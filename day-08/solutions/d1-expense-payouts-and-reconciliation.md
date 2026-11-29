# D1 — Expense payouts and reconciliation

## Set the boundary and ownership

Support batch submission, status reads, bank submission and statement reconciliation. Use a relational database for approvals, expenses, cash commitments and payout history. The bank owns execution evidence. Approval decisions and receipt recognition are inputs to this design. Use the supplied 50,000 expenses per day and peak of 200 submissions per second to discuss batch sizes and contention. Bank throughput depends on how many expenses each payout batches.

| Operation | Result and owned record |
| --- | --- |
| `POST /payout-batches` | Returns a batch ID. Uses a caller retry key and records expense allocations, payouts and cash commitments. |
| `GET /payout-batches/{id}` | Returns a summary derived from child payouts. |
| Read an expense's status | Reads its allocation and payout state for the authorised employee. |
| Submit or query a payout | Uses one persisted bank request identity per payout. |
| Import a bank statement line | Records the statement identity and corresponding match or investigation entry. |

Validate approval and claim each expense once under a unique allocation constraint. Reserve cash against the account and currency, write the payout, and record pending submission in the same transaction. Concurrent batches have to contend on the same expense or cash decision. A worker can submit from the pending record outside that transaction.

## Trace a split batch and a missing callback

Suppose a bank cap splits a batch into P1 and P2, with each expense allocated to exactly one child. Submit each under its own stable reference. P1 times out and stays pending confirmation with its cash held. P2 can succeed independently. The batch summary shows both states, and the employee sees the state of the payout containing their expense.

When the restarted reconciliation worker sees P1's accepted statement line, correlate it with the stored reference. Commit the evidence, payout transition and cash effect with the line identity in one transaction. Count the debit once. When an authoritative cash balance already includes it, release its local reservation as part of recognising that observation. An identical line replay leaves the payout and cash records unchanged. A line with changed content under the same identity goes to investigation. Retain the audit history and resume from a checkpoint after the recorded effect.

## Justify and test the design

Race two administrators for one expense and assert one allocation. Race two payouts for scarce cash and assert one successful commitment. Replay the same statement after a checkpoint failure and assert one debit effect. Measure the oldest unresolved payout age. A separate payout worker is useful when bank latency or retries would block batch submission. At low volume, a scheduled batch can use the same records. A busy account and currency can concentrate contention on its cash record. Measure its lock wait before changing the reservation strategy.

## Reference

[Exercise brief](../d1-d2-architecture-rehearsals.md#d1--financial-mock) · [Reference design](../java/src/main/java/training/day08/solution/DESIGN-REVIEW.md#d1-reference)
