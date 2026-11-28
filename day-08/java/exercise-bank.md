# Day 08 — System-design exercise bank

Use these drills after the timed mocks. Choose one core behaviour, implement it, then explain the failure and changed requirement. Most cores suit a 20–40 minute practice block. A design follow-up is extra work, not a requirement to build distributed infrastructure.

All Java examples are in-memory models. Each prompt defines its local contract. Source plan scenarios become design follow-ups where a real database, network or multi-process runtime would be required.

## Coverage map

| System-design plan | Exercise or review | What you practise |
| --- | --- | --- |
| Interview method and self-review | `exercise.md`, root `REVIEW.md`, D1/D2 | Scope, connected flow, data, atomic rule, recovery, test, metric and trade-off |
| Day 1: partner baseline | B01 | Versions, duplicate events, out-of-order updates and commit/acknowledgement trace |
| Day 1: last-seat reservation | B02 | Race, exact hold identity, expiry, retry and database versus cache authority |
| Day 2: internal transfers | M1 in `mock-ide.md` | Precise money, balanced entries, concurrent spending, idempotency and lost responses |
| Day 2: external uncertainty | B03 | UNKNOWN outcomes, late evidence, recovery and the reservation/payment boundary |
| Day 3: reliable notifications | B04 | Atomic change-to-event handoff, duplicate delivery, receiver outage and retry age |
| Day 3: live updates | B05 | Replay, retention gaps, snapshots and transport choices |
| Day 4: cash commitments | B06 | Fresh cash, commitments, concurrent allocations and stale-feed policy |
| Day 4: reconciliation | B07 | Matching, checkpoint restart, duplicate-safe corrections and investigation |
| Day 5: unseen rehearsal | B08 in `unseen-component.md`; D2 | Unseen problem, changed requirement, failure and review |
| Optional Day 6: Twitter | B09 | Feed order, fan-out choices, celebrity load, pagination and ranking fallback |
| Optional Day 7: Uber | B10, with B02/B04/B05 transfer questions | Fresh locations, offers, assignment, expiry, notification and reconnect |
| Optional Day 8: Discord | M2 in `mock-browser.md`, data follow-ups below | Channel/time query, cursor, hot partition, coalescing and live migration |
| Further: appointment booking | B11 | Reuse the reservation rule with clinician/time slots |
| Further: settlement shortfall | B12 | Match one line to many transfers; separate accounts and currencies |
| Further: rate limiter | B13 | Atomic quota decision, boundary bursts and shared-store failure |
| Further: image processing | B14 | Upload, worker ownership, retry, completion and notification |
| Further: memory limit and bit vector | B15 | Bounded integer membership and explicit memory cost |
| Further: sharded search | B16 | Ordered merge, deduplication, bounded output and incomplete results |
| Full architecture mocks | D1/D2 in `design-mocks.md` | One unseen financial and one unseen non-financial design, 60 minutes each |

The bank order follows the source plan. You do not need to complete earlier drills before choosing one.

## Shared practice rules

- Implement the `exercise` class. Do not import the `solution` class into learner code or tests.
- Nested records and enums belong to their scenario class. Keep the supplied public signatures.
- Write your own normal `*Test` classes. The cases below are prompts for tests, not a complete test suite.
- For concurrency, use latches or barriers. For deadlines, use a controlled clock. Do not use sleep-based tests.
- A failure trace must state the remaining record, the safe retry and the user-visible result.
- For each design follow-up, name one metric and the condition that would require a design change.
- Open the matching `solution` package and its `*ReferenceCheck` only after recording your attempt.

The hidden B08 prompt and the full design mocks are in separate files so this index does not reveal their product problems.

## B01 — Subscription updates

Goal: apply newer partner events without reviving a cancelled subscription through an older message.

Package: `exercise.subscriptions`. Core: 20–30 minutes. This models existing subscriptions only.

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

## B02 — Last-seat reservations

Goal: keep a seat exclusive while its temporary hold is valid.

