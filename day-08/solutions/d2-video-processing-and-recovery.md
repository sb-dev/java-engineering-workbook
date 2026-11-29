# D2 — Video processing and recovery

## Separate file storage from processing state

Give the editor an upload ID and an object destination. Keep file bytes in object storage and ownership and upload state in a database. Accept the upload for processing after verifying the expected object and its metadata. Support large files directly in object storage to keep them off the application server's data path. Persist a processing request and pending work in one transaction after acceptance.

| Operation | Result and owned record |
| --- | --- |
| Start upload | Allocates an upload ID and target object for the authorised editor. |
| Finalise upload | Confirms the object and creates a processing job for the requested version. |
| Get job status | Reads current state, attempt progress and any published manifest. |
| Cancel or request a new version | Changes the desired job state or version. |
| Download result | Reads object keys from the published manifest. |

Store the job ID, upload ID, desired version, attempt token, lease deadline and state. Use a conditional update to claim a job. Write preview and thumbnails under keys specific to the version and attempt. Publish one manifest under a conditional update that checks the current version, attempt, lease and cancellation state. Processing is complete when that update commits.

## Trace a worker crash and stale completion

Worker A claims version 1, attempt 1, writes output objects and stops before publishing. Polling still shows the job as running. After expiry, B claims version 1 with a new attempt token and writes to separate keys. A resumes, but publication requires the current attempt, so its write is rejected. The same check protects a newer requested version and a cancelled job. The first status read after B publishes can expose its preview. If version 2 was requested while B worked on version 1, only a valid attempt for version 2 can publish the new result.

Collect orphan objects after a safe age threshold by checking them against live attempts and retained manifests. A cleanup retry must keep any currently referenced objects. Preserve the source upload so a new attempt or version can process it.

## Justify and test the design

Begin with polling because editors can reopen the job and read the current state. A live channel can use sequence numbers and a snapshot fallback. Test an expired attempt, cancellation before publication, queue redelivery and a crash after object writes. Assert that exactly one valid manifest is visible for the requested version. Track oldest pending age and orphan bytes. With the supplied 10,000 uploads per day, files up to 2 GB and 500 concurrent jobs, measure compute saturation and storage bandwidth before choosing worker capacity. Consider separate preview and thumbnail jobs if they need distinct retry budgets or scale independently.

## Reference

[Exercise brief](../d1-d2-architecture-rehearsals.md#d2--non-financial-mock) · [Reference design](../java/src/main/java/training/day08/solution/DESIGN-REVIEW.md#d2-reference)
