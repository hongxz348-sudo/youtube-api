# Copilot Instructions for youtube-api

## Project overview

- This is a Java 21, Maven, Spring Boot 4.2.0 REST API for a YouTube-like service.
- The application entry point is `src/main/java/com/example/youtube_api/YoutubeApiApplication.java`.
- Persistence uses Spring Data JPA with Oracle Database. JPA models are in `src/main/java/com/example/entity/`.
- Keep generated build output in `target/`; it is ignored and should not be edited or committed.

## Package layout and component discovery

- Place controllers in `com.example.controller`, repositories in `com.example.repository`, and services in `com.example.service`.
- The existing entities use package `com.example.entity`, while the application class uses `com.example.youtube_api`.
- Spring Boot may not discover entities or components outside the `com.example.youtube_api` package tree. When completing this layering, either move `YoutubeApiApplication` to `com.example` or configure `@SpringBootApplication(scanBasePackages = "com.example")` and relevant JPA repository/entity scanning if needed.
- Do not change package names or move classes merely to compensate for a missing component unless it is part of a deliberate package-layout cleanup.

## Build and run

- Use the Maven wrapper on Windows: `.\mvnw.cmd test` and `.\mvnw.cmd spring-boot:run`.
- Use `.\mvnw.cmd clean test` for a full clean test run.
- Build a JAR with `.\mvnw.cmd package`.
- Do not assume the local Oracle service is available. Database-dependent tests require an Oracle instance and matching configuration.
- Preserve Java 21 language and API compatibility.

## Architecture conventions

- Keep controllers limited to HTTP concerns: routing, request/response mapping, validation entry points, and service delegation.
- Use `@RestController` and `@RequestMapping` for HTTP endpoints; return explicit DTOs rather than exposing JPA entities directly.
- Use `@Service` classes for business logic and `JpaRepository` interfaces for persistence.
- Organize REST resources around existing domain concepts: users, videos, comments, subscriptions, and likes.
- Prefer constructor injection over field injection.
- Validate request data with Bean Validation annotations and `@Valid`.
- Use `Instant` for timestamps and keep timestamps set at persistence boundaries with `@PrePersist`.

## JPA entity conventions

- Preserve the existing Oracle/JPA style: `@Entity`, explicit table names, sequence generators, unique constraints, and lazy `@ManyToOne` relationships.
- Use enum storage as strings with `@Enumerated(EnumType.STRING)`.
- Keep validation constraints and database constraints aligned.
- Maintain the unique constraints for subscriptions (`subscriber_id`, `channel_id`) and video likes (`user_id`, `video_id`).
- For relationships:
  - Use `FetchType.LAZY`.
  - Avoid serializing entity graphs directly.
  - Use `@JoinColumn` and nullable constraints consistently.
- Add getters/setters or a clear, consistent alternative when entities become usable outside their package. Do not leave placeholder comments where implementation is required.
- Domain status values are `PROCESSING`, `READY`, and `FAILED`; visibility values are `PUBLIC`, `UNLISTED`, and `PRIVATE`.

## Configuration and secrets

- Never add credentials or secrets to source files or commit real database passwords.
- Existing `application.properties` contains local Oracle credentials. Use environment variables or Spring profile/property overrides for real deployments.
- Do not change the Oracle dialect or connection settings unless the task requires it.
- Keep `spring.jpa.hibernate.ddl-auto=update` behavior in mind, and avoid relying on schema generation for production migrations.

## Testing

- Add focused JUnit 5 tests under `src/test/java`.
- Keep test package naming aligned with the code package or intentionally configure Spring test discovery.
- For a Spring context test, use `@SpringBootTest` and ensure required datasource configuration is available.
- Use repository slices or mock services for focused tests instead of requiring a live database whenever possible.
- Run the smallest relevant Maven test first, then `.\mvnw.cmd test` if the change affects the wider application.

## Change discipline

- Make small, complete changes and avoid editing `target/` or the Maven wrapper.
- Search existing code before introducing a helper or new pattern.
- Preserve public behavior unless the user explicitly requests a change.
- Fix compile failures and test failures caused by the change before finishing.