Package: `exercise.reservations`. Core: 30–40 minutes. Payments are outside this case.

```java
ReservationBook(Set<String> seats, Clock clock, Duration ttl, Supplier<String> tokens)
Optional<Hold> hold(String seatId, String authenticatedCustomerId)
Optional<Booking> confirm(String seatId, String authenticatedCustomerId, String token)
Map<String, Booking> bookings()

record Hold(String token, String seatId, String customerId, Instant expiresAt) {}
record Booking(String bookingId, String seatId, String customerId, String holdToken) {}
```

Copy the known-seat set. The clock, token supplier and positive TTL are required. Null inputs, blank IDs or tokens, unknown seats and a zero/negative TTL cause `IllegalArgumentException`. The customer ID is supplied by a trusted authentication adapter; it is not a request-body claim.

A free or expired seat can acquire a hold. Sample the clock once after entering the atomic operation. A hold is valid only while `now < expiresAt`. The same customer's reserve retry returns the original token and deadline. Another customer gets empty while that hold is active. A new hold uses a fresh, non-blank generated token. A faulty supplier that repeats a token causes `IllegalStateException`, with no state change.

Confirmation requires the correct seat, customer and current token before expiry. A failed match returns empty. A successful confirmation returns `Booking("booking-" + token, seatId, customerId, token)`. That exact confirmation returns the same booking on every retry, even after the old deadline. A confirmed seat cannot be held again. Return an unmodifiable booking snapshot.

Example: Alice holds S until 10:00:30. At 10:00:10 her retry keeps that deadline. At 10:00:30 her confirmation fails. Bob can now obtain a new hold. Alice's old token cannot confirm Bob's hold. Bob's confirmation returns one stable booking.

Tests: exact expiry, one nanosecond before expiry, same-owner retry, wrong owner, wrong seat, wrong token, replacement hold, confirmation replay, two concurrent customers, invalid token supplier.

Failure trace: booking commits and its response is lost. Design question: compare a conditional database update with a Redis-assisted hold; identify the authoritative store. Change: add cancellation without allowing an old confirmation retry to create a second booking.

## B03 — External transfer uncertainty

Goal: retain an unknown outcome until authoritative evidence resolves it.

Package: `exercise.partner`. Core: 20–30 minutes.

```java
PartnerTransfer(String requestKey)
String requestKey()
Status status()
Status submit()
Status timeout()
Status observe(PartnerResult result)
NextAction nextAction()

enum Status { CREATED, SENT, UNKNOWN, SUCCEEDED, FAILED }
enum PartnerResult { PENDING, SUCCEEDED, FAILED }
enum NextAction { SEND_WITH_SAME_KEY, QUERY_STATUS, NONE }
```

A non-blank stable key is required. The initial status is `CREATED`. `submit()` changes only `CREATED` to `SENT`; later calls return the existing status. It models a state decision, not a network request.

A timeout changes `SENT` to `UNKNOWN`. Further timeouts do not change the outcome. Observed `PENDING` preserves the current status. An authoritative success or failure makes the status terminal. Repeating that terminal result is safe. A contradictory terminal result throws `IllegalStateException`. Timeout or observation before submission also throws `IllegalStateException`. A null observation or invalid key causes `IllegalArgumentException`.

The next action is `SEND_WITH_SAME_KEY` in `CREATED`, `QUERY_STATUS` in `SENT/UNKNOWN`, and `NONE` after a terminal result.

Example: `submit -> SENT; timeout -> UNKNOWN; observe(PENDING) -> UNKNOWN; observe(SUCCEEDED) -> SUCCEEDED`. Never turn a timeout into a confirmed failure.

Tests: every transition, repeated observations, missing callback, contradictory terminal result and invalid inputs.

Failure trace: the partner accepts the request but its callback never arrives. Design question: what query, retry contract and investigation deadline resolve uncertainty without paying twice? Change: the seat hold expires during payment. Explain whether to complete the reservation or compensate the payment. Do not silently restore an expired hold.

## B04 — Reliable notifications

