# B06 — Cash commitments

Start with [`CashAllocator`](../src/main/java/training/day08/exercise/cash/CashAllocator.java). Write tests under `src/test/java/training/day08/exercise/cash/`.

Goal: reserve payout funds without confusing a posted balance with usable bank cash.

Core: 30–40 minutes. Each instance is scoped to one bank account and one currency. All amounts use its minor unit. The initial posted balance is fixed during this drill.

## Task

Implement the cash allocator API. Start with the initial bank observation and a snapshot, then add reservations, release and observation updates. Use a controlled clock in tests. Assert the result and the snapshot after a declined request. Describe stale-feed handling and posted-balance updates as follow-ups.

## API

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

## Contract

Initial balances are non-negative. Time values and clock are required. `maxAge` is positive. Observations cannot be in the future. Reject invalid inputs with `IllegalArgumentException`.

For this bounded model, `customerAvailable = postedBalance - commitments` and `bankAvailable = bankCash - commitments`. `usableCash = max(0, min(customerAvailable, bankAvailable))`. Real systems may have other holds; those are excluded here.

A feed is fresh when its age is in `[0, maxAge]`. For a new positive payout, return `STALE_DATA` if the feed is stale. Otherwise reserve only if usable cash covers the whole amount. Return `INSUFFICIENT_CASH` if it does not. These unsuccessful attempts consume no ID.

An exact replay of a reserved ID returns `RESERVED`, even if the feed has since become stale. A different amount under that ID throws `IllegalArgumentException`. Release an active commitment once and return true. Unknown/already released IDs return false. Keep the released ID: the same reservation returns `RELEASED`; it cannot allocate again.

Bank updates must not move observation time backwards. The same timestamp may repeat the same amount, but not a different amount. A lower observed bank balance may make `bankAvailable` negative. Preserve existing commitments, expose the shortfall, and refuse new allocations. This model contains only unexecuted commitments. `release` means cancelling a local commitment, not recording a successful payout. Keep bank observations on that same basis; execution and debit-to-snapshot matching are follow-ups.

## Example

Start with a posted balance of 100, bank cash of 70 and a commitment of 40. Customer availability is 60 and bank availability is 30. A new payout of 31 cannot reserve funds.

## Tests to write

Cover exact capacity, stale boundary, fresh retry, replay/conflict/release, falling bank balance and two concurrent payouts of 80 against 100.

## Design follow-up

Failure trace: the feed goes stale before a payout deadline. Design question: explain the refusal policy and customer impact. Change: add intraday posted-balance updates without counting the same commitment twice. This in-memory model does not send payouts or reserve across service instances.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b06--cash-commitments) · [Detailed solution](../../solutions/b06-cash-commitments.md) · [Reference implementation](../src/main/java/training/day08/solution/cash/CashAllocator.java) · [Reference check](../src/test/java/training/day08/solution/cash/CashAllocatorReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=CashAllocatorReferenceCheck test`.
