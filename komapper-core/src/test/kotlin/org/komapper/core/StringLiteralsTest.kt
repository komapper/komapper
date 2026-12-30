package org.komapper.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StringLiteralsTest {
    @Test
    fun quote() {
        assertEquals("'abc'", StringLiterals.quote("abc"))
        assertEquals("''", StringLiterals.quote(""))
        assertEquals("'it''s'", StringLiterals.quote("it''s"))
    }

    @Test
    fun quote_singleQuote() {
        assertFailsWith<IllegalArgumentException> {
            StringLiterals.quote("x' or '1'='1")
        }
    }

    @Test
    fun quote_backslash() {
        assertFailsWith<IllegalArgumentException> {
            StringLiterals.quote("a\\", backslashEscapes = true)
        }
        // On MySQL this would become '\'' or 1=1 -- ', which ends the literal after the first quote pair.
        assertFailsWith<IllegalArgumentException> {
            StringLiterals.quote("\\'' or 1=1 -- ", backslashEscapes = true)
        }
    }

    @Test
    fun quote_backslash_notEscapeCharacter() {
        assertEquals("'C:\\tmp'", StringLiterals.quote("C:\\tmp"))
    }

    @Test
    fun quote_null() {
        assertEquals("null", StringLiterals.quote(null))
    }

    @Test
    fun dryRunDataOperator() {
        assertEquals("'abc'", DryRunDataOperator.formatValueToLiteral("abc", kotlin.reflect.typeOf<String>()))
        assertFailsWith<IllegalArgumentException> {
            DryRunDataOperator.formatValueToLiteral("x' or '1'='1", kotlin.reflect.typeOf<String>())
        }
    }
}