Goal: keep a pending event with a business-state update, then handle repeated delivery.

Class: `training.day08.exercise.outbox.Outbox`. Core scope: one sender worker and one receiver. No network or database.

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

`Event` and `State` are supplied in the starter. An accepted event starts `PENDING`. Store the business payload and event as one process-local atomic operation. Reusing an ID with the same aggregate and payload returns its current event. Different data for that ID throws `IllegalArgumentException`. A replay must not overwrite a newer business payload.

`ready` returns at most `limit` pending events in acceptance order. It does not claim or send them. An event is due at `nextAttemptAt`, including equality. `retryLater` increments `failures` and schedules another attempt from the current clock. `acknowledgeDelivery` records `DELIVERED`, not receiver processing. Both methods leave terminal events unchanged.

At `expiresAt`, a pending event becomes `EXPIRED`. Expiry does not reverse the business update. Expiry is checked by event operations, not by a background thread. The receiver processes each ID once. It returns `true` for first processing and `false` for an identical replay. Conflicting data throws `IllegalArgumentException`.

Use positive durations and limits. Null arguments throw `NullPointerException`. Blank strings and unknown event IDs throw `IllegalArgumentException`. Return immutable lists. A time or counter overflow must fail without applying the requested business update.

Example: accept `e1`; receiver processes it; worker stops before recording delivery; `e1` remains ready; the receiver ignores its replay. Record delivery only after the acknowledgement.

Tests to write: conflicting replay, business/event pairing, send-before-ack crash, retry boundary, expiry boundary, immutable output. Show a delivered event whose receiver processing count is still zero.

Failure trace: stop after acceptance, then resume the worker on the same object. Which work remains? This simulates worker failure, not loss of the whole process.

Changed requirement: add a second sender worker. Define a claim or lease and receiver-side deduplication. Design follow-up: define database transaction boundaries, retained duplicate IDs, retry expiry, backlog metrics, and an operator recovery path. A transport acknowledgement alone is not proof of business processing.

## B05 — Reconnect after missed updates

Goal: return either a continuous event sequence or one current-state snapshot.

Class: `training.day08.exercise.updates.UpdateLog`.

```java
UpdateLog(int capacity)
Update append(String value)
Replay replay(long afterExclusive)
```

Sequences start at `1`. Retain only the latest `capacity` updates. The value of the latest update is the complete current state, not a partial patch. `Replay` contains `snapshotRequired`, `latestSequence`, `snapshot`, and `updates`.

If every update after the cursor is retained, return those updates in sequence order. Set `snapshotRequired=false` and leave `snapshot` empty. If any required update was discarded, return the latest value as `snapshot`, set `snapshotRequired=true`, and return no updates. The caller continues from `latestSequence`. Compute the response from one atomic observation.

The empty log accepts cursor `0` and returns no updates. Reject cursors below zero or above the latest sequence. Reject a non-positive capacity or blank value with `IllegalArgumentException`. Null values throw `NullPointerException`. Results are immutable snapshots. Sequence overflow throws `ArithmeticException` without appending.

Example: capacity `2`, values `A`, `B`, `C`. Cursor `1` returns sequences `2,3`. Cursor `0` requires snapshot `C` with latest sequence `3`.

Tests to write: empty log, exact retention boundary, current cursor, impossible cursor, snapshot stability after another append.

Failure trace: a client disconnects after sequence `1`. Retention advances while it is offline. Explain why partial replay without a gap signal is unsafe.

Changed requirement: keep history for each customer. Define cursor scope and authorization. Design follow-up: compare polling, SSE, WebSockets and streaming RPC. Explain the reconnect rule for each. A different transport does not remove the need for state recovery.

## B06 — Cash commitments

Goal: reserve payout funds without confusing a posted balance with usable bank cash.

Package: `exercise.cash`. Core: 30–40 minutes. Each instance is scoped to one bank account and one currency. All amounts use its minor unit. The initial posted balance is fixed during this drill.

