package org.komapper.core.dsl.options

import org.komapper.core.ExecutionOptions
import org.komapper.core.ExecutionOptionsProvider
import org.komapper.core.ThreadSafe

@ThreadSafe
interface QueryOptions : ExecutionOptionsProvider {
    /**
     * The query timeout in seconds.
     */
    val queryTimeoutSeconds: Int?

    /**
     * Whether to suppress SQL logging.
     * When this is `false`, the value in the database configuration is used.
     */
    val suppressLogging: Boolean

    override fun getExecutionOptions(): ExecutionOptions {
        return ExecutionOptions(
            queryTimeoutSeconds = queryTimeoutSeconds,
            // false must not override the database configuration, because it is also the default value
            suppressLogging = if (suppressLogging) true else null,
        )
    }
}
