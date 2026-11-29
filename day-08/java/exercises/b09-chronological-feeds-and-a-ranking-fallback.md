# B09 — Chronological feeds and a ranking fallback

Start with [`FeedAssembler`](../src/main/java/training/day08/exercise/feed/FeedAssembler.java). Write tests under `src/test/java/training/day08/exercise/feed/`.

Build a feed for the authors a user follows.

## Task

Implement chronological paging first. Then add first-page ranking and its chronological fallback. Test that a scorer failure after one successful score gives the same order as the normal first page. Discuss distributed feed assembly after the core passes.

## API

```java
public static Page getPage(List<Post> posts, Set<String> followedAuthors,
                           Cursor before, int limit)
public static RankedPage rankFirstPage(List<Post> posts, Set<String> followedAuthors,
                                      int limit, ToDoubleFunction<Post> scorer)

record Post(long postId, String authorId, Instant createdAt, String text)
record Cursor(Instant createdAt, long postId)
record Page(List<Post> items, Cursor nextCursor)
record RankedPage(List<Post> items, boolean usedFallback)
```

## Contract

- Include only followed authors. An empty follow set returns an empty feed.
- Chronological pages sort by `createdAt` descending, then `postId` descending. IDs are positive and globally unique in the input.
- Use an exclusive full-key cursor. Return the last item's cursor only if another eligible item exists.
- Limits are 1–100. Lists and returned values must not share mutable state.
- `rankFirstPage` evaluates each eligible post at most once. On success, it scores every eligible post. After a failure, no further scoring is required. Higher finite scores sort first. Equal scores use chronological order.
- If the scorer throws a `RuntimeException` or returns NaN/infinity, discard all partial scores. Return the first chronological page with `usedFallback == true`.
- A successful ranking returns `usedFallback == false`. Do not combine ranked results with chronological cursors. This method returns only a first page.
- Null input collections, required fields, scorer or elements cause `NullPointerException`. Blank author names, nonpositive IDs, duplicate post IDs or invalid limits cause `IllegalArgumentException`.

## Example

Two followed posts have keys `(id=1,time=10:00)` and `(id=2,time=10:01)`. Chronological order is `[2,1]`. With scores `{1:9,2:4}`, ranking returns `[1,2]`. A scorer failure returns `[2,1]` and marks the fallback.

## Tests to write

Cover follow filtering; same-time ordering; full pagination; a new post between pages; scorer tie/error/non-finite value; duplicate IDs; unchanged input; immutable output.

## Design follow-up

The core works on an in-memory post list and a supplied scorer. Cover distributed feed storage and production ranking in the design discussion.

Failure trace: ranking succeeds for one post and fails for the next. The response must use one consistent ordering, not a mixture.

Changed requirement: one author gains millions of followers. Compare building recipient feeds during writes with assembling them on reads. Choose a mixed policy only if measured cost requires it. State cache freshness, rebuild rules and an observable lag metric.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b09--feed-assembly) · [Detailed solution](../../solutions/b09-chronological-feeds-and-a-ranking-fallback.md) · [Reference implementation](../src/main/java/training/day08/solution/feed/FeedAssembler.java) · [Reference check](../src/test/java/training/day08/solution/feed/FeedAssemblerReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=FeedAssemblerReferenceCheck test`.
