package com.buddy.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "app")
open class AppConfig {
    lateinit var openai: OpenAiConfig
    lateinit var claude: ClaudeConfig
    lateinit var search: SearchConfig
    lateinit var policy: PolicyConfig
    
    data class OpenAiConfig(
        var apiKey: String = "",
        var model: String = "gpt-4o",
        var maxTokens: Int = 4000,
        var temperature: Double = 0.7
    )
    
    data class ClaudeConfig(
        var apiKey: String = "",
        var model: String = "claude-3-5-sonnet-20241022",
        var maxTokens: Int = 4000
    )
    
    data class SearchConfig(
        var bing: BingConfig? = null,
        var serpapi: SerpApiConfig? = null
    )
    
    data class BingConfig(
        var apiKey: String = "",
        var endpoint: String = "https://api.bing.microsoft.com/v7.0/search"
    )
    
    data class SerpApiConfig(
        var apiKey: String = "",
        var endpoint: String = "https://serpapi.com/search"
    )
    
    data class PolicyConfig(
        var allowedDomains: List<String> = emptyList(),
        var blockedKeywords: List<String> = emptyList(),
        var maxSearchResults: Int = 10,
        var maxResponseLength: Int = 2000
    )
}

