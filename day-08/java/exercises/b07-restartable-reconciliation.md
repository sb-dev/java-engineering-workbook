# B07 — Restartable reconciliation

Start with [`Reconciler`](../src/main/java/training/day08/exercise/reconciliation/Reconciler.java). Write tests under `src/test/java/training/day08/exercise/reconciliation/`.

Goal: compare bank rows with expected transfers and preserve an auditable difference.

Core: 30–40 minutes. One immutable batch, one account, one currency.

## Task

Implement the batch API below. A run must be able to stop after any input position and resume from its checkpoint. Compare the restored result with a one-pass result. Describe durable writes and revised bank files as follow-ups.

## API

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

## Contract

Copy inputs. IDs must be non-blank and amounts non-negative. Reject null members, conflicting bank IDs, or different bank IDs for the same transfer with `IllegalArgumentException`. Exact repeated bank rows are allowed.

Process at most `maxRecords` input positions in order; this limit must be positive. Return the next input index. The same bank ID affects output once. A known transfer appends a correction only when `bankAmount - expectedAmount != 0`. Unknown transfer rows go to the unmatched list. Keep expected values unchanged. During processing, `missingTransfers()` reports expected transfers absent from the processed prefix. Treat the result as final only after the batch ends.

The checkpoint contains independent, unmodifiable copies of inputs, cursor and effects. Restore that exact progress. Reject a cursor outside the batch or effects that do not agree with its prefix. Continuing a restored run must match an uninterrupted run. Processing after the end changes nothing.

## Example

Start with expected amounts `T1=100, T2=200, T3=50`. Process `B1/T1=90`, its duplicate, `B2/T2=200` and `B3/unknown=7`. Final output is one `B1/T1/-10` correction, one unmatched row and missing `T3`.

## Tests to write

- Stop after each prefix and restore. Check duplicate rows, conflicts, zero differences and invalid cursors or effects.
- Include a bank row for an unknown transfer and an expected transfer with no bank row. Check that `checkpoint().unmatched()` contains the bank row and `missingTransfers()` contains only the ID of the expected transfer.
- Mutate the caller's `expected` map and `rows` list after construction. Check that processing uses the original data. Verify that the snapshot collections and missing-transfer set are unmodifiable.

## Design follow-up

Failure trace: stop after a correction is recorded but before the cursor advances. Design question: which effects, deduplication key and checkpoint must be in the same durable transaction? Change: accept a revised bank file while keeping the original corrections. In this exercise the snapshot is a value in memory, not a persisted database commit.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b07--reconciliation) · [Detailed solution](../../solutions/b07-restartable-reconciliation.md) · [Reference implementation](../src/main/java/training/day08/solution/reconciliation/Reconciler.java) · [Reference check](../src/test/java/training/day08/solution/reconciliation/ReconcilerReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=ReconcilerReferenceCheck test`.
