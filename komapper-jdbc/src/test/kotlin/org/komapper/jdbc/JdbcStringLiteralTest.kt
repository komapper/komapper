package org.komapper.jdbc

import org.komapper.core.type.ClobString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class JdbcStringLiteralTest {
    @Test
    fun default() {
        assertEquals("'C:\\tmp'", JdbcStringType("varchar").toLiteral("C:\\tmp"))
        assertEquals("'C:\\tmp'", JdbcClobStringType("clob").toLiteral(ClobString("C:\\tmp")))
        assertEquals("null", JdbcStringType("varchar").toLiteral(null))
        assertEquals("null", JdbcClobStringType("clob").toLiteral(null))
    }

    @Test
    fun default_singleQuote() {
        assertFailsWith<IllegalArgumentException> { JdbcStringType("varchar").toLiteral("it's") }
        assertFailsWith<IllegalArgumentException> { JdbcClobStringType("clob").toLiteral(ClobString("it's")) }
    }

    @Test
    fun any() {
        assertEquals("null", JdbcAnyType("other").toLiteral(null))
        assertEquals("custom", JdbcAnyType("other") { "custom" }.toLiteral("abc"))
        assertFailsWith<IllegalArgumentException> { JdbcAnyType("other").toLiteral("abc") }
    }

    @Test
    fun customToLiteral() {
        val stringType = JdbcStringType("varchar") { "'" + it?.replace("'", "''") + "'" }
        val clobStringType = JdbcClobStringType("clob") { "'" + it?.value?.replace("'", "''") + "'" }
        assertEquals("'it''s'", stringType.toLiteral("it's"))
        assertEquals("'it''s'", clobStringType.toLiteral(ClobString("it's")))
    }
}
