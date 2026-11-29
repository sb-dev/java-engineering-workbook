# B07 — Restartable reconciliation

## Derive effects from an immutable prefix

Validate and copy the expected transfers and bank rows. Index bank IDs and transfer IDs during validation. Allow repeated copies of the same row. Reject conflicting bank IDs and ambiguous matches before processing starts.

Process input positions in order. Advance the index even when a row is a duplicate. On its first bank ID, append an unmatched row if the transfer is unknown. For a known transfer, mark it matched even when the difference is zero. Append a correction only for a non-zero difference, using bank amount minus expected amount. A missing transfer is an expected ID absent from the matched set. Treat that set as provisional until the batch ends.

The reference restores a snapshot by reconstructing the original batch, replaying up to `nextIndex` and comparing the recomputed effects with the supplied effects. This also restores the seen-ID and matched-ID sets. A snapshot with a valid index but the wrong correction must fail validation.

## Trace a checkpoint

For expected `T1=100, T2=200, T3=50`, process `B1/T1=90` and checkpoint at index 1 with correction `-10`. Restore and process the next row, an exact copy of B1. The index advances to 2 while the correction count stays one. Processing `B2/T2=200` removes T2 from missing without creating a correction. `B3/unknown=7` appends one unmatched row. At the end, T3 is missing.

Restore at every prefix and compare the final snapshot with a one-pass run. Try an altered snapshot with a valid index. The validation and prefix replay during restore take linear time in the batch inputs and processed prefix.

## Make the checkpoint durable

Commit the correction or match effect, its stable bank ID and the next index in one transaction. Use a unique effect identity so retry after a lost acknowledgement can recognise work already applied. Give a revised statement a distinct version and link any adjustment to the earlier correction. Keep the source amounts and earlier effects available for audit.

## Reference

[Exercise brief](../java/exercises/b07-restartable-reconciliation.md) · [Reference implementation](../java/src/main/java/training/day08/solution/reconciliation/Reconciler.java) · [Reference check](../java/src/test/java/training/day08/solution/reconciliation/ReconcilerReferenceCheck.java)
