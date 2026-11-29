# B05 — Reconnect after missed updates

## Detect the gap before building the reply

Keep a strictly increasing sequence and a deque with the most recent `capacity` updates. Increment the sequence with exact arithmetic before appending. Append at the tail and evict from the head when the deque exceeds capacity.

In a replay call, check the cursor against the latest sequence. The smallest cursor that can be served is one less than the first retained sequence. A cursor older than that boundary gets the latest full value as a snapshot. A cursor at or above the boundary gets all retained updates whose sequence is greater than the cursor. Capture the response fields together under the same lock and copy the list.

## Work through the boundary

With capacity 2, append `A`, `B` and `C`. The deque holds `(2,B)` and `(3,C)`.

| Cursor | Reply | Next cursor |
| --- | --- | ---: |
| 0 | `snapshotRequired=true`, value `C`, zero updates | 3 |
| 1 | `snapshotRequired=false`, updates 2 and 3 | 3 |
| 3 | `snapshotRequired=false`, zero updates | 3 |
| 4 | `IllegalArgumentException` | — |

Check the empty log with cursor 0. Save a replay response, append `D`, and assert that the earlier response keeps its original fields and items. Append is amortised O(1). Replay scans at most the retained capacity and copies the matching updates.

## Reconnect across transports

Scope each cursor to one authorised customer and stream. On reconnect, the client sends the last applied sequence and either applies the ordered updates or replaces its local state with the latest snapshot. Polling can pass the cursor with each request. SSE can carry it as an event ID. WebSocket and streaming RPC clients can send it on session setup. Each uses the same gap rule. Persist retention data or the latest snapshot if recovery must survive process loss.

## Reference

[Exercise brief](../java/exercises/b05-reconnect-after-missed-updates.md) · [Reference implementation](../java/src/main/java/training/day08/solution/updates/UpdateLog.java) · [Reference check](../java/src/test/java/training/day08/solution/updates/UpdateLogReferenceCheck.java)
