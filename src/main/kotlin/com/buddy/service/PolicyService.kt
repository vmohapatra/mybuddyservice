package com.buddy.service

import com.buddy.config.AppConfig
import com.buddy.model.SearchResult
import org.springframework.stereotype.Service
import java.net.URL

@Service
class PolicyService(
    private val appConfig: AppConfig
) {
    
    fun validateQuery(query: String): ValidationResult {
        val blockedKeywords = appConfig.policy.blockedKeywords
        val queryLower = query.lowercase()
        
        val foundBlockedKeywords = blockedKeywords.filter { keyword ->
            queryLower.contains(keyword.lowercase())
        }
        
        return if (foundBlockedKeywords.isNotEmpty()) {
            ValidationResult(
                isValid = false,
                reason = "Query contains blocked keywords: ${foundBlockedKeywords.joinToString(", ")}"
            )
        } else {
            ValidationResult(isValid = true)
        }
    }
    
    fun filterSearchResults(results: List<SearchResult>): List<SearchResult> {
        val allowedDomains = appConfig.policy.allowedDomains
        val maxResults = appConfig.policy.maxSearchResults
        
        return results
            .filter { result ->
                isDomainAllowed(result.domain, allowedDomains)
            }
            .sortedByDescending { it.relevanceScore }
            .take(maxResults)
    }
    
    fun validateResponse(response: String): ValidationResult {
        val maxLength = appConfig.policy.maxResponseLength
        
        return if (response.length > maxLength) {
            ValidationResult(
                isValid = false,
                reason = "Response exceeds maximum length of $maxLength characters"
            )
        } else {
            ValidationResult(isValid = true)
        }
    }
    
    private fun isDomainAllowed(domain: String, allowedDomains: List<String>): Boolean {
        val domainLower = domain.lowercase()
        
        return allowedDomains.any { allowedDomain ->
            domainLower.contains(allowedDomain.lowercase()) ||
            allowedDomain.lowercase().contains(domainLower)
        }
    }
    
    fun sanitizeUrl(url: String): String {
        return try {
            val parsedUrl = URL(url)
            // Only allow HTTP and HTTPS protocols
            if (parsedUrl.protocol in listOf("http", "https")) {
                url
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }
    
    fun getPolicySummary(): PolicySummary {
        return PolicySummary(
            allowedDomains = appConfig.policy.allowedDomains,
            blockedKeywords = appConfig.policy.blockedKeywords,
            maxSearchResults = appConfig.policy.maxSearchResults,
            maxResponseLength = appConfig.policy.maxResponseLength
        )
    }
    
    data class ValidationResult(
        val isValid: Boolean,
        val reason: String? = null
    )
    
    data class PolicySummary(
        val allowedDomains: List<String>,
        val blockedKeywords: List<String>,
        val maxSearchResults: Int,
        val maxResponseLength: Int
    )
}

