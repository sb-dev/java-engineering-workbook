# Day 8 — Import verification

Checked 28 November 2026 against the original Day 8 archive (SHA-256 `1fba72bea660f3897a885cd0343a9a4f5b7f39a8d4ab5e0744dbaa753da48b52`).

- Compiled the 34 plain-Java main files and framework-free Spring `TransferService` with `javac --release 21`.
- Dependency-free checks passed 85,612 assertions (39,097 financial, 12,002 workflow, 34,513 data/HTTP service).
- Three standalone browser examples passed. All 65 Java source files passed syntax parsing. All 17 learner/reference Java APIs matched; no learner imports a reference.
- Both Maven wrapper test attempts stopped before compilation because the Maven 3.9.11 distribution could not download. JUnit, AssertJ, Spring wiring and MockMvc remain unverified. Root reactor execution is unverified.

The model checks do not establish durability, distributed coordination or production performance. Run `./mvnw -pl day-08/java,day-08/spring test` from the root, then `./mvnw -pl day-08/java,day-08/spring -Dtest='*ReferenceCheck' test` once Maven dependencies are available.
