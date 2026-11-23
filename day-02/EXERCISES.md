# Day 2 — Stacks, queues and Java generics

**Goal:** Implement a generic stack, use a queue, and solve a nesting problem with a clear contract and tests.

Use your local IDE. Type the code yourself, explain your choices aloud, and keep hints and solutions closed until needed. If Day 1 exposed a weak syntax drill, repeat it before this session.

## Start

Open `java/pom.xml` as a Maven project. Use JDK 21. The project includes JUnit 5 and AssertJ. Open `spring/pom.xml` separately for the Spring drill. Run the setup tests in both folders before starting the timer:

```sh
sh ./mvnw test
```

On Windows PowerShell, use `.\mvnw.cmd test`. The first run may download Maven and dependencies. A green setup test only confirms that the project builds; it does not test your exercise code.

## Session order — 150 minutes

| Block | Time | Output |
| --- | ---: | --- |
| Java typing | 25 min | A generic linked stack, a queue method, and tests |
| Princeton §1.3 | 30 min | LIFO/FIFO trace and cost explanation |
| Coding challenge | 70 min | Delimiter validator and tests |
| Spring syntax | 10 min | Constructor injection, one `@Bean`, and a mock test |
| Review | 15 min | Completed `REVIEW.md` |

Keep the blocks bounded. Record unfinished work. Do not sacrifice the test and review blocks to finish an optional extension.

## Practice

1. Open the [Java exercises](java/exercise.md) for the typing drills, [lesson](LESSON.md), hand trace and coding challenge.
2. Complete the [Spring exercise](spring/exercise.md).
3. Use [hints](HINTS.md) one level at a time.

## 5. Review

Complete `REVIEW.md` before opening the solutions. Record commands, observed results, syntax lookups, hint use, and the edge cases you tested. Explain the stack invariant and the difference between a direct Mockito unit test and a Spring wiring test.

After the review, compare your solution with the reference. Different code is fine when it meets the contract.

[Hints](HINTS.md) · [Review worksheet](REVIEW.md) · [Solution walkthrough](SOLUTIONS.md)
