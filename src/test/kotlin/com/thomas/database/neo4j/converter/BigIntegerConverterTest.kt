package com.thomas.database.neo4j.converter

import java.math.BigInteger
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class BigIntegerConverterTest {

    private val converter = BigIntegerConverter()

    @Test
    fun `toGraphProperty should return null when value is null`() {
        val result = converter.toGraphProperty(null)
        assertNull(result)
    }

    @Test
    fun `toGraphProperty should convert BigInteger to Long`() {
        val value = BigInteger.valueOf(Long.MAX_VALUE)
        val result = converter.toGraphProperty(value)
        assertEquals(value.toLong(), result)
    }

    @Test
    fun `toEntityAttribute should return null when value is null`() {
        val result = converter.toEntityAttribute(null)
        assertNull(result)
    }

    @Test
    fun `toEntityAttribute should convert Long to BigInteger`() {
        val value = Long.MAX_VALUE
        val result = converter.toEntityAttribute(value)
        assertEquals(value.toBigInteger(), result)
    }
}
