# Day 08 — Pairing and System-Design Patterns

Turn a system rule into a small, tested Java component. Then state what the component does not guarantee.

Read this after the two coding mocks. Before a [practice drill](java/exercise.md#practice-drills), read the relevant section. The briefs contain exact APIs and examples. No external reading is required.

## 1. Start with the rule

An invariant is a rule that must always hold. “One seat has at most one confirmed buyer” is an invariant. “Use Redis” is a technology choice, not a rule.

Name the record that owns the decision. This is the authoritative record. A cached availability page can be stale. It cannot grant ownership. State the input, expected result, invalid cases and the point at which the operation becomes committed.

For each exercise, explain one normal request, one repeated request and one failed request. Add a component only when it solves a stated requirement.

## 2. Make the whole decision atomic

An atomic operation has no visible half-completed state. A thread-safe map does not make a sequence of reads and writes atomic.

Consider two callers. Each reads one available unit. Each decides to reserve it. Both write success. Safe individual map operations did not protect the shared rule.

In one JVM, a lock can protect the read, decision and update together. In a database, use a transaction with an appropriate row lock or conditional update. All service instances must use the same authority. A Java lock cannot coordinate two processes.

For a transfer, validate both accounts and calculate both new balances before changing either. Keep the debit, credit, idempotency result and ledger entries in one local transaction when you move this design to persistent storage.

Do not keep a database lock while waiting for a user or payment partner. Hold the lock only for the short state transition.

## 3. Use versions and exact reservation identities

A version tells you which full-state update is newer. It is not an arrival timestamp. If the stored subscription is CANCELLED at version 42, an ACTIVE event at version 41 cannot restore access.

The comparison and update must share one atomic boundary. An event ID identifies a delivery for duplicate checks. A subscription version orders state for one subscription. These are different jobs.

An identical event replay has no new effect. Reusing an event ID with different data is a conflict. State-only version checks can prevent regression, but an additional side effect needs its own duplicate protection.

A reservation needs a resource ID, owner, hold token and deadline. A new hold needs a new identity. An old customer cannot confirm a replacement hold, even when the old customer later reserves the same resource again.

Trace: Alice receives H1. H1 expires. Bob receives H2. Alice's H1 confirmation fails. Bob confirms H2. If Bob loses the response, a retry returns the same saved booking ID.

Check expiry after acquiring exclusive control. Read time once for that decision. A deadline equal to the current time is expired. An active hold retry by the same owner returns its original token and deadline. A successful confirmation retry returns its saved result even after the old deadline.

In PostgreSQL, transaction-start time can be too old after a lock wait. For this reservation rule, read current database time after the lock. A cleanup job is useful for housekeeping, but request-time validation must still enforce expiry.

## 4. Make time testable

Inject a `Clock` instead of reading the system clock inside each method. Production code can use `Clock.systemUTC()`. A test can use a fixed or controllable clock.

```java
Clock clock = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
boolean expired = !clock.instant().isBefore(deadline);
```

Test just before the deadline, exactly at it and just after it. Advance a test clock; do not sleep. State whether the contract assumes time moves forward. A clock reading is not a globally ordered sequence number.

## 5. Separate retries from new work

Idempotency means that repeating one logical operation does not repeat its effect. Store a stable key, the request parameters and its result together.

The same key with the same parameters returns the saved result. The same key with changed parameters is a conflict. A newly generated key represents new work, even if the user intended a retry.

Validate malformed requests before reserving a key. Define whether a valid business refusal is saved. In M1, insufficient funds produces a saved decline, so adding funds later does not turn that old request into a new transfer.

A replay result is a historical result. Its balance fields describe the first attempt, not necessarily the current account balances. Use a separate read when the caller needs current state.

For persistent service code, define key scope, retention and concurrent in-progress behaviour. Do not expire keys sooner than the supported retry window. The in-memory exercise deliberately does not implement persistent retention.

## 6. Money, ledgers and unknown results

Use integer minor units for the single-currency drills. `1250` represents 12.50 only when the chosen currency has two decimal places. Do not use binary floating-point values for exact monetary totals.

An internal transfer of 300 produces a source delta of -300 and a destination delta of +300. Their sum is zero. Use checked arithmetic, such as `Math.addExact`, before changing state. Overflow must not leave one account changed.

A local commit is not a partner commit. If a request times out, the partner may have accepted it. Preserve an UNKNOWN result until reliable evidence resolves it. Keep the original request reference for queries, retries and reconciliation.

A late callback can resolve UNKNOWN to success or failure. An identical final callback is harmless. Conflicting final evidence needs investigation. Do not silently overwrite one final outcome with another.

If a seat hold expires while payment is unknown, do not confirm a replacement hold. The product needs an explicit recovery policy: retain the pending obligation, investigate, or refund after confirmed payment. A timeout alone is not evidence for a refund or a second charge.

## 7. Keep acceptance, delivery and processing separate

Acceptance means the sender committed the work. Delivery means the receiver got the message. Processing means the receiver committed its business effect. One acknowledgement must say which of these it proves.

A transactional outbox writes the business change and a pending event in the same database transaction. A worker later sends the event. This avoids a committed change with no recorded notification to send.

Trace the worker at two points. Before send, a crash leaves pending work. After send but before recording success, a crash leaves uncertainty. Retrying can deliver the same event again. The receiver therefore needs a stable event ID and a duplicate-safe processing transaction.

An HTTP success response may acknowledge only a durable inbox write. It need not mean the receiver finished the business operation. For long processing, expose a separate status.

Bound retry rate and backlog age. Keep expired or exhausted work visible for investigation. Removing an item from a retry queue must not erase an unresolved business obligation.

The outbox exercise models these transitions in memory. It does not run a database transaction or survive a killed JVM.

## 8. Recover workers and reconnect clients

A lease gives one worker temporary ownership. Store an attempt token with the lease. Completion must match the current token and the chosen deadline rule. An old worker must not publish after a replacement worker takes over.

This applies to image jobs and time-sensitive driver offers. A notification can repeat after assignment. The assignment itself must not repeat. Recheck offer ownership, driver availability and expiry at the atomic assignment point.

A sequence number lets a client ask for updates after its last processed item. If that position is older than retained history, return a current snapshot and a new sequence position. Do not pretend a partial replay is complete.

Polling repeatedly reads current state. SSE supports a server-to-client stream. WebSockets support two-way messages. Streaming RPC is useful when both ends can use the protocol. All still need reconnection, acknowledgement and overload rules. Choose from the product need, not the transport name.

## 9. Keep cash concepts distinct

A posted ledger balance records completed accounting movements. A customer-available balance also reflects relevant holds or limits. Usable bank cash is the fresh external cash position less commitments and the chosen safety reserve. These values are not interchangeable.

For one account and one currency, check and reserve payout capacity atomically. Two separate successful reads must not allocate the same money twice.

State how a bank snapshot relates to pending payouts. Once a snapshot includes a debit, do not subtract that same debit again as a still-pending commitment. Correlate transfers with bank evidence before changing the commitment basis.

A stale feed increases uncertainty. A conservative drill can refuse new commitments while retaining existing ones. Explain the delayed payout to the customer. Do not relabel stale data as current cash.

Reconciliation compares independent records. A cursor says how far a batch progressed. It does not prevent duplicate effects by itself. Record a stable source identity and apply each correction once, together with its processed marker.

Keep original records. Append a correction or investigation item with its evidence. One settlement line can cover several transfers. Compare the line with their total in the same currency. A shortfall remains visible. Never add amounts in different currencies without explicit conversion terms and rounding rules.

## 10. Design history queries before storage

Choose a total order: a comparison that resolves every tie. For history, order by timestamp and then a unique message ID. A cursor contains both values and selects rows strictly after that position in the chosen order.

Newer writes before the first page do not shift an exclusive cursor into repeated rows as an offset can. This is not a frozen snapshot. A late, backdated row may still appear on a later page. If the product requires a fixed view, add a snapshot or ingestion-watermark rule.

For a database query by channel and time, consider an index beginning with channel ID and then the sort fields. Start relational when that satisfies the load. Time buckets can bound partition size, but one busy current bucket can still receive most reads.

Request coalescing combines identical reads that are already in progress. Its key must include the channel, cursor, limit and access scope. Remove the in-flight entry after completion or failure. It is not a permanent cache and must not mix users' permissions.

For a live migration, define a backfill boundary and capture later changes. Apply both with stable IDs or versions. Save checkpoints only after the target write. Compare counts and sampled content per range, track change lag, then switch a small share of reads. Keep a rollback path until the evidence supports retiring the old reader. A one-time copy while writes continue is not enough.

## 11. Reuse ordering and bounded memory

A chronological feed can merge posts from followed authors. A write-time feed copies references into readers' feeds. A read-time feed assembles them on demand. The first moves cost to writes; the second moves cost to reads.

A very popular author can make write-time fan-out expensive. A mixed design can read those authors at request time. Define freshness and fallback rules. If ranking is unavailable, a chronological fallback must still preserve the caller's access rules.

A bit vector stores membership for a known integer range. For value `x`, select word `x / 64` and bit `x % 64`. A `long[]` requires about `8 * ceil(range / 64)` payload bytes, plus array overhead. A sparse, unbounded ID set needs a different representation.

A priority queue can merge sorted shard results by keeping one current item per shard. Work depends on the number consumed and the number of shards. Duplicate IDs can require reading more than K candidates to return K distinct results. The exercise states its duplicate and partial-failure rules.

State the limit before naming an optimisation. A bounded result list does not imply bounded input memory. A slow shard still needs a timeout or an explicit incomplete result in a networked system.

## 12. Rate limits and HTTP mapping

A fixed-window limiter counts accepted requests in a time bucket. The read, limit check and increment must be atomic. A boundary can allow a burst at the end of one window and another at the start of the next. A token bucket or sliding window changes that behaviour.

A per-process limiter cannot enforce one global quota across replicas. A shared-store failure needs an explicit policy: refuse requests, permit them, or use a documented degraded limit. That choice depends on the protected operation.

In the Spring drill, the controller binds `Idempotency-Key` and the JSON body, then calls a supplied service. It maps a new accepted request, an identical replay, invalid input and a key conflict to the stated HTTP responses.

Keep the controller small. Test binding, validation, response fields and status codes with MockMvc. A real supplied bean avoids a missing dependency at startup. Only one of the learner and reference controllers should be active in a test context.

MockMvc exercises Spring MVC request handling without a listening HTTP server. It does not prove network behaviour or database durability.

## 13. Test the boundary and explain the limit

Use fixed data for examples and a fixed seed for generated tests. Check empty inputs, invalid values, exact deadlines, duplicate requests, conflicts and unchanged input collections.

Use barriers or latches to start competing operations. Check the invariant afterward. A successful concurrency test covers that run; it is not a proof of every possible thread schedule.

Place failure points before and after the important state change. Name the state that remains and the safe next action. Distinguish an executed test from a paper trace and a proposed production test.

Finish with one correctness test, one useful metric and one scaling limit. For an outbox, oldest pending age can reveal a stuck backlog that a throughput total hides. For reservations, conflicts and lock waits help explain contention.

Use the review scores for scope, data, concurrency and recovery. Keep one correction supported by evidence. The goal is clearer reasoning, not a larger architecture.

## Further reading

- The [exercise coverage map](java/exercise.md#coverage-map) links each system-design topic to a drill. See [B01](java/exercises/b01-subscription-updates.md) for subscription versions and [B02](java/exercises/b02-b11-reservations-and-appointments.md#b02--last-seat-reservations) for reservation rules.
- [Java 21 Clock](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Clock.html): controllable time for tests.
- [PostgreSQL row locks](https://www.postgresql.org/docs/current/explicit-locking.html#LOCKING-ROWS) and [clock functions](https://www.postgresql.org/docs/current/functions-datetime.html): short transactions and current-time checks.
- [Stripe idempotent requests](https://docs.stripe.com/api/idempotent_requests) and [webhooks](https://docs.stripe.com/webhooks): request identity and repeated delivery. This pack defines its own small API contract; it is not a Stripe client.
- [AWS transactional outbox](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/transactional-outbox.html): durable change-to-event handoff.
- [Discord message storage, 2023](https://discord.com/blog/how-discord-stores-trillions-of-messages): channel/time partitions, hot reads and coalescing. This is a published historical case study, not a claim about today's deployment.
- [Spring MockMvc](https://docs.spring.io/spring-framework/reference/6.2/testing/mockmvc.html): focused MVC checks.
- [Stripe rate limiters](https://stripe.com/blog/rate-limiters): rate-control choices. B13 uses a deliberately small fixed-window model.
