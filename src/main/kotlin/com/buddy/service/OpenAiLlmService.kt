package com.buddy.service

// TODO: Fix OpenAI client imports - version compatibility issue
// import com.aallam.openai.api.http.Timeout
// import com.aallam.openai.api.chat.ChatCompletionRequest
// import com.aallam.openai.api.chat.ChatMessage
// import com.aallam.openai.api.chat.ChatRole
// import com.aallam.openai.client.OpenAI
import com.buddy.config.AppConfig
import com.buddy.model.SearchResult
import kotlinx.coroutines.reactor.mono
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import java.time.Duration

@Service
@Primary
class OpenAiLlmService(
    private val appConfig: AppConfig
) : LlmService {
    
    // TODO: Fix OpenAI client initialization
    // private val openAI = OpenAI(
    //     token = appConfig.openai.apiKey,
    //     timeout = Timeout(socket = Duration.ofSeconds(60))
    // )
    
    override suspend fun generateAnswer(
        query: String,
        searchResults: List<SearchResult>,
        context: String?
    ): String {
        // TODO: Implement OpenAI integration
        return "OpenAI service temporarily disabled - needs dependency fix"
    }
    
    override fun generateStreamingAnswer(
        query: String,
        searchResults: List<SearchResult>,
        context: String?
    ): Flux<String> {
        return mono {
            generateAnswer(query, searchResults, context)
        }.flatMapMany { answer ->
            // Simulate streaming by splitting the answer into chunks
            val chunks = answer.chunked(50)
            Flux.fromIterable(chunks)
        }
    }
    
    override fun getModelName(): String = appConfig.openai.model
    
    private fun buildSystemPrompt(searchResults: List<SearchResult>, context: String?): String {
        val contextInfo = if (context != null) "Context: $context\n" else ""
        val searchInfo = if (searchResults.isNotEmpty()) {
            "Search Results:\n" + searchResults.joinToString("\n") { result ->
                "- ${result.title}: ${result.snippet} (${result.url})"
            }
        } else {
            "No search results available."
        }
        
        return """
            You are a helpful AI assistant. Use the following information to answer the user's question:
            
            $contextInfo
            $searchInfo
            
            Guidelines:
            - Provide accurate, helpful answers based on the search results
            - Cite sources when possible
            - Be concise but comprehensive
            - If the search results don't contain enough information, say so
            - Format your response clearly and professionally
        """.trimIndent()
    }
    
    private fun buildUserPrompt(query: String): String {
        return "Question: $query\n\nPlease provide a comprehensive answer based on the available information."
    }
}

