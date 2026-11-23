# Day 4 — Sorting and merging

**Goal:** Use Java comparators, implement stable mergesort, and test a validated Spring POST endpoint.

Use your local IDE and JDK 21. Type the exercise code yourself. The reference solutions are in the **same Maven projects**, under `solution/`. Keep those packages closed until after your attempt and review.

## Start

Open `java/pom.xml` and `spring/pom.xml` as **independent** Maven projects. Each project has its own `exercise.md` with the exact contract, examples, and test instructions.

Run this command from **each** project before starting:

```sh
sh ./mvnw test
```

On Windows PowerShell, run `.\mvnw.cmd test`. The first run may download Maven and dependencies. The supplied setup tests do not check unfinished exercise code.

## Session order — 150 minutes

| Block | Time | Output |
| --- | ---: | --- |
| Java typing | 25 min | Comparator and method-reference drill |
| Princeton §2.1–2.2 | 30 min | Sorting comparison and merge trace |
| Coding challenge | 70 min | Stable merge and mergesort, with tests |
| Spring syntax | 10 min | Validated POST endpoint and MVC test |
| Review | 15 min | Completed `REVIEW.md` |

Stop when a block ends. Record unfinished work instead of skipping the review.

## Java project

Read [java exercises](java/exercise.md). It contains:

1. Comparator syntax and a short sort using `Comparator.comparingInt`, `thenComparing`, and method references.
2. `StableMergeSort.mergeSorted`: merge two sorted lists.
3. `StableMergeSort.mergeSort`: stable, comparator-based mergesort.
4. An optional bottom-up extension.

Before coding, read [the lesson](LESSON.md). It contains the required ideas from Princeton and concrete traces. No external reading is required.

## Spring project

Read [spring exercises](spring/exercise.md). It covers one validated `POST /transfers` endpoint with `@RequestBody`, `@Valid`, and a `MockMvc` test. The project supplies a working service bean so normal Spring wiring has no missing dependency. Do not add a database or start a server.

## Tests and solutions

- Put your implementation in each project's `exercise/` package and tests in the matching test package. Name your tests `My...Test`.
- The `solution/` package contains the reference implementation and reference checks. Those checks are **not** selected by the normal `mvn test` command.
- After completing `REVIEW.md`, compare with the reference and run the reference checks from either project:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

This second command tests the **reference solution**, not your exercise. Keep your own tests and verify your own implementation separately.

## Review

Record actual command results, hint use, sorting stability evidence, and the valid/invalid HTTP cases. Passing a setup test or a reference test is not evidence that your exercise works.

[Hints](HINTS.md) · [Review worksheet](REVIEW.md) · [Solution walkthrough](SOLUTIONS.md)
