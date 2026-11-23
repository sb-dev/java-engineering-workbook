# Day 7 — Spring Boot configuration and integration test

**Goal:** Bind a configuration record, register a dependent service, and verify both through a Spring-managed integration test.

Work in `training.day07.spring.exercise`. This project is independent of the plain-Java exercises. It uses Spring Boot 3.5.14 and does not require a database or listening web server.

## Supplied code

- `src/main/resources/application.properties` sets `reconciliation.max-attempts=3` and `reconciliation.timeout=2s`.
- `exercise/ReconciliationProperties.java` is a record with `int maxAttempts` and `Duration timeout`.
- `exercise/ExerciseConfiguration.java` is a skeleton configuration class active under the `exercise` Spring profile.
- `common/ReconciliationPolicy.java` is a working service with a constructor `(int maxAttempts, Duration timeout)`, `canRetry(int failedAttempts)`, and `timeout()`.

## Exercise

1. Add `@ConfigurationProperties(prefix = "reconciliation")` to the **exercise** record.
2. Add `@EnableConfigurationProperties(ReconciliationProperties.class)` to `ExerciseConfiguration`.
3. Add a `@Bean` method that creates a `ReconciliationPolicy` from the bound record.
4. Create `MyReconciliationTest` with `@ActiveProfiles("exercise")` and `@SpringBootTest(classes = Day07Application.class)`. Autowire the record and the service.
5. Assert that `maxAttempts == 3`, `timeout.equals(Duration.ofSeconds(2))`, `canRetry(2)` is `true`, and `canRetry(3)` is `false`.

Use the imports from Spring Boot's configuration-properties package. No `@ConstructorBinding` is needed for a Java record with one constructor.

The supplied service rejects negative attempt counts. One extra test can cover that case if time permits. Do not add persistence, a REST endpoint, or networking.

## Run and compare

Before coding, the normal setup test runs without enabling the exercise or reference profiles:

```sh
sh ./mvnw test
```

After writing your test, it must pass under the `exercise` profile. The completed reference configuration is in `solution/` under a **different** `reference` profile. To check it after your attempt:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

A passing reference check is not evidence that your exercise configuration works. Record your test results in `../REVIEW.md`.
