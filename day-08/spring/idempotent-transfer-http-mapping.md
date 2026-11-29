# Spring companion — Idempotent transfer HTTP mapping

Map a validated POST request to a supplied service and test the HTTP contract.

This drill is additional practice outside the 150-minute mock session. It uses no database, Docker or payment provider.

## Open and run

Open this folder as its own Maven project with JDK 21.

```sh
sh ./mvnw test
```

The default smoke test starts the learner application and checks that its service and controller are wired. It does not invoke the unfinished method.

Implement [`ExerciseTransferController.submit`](src/main/java/training/day08/spring/exercise/ExerciseTransferController.java). Write MVC tests under `src/test/java/training/day08/spring/exercise/`.

## Task

Implement the learner controller method and write MockMvc tests for `POST /transfers`. Use one service instance for the first request and its retry so the test checks the stored key. Keep binding and exception handling in the supplied Spring components.

## Endpoint

```http
POST /transfers
Content-Type: application/json
Idempotency-Key: request-123

{"fromAccount":"A","toAccount":"B","amountMinor":250}
```

The method signature is supplied:

```java
public ResponseEntity<TransferService.Transfer> submit(
    String key, CreateTransferRequest request)
```

Its Spring annotations bind the required header and validated request body. Constructor injection supplies `TransferService`. The normal application already declares that bean.

## Contract

| Request | Status | Body |
| --- | ---: | --- |
| New valid key and request | 201 | The registered transfer |
| Same key and identical request | 200 | The same transfer, including its ID |
| Same key with different valid parameters | 409 | Error response |
| Missing/blank header, invalid JSON or invalid request | 400 | Error response |

A success body has `transferId`, `fromAccount`, `toAccount` and `amountMinor`. Error-body text is not part of this exercise's public contract.

- Accounts must be nonblank and different. Comparisons are case-sensitive.
- `amountMinor` is a positive `long`. One unit means one minor currency unit. Currency conversion is outside scope.
- The idempotency key is nonblank and no longer than 100 characters. Pass it unchanged; do not trim or change case.
- Validation failures do not claim a key.
- The provided service uses `submit(String key, Command command)`. It returns `Submission(Transfer transfer, boolean replay)`.
- The provided `ApiExceptionHandler` maps service validation to 400 and key conflict to 409. Do not duplicate these rules in the controller.

The service is an in-memory request registry. A 201 response means the request was registered here. It does not mean that money moved or that a durable payment exists.

## Tests to write

Use MockMvc to check a new request, identical replay, changed amount, missing header, blank header, zero amount, blank account, equal accounts and malformed JSON.

After an invalid request, retry the same key with a valid request and expect `201`. Check that a replay returns the exact original transfer ID. Check the response body as well as the status.

## Failure and changed requirement

The first request is registered but its HTTP response is lost. Retry it with the same key and show the result.

Then restart the process. Explain why the in-memory service can no longer prove that the key was used. State the database uniqueness rule and transaction boundary needed before claiming durable idempotency. Do not add a database to this focused drill.

## After your attempt

Record your result in the [review](../REVIEW.md) first.

[Hints](../HINTS.md#spring--transfer-http-mapping) · [Detailed solution](../solutions/idempotent-transfer-http-mapping.md) · [Reference implementation](src/main/java/training/day08/spring/solution/ReferenceTransferController.java) · [Reference check](src/test/java/training/day08/spring/solution/TransferControllerReferenceCheck.java)

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

These tests exercise the independent reference controller. A passing reference check does not validate your learner implementation.