```java
CashAllocator(long postedBalance, long bankCash, Instant observedAt, Duration maxAge, Clock clock)
Result reserve(String payoutId, long amountMinor)
boolean release(String payoutId)
void updateBankCash(long amountMinor, Instant at)
Snapshot snapshot()

enum Result { RESERVED, RELEASED, INSUFFICIENT_CASH, STALE_DATA }
record Snapshot(long postedBalance, long commitments, long customerAvailable,
                long bankCash, long bankAvailable, long usableCash, boolean feedFresh) {}
```

Initial balances are non-negative. Time values and clock are required. `maxAge` is positive. Observations cannot be in the future. Reject invalid inputs with `IllegalArgumentException`.

For this bounded model, `customerAvailable = postedBalance - commitments` and `bankAvailable = bankCash - commitments`. `usableCash = max(0, min(customerAvailable, bankAvailable))`. Real systems may have other holds; those are excluded here.

A feed is fresh when its age is in `[0, maxAge]`. For a new positive payout, return `STALE_DATA` if the feed is stale. Otherwise reserve only if usable cash covers the whole amount. Return `INSUFFICIENT_CASH` if it does not. These unsuccessful attempts consume no ID.

An exact replay of a reserved ID returns `RESERVED`, even if the feed has since become stale. A different amount under that ID throws `IllegalArgumentException`. Release an active commitment once and return true. Unknown/already released IDs return false. Keep the released ID: the same reservation returns `RELEASED`; it cannot allocate again.

Bank updates must not move observation time backwards. The same timestamp may repeat the same amount, but not a different amount. A lower observed bank balance may make `bankAvailable` negative. Preserve existing commitments, expose the shortfall, and refuse new allocations. This model contains only unexecuted commitments. `release` means cancelling a local commitment, not recording a successful payout. Keep bank observations on that same basis; execution and debit-to-snapshot matching are follow-ups.

Example: posted 100, bank cash 70, commitment 40 gives customer-available 60 and bank-available 30. A new payout of 31 cannot reserve.

Tests: exact capacity, stale boundary, fresh retry, replay/conflict/release, falling bank balance and two concurrent payouts of 80 against 100.

Failure trace: the feed goes stale before a payout deadline. Design question: explain the refusal policy and customer impact. Change: add intraday posted-balance updates without counting the same commitment twice. This in-memory model does not send payouts or reserve across service instances.

## B07 — Restartable reconciliation

Goal: compare bank rows with expected transfers and preserve an auditable difference.

Package: `exercise.reconciliation`. Core: 30–40 minutes. One immutable batch, one account, one currency.

```java
Reconciler(Map<String, Long> expected, List<BankRecord> rows)
int processNext(int maxRecords)
Snapshot checkpoint()
static Reconciler restore(Snapshot snapshot)
Set<String> missingTransfers()

record BankRecord(String bankId, String transferId, long amountMinor) {}
record Correction(String bankId, String transferId, long deltaMinor) {}
record Snapshot(Map<String, Long> expected, List<BankRecord> rows, int nextIndex,
                List<Correction> corrections, List<BankRecord> unmatched) {}
```

Copy inputs. IDs must be non-blank and amounts non-negative. Reject null members, conflicting bank IDs, or different bank IDs for the same transfer with `IllegalArgumentException`. Exact repeated bank rows are allowed.

Process at most `maxRecords` input positions in order; this limit must be positive. Return the next input index. The same bank ID affects output once. A known transfer appends a correction only when `bankAmount - expectedAmount != 0`. Unknown transfer rows go to the unmatched list. Keep expected values unchanged. Missing transfers are those not matched in the processed prefix; finalise this list only after the batch ends.

The checkpoint contains independent, unmodifiable copies of inputs, cursor and effects. Restore that exact progress. Reject a cursor outside the batch or effects that do not agree with its prefix. Continuing a restored run must match an uninterrupted run. Processing after the end changes nothing.

Example: expected `T1=100, T2=200, T3=50`; rows `B1/T1=90`, its duplicate, `B2/T2=200`, `B3/unknown=7`. Final output is one `B1/T1/-10` correction, one unmatched row and missing `T3`.

