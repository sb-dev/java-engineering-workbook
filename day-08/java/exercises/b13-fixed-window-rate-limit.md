# B13 — Fixed-window rate limit

Start with [`FixedWindowRateLimiter`](../src/main/java/training/day08/exercise/ratelimit/FixedWindowRateLimiter.java). Write tests under `src/test/java/training/day08/exercise/ratelimit/`.

Goal: decide and consume a per-key request allowance atomically.

## Task

Implement the constructor and `allow` for one limiter instance. Use a controlled clock to run calls on both sides of a window boundary. Assert `allowed`, `remaining` and `resetsAt`. Discuss shared limits and burst control after the core passes.

## API

```java
FixedWindowRateLimiter(Clock clock, int limit, Duration window)
Decision allow(String key)
```

## Contract

Windows align to Unix epoch time. Use `floor(epochMillis / windowMillis)` as the window index. A key can make `limit` accepted calls per window. Rejected calls do not consume extra allowance. `Decision` contains `allowed`, remaining allowance after the call, and the exclusive window end `resetsAt`. At that end, start a new window. Keys are independent.

Require a positive limit and a positive whole-millisecond window. Invalid values or blank keys throw `IllegalArgumentException`; null arguments throw `NullPointerException`. If time moves backwards after an earlier call, throw `IllegalStateException` even when the key changes. Unrepresentable time arithmetic throws `ArithmeticException`. Do not change counters after rejected input.

## Example

Set the limit to `2` and the window to `10s`. The first two calls at `00:00:01` succeed and return `1` and `0` remaining. The third call is rejected with `0` remaining. At `00:00:10`, the next call succeeds with `1` remaining.

## Tests to write

Cover independent keys, exact reset time, rejected calls, backwards clock, and simultaneous callers sharing one allowance.

## Design follow-up

Failure trace: one application instance loses access to the shared limiter store. State whether it rejects requests or permits them and why. The supplied core has no shared store.

Changed requirement: smooth bursts across a boundary. Show how two accepted groups can cluster around a fixed-window edge. Design follow-up: compare a sliding window or token bucket; address uneven keys, expired-key cleanup, and atomic updates across replicas.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b13--fixed-window-rate-limit) · [Detailed solution](../../solutions/b13-fixed-window-rate-limit.md) · [Reference implementation](../src/main/java/training/day08/solution/ratelimit/FixedWindowRateLimiter.java) · [Reference check](../src/test/java/training/day08/solution/ratelimit/RateLimiterReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=RateLimiterReferenceCheck test`.
