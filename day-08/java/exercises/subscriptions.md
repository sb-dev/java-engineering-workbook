# B01 — Subscription updates

Start with [`SubscriptionReducer`](../src/main/java/training/day08/exercise/subscriptions/SubscriptionReducer.java). Write tests under `src/test/java/training/day08/exercise/subscriptions/`.

Goal: apply newer partner events without reviving a cancelled subscription through an older message.

Core: 20–30 minutes. This models existing subscriptions only.

```java
SubscriptionReducer(Map<String, State> initial)
Outcome apply(Event event)
Optional<State> state(String subscriptionId)

record Event(String eventId, String subscriptionId, long version, Status status) {}
record State(long version, Status status) {}
enum Status { ACTIVE, CANCELLED }
enum Outcome { APPLIED, DUPLICATE, STALE }
```

Copy the initial map. Initial versions are non-negative. Event versions are positive. Null values, blank IDs, unknown subscriptions and missing statuses cause `IllegalArgumentException`. A query for an unknown non-blank subscription returns empty.

An unseen event with a higher version changes the state and returns `APPLIED`. A lower version returns `STALE`. An equal version with the same status is also stale. An equal current version with a different status is a conflict. An exact replay of an accepted or stale event returns `DUPLICATE`. Reuse of an event ID with different fields is a conflict. Conflicts throw `IllegalArgumentException` and change nothing. Older versions are ignored; this bounded model does not retain a complete per-version audit log.

Example: initialise `S1=ACTIVE v40`. Apply `E42: CANCELLED v42`, then `E41: ACTIVE v41`, then `E42` again. Outcomes are `APPLIED, STALE, DUPLICATE`. Final state is `CANCELLED v42`.

Tests: baseline trace, exact duplicate, stale replay, equal-version conflict, reused ID, unknown subscription, invalid version, independent initial map.

Failure trace: stop before commit, then after commit but before acknowledgement. State what the redelivered event should do. Design question: which state update and processed-event record must commit together? Change: add a complete audit trail without using arrival time as the version.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b01--subscription-updates) · [Solution notes](../../SOLUTIONS.md#b01--subscription-updates) · [Reference implementation](../src/main/java/training/day08/solution/subscriptions/SubscriptionReducer.java) · [Reference check](../src/test/java/training/day08/solution/subscriptions/SubscriptionReducerReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=SubscriptionReducerReferenceCheck test`.