Tests: stop after each prefix and restore, duplicate rows, conflicts, unmatched/missing distinction, zero difference, invalid cursor/effects and immutable inputs/results.

Failure trace: stop after a correction is recorded but before the cursor advances. Design question: which effects, deduplication key and checkpoint must be in the same durable transaction? Change: accept a revised bank file while keeping the original corrections. In this exercise the snapshot is a value in memory, not a persisted database commit.

## B08 — Unseen component

Open `unseen-component.md` only when you begin this attempt. It contains the product problem, exact API, one concealed requirement change, and one failure case. Keep the reference package and hints closed until review.

## B09 — Chronological feeds and a ranking fallback

Build a feed for the authors a user follows. Use `exercise.feed.FeedAssembler`.

```java
public static Page getPage(List<Post> posts, Set<String> followedAuthors,
                           Cursor before, int limit)
public static RankedPage rankFirstPage(List<Post> posts, Set<String> followedAuthors,
                                      int limit, ToDoubleFunction<Post> scorer)

record Post(long postId, String authorId, Instant createdAt, String text)
record Cursor(Instant createdAt, long postId)
record Page(List<Post> items, Cursor nextCursor)
record RankedPage(List<Post> items, boolean usedFallback)
```

### Core contract

- Include only followed authors. An empty follow set returns an empty feed.
- Chronological pages sort by `createdAt` descending, then `postId` descending. IDs are positive and globally unique in the input.
- Use an exclusive full-key cursor. Return the last item's cursor only if another eligible item exists.
- Limits are 1–100. Lists and returned values must not share mutable state.
- `rankFirstPage` evaluates each eligible post at most once. On success, it scores every eligible post. After a failure, no further scoring is required. Higher finite scores sort first. Equal scores use chronological order.
- If the scorer throws a `RuntimeException` or returns NaN/infinity, discard all partial scores. Return the first chronological page with `usedFallback == true`.
- A successful ranking returns `usedFallback == false`. Do not combine ranked results with chronological cursors. This method returns only a first page.
- Null input collections, required fields, scorer or elements cause `NullPointerException`. Blank author names, nonpositive IDs, duplicate post IDs or invalid limits cause `IllegalArgumentException`.

Example: followed posts `(id=1,time=10:00)` and `(id=2,time=10:01)` return `[2,1]`. Scores `{1:9,2:4}` return `[1,2]`. A scorer failure returns `[2,1]` and marks the fallback.

Tests: follow filtering; same-time ordering; full pagination; a new post between pages; scorer tie/error/non-finite value; duplicate IDs; unchanged input; immutable output.

Failure trace: ranking succeeds for one post and fails for the next. The response must use one consistent ordering, not a mixture.

Changed requirement: one author gains millions of followers. Compare building recipient feeds during writes with assembling them on reads. Choose a mixed policy only if measured cost requires it. State cache freshness, rebuild rules and an observable lag metric.

Reference: `solution.feed.FeedAssembler`. This code processes a list. It does not implement distributed feed storage or a production ranking model.

## B10 — Driver offers and assignment

Goal: assign a driver to at most one trip and retain its pending notification.

Class: `training.day08.exercise.matching.DriverMatcher`. Coordinates are integer grid units. Use Manhattan distance: `abs(dx) + abs(dy)`, computed without integer overflow. This is a small nearby-search model, not a geographic index.

```java
DriverMatcher(Clock clock, Duration locationMaxAge)
Driver updateDriver(String id, int x, int y, Instant observedAt, boolean online)
List<Driver> nearby(int x, int y, int maxDistance)
Offer offer(String id, String tripId, String driverId, Duration ttl)
Offer accept(String id)
Map<String, String> assignments()
List<Offer> pendingNotifications()
void acknowledgeNotification(String id)
```

Ignore older location observations. Reject future observations or different data at the same timestamp. A location is fresh only while `now - observedAt < locationMaxAge`. `nearby` returns online, fresh drivers with no assignment or open offer. Include distance equality. Sort by distance, then driver ID.

