# B16 — Merge ranked search results from shards

## Keep one candidate from each shard

Validate each shard name and the entire sort order before returning any result. Unavailable shards contribute their names and no hits. Order hits by score descending and then ID ascending. Compare signed scores directly to avoid overflow from subtracting them.

Add the first hit of each available non-empty shard to a priority queue. Repeatedly remove the best head. Emit it only if its ID has not been emitted, and advance that shard even on a duplicate. Every remaining hit ranks at or below its shard's head. The first popped hit for an ID therefore carries its highest score. Stop after k unique hits or when all heads are exhausted.

## Work through duplicates and partial results

Shard A contains `[(z,20),(b,10),(x,4)]` and shard B contains `[(a,10),(b,8)]`. Pop z first, then a before b at score 10, then b. With `k=4`, the lower-scored copy of b is popped and skipped before x is emitted.

Add an unavailable shard C with zero hits. The result reports C and `complete=false` even if it contains k hits. Test an out-of-order pair after the requested page. It must still fail. Compare seeded valid inputs with a flatten-and-sort oracle in tests.

For n hits, s shards and p popped heads, validation scans O(n) hits and the reference's queue and ordered unavailable set use O((s + p) log(s + 1)) time. Auxiliary storage is O(s + k). Duplicate runs can make p much larger than k.

## Retrieve more hits when needed

A remote caller can request another page from a shard after consuming its current candidates. Duplicate IDs can exhaust a fixed initial page without producing enough unique results. Track per-shard continuation and distinguish an exhausted shard from an unavailable one. If shards use different score scales, require a common scoring contract or rerank a stated candidate set and explain its coverage.

## Reference

[Exercise brief](../java/exercises/b16-merge-ranked-search-results-from-shards.md) · [Reference implementation](../java/src/main/java/training/day08/solution/search/ShardedSearch.java) · [Reference check](../java/src/test/java/training/day08/solution/search/ShardedSearchReferenceCheck.java)
