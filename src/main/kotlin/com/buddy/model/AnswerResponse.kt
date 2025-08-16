package com.buddy.model

data class AnswerResponse(
    val answer: String,
    val sources: List<Source>,
    val query: String,
    val timestamp: Long = System.currentTimeMillis(),
    val model: String,
    val processingTime: Long
)

data class Source(
    val title: String,
    val url: String,
    val snippet: String,
    val relevanceScore: Double
)

data class StreamingChunk(
    val content: String,
    val isComplete: Boolean = false,
    val sources: List<Source> = emptyList(),
    val error: String? = null
)

