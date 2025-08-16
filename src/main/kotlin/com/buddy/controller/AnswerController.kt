package com.buddy.controller

import com.buddy.model.*
import com.buddy.service.LlmService
import com.buddy.service.PolicyService
import com.buddy.service.SearchService
import jakarta.validation.Valid
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux

@RestController
@RequestMapping("/api/answer")
class AnswerController(
    private val searchService: SearchService,
    private val llmService: LlmService,
    private val policyService: PolicyService
) {
    
    @PostMapping(produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    suspend fun generateAnswer(@Valid @RequestBody request: QueryRequest): Flux<StreamingChunk> {
        // Validate query against policy
        val validation = policyService.validateQuery(request.query)
        if (!validation.isValid) {
            return Flux.just(StreamingChunk(
                content = "",
                isComplete = true,
                error = validation.reason
            ))
        }
        
        return try {
            // Perform search if requested
            val searchResults = if (request.useSearch) {
                val searchResponse = searchService.searchBing(
                    query = request.query,
                    maxResults = request.maxResults
                )
                policyService.filterSearchResults(searchResponse.results)
            } else {
                emptyList()
            }
            
            // Generate streaming answer
            val startTime = System.currentTimeMillis()
            
            if (request.streaming) {
                llmService.generateStreamingAnswer(
                    query = request.query,
                    searchResults = searchResults,
                    context = request.context
                ).map { chunk ->
                    StreamingChunk(
                        content = chunk,
                        isComplete = false,
                        sources = searchResults.map { result ->
                            Source(
                                title = result.title,
                                url = result.url,
                                snippet = result.snippet,
                                relevanceScore = result.relevanceScore
                            )
                        }
                    )
                }.concatWith(
                    Flux.just(StreamingChunk(
                        content = "",
                        isComplete = true,
                        sources = searchResults.map { result ->
                            Source(
                                title = result.title,
                                url = result.url,
                                snippet = result.snippet,
                                relevanceScore = result.relevanceScore
                            )
                        }
                    ))
                )
            } else {
                // Non-streaming response
                val answer = llmService.generateAnswer(
                    query = request.query,
                    searchResults = searchResults,
                    context = request.context
                )
                
                // Validate response length
                val responseValidation = policyService.validateResponse(answer)
                if (!responseValidation.isValid) {
                    Flux.just(StreamingChunk(
                        content = "",
                        isComplete = true,
                        error = responseValidation.reason
                    ))
                } else {
                    Flux.just(StreamingChunk(
                        content = answer,
                        isComplete = true,
                        sources = searchResults.map { result ->
                            Source(
                                title = result.title,
                                url = result.url,
                                snippet = result.snippet,
                                relevanceScore = result.relevanceScore
                            )
                        }
                    ))
                }
            }
            
        } catch (e: Exception) {
            Flux.just(StreamingChunk(
                content = "",
                isComplete = true,
                error = "Error generating answer: ${e.message}"
            ))
        }
    }
    
    @PostMapping("/non-streaming")
    suspend fun generateNonStreamingAnswer(@Valid @RequestBody request: QueryRequest): ResponseEntity<AnswerResponse> {
        // Validate query against policy
        val validation = policyService.validateQuery(request.query)
        if (!validation.isValid) {
            return ResponseEntity.badRequest().build()
        }
        
        val startTime = System.currentTimeMillis()
        
        try {
            // Perform search if requested
            val searchResults = if (request.useSearch) {
                val searchResponse = searchService.searchBing(
                    query = request.query,
                    maxResults = request.maxResults
                )
                policyService.filterSearchResults(searchResponse.results)
            } else {
                emptyList()
            }
            
            // Generate answer
            val answer = llmService.generateAnswer(
                query = request.query,
                searchResults = searchResults,
                context = request.context
            )
            
            // Validate response length
            val responseValidation = policyService.validateResponse(answer)
            if (!responseValidation.isValid) {
                return ResponseEntity.badRequest().build()
            }
            
            val response = AnswerResponse(
                answer = answer,
                sources = searchResults.map { result ->
                    Source(
                        title = result.title,
                        url = result.url,
                        snippet = result.snippet,
                        relevanceScore = result.relevanceScore
                    )
                },
                query = request.query,
                timestamp = System.currentTimeMillis(),
                model = llmService.getModelName(),
                processingTime = System.currentTimeMillis() - startTime
            )
            
            return ResponseEntity.ok(response)
            
        } catch (e: Exception) {
            return ResponseEntity.internalServerError().build()
        }
    }
}

