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
     * A backslash is not allowed, because some databases, such as MySQL and MariaDB with their default settings,
     * treat it as an escape character inside string literals.
     *
     * @param value the value to check
     * @exception IllegalArgumentException if the value contains an unescaped single quote or a backslash
     */
    fun check(value: String) {
        if (containsUnescapedSingleQuote(value)) {
            throw IllegalArgumentException("The value must not contain the single quote.")
        }
        if (value.contains('\\')) {
            throw IllegalArgumentException("The value must not contain the backslash.")
        }
    }

    /**
     * Checks the value with [check] and encloses it in single quotes.
     *
     * @param value the value to quote
     * @return the string literal
     * @exception IllegalArgumentException if the value contains an unescaped single quote or a backslash
     */
    fun quote(value: String): String {
        check(value)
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
