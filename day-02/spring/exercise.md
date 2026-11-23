# Day 2 Spring exercises

Paths below start in the day folder unless the instructions name another directory.

## 4. Spring syntax — constructor injection and Mockito

Open the separate `spring/` project. It supplies `MessageSender`, plus a simple `DemoMessageSender` component. Do not add any Spring dependencies to `java/`.

Create `NotificationService.java` in package `training.day02.spring`:

- Define a `public final` class with one constructor accepting `MessageSender`.
- Store the sender in a final field. No field injection is needed.
- Implement `public String notify(String recipient, String message)`.
- Reject a null or blank recipient or message with `IllegalArgumentException`.
- Otherwise return `sender.send(recipient, message)` without changing either argument.

Create `NotificationsConfig.java` annotated with `@Configuration`. Add one `@Bean` method:

```java
public NotificationService notificationService(MessageSender sender)
```

Return a new service using the supplied sender. The method name acts as the bean name.

Write `MyNotificationServiceTest.java` as a **direct** JUnit test. Use `Mockito.mock(MessageSender.class)`, stub `send` with `when(...).thenReturn(...)`, construct the service yourself, and use `verify(...)` to check delegation. Also test one invalid input. Do not use `@SpringBootTest` in this drill. The optional checks include a small bean-wiring check.
