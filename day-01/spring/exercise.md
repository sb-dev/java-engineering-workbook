# Day 1 Spring exercises

Paths below start in the day folder unless the instructions name another directory.

## 4. Spring syntax — 10 minutes

Open `spring/pom.xml` as a separate Maven project. This lab does not add Spring dependencies to the plain Java project.

The lab supplies a `GreetingFormatter` component. Its `format(String name)` method returns `"Hello, " + name`.

Create `spring/src/main/java/training/day01/spring/GreetingService.java` in package `training.day01.spring`:

- Define a `public final` class annotated with `@Service`.
- Store `GreetingFormatter` in a final field.
- Add one public constructor: `GreetingService(GreetingFormatter formatter)`.
- Add `public String greet(String name)`.
- Reject null or blank names with `IllegalArgumentException`.
- For other names, call `formatter.format(name)` and return its result. Preserve the supplied name exactly; do not trim it.

The constructor assumes a non-null formatter. You do not need a null-formatter test today. A single constructor does not need `@Autowired`.

Write `MyGreetingServiceTest.java` in `spring/src/test/java/training/day01/spring/`. Create the service directly with `new GreetingFormatter()`. Check `"Hello, Samir"` and rejection of null, empty, and whitespace-only names.

Run the wrapper from `spring/`. Use a normal unit test, not `@SpringBootTest`. This task checks Java behaviour and constructor use; it does not verify Spring's bean wiring. Context tests come later.

After your attempt, you may copy `checks/spring/GreetingServiceVerificationTest.java` into the Spring test folder and rerun the tests. Use a different name for your own test class.
