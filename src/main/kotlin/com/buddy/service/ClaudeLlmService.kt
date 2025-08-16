package com.buddy.service

import com.buddy.config.AppConfig
import com.buddy.model.SearchResult
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux

@Service
class ClaudeLlmService(
    private val appConfig: AppConfig
) : LlmService {
    
    override suspend fun generateAnswer(
        query: String,
        searchResults: List<SearchResult>,
        context: String?
    ): String {
        // TODO: Implement Claude API integration
        // For now, return a placeholder response
        return "Claude integration coming soon. Please use OpenAI service for now."
    }
    
    override fun generateStreamingAnswer(
        query: String,
        searchResults: List<SearchResult>,
        context: String?
    ): Flux<String> {
        return Flux.just("Claude integration coming soon. Please use OpenAI service for now.")
    }
    
    override fun getModelName(): String = appConfig.claude.model
}

