# Day 2 solutions

**Java**  
[DelimiterValidator](java/src/main/java/training/day02/solution/DelimiterValidator.java) · [LinkedStack](java/src/main/java/training/day02/solution/LinkedStack.java) · [QueueWarmup](java/src/main/java/training/day02/solution/QueueWarmup.java)

**Spring**  
[NotificationService](spring/src/main/java/training/day02/solution/spring/NotificationService.java) · [NotificationsConfig](spring/src/main/java/training/day02/solution/spring/NotificationsConfig.java)

## Reasoning

**Linked stack:** The top field points to the most recent node. Push changes one reference; pop advances that reference. Each operation costs O(1) time. The nodes use O(n) space for n stored elements. `peek` reads without changing either the reference or size.

**Queue:** Add to the tail and remove from the head. Both deque operations are constant time under normal ArrayDeque operation. Traversing n inputs and draining n items makes the full method O(n) time and O(n) extra space.

**Delimiters:** The stack holds unmatched opening brackets, newest first. An invalid closing bracket can be rejected immediately because it must match the top opener. A leftover opener is detected at the end. Each input character is inspected once, giving O(n) time and up to O(n) space. Non-bracket text has no special treatment.

**First error index:** A wrong closer returns its position. When the scan ends with remaining openers, `input.length()` identifies the missing closing bracket at end of text. A balanced string returns `-1`.

**Spring:** The service depends on an interface passed in its constructor. The direct Mockito test checks delegation and input validation without a Spring context. `NotificationsConfig` declares a bean. The context test separately checks that Spring can wire the service from the provided sender component.

Different implementations are acceptable when they meet the contract and complexity bounds. Do not use test counts alone to claim a proof of correctness.

## Trace the first error

For `"([)]"`, push `(` and then `[`. At index 2, the closer `)` needs `(` on top. It finds `[`, so `firstErrorIndex` returns 2. For `"(["`, neither opener meets a closer. The method returns the length, which also happens to be 2. The same number identifies two different failure conditions.

## Supply the sender bean

The wiring test explicitly registers `NotificationsConfig.class` and `DemoMessageSender.class` in an `AnnotationConfigApplicationContext`. Spring can then resolve the `MessageSender` parameter of the bean method. Registering the configuration class alone leaves that parameter unsatisfied. A Mockito mock created inside a direct unit test belongs only to that test.

## Run the reference checks

From this day’s `java/` or `spring/` folder, run:

```sh
./mvnw -Dtest='*ReferenceCheck' test
```

Run `./mvnw test` separately for the setup tests and your own exercise tests.
