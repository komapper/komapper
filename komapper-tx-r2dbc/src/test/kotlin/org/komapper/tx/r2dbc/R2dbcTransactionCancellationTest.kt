package org.komapper.tx.r2dbc

import io.r2dbc.pool.ConnectionPool
import io.r2dbc.pool.ConnectionPoolConfiguration
import io.r2dbc.spi.ConnectionFactories
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.komapper.core.dsl.Meta
import org.komapper.core.dsl.QueryDsl
import org.komapper.dialect.h2.r2dbc.H2R2dbcDialect
import org.komapper.r2dbc.R2dbcDatabase
import java.time.Duration
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class R2dbcTransactionCancellationTest {
    private val pool = ConnectionPool(
        ConnectionPoolConfiguration.builder(ConnectionFactories.get("r2dbc:h2:mem:///cancellation-test;DB_CLOSE_DELAY=-1"))
            .maxSize(2)
            .maxAcquireTime(Duration.ofSeconds(3))
            .build(),
    )
    private val plainDb = R2dbcDatabase(pool, H2R2dbcDialect())
    private val db = plainDb
    private val address = Address(1, "STREET 1", 1)

    @Test
    fun withTransaction_cancel() = runBlocking {
        val a = Meta.address
        val started = CompletableDeferred<Unit>()
        val job = launch {
            db.withTransaction {
                db.runQuery { QueryDsl.insert(a).single(address) }
                started.complete(Unit)
                awaitCancellation()
            }
        }
        started.await()
        job.cancelAndJoin()
        assertEquals(0, acquiredSize())
        assertEquals(emptyList(), plainDb.runQuery { QueryDsl.from(a) })
    }

    @Test
    fun withTransaction_timeout() = runBlocking {
        // more times than the size of the pool
        repeat(3) {
            val result = withTimeoutOrNull(100) {
                db.withTransaction { awaitCancellation() }
            }
            assertNull(result)
        }
        assertEquals(0, acquiredSize())
    }

    @Test
    fun flowTransaction_cancel() = runBlocking {
        val a = Meta.address
        val started = CompletableDeferred<Unit>()
        val job = launch {
            db.flowTransaction<Unit> {
                db.runQuery { QueryDsl.insert(a).single(address) }
                started.complete(Unit)
                awaitCancellation()
            }.collect()
        }
        started.await()
        job.cancelAndJoin()
        assertEquals(0, acquiredSize())
        assertEquals(emptyList(), plainDb.runQuery { QueryDsl.from(a) })
    }

    @Test
    fun flowQuery_cancel() = runBlocking {
        val a = Meta.address
        db.runQuery { QueryDsl.insert(a).single(address) }
        val started = CompletableDeferred<Unit>()
        val job = launch {
            db.flowQuery { QueryDsl.from(a) }.collect {
                started.complete(Unit)
                awaitCancellation()
            }
        }
        started.await()
        job.cancelAndJoin()
        assertEquals(0, acquiredSize())
    }

    private fun acquiredSize(): Int = pool.metrics.get().acquiredSize()

    @BeforeTest
    fun before() = runBlocking {
        plainDb.runQuery { QueryDsl.create(Meta.address) }
    }

    @AfterTest
    fun after() = runBlocking {
        plainDb.runQuery { QueryDsl.executeScript("DROP ALL OBJECTS") }
        pool.dispose()
    }
}
