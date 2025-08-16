package com.buddy.controller

import com.buddy.model.QueryRequest
import com.buddy.model.SearchResponse
import com.buddy.service.PolicyService
import com.buddy.service.SearchService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/search")
class SearchController(
    private val searchService: SearchService,
    private val policyService: PolicyService
) {
    
    @PostMapping
    suspend fun search(@Valid @RequestBody request: QueryRequest): ResponseEntity<SearchResponse> {
        // Validate query against policy
        val validation = policyService.validateQuery(request.query)
        if (!validation.isValid) {
            return ResponseEntity.badRequest().build()
        }
        
        // Perform search
        val searchResponse = searchService.searchBing(
            query = request.query,
            maxResults = request.maxResults
        )
        
        // Filter results based on policy
        val filteredResults = policyService.filterSearchResults(searchResponse.results)
        
        val finalResponse = SearchResponse(
            results = filteredResults,
            totalResults = filteredResults.size,
            query = searchResponse.query,
            searchTime = searchResponse.searchTime
        )
        
        return ResponseEntity.ok(finalResponse)
    }
    
    @GetMapping("/policy")
    fun getPolicySummary(): ResponseEntity<PolicyService.PolicySummary> {
        return ResponseEntity.ok(policyService.getPolicySummary())
    }
}

