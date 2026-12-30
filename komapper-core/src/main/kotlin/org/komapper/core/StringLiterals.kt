package org.komapper.core

/**
 * Helpers for embedding a string value directly in SQL as a string literal.
 *
 * Komapper embeds literal values without escaping them. A value can be embedded safely only when it
 * cannot end the literal early. This object rejects any value that could do so.
 */
@ThreadSafe
object StringLiterals {
    /**
     * Checks whether the value can be embedded in SQL as a string literal.
     *
     * A single quote is allowed only when it is already escaped as two consecutive single quotes (`''`).
     *
     * @param value the value to check
     * @param backslashEscapes whether the database treats a backslash as an escape character inside string literals,
     * as MySQL and MariaDB do with their default settings. If `true`, a backslash is not allowed.
     * @exception IllegalArgumentException if the value could end the literal early
     */
    fun check(value: String, backslashEscapes: Boolean = false) {
        if (containsUnescapedSingleQuote(value)) {
            throw IllegalArgumentException("The value must not contain the single quote.")
        }
        if (backslashEscapes && value.contains('\\')) {
            throw IllegalArgumentException("The value must not contain the backslash.")
        }
    }

    /**
     * Checks the value with [check] and encloses it in single quotes.
     *
     * @param value the value to quote
     * @param backslashEscapes whether the database treats a backslash as an escape character inside string literals
     * @return the string literal, or `null` keyword if the value is null
     * @exception IllegalArgumentException if the value could end the literal early
     */
    fun quote(value: String?, backslashEscapes: Boolean = false): String {
        if (value == null) return "null"
        check(value, backslashEscapes)
        return "'$value'"
    }

    internal fun containsUnescapedSingleQuote(value: String): Boolean {
        var quote = false
        for (c in value) {
            if (c == '\'') {
                quote = !quote
            } else if (quote) {
                return true
            }
        }
        return quote
    }
}
