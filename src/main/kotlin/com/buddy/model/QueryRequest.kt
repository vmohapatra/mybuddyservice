package com.buddy.model

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class QueryRequest(
    @field:NotBlank(message = "Query cannot be empty")
    @field:Size(max = 1000, message = "Query cannot exceed 1000 characters")
    val query: String,
    
    @field:Size(max = 50, message = "Context cannot exceed 50 characters")
    val context: String? = null,
    
    val useSearch: Boolean = true,
    val maxResults: Int = 5,
    val streaming: Boolean = true
)

