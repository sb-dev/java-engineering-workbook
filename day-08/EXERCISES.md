# Day 08 — Pairing mocks and system-design exercises

Build small Java components, test their rules, and explain what must change when the component runs across processes.

## Start here

1. Open `java/` as a Maven project with JDK 21, or import the root Maven project.
2. Run `sh ./mvnw test` from `java/`. On Windows, use `.\mvnw.cmd test`.
3. Read `java/exercise.md`. Keep the lesson, hints and `solution/` packages closed during the mocks.
4. Write your own tests. A passing setup check does not mean an exercise is complete.

The first run needs access to Maven Central. No database, Docker, Redis, Kafka or cloud account is required. See [VERIFICATION.md](VERIFICATION.md) for the checks that ran.

## Core session

| Block | Time | Open | Expected output |
| --- | ---: | --- | --- |
| M1: local IDE mock | 60 min | `java/mock-ide.md` | Transfer component, tests and spoken reasoning |
| M2: browser-style mock | 60 min | `java/mock-browser.md` | Standalone history query, assertions and complexity explanation |
| Review | 30 min | [Review](REVIEW.md), then the [lesson](LESSON.md) | Evidence, one correction and one repeat drill |

Only these blocks belong to the 150-minute session. The bank and Spring companion are additional practice. Do not try to finish the whole bank in one sitting.

## More practice

- `java/exercise-bank.md` contains B01–B16. Each is a focused coding exercise or a transfer of a pattern to a new problem. It also maps every part of the system-design plan to an exercise.
- `java/unseen-component.md` holds B08. Do not open it before that attempt.
- `java/design-mocks.md` holds two separate, unseen architecture mocks. Each takes 60 minutes, with review afterward. These are design discussions, not coding tasks.
- `spring/exercise.md` is the separate HTTP mapping and MockMvc drill. Open `spring/` as its own Maven project.
- The [lesson](LESSON.md) explains the required patterns. Open it after the mocks or before a bank exercise.
- Open [progressive hints](HINTS.md) one level at a time, or [solutions](SOLUTIONS.md) after review.

## After your attempt

Record your result before opening the matching `training.day08.solution` package. Reference checks run only when selected:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

Run this from each independent project. It checks reference code, not your learner code. Use normal `*Test` names for the tests you write.

The exercises use in-memory models. A lock in one JVM does not protect another process. A saved Java object does not survive a process restart. Each failure discussion identifies the persistent record or transaction needed beyond the exercise.
