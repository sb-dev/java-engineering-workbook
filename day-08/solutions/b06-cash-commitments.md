# B06 — Cash commitments

## Separate balances and commitments

Maintain the fixed posted balance, the latest bank observation and the total of active commitments. Keep each reservation ID with its original amount and active or released state.

1. Validate the payout ID and amount. For an existing ID, reject a changed amount or return the retained outcome before checking current freshness.
2. For a new ID, read one cash snapshot under the reservation lock. Compute posted and bank availability by subtracting commitments from each balance. Use the lower value, floored at zero, as usable cash.
3. If the feed is stale, return `STALE_DATA`. Otherwise require enough usable cash for the whole amount. Record an ID only if the reservation succeeds.
4. Release an active commitment once and retain its ID. Accept only non-decreasing observation times. At the same timestamp, require the same cash amount.

## Trace a shortfall

Start with posted 100 and bank cash 70. Reserve 40 as `P1`. Availability becomes 60 posted and 30 bank. A new payout for 31 gets `INSUFFICIENT_CASH`. When a newer observation lowers bank cash to 30, bank availability becomes -10 and usable cash is zero. The commitment stays 40. An exact `P1` replay still returns `RESERVED`.

Test freshness at `maxAge` and one instant later. After a stale refusal, supply a fresh observation and retry the same ID. Race two reservations of 80 against fresh posted and bank balances of 100. Assert that only one reserves. Each operation uses expected O(1) time and the ID map grows with successful reservations.

## Trace a production change

A stale feed stops new commitments and gives the caller a retryable reason. Alert based on feed age and payout deadlines. Persist the cash decision and reservation together if multiple replicas can reserve. For intraday posting updates, identify which debits each balance observation includes. Move an executed payout out of commitments at the point its debit enters the model, exactly once. The exercise's `release` models cancellation of an unexecuted reservation.

## Reference

[Exercise brief](../java/exercises/b06-cash-commitments.md) · [Reference implementation](../java/src/main/java/training/day08/solution/cash/CashAllocator.java) · [Reference check](../java/src/test/java/training/day08/solution/cash/CashAllocatorReferenceCheck.java)
