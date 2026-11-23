# Day 6 — Spring exception handling

**Goal:** Return predictable HTTP error responses without putting error mapping logic in a controller.

Work in `training.day06.spring.exercise`. The project includes a working `GET /transactions/{id}` controller, `TransactionService`, demo service, exceptions, and an `ErrorResponse` record.

## 1. Implement advice

Complete `TransactionErrorAdvice` using `@RestControllerAdvice` and two `@ExceptionHandler` methods. Handle:

| Cause | HTTP response | JSON `code` | JSON `message` |
| --- | --- | --- | --- |
| `TransactionNotFoundException` | 404 | `TRANSACTION_NOT_FOUND` | `No transaction was found.` |
| `IllegalArgumentException` | 400 | `INVALID_REQUEST` | `Transaction ID is invalid.` |

Return a `ResponseEntity<ErrorResponse>` from each handler. Use fixed messages. Do not expose exception messages or stack traces.

The controller must keep delegating to its service. Do not add a `try/catch` to the controller.

## 2. Write focused MVC tests

Use `@WebMvcTest(TransactionController.class)`, `MockMvc`, and `@MockitoBean TransactionService`.

Write `MyTransactionErrorTest` to verify:

1. A service result returns HTTP 200 with the correct transaction JSON.
2. `TransactionNotFoundException` returns HTTP 404, code, and safe message.
3. `IllegalArgumentException` returns HTTP 400, code, and safe message.
4. The error response contains no internal stack-trace field.

The service is mocked in MVC tests. No database or server is needed. Keep tests scoped to the exercise controller. The reference controller and advice use the `reference` Spring profile, so no routes or handlers collide.

## Commands

- Normal setup and your tests: `sh ./mvnw test`
- Reference checks **after** your attempt: `sh ./mvnw -Dtest='*ReferenceCheck' test`

`ReferenceCheck` tests use the independent `solution/` code and are not evidence that your advice works.

**Optional:** Explain when a domain exception should map to 409 Conflict instead of 400 Bad Request. Do not add that case unless you finish the core drill.
