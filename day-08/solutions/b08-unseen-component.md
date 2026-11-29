# B08 — Capacity allocation

## Preserve the capacity invariant

The available count plus the units held by accepted requests must equal initial capacity. Keep a map of request IDs to their original owner, units and current outcome. Protect the map and count with one lock.

1. Validate the owner, request ID and amount. Return the existing outcome for an exact retry. Reject a different owner or amount under that ID.
2. For a new request, compare its units with the available count. Subtract the full amount on acceptance and record the decision. Record rejection too, so the same request cannot become an acceptance on replay.
3. For release, add units back only on `ACCEPTED → RELEASED`. An already released or rejected request returns its existing outcome.

At capacity three, acquire two under A. B also asks for two and is rejected. Release A and replay B. B remains rejected and all three units stay available. Acquire two under C and test that the available count becomes one. Race two requests for the last unit with a latch or barrier and assert one acceptance.

## Add the per-owner limit

Track accepted units by owner. For a new ID, require enough global capacity and an owner total of at most two after the request. Check both and update both counters in the same operation. Release subtracts from the owner total and restores global capacity in that operation. Keep existing ID results, including rejections. Test two distinct IDs for one owner whose total exceeds two, then release the accepted request and try a new ID. The baseline reference covers global capacity. Apply this extension to your own attempt.

## Recover after restart

Expected lookup time is O(1). The request registry grows with retained IDs. If the response is lost before restart, the in-memory map can replay the accepted request. Across restart, a durable transaction needs the request identity and outcome plus the capacity and owner changes. A separate cache counter can lose alignment with the request record. Track refusal counts by reason and measure contention on a popular pool before deciding how to partition capacity.

## Reference

[Exercise brief](../java/exercises/b08-unseen-component.md) · [Reference implementation](../java/src/main/java/training/day08/solution/unseen/CapacityPool.java) · [Reference check](../java/src/test/java/training/day08/solution/unseen/UnseenReferenceCheck.java)