Allow at most one open offer per trip and per driver. Store unavailable offers as `REJECTED`. Unknown drivers throw `IllegalArgumentException`. Reusing an offer ID with identical trip, driver and TTL returns its current state. Changed parameters throw `IllegalArgumentException`.

An open offer expires when `now >= expiresAt`. On acceptance, recheck the driver's online state and location freshness. Assign the trip, assign the driver, and retain one pending notification atomically. Accepting the same assigned offer again returns it without another notification. An expired or rejected offer stays terminal. This core has no trip-completion operation.

All returned collections are immutable snapshots. Positive durations are required. Negative distances, blank strings, conflicting observations and unknown IDs throw `IllegalArgumentException`. Nulls throw `NullPointerException`. A notification can be acknowledged only for an assigned offer; otherwise throw `IllegalStateException`. Repeated acknowledgement is harmless.

Example: offer `o1` expires at `10:00:05`. Acceptance at `10:00:05` returns `EXPIRED`. A new offer may then reserve the driver.

Tests to write: same-distance ordering, stale boundary, offline-before-accept, duplicate acceptance, simultaneous offers, notification after assignment. Advance an injected clock; do not sleep.

Failure trace: assignment succeeds but the worker stops before notification. Restart that worker against the same object and inspect pending work. Changed requirement: a trip can offer to several drivers. Specify how exactly one acceptance wins. Design follow-up: compare a scan with a spatial index and explain the durable transaction needed for assignment plus notification.

## B11 — Appointment-booking transfer

Goal: apply B02 without copying its state machine.

Reuse `exercise.reservations.ReservationBook` and its exact API. Core: 20 minutes. A resource ID identifies one clinician and one fixed slot, such as `clinician-7@2026-02-03T09:00Z`. The customer ID identifies the authenticated patient. Slots do not overlap in this bounded model.

Use two slots. Test that two patients cannot reserve the same slot, but different slots can be reserved independently. Repeat a reserve request, confirm with the wrong patient, let a hold expire, and retry a successful confirmation. Preserve B02's output and exception rules.

Example: patient A holds 09:00; patient B gets empty for 09:00 but can hold 09:30. Both valid confirmations return different stable booking IDs.

Failure trace: the patient sees a timeout after confirmation. Design question: which identity and token must the retry carry? Change: appointments now have variable lengths. Explain why a unique slot key alone cannot prevent overlapping appointments.

The reference is B02's implementation. `ReservationBookReferenceCheck` includes an appointment-specific case.

## B12 — Settlement shortfall

Goal: match one bank settlement line to several transfers without mixing currencies.

Package: `exercise.settlement`. Core: 20–30 minutes.

```java
Result match(List<Transfer> transfers, SettlementLine line)

record Transfer(String id, String account, String currency, long amountMinor) {}
record SettlementLine(String id, String account, String currency,
                      List<String> transferIds, long receivedMinor) {}
record Result(long expectedMinor, long receivedMinor, long shortfallMinor,
              long surplusMinor, List<String> transferIds) {}
```

All IDs, account labels and currency labels must be non-blank. Labels compare exactly. Transfer amounts are positive; the received amount is non-negative. A line must list at least one transfer. Every member must exist and match the line's account and currency. Reject nulls, duplicate transfer definitions, duplicate line members or mismatches with `IllegalArgumentException`.

Sum only the named transfers using exact arithmetic. On overflow throw `ArithmeticException`. Set shortfall to `max(0, expected - received)` and surplus to `max(0, received - expected)`. Preserve line order in an independent, unmodifiable ID list. Change no caller inputs. Unlisted valid transfers are ignored.

Example: GBP transfers 100 and 200 settle for 280. Return expected 300, received 280, shortfall 20 and surplus 0.

Tests: exact match, shortfall, surplus, missing member, duplicate member/definition, wrong account, wrong currency, overflow and input/result isolation.

