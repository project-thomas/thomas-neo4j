package com.thomas.database.neo4j.node

import com.thomas.database.neo4j.exception.Neo4JNodeException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.neo4j.ogm.annotation.NodeEntity

@NodeEntity("AnnotatedLabel")
private data class AnnotatedNode(
    override var id: Long = 0L
) : Neo4JNode<Long>()

private class NoAnnotationNode(
    override var id: Long = 0L
) : Neo4JNode<Long>()

class Neo4JNodeTest {

    @Test
    fun `nodeName returns value from NodeEntity annotation`() {
        val node = AnnotatedNode()
        assertEquals("AnnotatedLabel", node.nodeName())
    }

    @Test
    fun `nodeName throws when NodeEntity annotation is missing`() {
        val node = NoAnnotationNode()
        val exception = assertThrows(Neo4JNodeException::class.java) {
            node.nodeName()
        }
        assertEquals("Neo4JNode classes must have @NodeEntity annotation", exception.message)
    }
}
