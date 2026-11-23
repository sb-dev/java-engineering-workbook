# Day 05 — Quicksort, Priority Queues and Persistence

Goal: practise array partitioning, bounded heaps, and a focused Spring Data JPA repository test.

Read [the lesson](LESSON.md) before starting.

| Block | Target | Output |
| --- | --- | --- |
| Java syntax (25 min) | Priority queues, comparators, and array swaps | Methods in `java/src/main/java/training/day05/exercise/HeapDrills.java` |
| Princeton concepts (30 min) | Quicksort partitioning and binary heaps | Explain the worked traces in the study note |
| Main challenge (70 min) | Partition a range and return the largest *k* values | Methods in `Partition.java` and `TopK.java` |
| Spring (10 min) | JPA repository query and persistence test | `spring/src/main/java/training/day05/exercise/TransactionRepository.java` |
| Review (15 min) | Evidence and recall | Complete `REVIEW.md` |

## Before starting

1. Open the two Maven projects independently using JDK 21.
2. Read the [Java exercises](java/exercise.md) and [Spring exercise](spring/exercise.md) for the exact contract and examples.
3. Run `./mvnw test` in both projects before starting. These are setup tests only.
4. Write your own `My...Test` classes as you implement the exercise methods. Optional test examples are under `checks/optional/`, outside Maven's active test directory.
5. After completing `REVIEW.md`, run `./mvnw -Dtest='*ReferenceCheck' test` to check the reference implementation.

The reference code and tests are intentionally visible in a separate package. Keep them closed until after your attempt.

## Completion

Explain the method contracts, verify normal and edge cases, and state the complexity of each algorithm. Record observed test results and mistakes in `REVIEW.md`.

[Hints](HINTS.md) · [Review worksheet](REVIEW.md) · [Solution walkthrough](SOLUTIONS.md)
