package com.thomas.database.neo4j.converter

import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class OffsetDateTimeConverterTest {

    private val converter = OffsetDateTimeConverter()

    @Test
    fun `toGraphProperty should return null when value is null`() {
        val result = converter.toGraphProperty(null)
        assertNull(result)
    }

    @Test
    fun `toGraphProperty should convert OffsetDateTime to ZonedDateTime`() {
        val value = OffsetDateTime.of(2023, 3, 17, 10, 5, 30, 123_000_000, ZoneOffset.ofHours(-3))
        val result = converter.toGraphProperty(value)
        assertEquals(value.toZonedDateTime(), result)
    }

    @Test
    fun `toEntityAttribute should return null when value is null`() {
        val result = converter.toEntityAttribute(null)
        assertNull(result)
    }

    @Test
    fun `toEntityAttribute should convert ZonedDateTime to OffsetDateTime`() {
        val zonedDateTime = ZonedDateTime.of(2023, 3, 17, 10, 5, 30, 987_000_000, ZoneOffset.UTC)
        val offsetDateTime = zonedDateTime.toOffsetDateTime()
        val result = converter.toEntityAttribute(zonedDateTime)
        assertEquals(offsetDateTime, result)
    }
}
