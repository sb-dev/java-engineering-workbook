# B04 — Reliable notifications

## Track acceptance, delivery and processing

Use a map for the business payload and an insertion-ordered map for events. Represent receiver processing with its own event-ID map.

1. For a new ID, calculate the acceptance and expiry times, then save the business update and pending event under one lock. For the same ID and data, return its current event. Reject conflicting data. A replay must leave a newer business payload in place.
2. Select due pending events in acceptance order. A pending event expires at `now >= expiresAt`. A due event qualifies at `now >= nextAttemptAt` while it remains pending. Return a copy and leave it eligible for a later worker call until another operation changes its state.
3. Reschedule a pending failure from the current time and increment its failure count. Mark a pending event delivered after transport acknowledgement. Keep terminal states stable.
4. Deduplicate at the receiver using ID and business data. An identical replay returns false and a conflicting one fails.

## Trace loss of acknowledgement

At time 0, accept `e1` with a ten-second lifetime. The receiver processes it, but the sender stops before recording delivery. The resumed worker can select `e1` again. The receiver returns false and its processed count stays one. After the sender records acknowledgement, the event leaves the ready list. In a separate test, record transport acknowledgement without calling the receiver and assert that its count is zero.

Test readiness at the exact retry deadline, and test expiry at the exact TTL even if the retry is also due. Expected event lookup is O(1). The reference scans and copies the event collection for `ready`, so that call costs O(n) time and O(n) temporary space.

## Extend to two workers

Store the business row and outbox row in the same durable transaction. Claim due rows conditionally and expire abandoned claims. A worker that no longer owns its claim cannot update it. Keep receiver deduplication with the receiver's business update so an acknowledgement loss can lead to safe redelivery. Monitor the age of the oldest due event and route expired work for investigation using the original ID.

## Reference

[Exercise brief](../java/exercises/b04-reliable-notifications.md) · [Reference implementation](../java/src/main/java/training/day08/solution/outbox/Outbox.java) · [Reference check](../java/src/test/java/training/day08/solution/outbox/OutboxReferenceCheck.java)
