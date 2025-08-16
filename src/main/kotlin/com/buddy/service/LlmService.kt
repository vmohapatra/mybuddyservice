package com.buddy.service

import com.buddy.model.SearchResult
import reactor.core.publisher.Flux

interface LlmService {
    suspend fun generateAnswer(
        query: String,
        searchResults: List<SearchResult>,
        context: String? = null
    ): String
    
    fun generateStreamingAnswer(
        query: String,
        searchResults: List<SearchResult>,
        context: String? = null
    ): Flux<String>
    
    fun getModelName(): String
}

