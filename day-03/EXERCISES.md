# Day 3 — Maps, sets and hash tables

**Goal:** Use Java maps and sets to group transactions, detect repeated IDs, and test one Spring MVC endpoint.

Use JDK 21 and your local IDE. Type the exercise code yourself. The reference solutions are in the **same Maven projects**, under `solution/`. Keep those packages closed until after your attempt and review.

## Start

Open `java/pom.xml` and `spring/pom.xml` as **independent** Maven projects. Each has its own `exercise.md` with exact method signatures, input rules, examples, and test instructions.

From each project, run:

```sh
sh ./mvnw test
```

On Windows PowerShell, use `.\mvnw.cmd test`. The first run may download Maven and dependencies. The supplied setup tests confirm that the projects build, not that unfinished exercises work.

## Session order — 150 minutes

| Block | Time | Output |
| --- | ---: | --- |
| Java typing | 25 min | Frequency map and first-seen deduplication |
| Princeton §§3.4–3.5 | 30 min | Hash collision and grouping traces |
| Coding challenge | 70 min | Transaction grouping, duplicate rules, tests |
| Spring syntax | 10 min | One GET endpoint and MVC slice test |
| Review | 15 min | Completed `REVIEW.md` |

Keep each block bounded. Record unfinished work. Do not skip the review for an optional extension.

## Java project

Read [java exercises](java/exercise.md). It covers:

1. `FrequencyCounter.count` using `HashMap` and `getOrDefault()`.
2. `DistinctValues.uniqueInFirstSeenOrder` using `HashSet`.
3. `TransactionGrouper.groupByAccount` with exact duplicate and conflict rules.
4. An optional `totalsByAccount` extension with checked overflow.

The shared `Transaction` record is in `training.day03.common`. Complete the skeletons in `training.day03.exercise`. Write your own tests in the matching test package.

[The lesson](LESSON.md) explains the required Java, Princeton, and Spring concepts with worked examples. No external reading is required.

## Spring project

Read [spring exercises](spring/exercise.md). Implement `GET /accounts/{accountId}` in `training.day03.spring.exercise.AccountController` and test it using `@WebMvcTest`, `MockMvc`, and `@MockitoBean`.

A working lookup service is supplied for normal Spring wiring. The reference controller is isolated so it cannot register a conflicting route during practice.

## Tests and solutions

- Write tests named `My...Test` against your exercise implementation.
- The `solution/` packages contain the completed code and opt-in reference checks.
- Reference checks are **not** run by ordinary `mvn test`.
- After finishing `REVIEW.md`, run this from either project:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

This checks the **reference solution**, not your exercise. Record both your own tests and the reference results separately.

## Review

Complete `REVIEW.md` before opening solutions. Record actual test results, hint use, invalid-data coverage, the grouping invariant, and the difference between a Spring MVC slice test and a direct unit test.


[Hints](HINTS.md) · [Review worksheet](REVIEW.md) · [Solution walkthrough](SOLUTIONS.md)
