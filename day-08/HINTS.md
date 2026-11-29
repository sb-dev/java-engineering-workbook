# Day 8 — Progressive hints

Open only the relevant exercise. Read one level at a time. Keep the solutions closed until review.

## M1 — Internal transfers

1. Store the original request and result together under its key. Decide whether it is a replay before inspecting current funds.
2. Calculate every new balance before changing the map. Append a debit and credit only for a posted transfer. Cache declines too.

## M2 — Message history

1. A timestamp alone does not define a total order. Treat `(sentAt,messageId)` as one key for sorting and filtering.
2. Validate the whole input first. Select the channel and keys below the cursor. Sort, take the limit, and test whether one more eligible row exists.

## B01 — Subscription updates

1. Event identity answers “have I seen this message?” Version answers “is its state newer?”
2. Keep a copy of the pre-existing subscriptions and a processed-event map. Record stale events too. Reject current-version conflicts before changing either map.

## B02 — Reservations

1. Decide from one clock sample while holding the local lock. Expiry uses a strict comparison.
2. Return an active same-owner hold unchanged. On confirmation, check an existing matching booking first, then validate owner, exact token and the active deadline.

## B03 — Partner uncertainty

1. Lack of a response is not evidence of failure.
2. Keep UNKNOWN until a definitive partner result arrives. Never move a terminal outcome backwards or silently replace it with its opposite.

## B04 — Reliable notifications

1. Track the business payload and event ID together. The delivery record and receiver processing record answer different questions.
2. Keep one map by event ID and one map for current business state. A ready-list query must not remove work. Protect the accept operation and its duplicate check together.

## B05 — Reconnect after missed updates

1. Compare the cursor with the oldest retained sequence. A partial list cannot tell a client what it missed.
2. Cursor `oldest - 1` is still safe. A smaller cursor needs a snapshot. Read the latest sequence and selected data together.

## B06 — Cash commitments

1. Calculate both customer-available money and bank-available cash. Use the smaller value.
2. Handle an existing payout ID before checking feed freshness. Keep released IDs so a retry cannot reallocate them.

## B07 — Reconciliation

1. Separate the input cursor from the set of bank IDs already applied. Exact repeated rows still occupy input positions.
2. Snapshot the input, cursor and effects together. Restore by rebuilding the processed prefix and checking that its effects agree with the snapshot.

## B08 — Unseen component

Open these hints only after attempting the [unseen component](java/exercises/b08-unseen-component.md).

1. A retry should not be a fresh capacity decision. Keep rejected and released request records too.
2. Check for a prior request before changing the counter. Allocation and release each need one atomic transition. An owner limit would require its counter in the same transition.

## B09 — Feed assembly

1. Separate the follow filter, chronological order and cursor rule. Do not let the ranking extension change the chronological contract.
2. Calculate all eligible scores before emitting a result. If any score fails, use the original chronological ordering for the entire page.

## B10 — Driver offers and assignment

1. A driver can become unavailable after an offer is created. Recheck time and availability when acceptance arrives.
2. Treat the open offer as a reservation. Check trip and driver ownership together. Retain pending notification work in the assignment operation.

## B11 — Appointment transfer

1. Treat a fixed clinician slot as the resource and the authenticated patient as the owner.
2. Use the existing reservation methods. Change the test data, not the state machine.

## B12 — Settlement shortfall

1. Resolve every line member before summing. Reject account and currency mismatches rather than hiding them in a total.
2. Keep expected, received, shortfall and surplus separate. Exact addition must fail on overflow.

## B13 — Fixed-window rate limit

1. Derive window boundaries from epoch time, not from a key's first request. Rejected calls must not increase usage.
2. Keep `(windowIndex, used)` for each key. Read, decide and increment under one lock. Test the same key from threads released by a latch.

## B14 — Image-processing worker recovery

1. A job ID identifies the upload. An attempt number identifies a worker's authority to complete it.
2. When a lease expires, allow a higher attempt number to claim the job. Reject completion from older attempts. Store success and the pending notification together.

## B15 — Integer membership

1. Divide a value by 64 to choose its word. Use the remainder to choose a bit.
2. Use `1L << bit`, not `1 << bit`. Check the previous bit before changing the count. Remove with a complemented mask.

## B16 — Sharded search

1. Each shard is already sorted. Keep only its current head in a priority queue.
2. Remove the best head, then add the next hit from that shard. Store only emitted IDs. The first occurrence of an ID has the highest score, so later occurrences can be skipped.

## Spring — Transfer HTTP mapping

1. The supplied service returns both the transfer and a replay flag. Map that flag to the response status.
2. Convert the validated request into a `TransferService.Command`. Pass the header unchanged. Return 201 for the first submission and 200 for a replay. The supplied advice maps conflicting keys to 409.
