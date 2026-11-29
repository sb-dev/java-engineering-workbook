# Day 08 Java — Exercise guide

Implement each unfinished constructor and method in the selected brief. Use the task section to choose the order. Preserve the public API, including nested records and enums.

## Setup

Open `day-08/java/` as a Maven project with JDK 21, or import the root Maven project. From `day-08/java/`, run `sh ./mvnw test`. On Windows, use `.\mvnw.cmd test`. The first run needs access to Maven Central.

The default run checks your setup and runs any `*Test` classes you add. A passing setup check only confirms the environment. Write and run your own tests to check the exercise.

The exercises use in-memory models. A JVM lock coordinates threads within one process. Use durable storage for state that must survive a process restart.

Learner code is under `src/main/java/training/day08/exercise/`. Use the brief to find the starter, the test package and the reference. Keep learner code and tests independent of `solution` classes.

## Timed mocks

- [M1 — Idempotent internal transfers](exercises/transfers.md)
- [M2 — Message history](exercises/history.md)

## Practice drills

After the timed session, choose a drill based on your review. Most drills take 20–40 minutes.

- [B01 — Subscription updates](exercises/subscriptions.md)
- [B02 — Last-seat reservations](exercises/reservations.md#b02--last-seat-reservations)
- [B03 — External transfer uncertainty](exercises/partner.md)
- [B04 — Reliable notifications](exercises/outbox.md)
- [B05 — Reconnect after missed updates](exercises/updates.md)
- [B06 — Cash commitments](exercises/cash.md)
- [B07 — Restartable reconciliation](exercises/reconciliation.md)
- [B08 — Unseen component](exercises/unseen.md) (open when you start B08)
- [B09 — Chronological feeds and a ranking fallback](exercises/feed.md)
- [B10 — Driver offers and assignment](exercises/matching.md)
- [B11 — Appointment-booking transfer](exercises/reservations.md#b11--appointment-booking-transfer)
- [B12 — Settlement shortfall](exercises/settlement.md)
- [B13 — Fixed-window rate limit](exercises/ratelimit.md)
- [B14 — Image-processing worker recovery](exercises/images.md)
- [B15 — A memory-bounded integer set](exercises/boundedset.md)
- [B16 — Merge ranked search results from shards](exercises/search.md)

## Work cycle

1. State the rule that must always hold. Give a valid example and a failure example.
2. Write a small test. Implement enough code to satisfy the stated contract.
3. Add boundary, invalid-input and retry tests.
4. Explain the cost and the limit of your implementation.
5. Reveal the changed requirement. Trace the failure without looking at the solution.
6. Record your result in the [review](../REVIEW.md) before opening the reference implementation or running its checks.

Name your tests with a `Test` suffix. Use a controlled clock for deadlines and a latch or barrier for concurrency tests. Avoid sleep-based tests. Each failure trace should name the remaining record, the safe retry and the result the user sees. Give one metric and one condition that would require a design change.

## Run the reference checks

The briefs link to the check for each exercise. To run all Java reference checks from this module, use the following command.

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

Treat the reference as one example. Use a simpler design if it meets the contract, and explain why it works.

## Coverage map

| System-design plan | Exercise or review | What you practise |
| --- | --- | --- |
| Interview method and self-review | [Work cycle](#work-cycle), [review](../REVIEW.md) and [D1/D2](../architecture-exercises.md) | Scope, connected flow, data, atomic rule, recovery, test, metric and trade-off |
| Day 1: partner baseline | [B01](exercises/subscriptions.md) | Versions, duplicate events, out-of-order updates and commit/acknowledgement trace |
| Day 1: last-seat reservation | [B02](exercises/reservations.md#b02--last-seat-reservations) | Race, exact hold identity, expiry, retry and database versus cache authority |
| Day 2: internal transfers | [M1](exercises/transfers.md) | Precise money, balanced entries, concurrent spending, idempotency and lost responses |
| Day 2: external uncertainty | [B03](exercises/partner.md) | UNKNOWN outcomes, late evidence, recovery and the reservation/payment boundary |
| Day 3: reliable notifications | [B04](exercises/outbox.md) | Atomic change-to-event handoff, duplicate delivery, receiver outage and retry age |
| Day 3: live updates | [B05](exercises/updates.md) | Replay, retention gaps, snapshots and transport choices |
| Day 4: cash commitments | [B06](exercises/cash.md) | Fresh cash, commitments, concurrent allocations and stale-feed policy |
| Day 4: reconciliation | [B07](exercises/reconciliation.md) | Matching, checkpoint restart, duplicate-safe corrections and investigation |
| Day 5: unseen rehearsal | [B08](exercises/unseen.md), [D2](../architecture-exercises.md#d2--non-financial-mock) | Unseen problem, changed requirement, failure and review |
| Optional Day 6: Twitter | [B09](exercises/feed.md) | Feed order, fan-out choices, celebrity load, pagination and ranking fallback |
| Optional Day 7: Uber | [B10](exercises/matching.md), [B02](exercises/reservations.md#b02--last-seat-reservations), [B04](exercises/outbox.md), [B05](exercises/updates.md) | Fresh locations, offers, assignment, expiry, notification and reconnect |
| Optional Day 8: Discord | [M2](exercises/history.md) storage follow-ups | Channel/time query, cursor, hot partition, coalescing and live migration |
| Further: appointment booking | [B11](exercises/reservations.md#b11--appointment-booking-transfer) | Reuse the reservation rule with clinician/time slots |
| Further: settlement shortfall | [B12](exercises/settlement.md) | Match one line to many transfers; separate accounts and currencies |
| Further: rate limiter | [B13](exercises/ratelimit.md) | Atomic quota decision, boundary bursts and shared-store failure |
| Further: image processing | [B14](exercises/images.md) | Upload, worker ownership, retry, completion and notification |
| Further: memory limit and bit vector | [B15](exercises/boundedset.md) | Bounded integer membership and explicit memory cost |
| Further: sharded search | [B16](exercises/search.md) | Ordered merge, deduplication, bounded output and incomplete results |
| Full architecture mocks | [D1/D2](../architecture-exercises.md) | One unseen financial and one unseen non-financial design, 60 minutes each |
