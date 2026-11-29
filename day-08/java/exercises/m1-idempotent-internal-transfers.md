# M1 — Idempotent internal transfers

Goal: implement a small transfer processor and explain what a retry can safely repeat.

Allow 60 minutes in your IDE. Start with [`TransferProcessor`](../src/main/java/training/day08/exercise/transfers/TransferProcessor.java). Write tests under `src/test/java/training/day08/exercise/transfers/`. Keep the reference package and hints closed.

## Task

Implement the constructor, `submit`, `balances` and `ledger`. First test a single posting, a declined transfer and an exact retry. Once they work, open the concurrency requirement and add competing requests. Write a short failure trace after the core tests pass.

## Problem

Two accounts use the same currency. A client can repeat a request after losing its response. Move the exact amount once. Return the original result when the client repeats the same key and parameters.

## API

The supplied records are nested in `TransferProcessor`.

```java
record TransferRequest(String idempotencyKey, String fromAccount,
                       String toAccount, long amountMinor) {}
enum Status { POSTED, DECLINED }
record TransferResult(String idempotencyKey, Status status,
                      long fromBalance, long toBalance) {}
record LedgerEntry(String idempotencyKey, String account, long deltaMinor) {}

TransferProcessor(Map<String, Long> initialBalances)
TransferResult submit(TransferRequest request)
Map<String, Long> balances()
List<LedgerEntry> ledger()
```

Amounts are integer minor units: `100` means £1.00 in a GBP instance. Do not use floating-point arithmetic. Each processor represents one currency. Currency conversion is outside scope.

## Required behaviour

- Copy the initial map. Account IDs must be non-blank. Initial balances must be non-null and non-negative. An empty initial map is valid.
- Reject a null request, blank IDs, unknown accounts, equal source and destination, or a non-positive amount with `IllegalArgumentException`. These errors do not consume the key.
- A new request with enough money returns `POSTED`. Decrease the source and increase the destination by the same amount. Append two ledger entries in debit-then-credit order. Their deltas sum to zero.
- A new request with insufficient money returns `DECLINED`. Keep balances and the ledger unchanged.
- Save both posted and declined outcomes. Return the original `TransferResult` for an exact replay. Its balances are the values at the first decision, not the current balances.
- Reject a previously used key with different account IDs or amount using `IllegalArgumentException`. Do not change state.
- Detect arithmetic overflow with `ArithmeticException`. Change no balance, ledger entry, or key record.
- Return independent, unmodifiable balance and ledger snapshots. Do not change caller inputs.

## Examples

Start with `A=100, B=0`.

| Request | Result | Balances after request | Ledger size |
| --- | --- | --- | ---: |
| `k1: A -> B, 60` | `POSTED, fromBalance=40, toBalance=60` | `A=40, B=60` | 2 |
| Exact replay of `k1` | Same original result | `A=40, B=60` | 2 |
| `k1: A -> B, 61` | `IllegalArgumentException` | Unchanged | 2 |
| `k2: A -> B, 50` | `DECLINED, 40, 60` | Unchanged | 2 |
| `k3: B -> A, 20` | `POSTED, 40, 60` | `A=60, B=40` | 4 |
| Replay `k2` | Original `DECLINED, 40, 60` | `A=60, B=40` | 4 |

## Tests to write

Cover a successful transfer, exact replay, conflicting key, insufficient funds, replay of a decline after funding, unknown account, zero/negative amount, source/destination equality, overflow, balanced entries and input/result isolation.

Explain the costs of a lookup, a submission and each snapshot. State which rule must always hold.

<details>
<summary>Changed requirement — open after the first working version</summary>

Two threads can spend from the same source at once. Starting with `A=100`, both try to transfer `80` under different keys. Exactly one must post. Also test simultaneous requests with the same key. Keep the balance update, ledger entries and saved result in one indivisible local operation.

</details>

<details>
<summary>Failure and design follow-up — open after the attempt</summary>

The transfer commits, but the HTTP response is lost. Explain the retry. Then stop the process and restart it. Which records must share a durable database transaction? Where would a unique constraint belong? Which metric would show unresolved requests?

This exercise uses process memory. A lock can prevent local races. It does not make state durable or coordinate multiple service instances.

</details>

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#m1--internal-transfers) · [Detailed solution](../../solutions/m1-idempotent-internal-transfers.md) · [Reference implementation](../src/main/java/training/day08/solution/transfers/TransferProcessor.java) · [Reference check](../src/test/java/training/day08/solution/transfers/TransferProcessorReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=TransferProcessorReferenceCheck test`.
