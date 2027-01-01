package org.komapper.sqlcommenter

import io.opentelemetry.api.trace.Span
import io.opentelemetry.api.trace.SpanContext
import io.opentelemetry.api.trace.TraceFlags
import io.opentelemetry.api.trace.TraceState
import org.komapper.core.Statement
import org.komapper.core.StatementPart
import kotlin.test.Test
import kotlin.test.assertEquals

internal class SqlCommenterTest {
    private val traceId = "0af7651916cd43dd8448eb211c80319c"
    private val spanId = "b7ad6b7169203331"

    @Test
    fun inspect() {
        val inspector = SqlCommenter()
        val statement = Statement(listOf(StatementPart.Text("select * from employee")))
        val newStatement = inspector.inspect(statement)
        assertEquals(2, newStatement.parts.size)
    }

    @Test
    fun noSpan() {
        assertEquals("", comment())
    }

    @Test
    fun sampled() {
        val comment = withSpan(TraceFlags.getSampled()) { comment() }
        assertEquals("/*traceparent='00-$traceId-$spanId-01'*/", comment)
    }

    @Test
    fun notSampled() {
        val comment = withSpan(TraceFlags.getDefault()) { comment() }
        assertEquals("", comment)
    }

    @Test
    fun traceState() {
        val traceState = TraceState.builder().put("congo", "t61rcWkgMzE").build()
        val comment = withSpan(TraceFlags.getSampled(), traceState) { comment() }
        assertEquals("/*traceparent='00-$traceId-$spanId-01',tracestate='congo%3Dt61rcWkgMzE'*/", comment)
    }

    @Test
    fun traceState_multipleEntries() {
        val traceState = TraceState.builder().put("rojo", "1").put("congo", "2").build()
        val expected = traceState.asMap().entries.joinToString("%2C") { (key, value) -> "$key%3D$value" }
        val comment = withSpan(TraceFlags.getSampled(), traceState) { comment() }
        assertEquals("/*traceparent='00-$traceId-$spanId-01',tracestate='$expected'*/", comment)
    }

    @Test
    fun traceState_specialCharacters() {
        val traceState = TraceState.builder().put("vendor", "a '*/?").build()
        val comment = withSpan(TraceFlags.getSampled(), traceState) { comment() }
        assertEquals(
            "/*traceparent='00-$traceId-$spanId-01',tracestate='vendor%3Da%20%27*%2F%3F'*/",
            comment,
        )
    }

    private fun comment(): String {
        val statement = Statement(listOf(StatementPart.Text("select * from employee")))
        val part = SqlCommenter().inspect(statement).parts.last() as StatementPart.Text
        return part.text.toString()
    }

    private fun <T> withSpan(
        flags: TraceFlags,
        traceState: TraceState = TraceState.getDefault(),
        block: () -> T,
    ): T {
        val context = SpanContext.create(traceId, spanId, flags, traceState)
        return Span.wrap(context).makeCurrent().use { block() }
    }
}
