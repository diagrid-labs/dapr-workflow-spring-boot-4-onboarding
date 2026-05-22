# Dapr Workflow onboarding for Spring Boot 4

Onboarding example showing how to build a Dapr Workflow application with Spring Boot 4 and the Dapr Java SDK Spring Boot 4 starter. It targets Java developers exploring Dapr Workflows on the latest Spring Boot generation and is intended to be used alongside Dapr University or a Dapr Workshop lesson.

## Prerequisites

- Java 21
- Maven (the project includes the Maven Wrapper, `./mvnw`)
- Dapr CLI installed and initialized (`dapr init`)
- Docker (for the Testcontainers-based PostgreSQL and RabbitMQ services used in tests)

## Run locally

1. Build and run the tests:
   ```
   ./mvnw verify
   ```
2. Start the app with a Dapr sidecar:
   ```
   dapr run --app-id workflows --app-port 8080 -- ./mvnw spring-boot:run
   ```
3. Trigger a workflow via the app's REST endpoints and watch the logs to confirm activities execute and the workflow completes.

## Project structure

- `pom.xml` — Maven build using `spring-boot-starter-parent` 4.0.2 and `dapr-spring-boot-4-starter` 1.17.0-rc-3.
- `src/main/java/io/...` — workflow, activity, and controller sources.
- `src/main/resources/application.properties` — Spring configuration.
- `src/test/` — Testcontainers-based integration tests (PostgreSQL + RabbitMQ).

## Related

- [Dapr Java SDK — Spring Boot starter](https://docs.dapr.io/developing-applications/sdks/java/spring-boot/)
- [Dapr Workflow docs](https://docs.dapr.io/developing-applications/building-blocks/workflow/)

---

Join the [Dapr Discord](https://diagrid.ws/dapr-discord) for Q&A and chat with other community members!
