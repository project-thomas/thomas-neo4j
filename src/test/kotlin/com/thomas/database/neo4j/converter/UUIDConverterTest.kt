package com.thomas.database.neo4j.converter

import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class UUIDConverterTest {

    private val converter = UUIDConverter()

    @Test
    fun `toGraphProperty should return null when value is null`() {
        val result = converter.toGraphProperty(null)
        assertNull(result)
    }

    @Test
    fun `toGraphProperty should convert UUID to String`() {
        val value = UUID.randomUUID()
        val result = converter.toGraphProperty(value)
        assertEquals(value.toString(), result)
    }

    @Test
    fun `toEntityAttribute should return null when value is null`() {
        val result = converter.toEntityAttribute(null)
        assertNull(result)
    }

    @Test
    fun `toEntityAttribute should convert valid String to UUID`() {
        val value = UUID.randomUUID()
        val result = converter.toEntityAttribute(value.toString())
        assertEquals(value, result)
    }

    @Test
    fun `toEntityAttribute should return null for invalid UUID String`() {
        val result = converter.toEntityAttribute("this-is-not-an-uuid")
        assertNull(result)
    }
}
