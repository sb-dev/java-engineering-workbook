# B14 — Image-processing worker recovery

Start with [`ImageJobs`](../src/main/java/training/day08/exercise/images/ImageJobs.java). Write tests under `src/test/java/training/day08/exercise/images/`.

Goal: permit retry after a worker stops without allowing an old worker to finish a newer attempt.

`inputKey` and `outputKey` identify stored objects. Do not process image bytes.

## Task

Implement the job lifecycle and notification methods using object keys. Test two workers by claiming the same job before and after the lease deadline and passing each attempt number to `complete`. Discuss object writes and multiple outputs after the tests pass.

## API

```java
ImageJobs(Clock clock, Duration lease, int maxAttempts)
Job submit(String id, String inputKey)
Optional<Job> claim(String id)
Job complete(String id, int attempt, String outputKey)
Job fail(String id, int attempt)
List<Job> pendingNotifications()
Job acknowledgeNotification(String id)
```

## Contract

A lease gives a worker time-limited authority to finish. New jobs are `QUEUED`. Repeated submission with the same ID and input returns the current job. A different input for the ID throws `IllegalArgumentException`.

`claim` returns a `RUNNING` job and increments its attempt number. An unexpired claim blocks another claim. At lease equality, a new claim may replace it. Each replacement consumes an attempt. Once attempts are exhausted, an expired claim becomes `FAILED` when `claim` is called. Terminal jobs cannot be claimed.

`complete` and `fail` require the current attempt and `now < leaseUntil`. Reject a stale, expired or non-running claim with `IllegalStateException`. `fail` returns the job to `QUEUED`, or marks it `FAILED` after its final attempt. Completion stores `SUCCEEDED`, its output key, and one pending notification atomically. Repeating a successful completion with the same attempt and output is harmless, even after notification acknowledgement. Different output is rejected.

Notification acknowledgement requires success and is repeatable. Returned lists are immutable snapshots. Require positive lease and attempt limits. Null arguments throw `NullPointerException`. Blank strings, unknown IDs, and non-positive attempt numbers throw `IllegalArgumentException`.

## Example

Attempt `1` expires. A worker claims the job again and starts attempt `2`. A late completion from attempt `1` must fail. Attempt `2` may complete.

## Tests to write

Cover duplicate upload, one winner under concurrent claims, exact lease expiry, old-worker rejection, retry exhaustion, and lost completion response.

## Design follow-up

Failure trace: stop a worker after producing an output but before recording completion. Explain how deterministic output keys can limit duplicate objects. Changed requirement: process several output formats. Design follow-up: define durable job storage, object cleanup, notification acknowledgement, and a retry/dead-letter policy. This exercise models worker recovery only while this Java object remains alive.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b14--image-processing-worker-recovery) · [Detailed solution](../../solutions/b14-image-processing-worker-recovery.md) · [Reference implementation](../src/main/java/training/day08/solution/images/ImageJobs.java) · [Reference check](../src/test/java/training/day08/solution/images/ImageJobsReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=ImageJobsReferenceCheck test`.
