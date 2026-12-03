# Dapr Workflow onboarding for Spring Boot 4

Onboarding example showing how to build a Dapr Workflow application with Spring Boot 4 and the Dapr Java SDK Spring Boot starter. It targets Java developers exploring Dapr Workflows on the latest Spring Boot generation and is intended to be used alongside Dapr University or a Dapr Workshop lesson.

## Prerequisites

- Java 21 or newer. Check with `java -version`. The build stops with a clear message on an older JDK.
- Maven (the project includes the Maven Wrapper, `./mvnw`)
- Dapr CLI 1.19.2. If you have an older Dapr, reinstall it:
  ```
  dapr uninstall --all
  dapr init --runtime-version 1.19.2
  dapr --version
  ```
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

## Inspect the workflows with the Dapr Dev Dashboard

The [Dapr Dev Dashboard](https://github.com/diagridio/dev-dashboard) is a local dev tool that shows the Dapr apps running on your machine. Look at the `SimpleWorkflow` you started in the last step, its activities and their inputs and outputs.

Install it on macOS or Linux:

```sh
curl -sSL https://raw.githubusercontent.com/diagridio/dev-dashboard/main/scripts/install.sh | sh
```

Or on Windows (PowerShell):

```powershell
iwr -useb https://raw.githubusercontent.com/diagridio/dev-dashboard/main/scripts/install.ps1 | iex
```

Start it while the app is running:

```sh
diagrid-dev-dashboard
```

It opens your browser at `http://localhost:9090`. If another process already uses port 9090 (the Dapr sidecar metrics port is 9090 when it runs on your machine, as with `dapr run`), start it on another port with `diagrid-dev-dashboard --port <port>`.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/diagridio/dev-dashboard/main/docs/images/workflow-overview-dark.png">
  <img alt="Dapr Dev Dashboard: workflow overview" src="https://raw.githubusercontent.com/diagridio/dev-dashboard/main/docs/images/workflow-overview-light.png">
</picture>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/diagridio/dev-dashboard/main/docs/images/workflow-detail-dark.png">
  <img alt="Dapr Dev Dashboard: workflow detail" src="https://raw.githubusercontent.com/diagridio/dev-dashboard/main/docs/images/workflow-detail-light.png">
</picture>

## Project structure

- `pom.xml` — Maven build using `spring-boot-starter-parent` 4.2.0 and `dapr-spring-boot-starter` 1.19.1.
- `src/main/java/io/...` — workflow, activity, and controller sources.
- `src/main/resources/application.properties` — Spring configuration.
- `src/test/` — Testcontainers-based integration tests (Dapr 1.19.2, PostgreSQL and RabbitMQ).

## Related

- [Dapr Java SDK — Spring Boot starter](https://docs.dapr.io/developing-applications/sdks/java/spring-boot/)
- [Dapr Workflow docs](https://docs.dapr.io/developing-applications/building-blocks/workflow/)

---

Join the [Dapr Discord](https://diagrid.ws/dapr-discord) for Q&A and chat with other community members!
