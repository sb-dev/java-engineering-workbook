# B10 — Driver offers and assignment

## Separate location, offer and assignment

Keep the latest driver observation, an offer map, assignment maps in both directions, and pending notification IDs. Check location freshness using `age < locationMaxAge` and require the driver to be online. For nearby search, mark expired offers, then filter by availability and Manhattan distance. Promote coordinate differences to `long` before subtraction. Break distance ties by driver ID.

For a new offer, expire old open offers and enforce at most one open offer per trip and driver. Record rejections for known drivers. For an exact ID replay, return the current offer state. When accepting an open offer, expire it first if necessary. Recheck freshness and online status. Commit the assigned offer, both assignment indexes and the notification under the same lock.

## Trace expiry and replay

Create an offer expiring at `10:00:05Z` for an online, fresh driver. Accept at exactly that time and expect `EXPIRED`, no assignment and no notification. In another run, accept before expiry and inspect both the trip assignment and one pending notification. Simulate a worker stopping before delivery by leaving that item pending. Acknowledge it and replay acceptance. The original assignment remains and the notification stays acknowledged.

Test equal distances, stale location equality, an offline observation before acceptance, and two racing offers for the same driver. The current nearby search checks each driver's open offers and then sorts, with worst-case time O(d×o + d log d) for d drivers and o offers.

## Allow competing offers

If a trip may offer to several drivers, make acceptance claim both the trip and the driver atomically. In a database, use uniqueness on each assignment identity and include the pending notification in the same transaction. Losing offers transition to an explicit terminal state. For geographic proximity, use an indexed candidate lookup and recheck freshness and availability at assignment. Measure offer-to-assignment latency and stale-location rejects.

## Reference

[Exercise brief](../java/exercises/b10-driver-offers-and-assignment.md) · [Reference implementation](../java/src/main/java/training/day08/solution/matching/DriverMatcher.java) · [Reference check](../java/src/test/java/training/day08/solution/matching/DriverMatcherReferenceCheck.java)
