# B08 — Unseen component

Open this prompt when your attempt begins. Do not read the reference package or hints first.

## Product problem

A museum lends audio guides to visitors. One group can request several guides. Two staff terminals can submit requests at the same time. Keep an exact count of guides still available.

Implement [`CapacityPool`](../src/main/java/training/day08/exercise/unseen/CapacityPool.java). Write tests under `src/test/java/training/day08/exercise/unseen/`.

```java
CapacityPool(int capacity)
Allocation acquire(String requestId, String owner, int units)
Allocation release(String requestId)
int available()
```

`Allocation` contains `requestId`, `owner`, `units`, and `state`. Its states are `ACCEPTED`, `REJECTED`, and `RELEASED`.

## Contract

- Require positive capacity and units. Reject zero or negative values with `IllegalArgumentException`.
- Accept the complete requested quantity only when enough guides remain. Otherwise store a `REJECTED` result. Do not allocate a partial quantity.
- Use the request ID to identify one logical request. Its owner and quantity cannot change. Conflicting reuse throws `IllegalArgumentException`.
- An identical retry returns the current result, without another allocation. A rejected request stays rejected even if guides later become available. A released request stays released.
- Release an accepted request once. Add its guides back to the available count. Repeating a release is harmless. Releasing a rejected request returns its rejected result.
- Blank strings and unknown release IDs throw `IllegalArgumentException`. Null strings throw `NullPointerException`.
- Concurrent calls must never allocate more than the initial capacity.

Example: capacity `3`; request `A` asks for `2` and succeeds; request `B` asks for `2` and is rejected. Release `A`. Retry `B` and return the same rejection. A new request `C` may now ask for `2`.

## Task

State the rule that must always hold. Implement the constructor, `acquire`, `release` and `available` for the baseline contract. Test two terminals competing for the last guide. Record your baseline result before opening the changed requirement.

## Tests to write

Check exact capacity, an oversized request, identical and conflicting retries, repeated release, invalid input, and simultaneous requests. Keep the reference closed.

<details>
<summary>Reveal the changed requirement after your first implementation</summary>

Each owner can hold at most two guides at a time across all accepted requests. Extend your baseline implementation. Test two different request IDs for the same owner, then release one and attempt a new request. Preserve existing idempotency and release behaviour. Decide whether the owner limit and total-capacity limit must be checked in one atomic operation. This extension is not implemented in the baseline reference.

</details>

<details>
<summary>Reveal the failure scenario after tracing the change</summary>

A request is accepted, but the terminal receives no response. It retries. Then the server process restarts. Explain what the in-memory implementation guarantees before restart and which stored records a durable implementation must preserve.

</details>

## Review

Record one correctness test, one operational metric, and one scaling limit. Compare one database transaction with a separate cache counter. Score scope, data model, concurrency and recovery from `0` to `2`. Write one correction before opening the reference.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b08--unseen-component) · [Detailed solution](../../solutions/b08-unseen-component.md) · [Reference implementation](../src/main/java/training/day08/solution/unseen/CapacityPool.java) · [Reference check](../src/test/java/training/day08/solution/unseen/UnseenReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=UnseenReferenceCheck test`.
