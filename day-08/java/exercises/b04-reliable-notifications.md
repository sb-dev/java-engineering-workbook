# B04 — Reliable notifications

Start with [`Outbox`](../src/main/java/training/day08/exercise/outbox/Outbox.java). Write tests under `src/test/java/training/day08/exercise/outbox/`.

Goal: keep a pending event with a business-state update, then handle repeated delivery.

Core scope: one sender worker and one receiver. No network or database.

## Task

Implement the `Outbox` API and the separate `Receiver`. Test the sender and receiver independently first. Then simulate a worker crash by calling the receiver and skipping the sender acknowledgement. Discuss a second worker after the core tests pass.

## API

```java
Outbox(Clock clock, Duration ttl, Duration retryDelay)
Event accept(String eventId, String aggregateId, String payload)
Optional<String> businessState(String aggregateId)
List<Event> ready(int limit)
Event retryLater(String eventId)
Event acknowledgeDelivery(String eventId)
boolean Receiver.process(Event event)
int Receiver.processedCount()
```

## Contract

`Event` and `State` are supplied in the starter. An accepted event starts `PENDING`. Store the business payload and event as one process-local atomic operation. Reusing an ID with the same aggregate and payload returns its current event. Different data for that ID throws `IllegalArgumentException`. A replay must not overwrite a newer business payload.

`ready` returns at most `limit` pending events in acceptance order. It does not claim or send them. An event is due at `nextAttemptAt`, including equality. `retryLater` increments `failures` and schedules another attempt from the current clock. `acknowledgeDelivery` records `DELIVERED`, not receiver processing. Both methods leave terminal events unchanged.

At `expiresAt`, a pending event becomes `EXPIRED`. Expiry does not reverse the business update. Expiry is checked by event operations, not by a background thread. The receiver processes each ID once. It returns `true` for first processing and `false` for an identical replay. Conflicting data throws `IllegalArgumentException`.

Use positive durations and limits. Null arguments throw `NullPointerException`. Blank strings and unknown event IDs throw `IllegalArgumentException`. Return immutable lists. A time or counter overflow must fail without applying the requested business update.

## Example

Accept `e1` and send it to the receiver. The receiver processes it. The worker stops before recording delivery, so `e1` remains ready. The receiver ignores the replay. Record delivery only after the acknowledgement.

## Tests to write

Cover conflicting replay, business/event pairing, send-before-ack crash, retry boundary, expiry boundary, immutable output. Show a delivered event whose receiver processing count is still zero.

## Design follow-up

Failure trace: stop after acceptance, then resume the worker on the same object. Which work remains? This simulates worker failure, not loss of the whole process.

Changed requirement: add a second sender worker. Define a claim or lease and receiver-side deduplication. Design follow-up: define database transaction boundaries, retained duplicate IDs, retry expiry, backlog metrics, and an operator recovery path. A transport acknowledgement alone is not proof of business processing.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b04--reliable-notifications) · [Detailed solution](../../solutions/b04-reliable-notifications.md) · [Reference implementation](../src/main/java/training/day08/solution/outbox/Outbox.java) · [Reference check](../src/test/java/training/day08/solution/outbox/OutboxReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=OutboxReferenceCheck test`.
