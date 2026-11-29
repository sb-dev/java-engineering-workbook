# B10 — Driver offers and assignment

Start with [`DriverMatcher`](../src/main/java/training/day08/exercise/matching/DriverMatcher.java). Write tests under `src/test/java/training/day08/exercise/matching/`.

Goal: assign a driver to at most one trip and retain its pending notification.

Coordinates are integer grid units. Use Manhattan distance: `abs(dx) + abs(dy)`, computed without integer overflow. This is a small nearby-search model, not a geographic index.

## Task

Implement location updates and nearby search first. Then add offers, assignments and notifications. Test the pending list before and after acknowledgement. Use a controlled clock to test location freshness separately from offer expiry. Discuss multiple offers per trip after the core passes.

## API

```java
DriverMatcher(Clock clock, Duration locationMaxAge)
Driver updateDriver(String id, int x, int y, Instant observedAt, boolean online)
List<Driver> nearby(int x, int y, int maxDistance)
Offer offer(String id, String tripId, String driverId, Duration ttl)
Offer accept(String id)
Map<String, String> assignments()
List<Offer> pendingNotifications()
void acknowledgeNotification(String id)
```

## Contract

Ignore older location observations. Reject future observations or different data at the same timestamp. A location is fresh only while `now - observedAt < locationMaxAge`. `nearby` returns online, fresh drivers with no assignment or open offer. Include distance equality. Sort by distance, then driver ID.

Allow at most one open offer per trip and per driver. Store unavailable offers as `REJECTED`. Unknown drivers throw `IllegalArgumentException`. Reusing an offer ID with identical trip, driver and TTL returns its current state. Changed parameters throw `IllegalArgumentException`.

An open offer expires when `now >= expiresAt`. On acceptance, recheck the driver's online state and location freshness. Assign the trip, assign the driver, and retain one pending notification atomically. Accepting the same assigned offer again returns it without another notification. An expired or rejected offer stays terminal. This core has no trip-completion operation.

All returned collections are immutable snapshots. Positive durations are required. Negative distances, blank strings, conflicting observations and unknown IDs throw `IllegalArgumentException`. Nulls throw `NullPointerException`. A notification can be acknowledged only for an assigned offer; otherwise throw `IllegalStateException`. Repeated acknowledgement is harmless.

## Example

Offer `o1` expires at `10:00:05`. Acceptance at `10:00:05` returns `EXPIRED`. A new offer may then reserve the driver.

## Tests to write

Cover same-distance ordering, stale boundary, offline-before-accept, duplicate acceptance, simultaneous offers, notification after assignment. Advance an injected clock; do not sleep.

## Design follow-up

Failure trace: assignment succeeds but the worker stops before notification. Restart that worker against the same object and inspect pending work. Changed requirement: a trip can offer to several drivers. Specify how exactly one acceptance wins. Design follow-up: compare a scan with a spatial index and explain the durable transaction needed for assignment plus notification.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b10--driver-offers-and-assignment) · [Detailed solution](../../solutions/b10-driver-offers-and-assignment.md) · [Reference implementation](../src/main/java/training/day08/solution/matching/DriverMatcher.java) · [Reference check](../src/test/java/training/day08/solution/matching/DriverMatcherReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=DriverMatcherReferenceCheck test`.
