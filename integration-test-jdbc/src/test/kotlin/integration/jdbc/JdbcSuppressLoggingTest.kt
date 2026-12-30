package integration.jdbc

import integration.core.address
import org.junit.jupiter.api.extension.ExtendWith
import org.komapper.core.DefaultLoggerFacade
import org.komapper.core.ExecutionOptions
import org.komapper.core.LogCategory
import org.komapper.core.Logger
import org.komapper.core.LoggerFacade
import org.komapper.core.dsl.Meta
import org.komapper.core.dsl.QueryDsl
import org.komapper.jdbc.JdbcDatabase
import org.komapper.jdbc.JdbcDatabaseConfig
import kotlin.test.Test
import kotlin.test.assertTrue

@ExtendWith(JdbcEnv::class)
class JdbcSuppressLoggingTest(private val db: JdbcDatabase) {
    private class RecordingLogger : Logger {
        val categories = mutableListOf<String>()

        override fun trace(category: String, message: () -> String) = record(category, message)
        override fun debug(category: String, message: () -> String) = record(category, message)
        override fun info(category: String, message: () -> String) = record(category, message)
        override fun warn(category: String, message: () -> String) = record(category, message)
        override fun error(category: String, message: () -> String) = record(category, message)

        private fun record(category: String, message: () -> String) {
            message()
            categories.add(category)
        }
    }

    private fun createDatabase(logger: Logger, suppressLogging: Boolean?): JdbcDatabase {
        val base = db.config
        val config = object : JdbcDatabaseConfig by base {
            override val executionOptions: ExecutionOptions = base.executionOptions.copy(suppressLogging = suppressLogging)
            override val logger: Logger = logger
            override val loggerFacade: LoggerFacade = DefaultLoggerFacade(logger)
        }
        return JdbcDatabase(config)
    }

    @Test
    fun suppressedByDatabaseConfig() {
        val logger = RecordingLogger()
        val a = Meta.address
        createDatabase(logger, suppressLogging = true).runQuery {
            QueryDsl.from(a).where { a.addressId eq 1 }
        }
        assertTrue(logger.categories.none { it == LogCategory.SQL || it == LogCategory.SQL_WITH_ARGS }, logger.categories.toString())
    }

    @Test
    fun queryOptionOverridesDatabaseConfig() {
        val logger = RecordingLogger()
        val a = Meta.address
        createDatabase(logger, suppressLogging = true).runQuery {
            QueryDsl.from(a).where { a.addressId eq 1 }.options { it.copy(suppressLogging = false) }
        }
        assertTrue(logger.categories.contains(LogCategory.SQL), logger.categories.toString())
    }

    @Test
    fun notSuppressedByDefault() {
        val logger = RecordingLogger()
        val a = Meta.address
        createDatabase(logger, suppressLogging = null).runQuery {
            QueryDsl.from(a).where { a.addressId eq 1 }
        }
        assertTrue(logger.categories.contains(LogCategory.SQL), logger.categories.toString())
    }
}
