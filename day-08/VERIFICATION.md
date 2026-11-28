# Day 8 — Import verification

Checked 28 November 2026 against the original Day 8 archive (SHA-256 `1fba72bea660f3897a885cd0343a9a4f5b7f39a8d4ab5e0744dbaa753da48b52`).

- Compiled the 34 plain-Java main files and framework-free Spring `TransferService` with `javac --release 21`.
- Dependency-free checks passed 85,612 assertions (39,097 financial, 12,002 workflow, 34,513 data/HTTP service).
- Three standalone browser examples passed. All 65 Java source files passed syntax parsing. All 17 learner/reference Java APIs matched; no learner imports a reference.
- The initial Maven wrapper attempts stopped before compilation when the Maven 3.9.11 distribution could not download.

The model checks do not establish durability, distributed coordination or production performance.

## Review follow-up

On JDK 21.0.13.1, the Day 8 Java and Spring setup and reference suites passed 82 tests with zero failures, errors or skips. This includes the missing-message regression test and the Spring MVC checks.

Run both Day 8 suites from the repository root.

```sh
./mvnw -pl day-08/java,day-08/spring -Dtest='*ReferenceCheck,*Test' -Dsurefire.failIfNoSpecifiedTests=false test
```

The local run preloaded Mockito with `-DargLine=-javaagent:<path-to-mockito-core-5.17.0.jar>` because automatic JVM attachment was unavailable.
