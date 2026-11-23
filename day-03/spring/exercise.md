# Day 3 Spring — REST controller and MockMvc

**Goal:** Implement a GET endpoint and verify its HTTP status, response body, and service call with a Spring MVC slice test.

Open this independent Maven project with JDK 21. Run `sh ./mvnw test` before starting. The project supplies Spring Web, JUnit, Mockito, and MockMvc.

The project supplies `training.day03.spring.shared.AccountLookup` and a simple `@Service` implementation. This in-memory service exists so constructor injection works in a normal Spring context. An MVC slice test uses `@MockitoBean` instead.

## 1. Controller

Complete `training.day03.spring.exercise.AccountController`:

- Annotate the class with `@RestController`.
- Keep constructor injection of `AccountLookup` and its final field.
- Add `@GetMapping("/accounts/{accountId}")` to `findAccountLabel`.
- Add `@PathVariable` to its `String accountId` parameter.
- Return `lookup.findLabel(accountId)` directly as plain text.
- Keep this drill to successful GET responses. Do not add validation, 404 handling, or a database.

Example: when the lookup returns `"Primary"` for `"A1"`, `GET /accounts/A1` must return HTTP 200 and body `Primary`.

## 2. MVC slice test

Write `MyAccountControllerTest` in `training.day03.spring.exercise` under `src/test/java`.

- Use `@WebMvcTest(AccountController.class)`.
- Inject `MockMvc` with `@Autowired`.
- Use `@MockitoBean AccountLookup lookup` to supply the collaborator.
- Stub `lookup.findLabel("A1")` to return `"Primary"`.
- Call `mvc.perform(get("/accounts/A1"))`.
- Assert HTTP 200 and exact body `Primary`.
- Verify that the controller called `lookup.findLabel("A1")`.

Use the static methods `get`, `status`, and `content` from Spring's MockMvc request and result matchers. A slice test checks MVC routing without opening a listening HTTP port.

The application scans only the exercise and shared packages. The reference controller lives in `solution/` and is imported only by its reference test, so the two controllers do not register conflicting routes.

## Reference checks

Complete the review before opening the solution package. Ordinary `mvn test` does not run `*ReferenceCheck` classes. To test the supplied reference:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

This verifies the reference controller, not your own implementation. Record your observed results in `../REVIEW.md`.
