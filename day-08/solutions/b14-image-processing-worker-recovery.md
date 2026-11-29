# B14 — Image-processing worker recovery

## Give each claim a distinct attempt number

Keep job state by ID. An identical submission returns the existing job, while a changed input key conflicts. A claim starts or replaces work only when the job is queued or its running lease has expired. Each successful claim increments the attempt number and sets a deadline. An expired job at its attempt limit becomes failed when a worker tries to claim it.

Require a running job, the current attempt and `now < leaseUntil` for new completion and failure. Failure requeues the job if another attempt is available. Completion saves the output and marks one pending notification in the same update. An exact retry of a successful completion returns the saved job before checking the lease. It preserves the current acknowledgement state.

## Trace a stale worker

Attempt 1 claims a job until `10:00:05Z`. A second claim before that time returns empty. At exactly `10:00:05Z` a worker can claim attempt 2 if the retry budget allows it. A late completion from attempt 1 throws `IllegalStateException`. Attempt 2 can complete before its own deadline. Acknowledge its notification, then repeat its exact completion and assert that the notification stays acknowledged.

Test the last allowed failure and, in a separate case, an expired final attempt. In the reference, job operations are expected O(1) and listing pending notifications scans all jobs.

## Recover object writes

A worker can write bytes and die before updating its job. Use predictable job, attempt and format identifiers for output keys so an attempt can safely repeat its writes and an old worker cannot overwrite another attempt's bytes. Publish a manifest only after the current attempt completes all required formats. Delete unreferenced objects after a safe retention interval. In a durable design, store job and notification state together, retain the failure reason when retries run out, and track oldest pending age and expired leases.

## Reference

[Exercise brief](../java/exercises/b14-image-processing-worker-recovery.md) · [Reference implementation](../java/src/main/java/training/day08/solution/images/ImageJobs.java) · [Reference check](../java/src/test/java/training/day08/solution/images/ImageJobsReferenceCheck.java)
