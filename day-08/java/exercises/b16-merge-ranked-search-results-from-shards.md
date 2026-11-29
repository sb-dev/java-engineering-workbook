# B16 — Merge ranked search results from shards

Start with [`ShardedSearch`](../src/main/java/training/day08/exercise/search/ShardedSearch.java). Write tests under `src/test/java/training/day08/exercise/search/`.

Return the best unique hits without flattening every shard into another collection.

## Task

Implement `topK` over the supplied shard responses. Test ranking and completeness separately. Use an input with a duplicate near the top and an invalid sort later in a shard. Discuss fetching and normalising scores after the core passes.

## API

```java
public static Result topK(List<Shard> shards, int k)

record Hit(String id, long score)
record Shard(String shardId, List<Hit> hits, boolean available)
record Result(List<Hit> hits, boolean complete, Set<String> unavailableShardIds)
```

## Contract

- Each available shard provides hits sorted by score descending, then ID ascending. Validate the whole list, including rows after the requested page.
- Scores are signed `long` values. IDs and shard names are nonblank strings. Shard names are unique.
- A hit ID may repeat within or across shards. Keep its highest score. Equal-score duplicates collapse to one hit.
- Return at most `k` unique hits in the same score/ID order. Valid `k` is 1–100.
- An unavailable shard must have an empty hit list. Include its name in `unavailableShardIds`.
- `complete` is false if any shard is unavailable, even when the result contains `k` hits. An empty shard list returns an empty, complete result.
- Do not mutate inputs. Returned collections are immutable.
- Use at most O(number of shards + k) auxiliary storage, excluding the supplied lists and the result. Do not keep a second set of every input ID.
- Null collections, elements or required fields cause `NullPointerException`. Bad order, duplicate shard names, unavailable shards with hits, blank names or invalid `k` cause `IllegalArgumentException`.

## Example

Shard A has `[(z,20),(b,10),(x,4)]`. Shard B has `[(a,10),(b,8)]`. For `k=3`, return `[(z,20),(a,10),(b,10)]`.

## Tests to write

Cover score ties; duplicate runs; repeated IDs with different scores; empty shards; all shards unavailable; partial results; invalid sort order; immutable result. Compare seeded cases with a flatten-and-sort oracle in tests only.

## Design follow-up

The core consumes shard responses that have already been fetched. Cover network calls, retries and deadlines in the retrieval design.

Failure trace: one shard times out while others complete. Return explicit partial status. Do not present the available subset as a globally complete ranking.

Changed requirement: each shard uses its own score scale. Explain why merging raw scores becomes invalid. Define a common scoring contract or a separate re-ranking stage. Also compare bounded per-shard pages with streaming retrieval when duplicates consume the first page.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b16--sharded-search) · [Detailed solution](../../solutions/b16-merge-ranked-search-results-from-shards.md) · [Reference implementation](../src/main/java/training/day08/solution/search/ShardedSearch.java) · [Reference check](../src/test/java/training/day08/solution/search/ShardedSearchReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=ShardedSearchReferenceCheck test`.
