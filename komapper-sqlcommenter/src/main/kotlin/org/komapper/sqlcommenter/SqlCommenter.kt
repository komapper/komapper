package org.komapper.sqlcommenter

import io.opentelemetry.api.trace.Span
import io.opentelemetry.api.trace.SpanContext
import org.komapper.core.Statement
import org.komapper.core.StatementInspector
import org.komapper.core.StatementPart
import java.net.URLEncoder

/**
 * Appends the current OpenTelemetry trace context to SQL statements as a comment.
 *
 * The comment follows the [sqlcommenter specification](https://google.github.io/sqlcommenter/spec/).
 * It is empty when there is no sampled span.
 */
class SqlCommenter : StatementInspector {
    override fun inspect(statement: Statement): Statement {
        val comment = createComment(Span.current().spanContext)
        return statement.copy(parts = statement.parts + StatementPart.Text(comment))
    }

    private fun createComment(context: SpanContext): String {
        if (!context.isValid || !context.isSampled) return ""
        val traceParent = "00-${context.traceId}-${context.spanId}-${context.traceFlags.asHex()}"
        val traceState = context.traceState.asMap().entries.joinToString(",") { (key, value) -> "$key=$value" }
        // The specification requires the keys to be sorted
        return listOf("traceparent" to traceParent, "tracestate" to traceState)
            .filter { (_, value) -> value.isNotEmpty() }
            .joinToString(",", prefix = "/*", postfix = "*/") { (key, value) -> "$key='${encode(value)}'" }
    }

    // URLEncoder also encodes single quotes and slashes, so a value can't end the literal or the comment
    private fun encode(value: String): String {
        return URLEncoder.encode(value, Charsets.UTF_8).replace("+", "%20")
    }
}
