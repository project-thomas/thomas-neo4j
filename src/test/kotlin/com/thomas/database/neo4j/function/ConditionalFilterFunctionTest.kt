package com.thomas.database.neo4j.function

import java.util.function.UnaryOperator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.neo4j.ogm.cypher.BooleanOperator
import org.neo4j.ogm.cypher.ComparisonOperator
import org.neo4j.ogm.cypher.Filter
import org.neo4j.ogm.cypher.PropertyValueTransformer

class ConditionalFilterFunctionTest {

    private class PassthroughTransformer : PropertyValueTransformer {
        override fun transformPropertyValue(propertyValue: Any?): Any? = propertyValue
    }

    @Test
    fun `getValue devolve a lista de filtros`() {
        val f1 = Filter("age", ComparisonOperator.GREATER_THAN, 30)
        val f2 = Filter("name", ComparisonOperator.EQUALS, "Bob")
        val fn = ConditionalFilterFunction(listOf(f1, f2), BooleanOperator.AND)

        assertEquals(listOf(f1, f2), fn.value)
        assertEquals(listOf(f1, f2), fn.getValue())
    }

    @Test
    fun `expression concatena cyphers com operador e isola com parenteses e espaco`() {
        val f1 = Filter("age", ComparisonOperator.GREATER_THAN, 30)
        val f2 = Filter("name", ComparisonOperator.EQUALS, "Bob")

        val expected1 = f1.toCypher("n", false)
        val expected2 = f2.toCypher("n", false)
        val expected = "($expected1 ${BooleanOperator.AND} $expected2) "

        val fn = ConditionalFilterFunction(listOf(f1, f2), BooleanOperator.AND)
        val expr = fn.expression("n", "ignored", UnaryOperator.identity())

        assertEquals(expected, expr)
    }

    @Test
    fun `parameters combina os mapas de parametros de cada filtro`() {
        val f1 = Filter("age", ComparisonOperator.GREATER_THAN, 30)
        val f2 = Filter("name", ComparisonOperator.EQUALS, "Bob")

        val expected = f1.parameters() + f2.parameters()

        val fn = ConditionalFilterFunction(listOf(f1, f2), BooleanOperator.AND)
        val params = fn.parameters(UnaryOperator.identity(), PassthroughTransformer())

        assertEquals(expected, params)
        assertEquals(expected.size, params.size)
    }
}
