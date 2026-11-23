# Day 4 Spring — Validated POST requests

**Goal:** Accept JSON in a Spring MVC controller and reject invalid requests before calling a service.

Open this independent Maven project with JDK 21. Run `sh ./mvnw test` before starting. The project includes Spring MVC, Jakarta Bean Validation, JUnit, Mockito, and MockMvc.

The project supplies `TransferService` and a simple `@Service` implementation. The service has no database. It exists so constructor injection works in a normal application context; the MVC test will mock it.

## 1. Request validation

Complete `training.day04.spring.exercise.TransferRequest`:

```java
public record TransferRequest(String accountId, long amountPence) {}
```

- Add `@NotBlank` to the account ID. Null, empty, and whitespace-only IDs are invalid.
- Add `@Positive` to the amount. Zero and negative amounts are invalid.
- Use annotations from `jakarta.validation.constraints`.

## 2. Controller

Complete `training.day04.spring.exercise.TransferController`:

- Annotate it with `@RestController`.
- Keep constructor injection of `TransferService`.
- Add `@PostMapping("/transfers")`.
- Use `@Valid @RequestBody TransferRequest request` as the method parameter.
- Call `service.create(request.accountId(), request.amountPence())` once for valid requests.
- Return HTTP **201 Created** with the service's returned ID as a plain text body.
- Let Spring MVC handle invalid JSON and Bean Validation failures with HTTP **400 Bad Request**. Do not call the service for those requests.
- Do not add persistence, an external HTTP client, or a running server.

Example valid request:

```json
{"accountId":"A1","amountPence":250}
```

With a mock service returning `transfer-123`, expect status 201 and body `transfer-123`.

Examples that must produce HTTP 400:

```json
{"accountId":" ","amountPence":250}
{"accountId":"A1","amountPence":0}
{"accountId":"A1","amountPence":-10}
```

Malformed JSON also produces HTTP 400.

## 3. MVC slice test

Write `MyTransferControllerTest` in the exercise test package.

- Annotate it with `@WebMvcTest(TransferController.class)`.
- Inject `MockMvc` and supply `@MockitoBean TransferService service`.
- Stub `service.create("A1", 250L)` to return `"transfer-123"`.
- Send a POST with `contentType(MediaType.APPLICATION_JSON)` and JSON content.
- Check HTTP 201, the response body, and the exact service call.
- Send an invalid request. Check HTTP 400 and `verifyNoInteractions(service)`.

The project config scans only the exercise and shared fixtures. The reference controller lives in a separate solution package and is imported only by its own reference test. This prevents duplicate `POST /transfers` mappings.

### Optional extension — domain failure

If the service throws `IllegalStateException` for an otherwise valid request, use `@RestControllerAdvice` and `@ExceptionHandler` to return HTTP **409 Conflict** with text `transfer rejected`. Add a focused MVC test. Do this only after core validation passes.

## Reference checks

The solution package and tests are in this same project. Complete your review before opening them. The normal `mvn test` command excludes `*ReferenceCheck` classes. To run the reference suite explicitly:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

The reference tests verify the supplied solution, not your exercise. Record your own observed results in `../REVIEW.md`.
