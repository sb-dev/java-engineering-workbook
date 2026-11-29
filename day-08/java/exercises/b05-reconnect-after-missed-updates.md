# B05 — Reconnect after missed updates

Start with [`UpdateLog`](../src/main/java/training/day08/exercise/updates/UpdateLog.java). Write tests under `src/test/java/training/day08/exercise/updates/`.

Goal: return either a continuous event sequence or one current-state snapshot.

## Task

Implement the constructor, `append` and `replay` for one history. Test a cursor at the edge of the retained history and one just behind it. Describe per-customer scoping and transport choices after the tests pass.

## API

```java
UpdateLog(int capacity)
Update append(String value)
Replay replay(long afterExclusive)
```

## Contract

Sequences start at `1`. Retain only the latest `capacity` updates. The value of the latest update is the complete current state, not a partial patch. `Replay` contains `snapshotRequired`, `latestSequence`, `snapshot`, and `updates`.

If every update after the cursor is retained, return those updates in sequence order. Set `snapshotRequired=false` and leave `snapshot` empty. If any required update was discarded, return the latest value as `snapshot`, set `snapshotRequired=true`, and return no updates. The caller continues from `latestSequence`. Compute the response from one atomic observation.

The empty log accepts cursor `0` and returns no updates. Reject cursors below zero or above the latest sequence. Reject a non-positive capacity or blank value with `IllegalArgumentException`. Null values throw `NullPointerException`. Results are immutable snapshots. Sequence overflow throws `ArithmeticException` without appending.

## Example

With capacity `2`, append `A`, `B` and `C`. Cursor `1` returns sequences `2,3`. Cursor `0` requires snapshot `C` with latest sequence `3`.

## Tests to write

Cover empty log, exact retention boundary, current cursor, impossible cursor, snapshot stability after another append.

## Design follow-up

Failure trace: a client disconnects after sequence `1`. Retention advances while it is offline. Explain why partial replay without a gap signal is unsafe.

Changed requirement: keep history for each customer. Define cursor scope and authorization. Design follow-up: compare polling, SSE, WebSockets and streaming RPC. Explain the reconnect rule for each. A different transport does not remove the need for state recovery.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b05--reconnect-after-missed-updates) · [Detailed solution](../../solutions/b05-reconnect-after-missed-updates.md) · [Reference implementation](../src/main/java/training/day08/solution/updates/UpdateLog.java) · [Reference check](../src/test/java/training/day08/solution/updates/UpdateLogReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=UpdateLogReferenceCheck test`.
