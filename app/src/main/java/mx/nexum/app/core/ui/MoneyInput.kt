package mx.nexum.app.core.ui

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.Locale

sealed interface MoneyParse {
    /** [canonical] cumple el patrón del contrato: `^(0|[1-9][0-9]{0,11})\.[0-9]{2}$`. */
    data class Valid(val canonical: String) : MoneyParse
    data class Invalid(val message: String) : MoneyParse
}

/**
 * Interpretación única de importes escritos por el usuario (sin Double, sin redondeo silencioso).
 * Acepta enteros ("500"), uno o dos decimales ("100.5", "0.50") y separador de miles bien formado
 * ("1,500.25"). El separador decimal y el de miles dependen de la configuración regional; un separador
 * que pueda ser ambiguo se rechaza en lugar de adivinarse.
 */
object MoneyInput {
    const val MAX_INTEGER_DIGITS = 12

    fun parse(raw: String, locale: Locale = Locale.getDefault(), allowZero: Boolean = false): MoneyParse {
        val symbols = DecimalFormatSymbols.getInstance(locale)
        return parse(raw, symbols.decimalSeparator, symbols.groupingSeparator, allowZero)
    }

    fun parse(raw: String, decimal: Char, grouping: Char, allowZero: Boolean = false): MoneyParse {
        val text = raw.replace("$", "").trim()
        if (text.isEmpty()) return MoneyParse.Invalid("Ingresa el monto.")
        if (text.startsWith("-")) return MoneyParse.Invalid("El monto no puede ser negativo.")
        val example = "100${decimal}50"
        if (text.any { !it.isDigit() && it != decimal && it != grouping }) {
            return MoneyParse.Invalid("Escribe solo números y el separador decimal (\"$decimal\"). Ejemplo: $example.")
        }
        if (text.count { it == decimal } > 1) {
            return MoneyParse.Invalid("El monto solo puede tener un separador decimal. Ejemplo: $example.")
        }
        val integerRaw = text.substringBefore(decimal)
        val fraction = if (text.contains(decimal)) text.substringAfter(decimal) else ""
        if (fraction.contains(grouping)) {
            return MoneyParse.Invalid("Formato de monto no válido. Ejemplo: $example.")
        }
        val integer = when {
            !integerRaw.contains(grouping) -> integerRaw
            Regex("^[0-9]{1,3}(${Regex.escape(grouping.toString())}[0-9]{3})+$").matches(integerRaw) -> integerRaw.replace(grouping.toString(), "")
            else -> return MoneyParse.Invalid("Formato de monto no válido. Ejemplo: $example.")
        }
        if (fraction.length > 2) return MoneyParse.Invalid("El monto admite como máximo dos decimales.")
        val digits = integer.trimStart('0')
        if (digits.length > MAX_INTEGER_DIGITS) return MoneyParse.Invalid("El monto supera el máximo permitido.")
        val value = BigDecimal("${digits.ifEmpty { "0" }}.${fraction.ifEmpty { "0" }}").setScale(2)
        if (value.signum() < 0 || (value.signum() == 0 && !allowZero)) return MoneyParse.Invalid("El monto debe ser mayor que cero.")
        return MoneyParse.Valid(value.toPlainString())
    }

    /** Filtra lo escrito en el campo: solo dígitos y separadores; permite borrar y editar libremente. */
    fun sanitizeTyping(text: String, locale: Locale = Locale.getDefault()): String {
        val symbols = DecimalFormatSymbols.getInstance(locale)
        return text.filter { it.isDigit() || it == symbols.decimalSeparator || it == symbols.groupingSeparator }
    }
}
