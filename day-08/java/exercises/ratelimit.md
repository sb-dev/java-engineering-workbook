# B13 — Fixed-window rate limit

Start with [`FixedWindowRateLimiter`](../src/main/java/training/day08/exercise/ratelimit/FixedWindowRateLimiter.java). Write tests under `src/test/java/training/day08/exercise/ratelimit/`.

Goal: decide and consume a per-key request allowance atomically.



```java
FixedWindowRateLimiter(Clock clock, int limit, Duration window)
Decision allow(String key)
```

Windows align to Unix epoch time. Use `floor(epochMillis / windowMillis)` as the window index. A key can make `limit` accepted calls per window. Rejected calls do not consume extra allowance. `Decision` contains `allowed`, remaining allowance after the call, and the exclusive window end `resetsAt`. At that end, start a new window. Keys are independent.

Require a positive limit and a positive whole-millisecond window. Invalid values or blank keys throw `IllegalArgumentException`; null arguments throw `NullPointerException`. If time moves backwards after an earlier call, throw `IllegalStateException`. Unrepresentable time arithmetic throws `ArithmeticException`. Do not change counters after rejected input.

Example: limit `2`, window `10s`, calls at `00:00:01` return remaining `1`, then `0`, then rejected with `0`. At `00:00:10`, the next call succeeds with `1` remaining.

Tests to write: independent keys, exact reset time, rejected calls, backwards clock, and simultaneous callers sharing one allowance.

Failure trace: one application instance loses access to the shared limiter store. State whether it rejects requests or permits them and why. The supplied core has no shared store.

Changed requirement: smooth bursts across a boundary. Show how two accepted groups can cluster around a fixed-window edge. Design follow-up: compare a sliding window or token bucket; address uneven keys, expired-key cleanup, and atomic updates across replicas.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b13--fixed-window-rate-limit) · [Solution notes](../../SOLUTIONS.md#b13--fixed-window-rate-limit) · [Reference implementation](../src/main/java/training/day08/solution/ratelimit/FixedWindowRateLimiter.java) · [Reference check](../src/test/java/training/day08/solution/ratelimit/RateLimiterReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=RateLimiterReferenceCheck test`.
