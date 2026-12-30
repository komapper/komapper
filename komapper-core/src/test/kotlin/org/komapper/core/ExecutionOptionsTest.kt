package org.komapper.core

import org.komapper.core.dsl.options.DeleteOptions
import org.komapper.core.dsl.options.InsertOptions
import org.komapper.core.dsl.options.SelectOptions
import org.komapper.core.dsl.options.TemplateSelectOptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class ExecutionOptionsTest {
    @Test
    fun plus() {
        val a = ExecutionOptions(batchSize = 1, fetchSize = 1)
        val b = ExecutionOptions(fetchSize = 2, maxRows = 2)
        val c = a + b
        assertEquals(1, c.batchSize)
        assertEquals(2, c.fetchSize)
        assertEquals(2, c.maxRows)
    }

    @Test
    fun getValidBatchSize_default() {
        val options = ExecutionOptions()
        assertEquals(10, options.getValidBatchSize())
    }

    @Test
    fun getValidBatchSize_zero() {
        val options = ExecutionOptions(batchSize = 0)
        assertEquals(10, options.getValidBatchSize())
    }

    @Test
    fun getValidBatchSize_negativeNumber() {
        val options = ExecutionOptions(batchSize = -1)
        assertEquals(10, options.getValidBatchSize())
    }

    @Test
    fun getValidBatchSize_positiveNumber() {
        val options = ExecutionOptions(batchSize = 1)
        assertEquals(1, options.getValidBatchSize())
    }

    @Test
    fun suppressLogging_configTrue_queryDefault() {
        val config = ExecutionOptions(suppressLogging = true)
        listOf(
            SelectOptions.DEFAULT,
            InsertOptions.DEFAULT,
            DeleteOptions.DEFAULT,
            TemplateSelectOptions.DEFAULT,
        ).forEach { options ->
            val merged = config + options.getExecutionOptions()
            assertEquals(true, merged.suppressLogging, options.toString())
        }
    }

    @Test
    fun suppressLogging_configTrue_queryFalse() {
        val config = ExecutionOptions(suppressLogging = true)
        val merged = config + SelectOptions(suppressLogging = false).getExecutionOptions()
        assertEquals(false, merged.suppressLogging)
    }

    @Test
    fun suppressLogging_configDefault_queryTrue() {
        val config = ExecutionOptions()
        val merged = config + SelectOptions(suppressLogging = true).getExecutionOptions()
        assertEquals(true, merged.suppressLogging)
    }

    @Test
    fun suppressLogging_configDefault_queryDefault() {
        val config = ExecutionOptions()
        val merged = config + SelectOptions.DEFAULT.getExecutionOptions()
        assertNull(merged.suppressLogging)
    }
}
