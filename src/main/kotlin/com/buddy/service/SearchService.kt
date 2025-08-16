package com.buddy.service

import com.buddy.config.AppConfig
import com.buddy.model.SearchResult
import com.buddy.model.SearchResponse
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.util.UriComponentsBuilder
import java.net.URL

@Service
class SearchService(
    private val appConfig: AppConfig,
    private val webClient: WebClient
) {
    
    suspend fun searchBing(query: String, maxResults: Int = 10): SearchResponse {
        val startTime = System.currentTimeMillis()
        
        try {
            val response = webClient.get()
                .uri { uriBuilder ->
                    uriBuilder.path(appConfig.search.bing?.endpoint ?: "https://api.bing.microsoft.com/v7.0/search")
                        .queryParam("q", query)
                        .queryParam("count", maxResults)
                        .queryParam("mkt", "en-US")
                        .queryParam("responseFilter", "Webpages")
                        .build()
                }
                .header("Ocp-Apim-Subscription-Key", appConfig.search.bing?.apiKey ?: "")
                .retrieve()
                .awaitBody<BingSearchResponse>()
            
            val results = response.webPages?.value?.map { page ->
                SearchResult(
                    title = page.name,
                    snippet = page.snippet,
                    url = page.url,
                    domain = extractDomain(page.url),
                    relevanceScore = calculateRelevanceScore(page, query)
                )
            } ?: emptyList()
            
            return SearchResponse(
                results = results,
                totalResults = response.webPages?.totalEstimatedMatches ?: 0,
                query = query,
                searchTime = System.currentTimeMillis() - startTime
            )
            
        } catch (e: Exception) {
            // Fallback to SerpAPI if Bing fails
            return searchSerpApi(query, maxResults)
        }
    }
    
    suspend fun searchSerpApi(query: String, maxResults: Int = 10): SearchResponse {
        val startTime = System.currentTimeMillis()
        
        try {
            val response = webClient.get()
                .uri { uriBuilder ->
                    uriBuilder.path(appConfig.search.serpapi?.endpoint ?: "https://serpapi.com/search")
                        .queryParam("q", query)
                        .queryParam("num", maxResults)
                        .queryParam("api_key", appConfig.search.serpapi?.apiKey ?: "")
                        .build()
                }
                .retrieve()
                .awaitBody<SerpApiResponse>()
            
            val results = response.organicResults?.map { result ->
                SearchResult(
                    title = result.title,
                    snippet = result.snippet,
                    url = result.link,
                    domain = extractDomain(result.link),
                    relevanceScore = calculateRelevanceScore(result, query)
                )
            } ?: emptyList()
            
            return SearchResponse(
                results = results,
                totalResults = results.size,
                query = query,
                searchTime = System.currentTimeMillis() - startTime
            )
            
        } catch (e: Exception) {
            return SearchResponse(
                results = emptyList(),
                totalResults = 0,
                query = query,
                searchTime = System.currentTimeMillis() - startTime
            )
        }
    }
    
    private fun extractDomain(url: String): String {
        return try {
            URL(url).host
        } catch (e: Exception) {
            "unknown"
        }
    }
    
    private fun calculateRelevanceScore(page: Any, query: String): Double {
        // Simple relevance scoring based on title and snippet matching
        val queryWords = query.lowercase().split(" ")
        val title = (page as? BingWebPage)?.name?.lowercase() ?: ""
        val snippet = (page as? BingWebPage)?.snippet?.lowercase() ?: ""
        
        var score = 0.0
        queryWords.forEach { word ->
            if (title.contains(word)) score += 2.0
            if (snippet.contains(word)) score += 1.0
        }
        
        return score.coerceAtMost(10.0)
    }
    
    // Data classes for API responses
    data class BingSearchResponse(
        val webPages: BingWebPages?
    )
    
    data class BingWebPages(
        val value: List<BingWebPage>?,
        val totalEstimatedMatches: Int?
    )
    
    data class BingWebPage(
        val name: String,
        val snippet: String,
        val url: String
    )
    
    data class SerpApiResponse(
        val organicResults: List<SerpApiResult>?
    )
    
    data class SerpApiResult(
        val title: String,
        val snippet: String,
        val link: String
    )
}