Failure trace: the same settlement file is imported twice. Design question: where should the settlement ID and matched membership be recorded to stop corrections repeating? Change: allocate funding across accounts and currencies. Keep a separate balance per currency; require an explicit exchange quote, rate direction and rounding rule before any conversion. The core matcher does not perform FX or persist deduplication between calls.

## B13 — Fixed-window rate limit

Goal: decide and consume a per-key request allowance atomically.

Class: `training.day08.exercise.ratelimit.FixedWindowRateLimiter`.

```java
FixedWindowRateLimiter(Clock clock, int limit, Duration window)
Decision allow(String key)
```

Windows align to Unix epoch time. Use `floor(epochMillis / windowMillis)` as the window index. A key can make `limit` accepted calls per window. Rejected calls do not consume extra allowance. `Decision` contains `allowed`, remaining allowance after the call, and the exclusive window end `resetsAt`. At that end, start a new window. Keys are independent.

Require a positive limit and a positive whole-millisecond window. Invalid values or blank keys throw `IllegalArgumentException`; null arguments throw `NullPointerException`. If time moves backwards after an earlier call, throw `IllegalStateException`. Unrepresentable time arithmetic throws `ArithmeticException`. Do not change counters after rejected input.

Example: limit `2`, window `10s`, calls at `00:00:01` return remaining `1`, then `0`, then rejected with `0`. At `00:00:10`, the next call succeeds with `1` remaining.

Tests to write: independent keys, exact reset time, rejected calls, backwards clock, and simultaneous callers sharing one allowance.

Failure trace: one application instance loses access to the shared limiter store. State whether it rejects requests or permits them and why. The supplied core has no shared store.

Changed requirement: smooth bursts across a boundary. Show how two accepted groups can cluster around a fixed-window edge. Design follow-up: compare a sliding window or token bucket; address uneven keys, expired-key cleanup, and atomic updates across replicas.

## B14 — Image-processing worker recovery

Goal: permit retry after a worker stops without allowing an old worker to finish a newer attempt.

Class: `training.day08.exercise.images.ImageJobs`. `inputKey` and `outputKey` identify stored objects. Do not process image bytes.

```java
ImageJobs(Clock clock, Duration lease, int maxAttempts)
Job submit(String id, String inputKey)
Optional<Job> claim(String id)
Job complete(String id, int attempt, String outputKey)
Job fail(String id, int attempt)
List<Job> pendingNotifications()
Job acknowledgeNotification(String id)
```

A lease gives a worker time-limited authority to finish. New jobs are `QUEUED`. Repeated submission with the same ID and input returns the current job. A different input for the ID throws `IllegalArgumentException`.

`claim` returns a `RUNNING` job and increments its attempt number. An unexpired claim blocks another claim. At lease equality, a new claim may replace it. Each replacement consumes an attempt. Once attempts are exhausted, an expired claim becomes `FAILED` when `claim` is called. Terminal jobs cannot be claimed.

`complete` and `fail` require the current attempt and `now < leaseUntil`. Reject a stale, expired or non-running claim with `IllegalStateException`. `fail` returns the job to `QUEUED`, or marks it `FAILED` after its final attempt. Completion stores `SUCCEEDED`, its output key, and one pending notification atomically. Repeating a successful completion with the same attempt and output is harmless, even after notification acknowledgement. Different output is rejected.

Notification acknowledgement requires success and is repeatable. Returned lists are immutable snapshots. Require positive lease and attempt limits. Null arguments throw `NullPointerException`. Blank strings, unknown IDs, and non-positive attempt numbers throw `IllegalArgumentException`.

Example: attempt `1` expires. Attempt `2` starts. A late completion from attempt `1` must fail; attempt `2` may complete.

Tests to write: duplicate upload, one winner under concurrent claims, exact lease expiry, old-worker rejection, retry exhaustion, and lost completion response.

Failure trace: stop a worker after producing an output but before recording completion. Explain how deterministic output keys can limit duplicate objects. Changed requirement: process several output formats. Design follow-up: define durable job storage, object cleanup, notification acknowledgement, and a retry/dead-letter policy. This exercise models worker recovery only while this Java object remains alive.

