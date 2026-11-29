# B13 — Fixed-window rate limit

## Count each key inside an epoch-aligned window

Store the window index and used count for each key. On a call, read the clock once and check that it has not moved backwards since the previous valid decision. This clock check is shared across keys. Compute the window index with `Math.floorDiv(epochMillis, windowMillis)`. At one millisecond before the epoch, the index for a ten-second window is -1.

Compute the exclusive end as `(index + 1) * windowMillis` with exact arithmetic before changing the map. Reuse the used count only if the stored index matches. Admit a request when used is below the limit, then increment it. A rejected request leaves the quota used unchanged. Return the new remaining allowance and the exclusive end. Hold the same lock for the read, decision and update.

## Trace a boundary

With a limit of 2 per ten seconds, calls for key A at `00:00:01Z` return `(true, 1)`, `(true, 0)`, then `(false, 0)`. All three reset at `00:00:10Z`. A call for key B has its own allowance. At `00:00:10Z`, the next A call is admitted and resets at `00:00:20Z`.

Test concurrent calls against one remaining permit and assert one admission. Move the clock backwards and assert failure. Expected time per decision is O(1). Retained keys use O(k) space for k keys.

## Discuss bursts and shared state

Two calls just before a boundary and two just after it can all pass. A sliding window limits calls over the previous interval. A token bucket refills gradually and allows an explicit burst capacity. For replicas, make admission atomic in shared state using a consistent time source. Expire old keys and watch for hot keys that contend on one counter. If the shared store fails, select and explain a behaviour for the operation being protected. A low-risk read might use a local limit temporarily, while a stricter quota might reject requests until shared state recovers.

## Reference

[Exercise brief](../java/exercises/b13-fixed-window-rate-limit.md) · [Reference implementation](../java/src/main/java/training/day08/solution/ratelimit/FixedWindowRateLimiter.java) · [Reference check](../java/src/test/java/training/day08/solution/ratelimit/RateLimiterReferenceCheck.java)
