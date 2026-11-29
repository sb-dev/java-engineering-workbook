# M2 — Message history

## Select one exclusive page

Treat `(sentAt, messageId)` as one key. Sort by both fields in descending order. A row qualifies for a non-null `before` cursor when its timestamp is earlier, or when the timestamp matches and its ID compares smaller under Java string ordering.

1. Validate the requested channel and limit. Walk every input message and record each ID in a set. A duplicate is invalid even if the row belongs to another channel or lies outside the current page.
2. Collect eligible rows in a separate list and sort them. Take up to the requested limit and copy the items into the result.
3. If an eligible row remains, return a cursor built from the last returned item. Return a null cursor for an empty or final page.

With `c@10:00:01Z` and `b@10:00:00Z` on page one, a cursor at `(10:00:00Z, b)` accepts `a@10:00:00Z` on page two. A newer row inserted before that cursor stays outside page two. An older row inserted beyond that cursor can appear on page two. Deleting an unseen row can remove it from that page. A client can resume after a process restart by passing the same cursor. A fixed view requires a snapshot or a suitable version bound.

## Verify decisions

Walk the example with a limit of two. Assert both page boundaries and a null final cursor. Include a cursor whose ID does not exist, a duplicate ID in a different channel, and an immutable result. The list solution scans O(n) rows and sorts O(m log m) eligible rows using O(n) extra space.

## Extend the storage design

An index on `(channel_id, sent_at DESC, message_id DESC)` supports the channel and exclusive-key predicate. For transaction history, use the account as scope and the posted timestamp plus transaction ID as the key. If the channel spans time buckets, query the cursor's bucket up to the boundary, then continue in the preceding bucket. A single busy channel still concentrates reads on its current bucket.

For coalescing, share a single in-flight lookup for the same access scope, channel, cursor and limit. Give each caller its own cancellation boundary. Remove the shared future on completion or failure. For migration, capture a snapshot and its change-stream position together. Apply later changes idempotently before saving each checkpoint. If the worker crashes between those writes, replay the same change. Compare representative rows and counts and monitor replication lag before cutover.

## Reference

[Exercise brief](../java/exercises/m2-message-history.md) · [Reference implementation](../java/src/main/java/training/day08/solution/history/MessageHistory.java) · [Reference check](../java/src/test/java/training/day08/solution/history/MessageHistoryReferenceCheck.java) · [Standalone reference](../java/browser/solution/Solution.java)
