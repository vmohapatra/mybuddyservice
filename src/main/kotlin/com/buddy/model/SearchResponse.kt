package com.buddy.model

data class SearchResponse(
    val results: List<SearchResult>,
    val totalResults: Int,
    val query: String,
    val searchTime: Long
)
