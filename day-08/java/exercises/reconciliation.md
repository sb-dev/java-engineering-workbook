# B07 — Restartable reconciliation

Start with [`Reconciler`](../src/main/java/training/day08/exercise/reconciliation/Reconciler.java). Write tests under `src/test/java/training/day08/exercise/reconciliation/`.

Goal: compare bank rows with expected transfers and preserve an auditable difference.

Core: 30–40 minutes. One immutable batch, one account, one currency.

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

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b07--reconciliation) · [Solution notes](../../SOLUTIONS.md#b07--reconciliation) · [Reference implementation](../src/main/java/training/day08/solution/reconciliation/Reconciler.java) · [Reference check](../src/test/java/training/day08/solution/reconciliation/ReconcilerReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=ReconcilerReferenceCheck test`.
