package com.thomas.database.neo4j.function

import com.thomas.database.neo4j.operator.FunctionOperator
import com.thomas.database.neo4j.transformer.GenericValueTransformer
import java.util.function.UnaryOperator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.neo4j.ogm.cypher.PropertyValueTransformer

class GenericFilterFunctionTest {

    private class RecordingOperator<V : Any> : FunctionOperator<V> {
        var lastParameter: String? = null
        var lastValue: Any? = null
        var lastTransformer: PropertyValueTransformer? = null

        override fun expression(property: String, parameter: String): String =
            "EXP:$property|$parameter"

        override fun parametersMap(
            parameter: String,
            value: V,
            transformer: PropertyValueTransformer
        ): Map<String, Any> {
            lastParameter = parameter
            lastValue = value
            lastTransformer = transformer
            return mapOf(parameter to "PM:$value:${transformer::class.simpleName}")
        }
    }

    private class PassthroughTransformer : PropertyValueTransformer {
        override fun transformPropertyValue(propertyValue: Any?): Any? = propertyValue
    }

    @Test
    fun `expression formata propriedade com backticks e usa o nome de parametro unico`() {
        val operator = RecordingOperator<Any>()
        val gf = GenericFilterFunction("abc", operator)
        val unique: UnaryOperator<String> = UnaryOperator { it + "_UNIQ" }

        val cypher = gf.expression("n", "field", unique)

        assertEquals("EXP:n.`field`|property_UNIQ", cypher)
    }

    @Test
    fun `parameters delega ao operador com GenericValueTransformer e valor correto`() {
        val operator = RecordingOperator<Any>()
        val gf = GenericFilterFunction("value123", operator)
        val unique: UnaryOperator<String> = UnaryOperator { s -> "${s}_UNIQ" }
        val base = PassthroughTransformer()

        val params = gf.parameters(unique, base)

        assertEquals(1, params.size)
        assertEquals("PM:value123:GenericValueTransformer", params["property_UNIQ"])
        assertEquals("property_UNIQ", operator.lastParameter)
        assertEquals("value123", operator.lastValue)
        // garante que o transformer repassado seja o wrapper GenericValueTransformer
        assertSame(GenericValueTransformer::class.java, operator.lastTransformer!!::class.java)
    }

    @Test
    fun `getValue retorna o valor original`() {
        val operator = RecordingOperator<Any>()
        val gf = GenericFilterFunction(777, operator)

        assertEquals(777, gf.value)
        assertEquals(777, gf.getValue())
    }
}
