# Unseen architecture mocks

Do one mock per session. Allow 60 minutes for the attempt. Review is additional time.

These are original practice prompts. They are not reported interview questions. Keep the requirement-change and failure sections closed until your first design is coherent. You need a design, not code.

## What to present

1. State the scope, exclusions and supplied load assumptions. List the API operations and the records each one reads or writes.
2. Trace one request from entry to a user-visible result. Mark which operation must happen atomically and who owns the result.
3. Open the changed requirement and revise the affected path. Then open the failure case and trace the retry or recovery.
4. Give one design alternative, one test with an expected result, one metric and one scaling limit.

## D1 — Financial mock

<details>
<summary>Open when starting D1</summary>

A company reimburses employee expenses. An approved expense can be included in one payout. A payout uses a single company bank account and one currency. Several administrators can submit payout batches at the same time. Employees need an accurate status, including when a bank outcome is not yet known.

Design approval-to-payout processing and bank-result reconciliation. Approval policy and receipt recognition are outside scope. Start with 50,000 expenses per day and a peak of 200 submissions per second. Treat these as supplied practice assumptions, not measured demand.

Trace one approved expense from batch submission through the employee status read. Label which records own approval, payout commitment and bank outcome. Explain how a batch avoids paying the same expense twice. Show how an employee can inspect the current state after a lost response.

<details>
<summary>Reveal after the initial design: changed requirement</summary>

A bank limit requires one approved batch to be split into several payouts. The user still needs one batch summary. Some payouts can complete while others remain unresolved. Adapt the model without treating the batch as one all-or-nothing external transaction.

</details>

<details>
<summary>Reveal next: failure</summary>

The bank accepted a payout. The client timed out. The callback is missing. A restarted reconciliation worker sees the corresponding bank statement line twice. Trace the payout, cash commitment and employee-visible state.

</details>

</details>

## D2 — Non-financial mock

<details>
<summary>Open when starting D2</summary>

A media team uploads large video files. Editors request a preview and a set of thumbnail images. The work can take several minutes. Users can close the page and later inspect progress or download results. Failed work must be recoverable without losing the original upload.

Design upload acceptance, job execution, status updates and result retrieval. Video editing, content recommendations and global low-latency streaming are outside scope. Start with 10,000 uploads per day, files up to 2 GB, and 500 concurrent jobs. These are supplied practice assumptions.

Trace one file from upload through the first status read that exposes a preview. Mark when the upload is accepted and when processing is complete. Show records, object references and the rule for publishing one current result version. Choose polling or a live status channel and explain the choice.

<details>
<summary>Reveal after the initial design: changed requirement</summary>

Editors can cancel a request or request a new preview version while the old worker is still running. Old workers must not replace the result of the new request.

</details>

<details>
<summary>Reveal next: failure</summary>

A worker wrote its result objects, then stopped before it recorded completion. A replacement worker starts. The first worker later resumes. Trace how the system prevents stale publication and how unused objects are recovered.

</details>

</details>

## After your attempt

Record your result in the [design review rubric](REVIEW.md#design-review). Then open the detailed solution for your mock.

- [D1 — Expense payouts and reconciliation](solutions/d1-expense-payouts-and-reconciliation.md)
- [D2 — Video processing and recovery](solutions/d2-video-processing-and-recovery.md)

The [reference designs](java/src/main/java/training/day08/solution/DESIGN-REVIEW.md) give a shorter comparison.
