package mx.nexum.app.core.network

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonSyntaxException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

private val SENSITIVE_EMAIL = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
private val SENSITIVE_CREDENTIAL = Regex(
    "(traceId|trace_id|token|authorization|password)\\s*[:=]\\s*[^\\s,;]+",
    RegexOption.IGNORE_CASE
)
private val SENSITIVE_LONG_VALUE = Regex("\\b[A-Za-z0-9_-]{24,}\\b")
private val WHITESPACE = Regex("\\s+")

/**
 * Adaptador seguro para ejecución de llamadas HTTP a través de Retrofit.
 * Captura excepciones de transporte y mapea códigos de estado de forma determinista.
 */
suspend fun <T> safeApiCall(
    gson: Gson = Gson(),
    apiCall: suspend () -> Response<T>
): ApiResult<T> {
    return try {
        val response = apiCall()
        val statusCode = response.code()

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Success(value = body, statusCode = statusCode)
            } else if (statusCode == 204) {
                @Suppress("UNCHECKED_CAST")
                ApiResult.Success(value = Unit as T, statusCode = statusCode)
            } else {
                ApiResult.NetworkFailure(NetworkErrorType.MalformedResponse("El cuerpo de la respuesta es nulo para el código $statusCode"))
            }
        } else {
            val errorBodyString = response.errorBody()?.string()
            val apiErrorDetail = parseApiErrorDetail(gson, errorBodyString)

            val httpError = when (statusCode) {
                400 -> HttpErrorType.BadRequest(apiErrorDetail)
                401 -> HttpErrorType.Unauthorized(apiErrorDetail)
                403 -> HttpErrorType.Forbidden(apiErrorDetail)
                404 -> HttpErrorType.NotFound(apiErrorDetail)
                409 -> HttpErrorType.Conflict(apiErrorDetail)
                412 -> HttpErrorType.PreconditionFailed(apiErrorDetail)
                422 -> HttpErrorType.UnprocessableEntity(apiErrorDetail)
                429 -> {
                    val retryAfter = response.headers()["Retry-After"]?.toIntOrNull()
                    HttpErrorType.RateLimited(retryAfterSeconds = retryAfter, errorDetail = apiErrorDetail)
                }
                in 500..599 -> HttpErrorType.ServerError(statusCode, apiErrorDetail?.message ?: "Error interno del servidor")
                else -> HttpErrorType.Other(statusCode, apiErrorDetail?.message ?: "Error HTTP no catalogado ($statusCode)")
            }

            ApiResult.HttpFailure(errorType = httpError, statusCode = statusCode)
        }
    } catch (e: SocketTimeoutException) {
        ApiResult.NetworkFailure(NetworkErrorType.Timeout(e.message ?: "Tiempo de espera agotado al conectar con el servidor"))
    } catch (e: UnknownHostException) {
        ApiResult.NetworkFailure(NetworkErrorType.NoConnectivity(e.message ?: "Sin resolución de nombre o sin conexión a internet"))
    } catch (e: ConnectException) {
        ApiResult.NetworkFailure(NetworkErrorType.NoConnectivity(e.message ?: "Fallo de conexión con el host remoto"))
    } catch (e: SSLException) {
        ApiResult.NetworkFailure(NetworkErrorType.SslFailure(e.message ?: "Fallo en la negociación TLS/SSL"))
    } catch (e: JsonSyntaxException) {
        ApiResult.NetworkFailure(NetworkErrorType.MalformedResponse(e.message ?: "Respuesta JSON no cumple con el esquema esperado"))
    } catch (e: IOException) {
        ApiResult.NetworkFailure(NetworkErrorType.NoConnectivity(e.message ?: "Error de E/S en transporte"))
    } catch (e: Throwable) {
        ApiResult.NetworkFailure(NetworkErrorType.Unknown(e))
    }
}

internal fun parseApiErrorDetail(gson: Gson = Gson(), json: String?): ApiErrorDetail? {
    if (json.isNullOrBlank()) return null
    return try {
        val root = gson.fromJson(json, JsonObject::class.java) ?: return null
        val errorObject = root.get("error")?.takeIf { it.isJsonObject }?.asJsonObject
        if (errorObject != null) {
            val code = jsonText(errorObject.get("code")).orEmpty()
            val message = jsonText(errorObject.get("message")).orEmpty()
            val traceId = jsonText(errorObject.get("traceId"))
            val details = mutableMapOf<String, Any>()
            val fieldErrors = mutableListOf<ApiFieldError>()
            appendFieldErrors(errorObject.get("details"), fieldErrors, details)
            return ApiErrorDetail(
                code = code,
                message = message,
                details = details.ifEmpty { null },
                fieldErrors = fieldErrors,
                traceId = traceId
            )
        }
        parseLooseApiError(root)
    } catch (_: Exception) {
        null
    }
}

internal fun formatApiErrorDetail(detail: ApiErrorDetail?): String? {
    if (detail == null) return null
    val fieldMessages = detail.fieldErrors.mapNotNull { error ->
        val field = error.field?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val reason = error.reason?.takeIf { it.isNotBlank() } ?: "inválido"
        "$field: $reason"
    }
    return listOfNotNull(
        detail.message.takeIf { it.isNotBlank() },
        fieldMessages.joinToString(" · ").takeIf { it.isNotBlank() }
    ).joinToString(" · ").takeIf { it.isNotBlank() }
}

internal fun formatUserFacingApiError(gson: Gson = Gson(), json: String?): String? =
    formatUserFacingApiErrorDetail(parseApiErrorDetail(gson, json))

