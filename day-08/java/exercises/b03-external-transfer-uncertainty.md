# B03 — External transfer uncertainty

Start with [`PartnerTransfer`](../src/main/java/training/day08/exercise/partner/PartnerTransfer.java). Write tests under `src/test/java/training/day08/exercise/partner/`.

Goal: retain an unknown outcome until authoritative evidence resolves it.

Core: 20–30 minutes.

## Task

Implement the API for one transfer, including its key and status accessors. Drive it through `submit`, `timeout` and `observe`, and test the next action for each state. Describe the network recovery and reservation policy after the tests pass.

## API

```java
PartnerTransfer(String requestKey)
String requestKey()
Status status()
Status submit()
Status timeout()
Status observe(PartnerResult result)
NextAction nextAction()

enum Status { CREATED, SENT, UNKNOWN, SUCCEEDED, FAILED }
enum PartnerResult { PENDING, SUCCEEDED, FAILED }
enum NextAction { SEND_WITH_SAME_KEY, QUERY_STATUS, NONE }
```

## Contract

A non-blank stable key is required. The initial status is `CREATED`. `submit()` changes only `CREATED` to `SENT`; later calls return the existing status. It models a state decision, not a network request.

A timeout changes `SENT` to `UNKNOWN`. Further timeouts do not change the outcome. Observed `PENDING` preserves the current status. An authoritative success or failure makes the status terminal. Repeating that terminal result is safe. A contradictory terminal result throws `IllegalStateException`. Timeout or observation before submission also throws `IllegalStateException`. A null observation or invalid key causes `IllegalArgumentException`.

The next action is `SEND_WITH_SAME_KEY` in `CREATED`, `QUERY_STATUS` in `SENT/UNKNOWN`, and `NONE` after a terminal result.

## Example

`submit -> SENT; timeout -> UNKNOWN; observe(PENDING) -> UNKNOWN; observe(SUCCEEDED) -> SUCCEEDED`. Never turn a timeout into a confirmed failure.

## Tests to write

Cover every transition, repeated observations, missing callback, contradictory terminal result and invalid inputs.

## Design follow-up

Failure trace: the partner accepts the request but its callback never arrives. Design question: what query, retry contract and investigation deadline resolve uncertainty without paying twice? Change: the seat hold expires during payment. Explain whether to complete the reservation or compensate the payment. Do not silently restore an expired hold.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b03--partner-uncertainty) · [Detailed solution](../../solutions/b03-external-transfer-uncertainty.md) · [Reference implementation](../src/main/java/training/day08/solution/partner/PartnerTransfer.java) · [Reference check](../src/test/java/training/day08/solution/partner/PartnerTransferReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=PartnerTransferReferenceCheck test`.
