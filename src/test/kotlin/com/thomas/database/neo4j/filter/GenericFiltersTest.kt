package com.thomas.database.neo4j.filter

import com.thomas.database.neo4j.node.Neo4JNode
import kotlin.reflect.jvm.javaField
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.neo4j.ogm.annotation.Property
import org.neo4j.ogm.cypher.Filters

private class TestNode(
    override var id: Long = 0L
) : Neo4JNode<Long>()

private data class TestEntity(
    @Property(name = "aliased_name")
    val name: String? = null,
    val city: String? = null,
    val node: TestNode? = null
)

class GenericFiltersTest {

    @Test
    fun `nodePropertyName returns alias when annotated and property name otherwise`() {
        val alias = TestEntity::name.nodePropertyName()
        val plain = TestEntity::city.nodePropertyName()

        assertEquals("aliased_name", alias)
        assertEquals("city", plain)
    }

    @Test
    fun `isEquals and isNotEquals produce correct Filter and negation`() {
        val f1 = isEquals(TestEntity::name, "Alice")
        val f2 = isNotEquals(TestEntity::city, "Paris")

        assertEquals("aliased_name", f1.propertyName)
        assertEquals("test.`aliased_name` = \$`aliased_name_0`", f1.toCypher("test", false).trim())
        assertTrue(!f1.isNegated)

        assertEquals("city", f2.propertyName)
        assertEquals("NOT(test.`city` = \$`city_0` )", f2.toCypher("test", false).trim())
        assertTrue(f2.isNegated)

        val c1 = f1.toCypher("n", false)
        val c2 = f2.toCypher("n", false)
        assertTrue(c1.contains("n.`aliased_name`"))
        assertTrue(c2.contains("n.`city`"))
    }

    @Test
    fun `isNull e isNotNull produzem operador e negacao esperados`() {
        val f1 = isNull(TestEntity::name)
        val f2 = isNotNull(TestEntity::city)

        assertEquals("aliased_name", f1.propertyName)
        assertEquals("test.`aliased_name` IS NULL", f1.toCypher("test", false).trim())
        assertTrue(!f1.isNegated)

        assertEquals("city", f2.propertyName)
        assertEquals("NOT(test.`city` IS NULL )", f2.toCypher("test", false).trim())
        assertTrue(f2.isNegated)

        val c1 = f1.toCypher("n", false)
        val c2 = f2.toCypher("n", false)
        assertTrue(c1.contains("IS NULL"))
        assertTrue(c2.contains("IS NULL"))
    }

    @Test
    fun `inValues e notInValues sem null escolhem operadores sem INCLUDE_NULL`() {
        val fIn = inValues(TestEntity::name, listOf("A", "B"))
        val fNotIn = notInValues(TestEntity::city, listOf("X", "Y"))

        val cyIn = fIn.toCypher("n", false)
        val cyNotIn = fNotIn.toCypher("n", false)

        assertTrue(cyIn.contains(" IN "))
        assertTrue(cyIn.contains("IS NOT NULL")) // variante IN sem null
        assertTrue(!cyIn.contains("NOT("))

        assertTrue(cyNotIn.contains("NOT("))      // NOT IN
        assertTrue(cyNotIn.contains(" IS NULL"))  // variante NOT IN sem null
    }

    @Test
    fun `inValues e notInValues com null escolhem operadores INCLUDE_NULL`() {
        val fIn = inValues(TestEntity::name, listOf("A", null, "B"))
        val fNotIn = notInValues(TestEntity::city, listOf("X", null, "Y"))

        val cyIn = fIn.toCypher("n", false)
        val cyNotIn = fNotIn.toCypher("n", false)

        assertTrue(cyIn.contains(" IN "))
        assertTrue(cyIn.contains(" IS NULL"))     // variante IN_INCLUDE_NULL
        assertTrue(!cyIn.contains("NOT("))

        assertTrue(cyNotIn.contains("NOT("))      // NOT_IN_INCLUDE_NULL
        assertTrue(cyNotIn.contains("IS NOT NULL"))
    }

    @Test
    fun `variantes aninhadas setam nome e tipo da propriedade corretamente`() {
        val fEq = isEquals<Long, String, TestNode>(TestEntity::city, TestEntity::node, "C1")
        val fNeq = isNotEquals<Long, String, TestNode>(TestEntity::city, TestEntity::node, "C2")
        val fNull = isNull<Long, String, TestNode>(TestEntity::city, TestEntity::node)
        val fNotNull = isNotNull<Long, String, TestNode>(TestEntity::city, TestEntity::node)
        val fIn = inValues<Long, String, TestNode>(TestEntity::city, TestEntity::node, listOf("A", null, "B"))
        val fNotIn = notInValues<Long, String, TestNode>(TestEntity::city, TestEntity::node, listOf("X", "Y"))

        listOf(fEq, fNeq, fNull, fNotNull, fIn, fNotIn).forEach { f ->
            assertEquals(TestEntity::node.name, f.nestedPropertyName)
            assertEquals(TestEntity::node.javaField!!.type, f.nestedPropertyType)
        }
    }

    @Test
    fun `or combina filtros com OR e isola em parenteses`() {
        val f1 = isEquals(TestEntity::name, "Alice")
        val f2 = isNull(TestEntity::city)

        val result = or(f1, f2)
        val cy = result.toCypher("n", false)

        assertTrue(cy.startsWith("("))
        assertTrue(cy.contains(" OR "))
        assertTrue(cy.endsWith(") "))
    }

    @Test
    fun `and agrega filtros via Filters com AND`() {
        val f1 = isEquals(TestEntity::name, "Alice")
        val f2 = isNotNull(TestEntity::city)

        val agg: Filters = and(listOf(f1, f2))
        val cy = agg.joinToString(""){it.toCypher("test", false)}

        assertEquals("AND test.`aliased_name` = \$`aliased_name_0` AND NOT(test.`city` IS NULL )", cy.trim())
    }

}
