package com.thomas.database.neo4j.converter

import java.math.BigDecimal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class BigDecimalConverterTest {

    private val converter = BigDecimalConverter()

    @Test
    fun `toGraphProperty should return null when value is null`() {
        val result = converter.toGraphProperty(null)
        assertNull(result)
    }

    @Test
    fun `toGraphProperty should convert BigDecimal to Double`() {
        val value = BigDecimal("12345.625")
        val result = converter.toGraphProperty(value)
        assertEquals(value.toDouble(), result)
    }

    @Test
    fun `toEntityAttribute should return null when value is null`() {
        val result = converter.toEntityAttribute(null)
        assertNull(result)
    }

    @Test
    fun `toEntityAttribute should convert Double to BigDecimal`() {
        val value = 12345.625
        val result = converter.toEntityAttribute(value)
        assertEquals(value.toBigDecimal(), result)
    }
}
