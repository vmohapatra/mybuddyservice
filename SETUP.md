# MyBuddy Service Setup Guide

## Prerequisites Installation

### 1. Install Java 17 or Higher

**Option A: Download from Oracle**
- Visit: https://www.oracle.com/java/technologies/downloads/
- Download Java 17 for Windows x64
- Run the installer and follow the setup wizard

**Option B: Use OpenJDK (Recommended)**
- Visit: https://adoptium.net/
- Download Eclipse Temurin JDK 17 for Windows x64
- Run the installer and follow the setup wizard

**Verify Java Installation:**
```bash
java -version
javac -version
```

### 2. Install Maven 3.6 or Higher

**Option A: Download from Apache**
- Visit: https://maven.apache.org/download.cgi
- Download Binary zip archive (apache-maven-3.9.x-bin.zip)
- Extract to a directory (e.g., `C:\Program Files\Apache\maven`)
- Add Maven to PATH environment variable

**Option B: Use Chocolatey (if available)**
```bash
choco install maven
```

**Option C: Use Scoop (if available)**
```bash
scoop install maven
```

**Verify Maven Installation:**
```bash
mvn -version
```

### 3. Environment Variables Setup

Add these to your Windows PATH:
```
JAVA_HOME=C:\Program Files\Java\jdk-17
MAVEN_HOME=C:\Program Files\Apache\maven
PATH=%PATH%;%JAVA_HOME%\bin;%MAVEN_HOME%\bin
```

## Project Structure Verification

Your project should have this structure:
```
mybuddyservice/
├── src/
│   └── main/
│       └── kotlin/
│           └── com/
│               └── buddy/
│                   ├── Application.kt
│                   ├── config/
│                   │   ├── AppConfig.kt
│                   │   ├── WebConfig.kt
│                   │   └── WebClientConfig.kt
│                   ├── controller/
│                   │   ├── AnswerController.kt
│                   │   └── SearchController.kt
│                   ├── model/
│                   │   ├── AnswerResponse.kt
│                   │   ├── QueryRequest.kt
│                   │   └── SearchResult.kt
│                   └── service/
│                       ├── ClaudeLlmService.kt
│                       ├── LlmService.kt
│                       ├── OpenAiLlmService.kt
│                       ├── PolicyService.kt
│                       └── SearchService.kt
├── pom.xml
├── application.yml
├── README.md
└── .gitignore
```

## Build and Run Instructions

### 1. Navigate to Project Directory
```bash
cd mybuddyservice
```

### 2. Clean Previous Builds
```bash
mvn clean
```

### 3. Build the Project
```bash
mvn clean package
```

### 4. Run the Application
```bash
mvn spring-boot:run
```

### 5. Alternative: Run Built JAR
```bash
java -jar target/mybuddyservice-0.0.1-SNAPSHOT.jar
```

## Troubleshooting

### Common Issues and Solutions

**Issue: 'mvn' is not recognized**
- Solution: Ensure Maven is in your PATH environment variable
- Verify with: `echo $env:PATH`

**Issue: 'java' is not recognized**
- Solution: Ensure Java is in your PATH environment variable
- Verify with: `echo $env:JAVA_HOME`

**Issue: Maven build fails with compilation errors**
- Solution: Ensure Java 17+ is installed and JAVA_HOME is set correctly
- Verify with: `java -version`

**Issue: Dependencies not found**
- Solution: Check internet connection and Maven repository access
- Try: `mvn dependency:resolve`

## Testing the Build

After successful build, you should see:
- `target/` directory created
- `mybuddyservice-0.0.1-SNAPSHOT.jar` file in target/
- No compilation errors in console output

## Next Steps

1. Set your API keys in environment variables:
   ```bash
   $env:OPENAI_API_KEY="your-openai-key"
   $env:BING_API_KEY="your-bing-key"
   ```

2. Test the API endpoints:
   - Base URL: http://localhost:8080
   - Search: POST /api/search
   - Answer: POST /api/answer

## Support

If you encounter issues:
1. Check the prerequisites installation
2. Verify environment variables
3. Check the project structure
4. Review Maven and Java versions