## B15 — A memory-bounded integer set

Store membership without one object per integer. Use `exercise.boundedset.BoundedIntSet`.

```java
public BoundedIntSet(int universeSize)
public boolean add(int value)
public boolean contains(int value)
public boolean remove(int value)
public int size()
public long storageBytes()
```

### Core contract

- `universeSize` is in 0–1,000,000. Valid values are `0 <= value < universeSize`.
- `add` returns true only when it inserts a new value. `remove` returns true only when it removes an existing value.
- `size` counts present values. Repeated operations must not change the count.
- Store bits in a `long[]`. Do not use a boxed set, list or one boolean per value.
- Each membership operation takes constant time. `storageBytes` reports only the array's word payload: `8 * ceil(universeSize / 64)`. It does not report JVM object headers or total heap use.
- The empty universe has size and payload zero. All membership operations then reject their value.
- An invalid universe causes `IllegalArgumentException`. An out-of-range value causes `IndexOutOfBoundsException`.
- Concurrent access is outside the core contract.

Example: universe 65 uses 16 payload bytes. Adding 0 and 64 gives size 2. Adding 64 again returns false.

Tests: values 0, 63, 64 and the last valid value; duplicates; removal; invalid values; empty universe; a seeded comparison against `HashSet<Integer>`.

Failure trace: a negative value arrives. Reject it before computing the array index or shift.

Changed requirement: the IDs become sparse 64-bit numbers. Explain why allocating one bit for every possible ID is no longer suitable. Compare a hash set with a compressed bitmap or an external sorted stream. State the memory budget before choosing.

Reference: `solution.boundedset.BoundedIntSet`.

## B16 — Merge ranked search results from shards

Return the best unique hits without flattening every shard into another collection. Use `exercise.search.ShardedSearch`.

```java
public static Result topK(List<Shard> shards, int k)

record Hit(String id, long score)
record Shard(String shardId, List<Hit> hits, boolean available)
record Result(List<Hit> hits, boolean complete, Set<String> unavailableShardIds)
```

### Core contract

- Each available shard provides hits sorted by score descending, then ID ascending. Validate the whole list, including rows after the requested page.
- Scores are signed `long` values. IDs and shard names are nonblank strings. Shard names are unique.
- A hit ID may repeat within or across shards. Keep its highest score. Equal-score duplicates collapse to one hit.
- Return at most `k` unique hits in the same score/ID order. Valid `k` is 1–100.
- An unavailable shard must have an empty hit list. Include its name in `unavailableShardIds`.
- `complete` is false if any shard is unavailable, even when the result contains `k` hits. An empty shard list returns an empty, complete result.
- Do not mutate inputs. Returned collections are immutable.
- Use at most O(number of shards + k) auxiliary storage, excluding the supplied lists and the result. Do not keep a second set of every input ID.
- Null collections, elements or required fields cause `NullPointerException`. Bad order, duplicate shard names, unavailable shards with hits, blank names or invalid `k` cause `IllegalArgumentException`.

Example: shard A has `[(z,20),(b,10),(x,4)]`; shard B has `[(a,10),(b,8)]`. For `k=3`, return `[(z,20),(a,10),(b,10)]`.

Tests: score ties; duplicate runs; repeated IDs with different scores; empty shards; all shards unavailable; partial results; invalid sort order; immutable result. Compare seeded cases with a flatten-and-sort oracle in tests only.

Failure trace: one shard times out while others complete. Return explicit partial status. Do not present the available subset as a globally complete ranking.

Changed requirement: each shard uses its own score scale. Explain why merging raw scores becomes invalid. Define a common scoring contract or a separate re-ranking stage. Also compare bounded per-shard pages with streaming retrieval when duplicates consume the first page.

Reference: `solution.search.ShardedSearch`. The core consumes already-fetched responses. Network calls, retries and deadlines are design followups.
