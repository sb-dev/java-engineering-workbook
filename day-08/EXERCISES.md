# Day 08 — Pairing mocks and system-design exercises

Build small Java components, test their rules, and explain what must change when the component runs across processes.

## Start here

Follow the [Java setup guide](java/exercise.md#setup). Keep the lesson, hints and reference packages closed during the mocks. Write your own tests for each exercise.

See [verification](VERIFICATION.md) for the checks that ran.

## Core session

| Block | Time | Open | Expected output |
| --- | ---: | --- | --- |
| M1 — Internal transfers | 60 min | [Transfers](java/exercises/m1-idempotent-internal-transfers.md) | Transfer component, tests and spoken reasoning |
| M2 — Message history | 60 min | [History](java/exercises/m2-message-history.md) | History query, assertions and complexity explanation |
| Review | 30 min | [Review](REVIEW.md), then the [lesson](LESSON.md) | Evidence, one correction and one repeat drill |

The core session takes 150 minutes.

## More practice

- Pick a [Java practice drill](java/exercise.md#practice-drills) based on your review.
- Allow 60 minutes for each [architecture rehearsal](d1-d2-architecture-rehearsals.md).
- Practise HTTP mapping and MockMvc in the [Spring exercise](spring/idempotent-transfer-http-mapping.md).
- The [lesson](LESSON.md) explains the required patterns. Open it after the mocks or before a practice drill.

## After your attempt

Record your result in the [review](REVIEW.md). Each brief links to its hints, solution and reference check.
