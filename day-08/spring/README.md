# Day 08 — Spring companion

Start with [the transfer HTTP mapping brief](idempotent-transfer-http-mapping.md). Use JDK 21.

- `sh ./mvnw test`: default application wiring smoke.
- `sh ./mvnw -Dtest='*ReferenceCheck' test`: explicit reference MVC checks.
- `src/main/java/training/day08/spring/exercise`: your implementation.
- `src/main/java/training/day08/spring/solution`: independent reference.
- `common`: supplied request type, registry and error advice.

The application scans the learner and common packages only. The reference suite creates its own isolated context. No network service or database is needed after Maven dependencies are downloaded.
