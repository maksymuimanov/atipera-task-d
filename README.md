# GitHub Repository Proxy API

This application serves as a proxy to the GitHub API, allowing the retrieval of a user's public repositories (excluding forks) along with information about branches and their last commits.

## Technologies
- **Java 26** (utilizes Preview features, including Structured Concurrency)
- **Spring Boot 4.1.0**
- **Spring RestClient**
- **Wiremock** (for integration tests)
- **Gradle (Kotlin DSL)**

## Architecture
The application is designed using the Controller-Service-Client model (as per task requirements).
All classes are located in the `io.atipera.task` package.

### Key Features:
- Use of `StructuredTaskScope` (Java Structured Concurrency) for parallel retrieval of branch data for multiple repositories, significantly improving performance.
- Error handling compliant with the specification (404 for non-existent user).
- Filtering of repositories that are forks.

## Endpoints

### Fetch user repositories
`GET /api/v1/repos/{username}`

**Header:** `Accept: application/json`

**Example response (200 OK):**
```json
[
  {
    "repositoryName": "repo-name",
    "ownerLogin": "user-login",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "7d9c..."
      }
    ]
  }
]
```

**Response for non-existent user (404 Not Found):**
```json
{
  "status": 404,
  "message": "User not found"
}
```

## Running
The application requires Java 26 with preview features enabled.

### Building and tests
```bash
./gradlew build
```

### Running the application
Using the script:
```bash
./start.sh
```

Using Gradle:
```bash
./gradlew bootRun
```
