package com.thomas.database.neo4j.node

import com.thomas.database.neo4j.exception.Neo4JNodeException
import java.io.Serializable
import kotlin.reflect.full.hasAnnotation
import org.neo4j.ogm.annotation.NodeEntity

abstract class Neo4JNode<ID : Serializable> {

    abstract var id: ID

    //changed due to coverage athrow problem
    fun nodeName(): String {
        if (!this::class.hasAnnotation<NodeEntity>()) {
            throw Neo4JNodeException()
        }
        return this::class.annotations.filterIsInstance<NodeEntity>().first().value
    }

}
