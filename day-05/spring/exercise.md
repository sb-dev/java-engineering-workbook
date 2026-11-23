# Day 05 — Spring Data JPA drill

Goal: implement one repository method and verify its behaviour against stored rows, using a prepared JPA entity and an embedded H2 database.

## Supplied code

- `training.day05.common.TransactionEntity` maps `id`, `accountId`, `amount` and `createdAt`.
- `training.day05.exercise.TransactionRepository` contains a temporary default method that throws `UnsupportedOperationException`.
- `SetupTest` checks the JPA fixture without testing the unfinished repository method. `checks/optional/TransactionRepositoryTest.java` shows an additional test that you may use after writing your own.
- `training.day05.solution.ReferenceTransactionRepository` holds the reference method.

No PostgreSQL server, HTTP controller, Docker or application process is required.

## Your task

1. Read the entity mapping, including `@Entity`, `@Id`, `@GeneratedValue` and `@Column`.
2. In `TransactionRepository`, remove the temporary default method body. Declare this Spring Data JPA query method:

```java
List<TransactionEntity> findByAccountIdOrderByCreatedAtDesc(String accountId);
```

3. Write a `MyTransactionRepositoryTest` using `@DataJpaTest`. Place the test in `training.day05.exercise` and add `@ContextConfiguration(classes = SetupTest.JpaSlice.class)` to reuse the exercise configuration. Persist transactions for two different account IDs. Flush and clear before calling the method.
4. Verify ordering and filtering. Add a case for an unknown account returning an empty list.

The method must filter by exact account ID and return that account's transactions in descending creation-time order. Equal timestamps need no defined order. Do not add an HTTP endpoint or a service layer.

## Tests

`./mvnw test` runs setup checks and any tests you add. The supplied setup check does not invoke the unfinished method. `./mvnw -Dtest='*ReferenceCheck' test` runs only the complete reference repository tests.

Use `@DataJpaTest` with H2. The exercise and solution each configure their own repository scan. The entity fixture is shared, so there are no duplicate table mappings.

Test that a query returns stored rows after flushing and clearing the persistence context. Also check account filtering, ordering, and an empty result for an unknown account.

## Finish

Explain why the test clears managed entities before querying. Record test results and errors in `../REVIEW.md`.
