package org.komapper.r2dbc

import org.komapper.core.type.ClobString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class R2dbcStringLiteralTest {
    @Test
    fun default() {
        assertEquals("'C:\\tmp'", R2dbcStringType("varchar").toLiteral("C:\\tmp"))
        assertEquals("'C:\\tmp'", R2dbcClobStringType("clob").toLiteral(ClobString("C:\\tmp")))
        assertEquals("null", R2dbcStringType("varchar").toLiteral(null))
        assertEquals("null", R2dbcClobStringType("clob").toLiteral(null))
    }

    @Test
    fun default_singleQuote() {
        assertFailsWith<IllegalArgumentException> { R2dbcStringType("varchar").toLiteral("it's") }
        assertFailsWith<IllegalArgumentException> { R2dbcClobStringType("clob").toLiteral(ClobString("it's")) }
    }

    @Test
    fun customToLiteral() {
        val stringType = R2dbcStringType("varchar") { "'" + it?.replace("'", "''") + "'" }
        val clobStringType = R2dbcClobStringType("clob") { "'" + it?.value?.replace("'", "''") + "'" }
        assertEquals("'it''s'", stringType.toLiteral("it's"))
        assertEquals("'it''s'", clobStringType.toLiteral(ClobString("it's")))
    }
}
