# B01 — Subscription updates

## Separate ordering from identity

Keep one map for current subscription states and one map for events already seen. Copy the initial map. Validate the subscription ID, event ID, positive version and status before applying the event.

1. Look up the event ID. Return `DUPLICATE` for the same event and reject conflicting fields.
2. Find the existing subscription. A higher version replaces its state. A lower version or the same version with the same status leaves the state unchanged. Record both applied and stale events in the seen map.
3. Reject a different status at the current version before writing either map. This leaves both the subscription and the event ID available for a valid retry.

## Trace out-of-order delivery

| Event | Outcome | Stored state |
| --- | --- | --- |
| Start | — | `ACTIVE v40` |
| `E42: CANCELLED v42` | `APPLIED` | `CANCELLED v42` |
| `E41: ACTIVE v41` | `STALE` | `CANCELLED v42` |
| Exact replay of E41 | `DUPLICATE` | `CANCELLED v42` |
| New ID, `ACTIVE v42` | `IllegalArgumentException` | `CANCELLED v42` |

Test that a conflicting event ID leaves the state intact. Mutate the caller's initial map after construction and confirm it cannot add another subscription to the reducer. Expected lookup and apply time are O(1). The seen map grows with the number of applied and stale event IDs.

## Explain recovery

In a durable consumer, commit the processed event ID and any version update together. A crash before commit leaves the event available to apply on redelivery. A crash after commit and before acknowledgement makes redelivery a duplicate. For a complete audit trail, append the incoming version, status and outcome to a history record. Use the partner version to order updates. Arrival time can document when the consumer saw the event.

## Reference

[Exercise brief](../java/exercises/b01-subscription-updates.md) · [Reference implementation](../java/src/main/java/training/day08/solution/subscriptions/SubscriptionReducer.java) · [Reference check](../java/src/test/java/training/day08/solution/subscriptions/SubscriptionReducerReferenceCheck.java)
