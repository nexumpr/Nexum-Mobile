package mx.nexum.app.core.offline

import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException

private data class CachedResponse(val storedAt: Long, val etag: String?, val body: String)

/**
 * Caché de solo lectura en la capa HTTP de los endpoints protegidos:
 * - GET 200: se guarda cifrado por usuario; si la API no responde (sin red, timeout o 502/503/504) se sirve lo último guardado.
 * - Escrituras: sin red se bloquean con un mensaje claro; nunca se encolan ni se simulan.
 * Los endpoints de autenticación, sesiones y exportaciones nunca se guardan.
 */
class OfflineCacheInterceptor(
    private val store: () -> OfflineBlobStore?,
    private val userId: () -> String?,
    private val networkAvailable: () -> Boolean,
    private val state: OfflineStateHolder,
    private val now: () -> Long = System::currentTimeMillis,
    private val writesLocked: () -> Boolean = { false },
    private val generation: () -> Int = { 0 }
) : Interceptor {
    private val gson = Gson()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        if (EXCLUDED.any { path.contains(it) }) return chain.proceed(request)
        return if (request.method == "GET") read(chain) else write(chain)
    }

    private fun write(chain: Interceptor.Chain): Response {
        val path = chain.request().url.encodedPath
        if (!networkAvailable() || writesLocked()) {
            if (QUIET.none { path.contains(it) }) state.notifyWriteBlocked()
            throw OfflineWriteBlockedException()
        }
        return try {
            chain.proceed(chain.request()).also { if (it.code < 500) state.markOnline(now()) }
        } catch (e: IOException) {
            state.markOffline()
            throw e
        }
    }

    private fun read(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val uid = userId()
        val gen = generation()
        val blobs = store()
        val key = request.url.toString()
        val response = try {
            chain.proceed(request)
        } catch (e: IOException) {
            return cached(request, uid, blobs, key) ?: run { state.markOffline(missingData = true); throw e }
        }
        if (response.code in UNAVAILABLE) {
            val fallback = cached(request, uid, blobs, key)
            if (fallback != null) { response.close(); return fallback }
            state.markOffline(missingData = true)
            return response
        }
        state.markOnline(now())
        // Una petición de otra cuenta o anterior al logout nunca escribe en la caché vigente.
        if (response.code == 200 && uid != null && blobs != null && gen == generation() && uid == userId()) {
            val peeked = response.peekBody(MAX_BYTES.toLong() + 1L)
            val text = peeked.string()
            if (text.length <= MAX_BYTES) {
                runCatching { blobs.put(uid, key, gson.toJson(CachedResponse(now(), response.header("ETag"), text)).toByteArray()) }
            }
        }
        return response
    }

    private fun cached(request: okhttp3.Request, uid: String?, blobs: OfflineBlobStore?, key: String): Response? {
        if (uid == null || blobs == null) return null
        val entry = blobs.get(uid, key)?.let { runCatching { gson.fromJson(String(it), CachedResponse::class.java) }.getOrNull() } ?: return null
        state.markOffline()
        return Response.Builder()
            .request(request).protocol(Protocol.HTTP_1_1).code(200).message("OK (datos guardados)")
            .header("X-Nexum-Offline", entry.storedAt.toString())
            .apply { entry.etag?.let { header("ETag", it) } }
            .body(entry.body.toResponseBody("application/json".toMediaType()))
            .build()
    }

    companion object {
        const val MAX_BYTES = 1_500_000
        private val UNAVAILABLE = setOf(502, 503, 504)
        /** Nunca se guardan ni se bloquean: autenticación y sesiones; exportaciones con datos completos. */
        private val EXCLUDED = listOf("/auth/", "/export", "/sessions")
        /** No se avisa al usuario cuando el bloqueo viene de tareas en segundo plano. */
        private val QUIET = listOf("push", "devices")
    }
}
