# M2 — Message history

Page through channel history using an exclusive cursor. Implement one version for your attempt. Choose the browser editor or Maven below.

## Set up

For a browser editor, use the [standalone starter](../browser/Solution.java). It uses the Java 21 standard library. Keep the class name `Solution` if the editor requires it.

For Maven, start with [`MessageHistory`](../src/main/java/training/day08/exercise/history/MessageHistory.java). Write tests under `src/test/java/training/day08/exercise/history/`.

From `day-08/java/`, compile the starter before the 60-minute mock:

```sh
java browser/Solution.java
```

This command checks that the starter compiles. It does not check the unfinished method. After implementation, use `java browser/Solution.java --check` and add your own examples in `main`. The three supplied examples are not a complete test suite.

## Implement

```java
public static Page getPage(List<Message> messages, String channelId,
                           Cursor before, int limit)

record Message(String messageId, String channelId, Instant sentAt, String body)
record Cursor(Instant sentAt, String messageId)
record Page(List<Message> items, Cursor nextCursor)
```

Implement `getPage` using the supplied records. Start with the example below, then check all pages using each returned cursor. Record what changes between pages in the design follow-up.

## Contract

- Return only messages whose `channelId` equals the requested channel.
- Sort by `sentAt` descending. Break equal timestamps by `messageId` descending, using Java's case-sensitive string comparison.
- `before == null` means the first page. Otherwise return only keys strictly smaller than the full cursor key. The cursor does not need to name an existing message.
- Return at most `limit` items. Valid limits are 1–100.
- Return a cursor for the last returned item only when more eligible items remain. Empty and final pages have `nextCursor == null`.
- Every message ID must be unique across the whole input, including other channels. Reject repeated IDs, even identical records.
- Do not change the input list. Return immutable page items.
- Reject null lists, null elements, null required fields and null channel IDs with `NullPointerException`. Blank IDs/channels and invalid limits use `IllegalArgumentException`.
- Bodies can be empty. Time can be any `Instant`. Message IDs are opaque strings; do not parse them as numbers.

## Example

All rows except `x` belong to channel `news`.

| ID | Timestamp | Channel |
| --- | --- | --- |
| a | 10:00:00Z | news |
| b | 10:00:00Z | news |
| c | 10:00:01Z | news |
| x | 10:00:02Z | other |

With `limit = 2`, the first page is `[c, b]`. Its cursor is `(10:00:00Z, b)`. The second page is `[a]`, with no cursor.

Use complete ISO timestamps in tests, such as `2026-01-01T10:00:00Z`.

## Tests to write

Cover equal timestamps, channel filtering, an empty channel, a cursor outside the data, page boundaries, duplicate IDs, invalid inputs, and input preservation. Walk all pages and check that each expected ID appears once.

Explain the time and space cost of your implementation. Distinguish the list algorithm from a database query that uses an index.

<details>
<summary>Open after the first implementation: requirement change and failure</summary>

A new message arrives between page requests. It sorts before your cursor. Show why the next page does not repeat earlier items.

Now insert a late-arriving message that sorts after the cursor, or delete an unseen message. State what the client can observe. This cursor contract does not promise a fixed snapshot. Explain what a snapshot token or high-water mark would change.

The process stops after returning the first page. Show how the client can resume using only its cursor. Do not use a server-local offset as hidden state.

</details>

## Storage design follow-ups — after the mock

These are design traces, not claims about this in-memory implementation.

1. Start with an index on `(channel_id, sent_at DESC, message_id DESC)`. Describe the matching exclusive-cursor query. Map the same access pattern to `(account_id, posted_at, transaction_id)` for transaction history.
2. Split a large channel into time buckets. Trace a page that crosses a bucket boundary. Identify the extra information the cursor or query needs.
3. One channel dominates reads. Identify its routing key, the hot storage partition and the cache key. Explain why more unrelated partitions do not remove that bottleneck.
4. Ten identical reads arrive before the first completes. Sketch a map of query keys to in-flight futures. Include the access scope, channel, cursor and limit in each key, so callers with different permissions cannot share a result. Remove the entry on success or failure. Explain why this is request coalescing, not a permanent cache, and what prevents one caller's cancellation from cancelling everyone's work.
5. Migrate history while writes continue. Define a snapshot position, an ordered change stream and a durable checkpoint. Replay changes idempotently. Compare row counts and sampled content, track replication lag, and shadow-read before cutover. Trace a crash between destination write and checkpoint update. Keep the old store until rollback and consistency criteria are met.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

Open the [lesson](../../LESSON.md) and compare the [standalone reference](../browser/solution/Solution.java). From `day-08/java/`, run `java browser/solution/Solution.java --check`.

[Hints](../../HINTS.md#m2--message-history) · [Detailed solution](../../solutions/m2-message-history.md) · [Reference implementation](../src/main/java/training/day08/solution/history/MessageHistory.java) · [Reference check](../src/test/java/training/day08/solution/history/MessageHistoryReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=MessageHistoryReferenceCheck test`.
