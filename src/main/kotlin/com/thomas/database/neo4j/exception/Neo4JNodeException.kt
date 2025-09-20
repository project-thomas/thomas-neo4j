package com.thomas.database.neo4j.exception

import com.thomas.core.exception.ApplicationException
import com.thomas.core.exception.ErrorType.INVALID_ENTITY

class Neo4JNodeException : ApplicationException(
    message = "Neo4JNode classes must have @NodeEntity annotation",
    type = INVALID_ENTITY
)
