# B09 — Feed assembly and ranking fallback

## Use one consistent order per response

Validate every input row and the follow set. Keep global post-ID uniqueness even for unfollowed authors. Chronological paging filters to followed authors, applies an exclusive `(createdAt, postId)` cursor and sorts descending on both fields. Use the last returned key only when more items remain.

For ranking, first prepare the chronological order. Evaluate the scorer once per eligible post and store finite scores separately. If all scores succeed, sort by score descending and use the chronological order for ties. The reference treats signed zero as the same numerical score. If a scorer throws a runtime exception or returns a non-finite score, abandon all scores and take the first chronological page. The ranked result carries a fallback flag and has no cursor.

## Trace fallback after partial scoring

Post 1 was created at 10:00 and post 2 at 10:01. The scorer gives post 1 a 9 and post 2 a 4. Successful ranking returns `[1,2]`. In a separate test, let the call for post 2 succeed and throw on the next call for post 1. The reference visits posts in chronological feed order, so fallback returns `[2,1]` with `usedFallback=true`. Check invocation counts and repeat with a non-finite score.

Use the same timestamp on two posts to test ID order. Insert a newer post after page one and resume with the original full key. Validation is O(n). Sorting and scoring the m eligible rows takes O(m log m) time plus scorer work. The reference keeps O(n) extra storage.

## Compare read and write paths

Write-time fan-out builds recipient timelines at publish time, which shortens reads but can make popular-author writes expensive. Read-time assembly queries followed authors when the recipient opens the feed. A mixed path can assemble popular authors on read and merge them with ordinary prebuilt timelines when measurements warrant it. Define how cached entries become stale and rebuild from source posts with stable IDs. Track publish-to-visible lag. For ranked pagination, use a stable ranking version or materialised result so score changes have an explicit boundary.

## Reference

[Exercise brief](../java/exercises/b09-chronological-feeds-and-a-ranking-fallback.md) · [Reference implementation](../java/src/main/java/training/day08/solution/feed/FeedAssembler.java) · [Reference check](../java/src/test/java/training/day08/solution/feed/FeedAssemblerReferenceCheck.java)
