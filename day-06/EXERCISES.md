# Day 6 — Trees and ordered queries

**Goal:** Implement binary-search-tree operations, use `TreeMap` for timestamp ranges, and test consistent Spring HTTP errors.

Open `java/pom.xml` and `spring/pom.xml` as **independent Maven projects** using JDK 21. Each project contains an `exercise.md` with the exact contracts and examples. Keep the `solution/` packages closed until after your attempt and review.

## Start

From each project directory, run:

```sh
sh ./mvnw test
```

On Windows PowerShell, use `.\mvnw.cmd test`. The setup tests do not depend on unfinished exercise methods. First-time use may need an internet connection for Maven dependencies.

## Session — 150 minutes

| Block | Time | Output |
| --- | ---: | --- |
| Java typing | 25 min | Node references, recursion, ordered-map APIs |
| Princeton concepts | 30 min | BST lookup trace, balancing, ordered queries |
| Coding challenges | 70 min | BST put/get and time-range index, with tests |
| Spring syntax | 10 min | Advice handlers and focused HTTP error tests |
| Review | 15 min | Completed `REVIEW.md` |

Read [the lesson](LESSON.md) before coding. It is self-contained; the external references are optional follow-up material.

## Java project

Read [java exercises](java/exercise.md) and work in `training.day06.exercise`:

1. Build a node and write a recursive count with an empty-tree base case.
2. Write ordered-map operations from memory.
3. Complete `BinarySearchTree.put`, `get`, and `size`.
4. Complete `TimelineIndex.add` and `between` using `TreeMap`.

Write your own tests in `src/test/java/training/day06/exercise/`. Explain how tree height affects search and insertion. Do not implement tree balancing or geometric indexes.

## Spring project

Read [spring exercises](spring/exercise.md). Implement exception handling for `GET /transactions/{id}` with `@RestControllerAdvice` and `@ExceptionHandler`. Test HTTP 200, 400, and 404 with `MockMvc`. A demo service is supplied; no database or server is required for the drill.

## Solutions and checks

The projects contain completed reference implementations under `solution/`. Reference test classes end in `ReferenceCheck`, so **normal** `mvn test` does not run them. After your own attempt and `REVIEW.md`, run in either project:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

This tests reference code, **not** your unfinished exercise. Use the results of your own `My...Test` classes to judge your work.

Open [HINTS.md](HINTS.md) one level at a time when blocked.

[Hints](HINTS.md) · [Review worksheet](REVIEW.md) · [Solution walkthrough](SOLUTIONS.md)
