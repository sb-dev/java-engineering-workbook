# M1 — Internal transfers

## Keep posting and replay consistent

Use a balance map, an append-only list of ledger entries, and a map from idempotency key to the original request and result. Copy the starting balances. The saved result must contain the balances at the time of the decision.

1. Validate the request and both accounts. Look up the key. Return the saved result for an exact match and reject changed parameters.
2. For a new key, compare the amount with the source balance. Save a decline with the current balances if the funds are insufficient.
3. For an accepted request, calculate both new balances with exact arithmetic before writing either. Then write both balances, the debit and credit, and the saved result under the same lock.
4. Copy balances and ledger entries under the lock when returning a snapshot. This keeps an earlier snapshot stable across later submissions.

A successful posting has two equal and opposite ledger deltas. A distinct key can use funds only if the current balance covers it. A retry repeats its saved decision even when the funds have changed.

## Trace a retry and a race

Start with `A=100, B=0`. Post 60 under `k1` and decline 50 under `k2`. Then move 20 back to A using a new key. Replaying `k2` still returns `DECLINED` with the saved balances `40,60`. Live balances stay `60,40` and the ledger still has four entries.

In a fresh processor, start two requests to spend 80 from A with distinct keys. Assert one posting, one decline, and a final source balance of 20. Then test a pair with the same key. Both callers get the same result and the ledger gains two entries in total. A separate overflow test can give the destination `Long.MAX_VALUE` and check that all three stores retain their pre-call state.

## Explain the boundary

Expected map lookup and submission time are O(1), with amortised O(1) appends. Copying a balance or ledger snapshot costs time and space proportional to its size. For restart recovery, commit the account changes, ledger entries and unique idempotency record in one database transaction. A lost response can then be rebuilt from the stored result. Track the age of requests with an uncertain outcome if submission crosses a service boundary.

## Reference

[Exercise brief](../java/exercises/m1-idempotent-internal-transfers.md) · [Reference implementation](../java/src/main/java/training/day08/solution/transfers/TransferProcessor.java) · [Reference check](../java/src/test/java/training/day08/solution/transfers/TransferProcessorReferenceCheck.java)
