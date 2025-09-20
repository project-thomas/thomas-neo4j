package com.thomas.database.neo4j.transformer

import java.math.BigDecimal
import java.math.BigInteger
import java.time.OffsetDateTime
import java.util.UUID
import org.neo4j.ogm.cypher.PropertyValueTransformer

class GenericValueTransformer(
    private val defaultTransformer: PropertyValueTransformer
) : PropertyValueTransformer {

    companion object {
        private val CONVERTABLE_VALUES = mapOf<Class<*>, PropertyValueTransformer>(
            BigInteger::class.java to PropertyValueTransformer { (it as BigInteger).toLong() },
            BigDecimal::class.java to PropertyValueTransformer{ (it as BigDecimal).toDouble() },
            UUID::class.java to PropertyValueTransformer{ (it as UUID).toString() },
            OffsetDateTime::class.java to PropertyValueTransformer{ (it as OffsetDateTime).toZonedDateTime() },
        )
    }

    override fun transformPropertyValue(
        propertyValue: Any?
    ): Any? = propertyValue?.let { value ->
        if (value is Collection<*>) {
            value.map { transformPropertyValue(it) }
        } else {
            (CONVERTABLE_VALUES[value::class.java] ?: defaultTransformer).transformPropertyValue(value)
        }
    }

}
