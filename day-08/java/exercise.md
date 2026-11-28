# Day 08 Java — Exercise guide

Implement one component at a time. Preserve its public API. Read its input rules before writing code.

## Setup

Use JDK 21 and the wrapper in this folder. `sh ./mvnw test` runs the environment check and your normal `*Test` classes. It does not run the unfinished methods or the reference checks.

Learner code is under `src/main/java/training/day08/exercise/`. Each scenario has a separate package. Reference code is under `solution/`. A learner class must not import or call a solution class.

## Choose the work

| Work | Brief | How to use it |
| --- | --- | --- |
| M1 | `mock-ide.md` | 60-minute local IDE mock |
| M2 | `mock-browser.md` | 60-minute standalone Java mock |
| B01–B16 | `exercise-bank.md` | Additional focused practice |
| B08 prompt | `unseen-component.md` | Open only when you start B08 |
| D1 and D2 | `design-mocks.md` | Two separate 60-minute architecture mocks |

The bank is not part of the timed Day 08 session. Start with the pattern that your review identified as weakest.

## Work cycle

1. State the rule that must always hold. Give a valid example and a failure example.
2. Write a small test. Implement enough code to satisfy the stated contract.
3. Add boundary, invalid-input and retry tests. Use a controlled clock where time affects the result.
4. Explain the cost and the limit of your implementation.
5. Reveal the changed requirement. Trace the failure without looking at the solution.
6. Record evidence in `../REVIEW.md`, then compare the reference.

The briefs give cases to test. They do not provide a complete learner test suite. Write your own tests under `src/test/java/training/day08/exercise/` with names ending in `Test`.

To check a reference after your attempt:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

The reference classes are examples, not the only valid designs. Match observable behaviour and justify a simpler alternative if it satisfies the contract.
