# Day 8 — Reference solutions

Read after your attempt and review. Run reference checks with `./mvnw -Dtest='*ReferenceCheck' test` from the module directory.

[Java solutions](java/src/main/java/training/day08/solution/) · [Spring solution](spring/src/main/java/training/day08/spring/solution/) · [Browser reference](java/browser/solution/Solution.java) · [Architecture review](java/src/main/java/training/day08/solution/DESIGN-REVIEW.md)

## M1 — Internal transfers

One synchronized submission protects the key lookup, balance checks, updates and outcome. Hash-map lookup is expected O(1). A snapshot costs O(n) for its copied collection. A database version needs a unique key and one transaction for the balances, ledger and result. The reference has no durable storage.

[Detailed solution](solutions/m1-idempotent-internal-transfers.md)

## M2 — Message history

The reference uses a defensive candidate list and sorts it. Its cost is O(n log n) time and O(n) extra space. The cursor is exclusive. Newer rows therefore do not shift already-returned rows into the next page. Late rows or deletion can still change the remaining pages; this is not snapshot isolation.

Storage trace: a database query can use the channel and ordered-key index instead of sorting an entire history. Time buckets add a cross-bucket boundary. A hot channel still concentrates work. Coalesce only identical in-flight requests, then remove the future even after failure.

Migration trace: write each destination change idempotently before advancing its checkpoint. A crash in between repeats work without losing it. Verify counts and content, not only that the worker reached the end.

[Detailed solution](solutions/m2-message-history.md)

## B01 — Subscription updates

E42 wins over E41 because 42 is higher, not because E42 arrived first. Subscription creation is outside the exercise. A database transaction would commit the state and processed ID together.

[Detailed solution](solutions/b01-subscription-updates.md)

## B02 — Reservations

A replacement hold has a new token. The old owner's token cannot confirm it. A stable booking record makes a lost response retryable after expiry. The lock works only inside one instance; a database requires an atomic conditional decision.

[Detailed solution](solutions/b02-last-seat-reservations.md)

## B03 — Partner uncertainty

A repeated submit call does not issue another network request in this model. The caller queries status using the same partner identity. A real integration needs the partner's retry contract and a policy for results that remain unresolved.

[Detailed solution](solutions/b03-external-transfer-uncertainty.md)

## B04 — Reliable notifications

One monitor makes the two local writes atomic. Expiry and retry times come from the injected clock. The receiver remembers processed event IDs separately. A crash after sending but before recording delivery can repeat the event. Maps do not survive process exit; a durable outbox needs a database transaction and receiver deduplication. Lookup is expected O(1); selecting ready work is O(n) in this small model.

[Detailed solution](solutions/b04-reliable-notifications.md)

## B05 — Reconnect after missed updates

A bounded deque stores the last `capacity` updates. The result is an immutable copy from one synchronized observation. A gap returns a complete latest value, not a partial replay. Append is O(1); replay scans at most the retained capacity. A real service also needs cursor scope, authorization and durable retention.

[Detailed solution](solutions/b05-reconnect-after-missed-updates.md)

## B06 — Cash commitments

100 posted, 70 cash and 40 committed leaves only 30 usable. A lower bank observation does not erase commitments. Expose a deficit and stop new reservations. The local lock does not reserve cash across replicas.

[Detailed solution](solutions/b06-cash-commitments.md)

## B07 — Reconciliation

The reference rebuild is deliberately small and deterministic. It does not re-send external corrections. A durable worker should atomically append its effects and checkpoint, using unique correction keys. Never overwrite original financial evidence to make a mismatch disappear.

[Detailed solution](solutions/b07-restartable-reconciliation.md)

## B08 — Unseen component

Each request has a retained outcome. A single monitor protects the available count and request map. Releasing a request changes its stored state, so a repeated release cannot add its units twice. This is expected O(1) per call. Stored idempotency and capacity records would be needed after a process restart.

[Detailed solution](solutions/b08-unseen-component.md)

## B09 — Feed assembly

Chronological filtering and sorting take O(n log n) time and O(n) extra space. The ranking method evaluates eligible posts once, stores their scores, and uses chronological order for ties. It deliberately has no ranked-pagination contract. A production ranked feed needs a stable ranking snapshot or a separate cursor model.

Fan-out trace: write-time fan-out shifts cost to publishing and duplicates per-recipient data. Read-time assembly shifts cost to reads. A high-follower author can make write fan-out too slow. A mixed policy adds maintenance and consistency costs, so justify it with measurements.

[Detailed solution](solutions/b09-chronological-feeds-and-a-ranking-fallback.md)

## B10 — Driver offers and assignment

One monitor protects offers, both assignment maps, and pending notification IDs. Expiry equality rejects acceptance. Existing assigned offers replay their recorded result. The small reference scans offers and drivers; nearby search is O(d log d + d×o) with d drivers and o offers, not a scalable geospatial index. A production design would add indexed availability, an appropriate geographic search, and a durable transaction/outbox. Do not claim these maps provide cross-process safety.

[Detailed solution](solutions/b10-driver-offers-and-assignment.md)

## B11 — Appointment transfer

Fixed slot IDs reuse the last-seat invariant. Variable durations require an overlap rule; the same ID uniqueness check is insufficient.

[Detailed solution](solutions/b11-appointment-booking-transfer.md)

## B12 — Settlement shortfall

One line can cover several transfers. Membership duplicates must not increase its expected amount. Repeated imports need durable line identity outside this stateless function. Conversion across currencies needs an explicit quoted rate and rounding policy.

[Detailed solution](solutions/b12-settlement-shortfall.md)

## B13 — Fixed-window rate limit

Division identifies the fixed window. A new window resets that key's counter. One synchronized method makes admission atomic inside one object. Different replicas still have different limits unless they share an atomic store. Calls near a boundary can admit almost twice the limit in a short interval. Cleanup of old keys is a follow-up; this bounded exercise retains them. Expected lookup is O(1).

[Detailed solution](solutions/b13-fixed-window-rate-limit.md)

## B14 — Image-processing worker recovery

The attempt number increases on every claim and prevents an old worker from overwriting a newer result. Completing the same successful attempt and output is idempotent. The output object itself can still have been written twice; deterministic output keys and cleanup need separate design. Job records and outbox work must be durable for process-restart recovery. Claim and completion use expected O(1) map access; listing pending notifications is O(n).

[Detailed solution](solutions/b14-image-processing-worker-recovery.md)

## B15 — Integer membership

One word represents 64 possible IDs. Bit operations and one array access take constant time. Bounds checks happen before shifting. The payload formula excludes JVM overhead, so it is not a measured heap-size result.

[Detailed solution](solutions/b15-a-memory-bounded-integer-set.md)

## B16 — Sharded search

Full input validation costs O(n). If p heads are popped before k unique hits are found, the merge adds O(p log s) time for s shards. Extra storage is O(s+k). Duplicate runs can make p much larger than k. Unavailable shards are reported even when k hits are returned.

[Detailed solution](solutions/b16-merge-ranked-search-results-from-shards.md)

## Spring — Transfer HTTP mapping

The controller performs HTTP mapping. The supplied synchronized service registers a request once per key during one process lifetime. It does not reserve funds, move money or persist an idempotency record. The MVC reference test creates an isolated context containing only the reference controller, service and advice. The normal application scans only the learner controller and common package.

[Detailed solution](solutions/idempotent-transfer-http-mapping.md)

## Architecture rehearsals

- [D1 — Expense payouts and reconciliation](solutions/d1-expense-payouts-and-reconciliation.md)
- [D2 — Video processing and recovery](solutions/d2-video-processing-and-recovery.md)
