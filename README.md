# MyBuddy Backend

A Spring Boot + Kotlin backend service that provides AI-powered search and answer generation with streaming capabilities.

## Features

- **AI Integration**: Support for OpenAI GPT-4o and Claude (coming soon)
- **Search Integration**: Bing Search API and SerpAPI integration
- **Streaming Responses**: Server-Sent Events (SSE) for real-time answer streaming
- **Policy Engine**: Content filtering, domain restrictions, and keyword blocking
- **RESTful API**: Clean REST endpoints with validation
- **CORS Support**: Cross-origin resource sharing enabled

## Tech Stack

- **Framework**: Spring Boot 3.2.0
- **Language**: Kotlin 1.9.20
- **Build Tool**: Maven with Kotlin Plugin
- **Java Version**: 17
- **AI Client**: OpenAI Kotlin client
- **HTTP Client**: Spring WebFlux WebClient
- **Validation**: Jakarta Validation

## Project Structure

```
backend/
├── src/main/kotlin/com/buddy/
│   ├── controller/
│   │   ├── AnswerController.kt      # /api/answer endpoint (SSE streaming)
│   │   └── SearchController.kt      # /api/search endpoint
│   ├── service/
│   │   ├── LlmService.kt            # interface for LLM integration
│   │   ├── OpenAiLlmService.kt      # GPT-4o implementation
│   │   ├── ClaudeLlmService.kt      # Claude implementation (optional)
│   │   ├── SearchService.kt         # Bing / SerpAPI integration
│   │   └── PolicyService.kt         # Rule engine: filtering, allowed domains, keywords
│   ├── model/
│   │   ├── QueryRequest.kt          # DTO for incoming query
│   │   ├── SearchResult.kt          # Structured search result
│   │   └── AnswerResponse.kt        # Formatted response to frontend
│   ├── config/
│   │   ├── AppConfig.kt             # API keys, environment variables
│   │   ├── WebConfig.kt             # CORS, JSON serialization, SSE config
│   │   └── WebClientConfig.kt       # HTTP client configuration
│   └── Application.kt               # Spring Boot main entry
├── pom.xml                          # Maven build file
└── application.yml                   # Configuration: keys, endpoints, rules
```

## API Endpoints

### Search API
- `POST /api/search` - Perform web search with policy filtering
- `GET /api/search/policy` - Get current policy configuration

### Answer API
- `POST /api/answer` - Generate streaming AI answer (SSE)
- `POST /api/answer/non-streaming` - Generate non-streaming AI answer

## Configuration

### Environment Variables

Set these environment variables for API access:

```bash
# OpenAI
export OPENAI_API_KEY=your-openai-api-key-here

# Claude (optional)
export CLAUDE_API_KEY=your-claude-api-key-here

# Search APIs
export BING_API_KEY=your-bing-api-key-here
export SERPAPI_KEY=your-serpapi-key-here
```

### Application Properties

Key configuration options in `application.yml`:

- **AI Models**: Configure model names, max tokens, temperature
- **Search APIs**: Bing and SerpAPI endpoints and keys
- **Policy Rules**: Allowed domains, blocked keywords, limits
- **Server**: Port, CORS settings, logging levels

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- API keys for OpenAI, Bing, and/or SerpAPI

### Running the Application

1. **Clone and navigate to the project**:
   ```bash
   cd mybuddyservice
   ```

2. **Set environment variables**:
   ```bash
   export OPENAI_API_KEY=your-key-here
   export BING_API_KEY=your-key-here
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access the API**:
   - Base URL: `http://localhost:8080`
   - API Docs: Available at `/api/search` and `/api/answer`

### Building the Project

```bash
# Build JAR file
mvn clean package

# Run tests
mvn test

# Clean build
mvn clean install

# Run with Spring Boot plugin
mvn spring-boot:run
```

## Usage Examples

### Search Request
```bash
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "Spring Boot Kotlin tutorial",
    "maxResults": 5,
    "useSearch": true
  }'
```

### Streaming Answer Request
```bash
curl -X POST http://localhost:8080/api/answer \
  -H "Content-Type: application/json" \
  -d '{
    "query": "How to implement Spring Boot with Kotlin?",
    "streaming": true,
    "useSearch": true,
    "maxResults": 3
  }'
```

### Non-Streaming Answer Request
```bash
curl -X POST http://localhost:8080/api/answer/non-streaming \
  -H "Content-Type: application/json" \
  -d '{
    "query": "Explain dependency injection in Spring",
    "streaming": false,
    "useSearch": true
  }'
```

## Policy Engine

The application includes a comprehensive policy engine that:

- **Filters Queries**: Blocks requests containing prohibited keywords
- **Restricts Domains**: Only allows search results from trusted domains
- **Limits Responses**: Enforces maximum response length and search result counts
- **Validates Content**: Ensures responses meet policy requirements

### Default Policy Settings

- **Allowed Domains**: Wikipedia, GitHub, Stack Overflow, official docs
- **Blocked Keywords**: Adult content, gambling, illegal activities
- **Limits**: Max 10 search results, 2000 character responses

## Error Handling

The application provides comprehensive error handling:

- **Validation Errors**: Request validation with detailed error messages
- **Policy Violations**: Clear feedback on blocked content
- **API Failures**: Graceful fallbacks between search providers
- **Streaming Errors**: Error chunks in SSE streams

## Development

### Adding New LLM Providers

1. Implement the `LlmService` interface
2. Add configuration properties in `AppConfig`
3. Register the service as a Spring bean
4. Update the controller to use the new service

### Extending Search Providers

1. Add new search method in `SearchService`
2. Implement response parsing for the new API
3. Add configuration properties
4. Update the service to use the new provider

### Customizing Policies

1. Modify `PolicyService` for new rule types
2. Update `application.yml` with new policy settings
3. Add validation logic for new policy types

## Testing

Run tests with:
```bash
mvn test
```

The project includes:
- Unit tests for services
- Integration tests for controllers
- Policy validation tests
- Error handling tests

## Deployment

### Docker

```dockerfile
FROM openjdk:17-jre-slim
COPY build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Environment-Specific Configs

Create environment-specific configuration files:
- `application-dev.yml` for development
- `application-prod.yml` for production
- `application-test.yml` for testing

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Create an issue in the repository
- Check the configuration examples
- Review the API documentation

