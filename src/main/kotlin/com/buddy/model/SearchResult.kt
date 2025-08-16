package com.buddy.model

data class SearchResult(
    val title: String,
    val snippet: String,
    val url: String,
    val domain: String,
    val relevanceScore: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)