internal fun formatUserFacingApiErrorDetail(detail: ApiErrorDetail?): String? {
    if (detail == null) return null
    val fieldMessages = detail.fieldErrors
        .mapNotNull { error ->
            val field = sanitizeUserText(error.field, 48)?.let(::friendlyField) ?: return@mapNotNull null
            val reason = sanitizeUserText(error.reason, 100) ?: "inválido"
            "$field: $reason"
        }
        .distinct()
        .take(2)
    val generalMessage = sanitizeUserText(detail.message, 100)
    val parts = (fieldMessages + listOfNotNull(generalMessage)).distinct().take(2)
    return parts.joinToString(" · ").takeIf { it.isNotBlank() }
}

private fun parseLooseApiError(root: JsonObject): ApiErrorDetail {
    val code = jsonText(root.get("code")).orEmpty()
    val detailText = jsonText(root.get("detail"))
    val message = jsonText(root.get("message"))?.takeIf { it.isNotBlank() } ?: detailText.orEmpty()
    val details = mutableMapOf<String, Any>()
    val fieldErrors = mutableListOf<ApiFieldError>()

    when (val rawDetail = root.get("detail")) {
        is JsonArray -> appendFieldErrors(rawDetail, fieldErrors, details)
        is JsonObject -> {
            if (jsonText(rawDetail.get("field")) != null) {
                appendFieldErrors(rawDetail, fieldErrors, details)
            } else {
                appendFieldErrors(rawDetail, fieldErrors, details)
                root.get("errors")?.let { appendFieldErrors(it, fieldErrors, details) }
            }
        }
        else -> root.get("errors")?.let { appendFieldErrors(it, fieldErrors, details) }
    }
    if (root.get("detail") !is JsonObject) {
        root.get("errors")?.let { appendFieldErrors(it, fieldErrors, details) }
    }

    return ApiErrorDetail(
        code = code,
        message = message,
        details = details.ifEmpty { null },
        fieldErrors = fieldErrors.distinct(),
        traceId = jsonText(root.get("traceId"))
    )
}

private fun appendFieldErrors(
    raw: JsonElement?,
    fieldErrors: MutableList<ApiFieldError>,
    details: MutableMap<String, Any>
) {
    when (raw) {
        is JsonArray -> raw.forEach { element ->
            if (!element.isJsonObject) return@forEach
            val item = element.asJsonObject
            val field = jsonText(item.get("field"))
                ?: jsonText(item.get("loc"))?.trim('.', '[', ']')?.substringAfterLast(',')?.trim().orEmpty()
            val reason = jsonText(item.get("reason"))
                ?: jsonText(item.get("message"))
                ?: jsonText(item.get("msg"))
            if (field.isNotBlank()) {
                fieldErrors += ApiFieldError(field, reason)
                details[field] = reason ?: ""
            }
        }

        is JsonObject -> {
            val field = jsonText(raw.get("field"))
            val reason = jsonText(raw.get("reason"))
                ?: jsonText(raw.get("message"))
                ?: jsonText(raw.get("msg"))
            if (!field.isNullOrBlank()) {
                fieldErrors += ApiFieldError(field, reason)
                raw.entrySet().forEach { (key, value) ->
                    details[key] = jsonText(value) ?: value.toString()
                }
            } else {
                raw.entrySet().forEach { (key, value) ->
                    val itemReason = jsonText(value)
                    if (!itemReason.isNullOrBlank() && key.isNotBlank() && key !in setOf("message", "code", "traceId")) {
                        fieldErrors += ApiFieldError(key, itemReason)
                        details[key] = itemReason
                    }
                }
            }
        }

        else -> Unit
    }
}

private fun jsonText(element: JsonElement?): String? =
    if (element != null && element.isJsonPrimitive) {
        element.asJsonPrimitive.asString.takeIf { it.isNotBlank() }
    } else {
        null
    }

private fun sanitizeUserText(raw: String?, maxLength: Int): String? {
    if (raw.isNullOrBlank()) return null
    val cleaned = raw
        .replace(SENSITIVE_CREDENTIAL, "[dato]")
        .replace(SENSITIVE_EMAIL, "[correo]")
        .replace(SENSITIVE_LONG_VALUE, "[dato]")
        .replace('\\', ' ')
        .replace('"', ' ')
        .replace(WHITESPACE, " ")
        .trim()
        .trim('*', '-', '_', '.', ':', ';', ',')
    if (cleaned.isBlank()) return null
    return if (cleaned.length > maxLength) cleaned.take(maxLength - 1) + "…" else cleaned
}

private fun friendlyField(field: String): String = when {
    field.equals("email", ignoreCase = true) -> "correo"
    field.equals("password", ignoreCase = true) -> "contraseña"
    field.equals("name", ignoreCase = true) -> "nombre"
    field.contains("income", ignoreCase = true) && field.contains("amount", ignoreCase = true) -> "ingreso mensual"
    field.contains("income", ignoreCase = true) && field.contains("frequency", ignoreCase = true) -> "frecuencia del ingreso"
    field.contains("recurringExpenses", ignoreCase = true) && field.contains("category", ignoreCase = true) -> "categoría del gasto"
    field.contains("recurringExpenses", ignoreCase = true) && field.contains("amount", ignoreCase = true) -> "monto del gasto"
    field.contains("recurringExpenses", ignoreCase = true) -> "gastos recurrentes"
    field.contains("privacy", ignoreCase = true) && field.contains("noticeVersion", ignoreCase = true) -> "versión del aviso"
    field.contains("privacy", ignoreCase = true) && field.contains("accepted", ignoreCase = true) -> "aceptación del aviso"
    field.contains("terms", ignoreCase = true) -> "términos"
    else -> field
}
