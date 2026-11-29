# B03 — External transfer uncertainty

## Represent what the caller knows

Keep the original request key and one status. Validate the key at construction. Serialize transitions on the instance so the status check and update happen together.

| Current state | Operation | Result |
| --- | --- | --- |
| `CREATED` | `submit()` | `SENT` |
| `CREATED` | Valid observation or timeout | `IllegalStateException` |
| `SENT` | `timeout()` | `UNKNOWN` |
| `SENT` or `UNKNOWN` | `observe(PENDING)` | Current state |
| `SENT` or `UNKNOWN` | Final observation | Matching terminal state |
| Terminal | Same final result, pending, timeout or submit | Current state |
| Terminal | Opposite final result | `IllegalStateException` |

A repeated `submit()` after the initial send returns the current status. Compute the next action from status. It is `SEND_WITH_SAME_KEY` in `CREATED`, `QUERY_STATUS` in `SENT` and `UNKNOWN`, and `NONE` in either terminal state.

## Trace an accepted request with a lost response

Submit key `K`, time out, and observe `PENDING`. The state is still `UNKNOWN` and the next action is `QUERY_STATUS`. A later authoritative success moves it to `SUCCEEDED`. Test the same success twice, then send the opposite result and assert that the final state stays unchanged. State and action lookups take O(1) time and space per transfer.

## Extend to a real partner

Persist the stable key before sending. Query or reconcile under the same partner identity after a timeout. Retransmit only when the partner's idempotency contract supports it. At the investigation deadline, expose the unresolved state to an operator while retaining the same identity. If the seat hold has expired, check whether a new reservation is allowed. Otherwise compensate the confirmed payment under a separate, stable compensation identity. The original payment result stays in the audit trail.

## Reference

[Exercise brief](../java/exercises/b03-external-transfer-uncertainty.md) · [Reference implementation](../java/src/main/java/training/day08/solution/partner/PartnerTransfer.java) · [Reference check](../java/src/test/java/training/day08/solution/partner/PartnerTransferReferenceCheck.java)
