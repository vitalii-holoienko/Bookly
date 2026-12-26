package io.github.vitaliiholoienko.booklytics.domain.model

object Isbn {

    fun normalize(raw: String): String? {
        val compact = raw.filterNot { it == '-' || it == ' ' }.uppercase()
        return when (compact.length) {
            13 -> compact.takeIf { isValidIsbn13(it) }
            10 -> compact.takeIf { isValidIsbn10(it) }?.let(::isbn10To13)
            else -> null
        }
    }

    private fun isValidIsbn13(value: String): Boolean {
        if (!value.all(Char::isDigit) || !(value.startsWith("978") || value.startsWith("979"))) return false
        val sum = value.dropLast(1).mapIndexed { index, c -> c.digitToInt() * if (index % 2 == 0) 1 else 3 }.sum()
        return (10 - sum % 10) % 10 == value.last().digitToInt()
    }

    private fun isValidIsbn10(value: String): Boolean {
        if (!value.dropLast(1).all(Char::isDigit)) return false
        val last = value.last()
        val check = when {
            last == 'X' -> 10
            last.isDigit() -> last.digitToInt()
            else -> return false
        }
        val sum = value.dropLast(1).mapIndexed { index, c -> c.digitToInt() * (10 - index) }.sum() + check
        return sum % 11 == 0
    }

    private fun isbn10To13(value: String): String {
        val body = "978" + value.dropLast(1)
        val sum = body.mapIndexed { index, c -> c.digitToInt() * if (index % 2 == 0) 1 else 3 }.sum()
        return body + (10 - sum % 10) % 10
    }
}
