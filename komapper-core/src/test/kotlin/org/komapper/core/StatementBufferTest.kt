package org.komapper.core

import kotlin.reflect.typeOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class StatementBufferTest {
    @Test
    fun appendAndBind() {
        val buffer = StatementBuffer()
        buffer.append("aaa")
        buffer.bind(Value(1, typeOf<Int>()))
        buffer.append("bbb")
        buffer.bind(Value(2, typeOf<Int>()))
        assertEquals(
            listOf(
                StatementPart.Text("aaa"),
                StatementPart.Value(Value(1, typeOf<Int>())),
                StatementPart.Text("bbb"),
                StatementPart.Value(Value(2, typeOf<Int>())),
            ),
            buffer.parts,
        )
    }

    @Test
    fun appendStatement() {
        val buffer = StatementBuffer()
        buffer.append("aaa")
        buffer.bind(Value(1, typeOf<Int>()))
        buffer.append(
            Statement(
                listOf(
                    StatementPart.Text("bbb"),
                    StatementPart.Value(Value(2, typeOf<Int>())),
                    StatementPart.Text("ccc"),
                ),
            ),
        )
        assertEquals(
            listOf(
                StatementPart.Text("aaa"),
                StatementPart.Value(Value(1, typeOf<Int>())),
                StatementPart.Text("bbb"),
                StatementPart.Value(Value(2, typeOf<Int>())),
                StatementPart.Text("ccc"),
            ),
            buffer.parts,
        )
    }

    @Test
    fun toStatementKeepsItsOwnPartsWhenTheBufferIsReused() {
        val first = Value(1, typeOf<Int>())
        val buffer = StatementBuffer().append("select ").bind(first)
        val statement = buffer.toStatement()

        buffer.append(", ").bind(Value(2, typeOf<Int>()))

        assertEquals("select ?", statement.toSql())
        assertEquals(listOf(first), statement.args)
        assertEquals("select ?, ?", buffer.toStatement().toSql())
    }

    @Test
    fun cutBack() {
        val buffer = StatementBuffer()
        buffer.append("abc")
        buffer.append("def")
        buffer.cutBack(2)
        val expected: List<StatementPart> = listOf(StatementPart.Text("abc"), StatementPart.Text("d"))
        assertEquals(expected, buffer.parts)
    }

    @Test
    fun cutBack_error_lengthIsTooLarge() {
        val buffer = StatementBuffer()
        buffer.append("abc")
        buffer.append("def")
        assertFailsWith<IllegalStateException> {
            buffer.cutBack(4)
        }
        assertEquals("abcdef", buffer.toString())
    }

    @Test
    fun cutBack_error_lastElementIsPlaceHolder() {
        val buffer = StatementBuffer()
        buffer.append("abc")
        buffer.bind(Value(1, typeOf<Int>()))
        assertFailsWith<IllegalStateException> {
            buffer.cutBack(1)
        }
        assertEquals("abc?", buffer.toString())
        assertEquals(listOf(Value(1, typeOf<Int>())), buffer.toStatement().args)
    }
}
