# Day 7 — Union-Find and connectivity

**Goal:** Implement connectivity operations from memory, process a sequence of connections, and verify Spring configuration binding.

Open `java/pom.xml` and `spring/pom.xml` as **independent Maven projects** with JDK 21. Each contains `exercise.md` with its exact contract. Keep the `solution/` packages closed until you have attempted the work.

## Start

From each project directory, run `sh ./mvnw test` (Windows: `.\mvnw.cmd test`) before starting the timer. First-time use requires network access to Maven Central.

## Session — 150 minutes

| Block | Time | Output |
| --- | ---: | --- |
| Java typing | 25 min | Array initialisation, loops and input validation |
| Princeton concepts | 30 min | Union-Find comparison and parent-array trace |
| Coding challenges | 70 min | Weighted Union-Find with path compression and connectivity events |
| Spring syntax | 10 min | Configuration record, bean registration and focused integration assertions |
| Review | 15 min | Completed `REVIEW.md` with evidence and a Day 8 weak topic |

Read [the lesson](LESSON.md) before the exercises. It includes the required concepts and worked traces. External references are optional.

## Java project

Read [java exercises](java/exercise.md). Complete `ArrayWarmups`, `UnionFind` and `ConnectionProcessor` in `training.day07.exercise`. Add your own JUnit tests. The optional extension finds the first connection that completes connectivity.

## Spring project

Read [spring exercises](spring/exercise.md). Complete the configuration annotations and bean method under the `exercise` profile. Write one `@SpringBootTest` test class. The supplied policy needs no implementation.

## Tests and hints

- Default command: `sh ./mvnw test` (environment test plus your own exercise tests).
- Reference check **after** review: `sh ./mvnw -Dtest='*ReferenceCheck' test` (reference code only).
- Open [HINTS.md](HINTS.md) one level at a time when needed.
- Do not count reference tests or setup tests as proof that your exercise works.

Stop after each time block. Use the review to select one weak Java topic for Day 8.

[Hints](HINTS.md) · [Review worksheet](REVIEW.md) · [Solution walkthrough](SOLUTIONS.md)
