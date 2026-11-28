# Architecture mock review — open after attempting

These are reference designs, not executable systems. Other designs are valid if they enforce the same rules and explain recovery.

## D1 reference

Start with one relational database, an API, a payout worker and a reconciliation worker. Keep the bank adapter behind an interface. The bank owns the external execution result. The database owns approvals, payout membership, local commitments and the audit trail.

In one database transaction, verify approval, claim each unpaid expense, reserve usable funds, create the payout and record pending submission. Enforce a unique relationship between an expense and its payout allocation. Lock or conditionally update the shared cash row so concurrent batches cannot reserve the same money.

Store the submission's stable reference before calling the bank. Keep the commitment while the result is unknown. Query by that reference where the bank supports it. Retry with the same partner idempotency key only under the bank's documented rules. Do not turn a timeout into a new independent payment.

For split payouts, store batch, payout and expense-allocation records separately. Derive the batch summary from its children. A partial or unresolved batch is a valid state. If an expense itself can be split, constrain the sum of its allocations and track that extra rule explicitly.

Reconciliation records each source line by a stable bank identifier and content fingerprint. In one transaction, append the matching result or correction and mark the line processed. An identical line is a replay. A conflicting line is an investigation item. Resume from a stored checkpoint, but keep deduplication independent of the checkpoint.

Accepted bank execution means the expense must not be offered for a new payout. A missing callback does not release funds. Matching evidence can resolve the unknown status. Keep the original request and earlier states in an append-only audit trail.

Alternative: a single scheduled batch process can be enough at low volume. Separate workers become useful when retries and external latency make request handling too slow. Do not add a separate distributed transaction coordinator merely to join bank work to a local transaction.

Validation: race two batches for one expense and for scarce cash. Replay one statement line after a checkpoint failure. Measure the age of unresolved payouts, not only worker throughput. Releasing a cash commitment must coincide with the model's confirmed debit or explicit failure; avoid counting the debit twice when a newer bank balance arrives.

## D2 reference

Use object storage for file bytes and a database for upload and job metadata. A completed, validated upload creates a versioned processing request and an outbox event in one transaction. The worker claims a lease: a time-limited right to process that job version.

Store the job ID, requested version, status, attempt token, lease deadline and result manifest. A completion update must match both the current version and attempt token. It must also obey the chosen lease rule. This is a fencing check: an old worker cannot publish after ownership has changed.

Write output objects under version- and attempt-specific keys. Publish their manifest only through the conditional completion update. A crash before publication can leave orphan objects. A cleanup process removes only objects that no live or retained manifest references, after a safe age threshold.

Cancellation changes the desired state. A worker may still finish its CPU work, but its publication check must fail. A new request gets a new version. Do not overwrite one shared output key before validating ownership.

Polling is a simple starting point because the user needs current status, not every progress tick. For a live channel, preserve sequence numbers and a snapshot fallback after retention gaps. A pushed message is not the authoritative job state.

Alternative: publish each stage as a separate job when preview and thumbnails have different retry or scaling needs. Keep one job with a result manifest when that separation adds no product value.

Validation: complete an expired attempt after a replacement claim; cancel while processing; crash after object writes; replay the queue message. Measure oldest pending job age, lease expirations, failed publication attempts and orphan bytes. Test worker restart and a versioned rollout before claiming recovery works.

## Score and correction

Return to the root `REVIEW.md`.

For scope, data model, concurrency and recovery: 0 = missing or unsafe; 1 = incomplete; 2 = mechanism explained and traced. Keep the original attempt. Record one failed trace and one concrete correction. A diagram or paper trace is not evidence that a service or performance target was tested.
