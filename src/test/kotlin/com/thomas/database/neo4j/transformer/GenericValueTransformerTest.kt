package com.thomas.database.neo4j.transformer

import java.math.BigDecimal
import java.math.BigInteger
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.neo4j.ogm.cypher.PropertyValueTransformer

class GenericValueTransformerTest {

    private class RecordingDefaultTransformer : PropertyValueTransformer {
        val calls = mutableListOf<Any?>()
        override fun transformPropertyValue(propertyValue: Any?): Any? {
            calls.add(propertyValue)
            return "DEFAULT:$propertyValue"
        }
    }

    @Test
    fun `transformPropertyValue returns null for null input without calling default transformer`() {
        val defaultT = RecordingDefaultTransformer()
        val transformer = GenericValueTransformer(defaultT)

        val result = transformer.transformPropertyValue(null)

        assertNull(result)
        assertTrue(defaultT.calls.isEmpty(), "Default transformer should not be called for null input")
    }

    @Test
    fun `transformPropertyValue converts supported scalar types without calling default transformer`() {
        val defaultT = RecordingDefaultTransformer()
        val transformer = GenericValueTransformer(defaultT)

        val bigInt = BigInteger.valueOf(123L)
        val bigDec = BigDecimal("123.5") // valor exato em double
        val uuid = UUID.randomUUID()
        val odt = OffsetDateTime.of(2024, 1, 15, 12, 30, 0, 0, ZoneOffset.UTC)

        val r1 = transformer.transformPropertyValue(bigInt)
        val r2 = transformer.transformPropertyValue(bigDec)
        val r3 = transformer.transformPropertyValue(uuid)
        val r4 = transformer.transformPropertyValue(odt)

        assertEquals(123L, r1)
        assertEquals(123.5, r2)
        assertEquals(uuid.toString(), r3)
        assertEquals(odt.toZonedDateTime(), r4)

        assertTrue(defaultT.calls.isEmpty())
    }

    private data class Foo(val x: Int)

    @Test
    fun `transformPropertyValue falls back to default transformer for unknown type`() {
        val defaultT = RecordingDefaultTransformer()
        val transformer = GenericValueTransformer(defaultT)
        val foo = Foo(7)

        val result = transformer.transformPropertyValue(foo)

        assertEquals("DEFAULT:$foo", result)
        assertEquals(listOf(foo), defaultT.calls)
    }

    @Test
    fun `transformPropertyValue maps collections recursively with mixed elements including nulls`() {
        val defaultT = RecordingDefaultTransformer()
        val transformer = GenericValueTransformer(defaultT)

        val uuid = UUID.randomUUID()
        val bi = BigInteger.valueOf(7L)
        val bd = BigDecimal("123.5") // exato em double
        val odt = OffsetDateTime.of(2024, 1, 15, 12, 30, 0, 0, ZoneOffset.UTC)

        val input = listOf<Any?>(
            bi,
            uuid,
            bd,
            "plain",
            null,
            odt
        )

        val result = transformer.transformPropertyValue(input)

        val expected = listOf(
            7L,
            uuid.toString(),
            123.5,
            "DEFAULT:plain",
            null,
            odt.toZonedDateTime()
        )

        assertEquals(expected, result)
        assertEquals(listOf("plain"), defaultT.calls)
    }

    @Test
    fun `transformPropertyValue handles nested collections recursively`() {
        val defaultT = RecordingDefaultTransformer()
        val transformer = GenericValueTransformer(defaultT)

        val uuid = UUID.randomUUID()
        val nested = listOf(uuid, "x")

        val input = listOf(
            BigInteger.ONE,
            nested
        )

        val result = transformer.transformPropertyValue(input)

        val expected = listOf(
            1L,
            listOf(uuid.toString(), "DEFAULT:x")
        )

        assertEquals(expected, result)
        assertEquals(listOf("x"), defaultT.calls)
    }
}
