# Day 3 solutions

**Java**  
[DistinctValues](java/src/main/java/training/day03/solution/DistinctValues.java) · [FrequencyCounter](java/src/main/java/training/day03/solution/FrequencyCounter.java) · [TransactionGrouper](java/src/main/java/training/day03/solution/TransactionGrouper.java)

**Spring**  
[AccountController](spring/src/main/java/training/day03/spring/solution/AccountController.java)

## Count words and preserve first-seen order

`FrequencyCounter.count` reads the old count with `getOrDefault(word, 0)` and writes back one more. For `["A", "B", "A"]`, the second A changes its count from 1 to 2. Empty and blank strings are valid keys. Null elements fail validation.

`DistinctValues.uniqueInFirstSeenOrder` uses the boolean result of `seen.add(value)`. Append to the result list only when the call succeeds. The same input produces `["A", "B"]`. The list records encounter order, which a hash set does not guarantee. Both methods take expected O(n) time and use O(u) storage for u distinct values.

## Accept each transaction once

`TransactionGrouper` keeps two maps. The first records the full transaction for each ID. The second collects accepted transactions by account. Validate the transaction and its IDs before updating either map.

| Next transaction (ID / account / pence) | Decision |
| --- | --- |
| t1 / A / 500 | Store t1 and append it to A’s list. |
| t2 / A / −100 | Store t2 and append it after t1. |
| t1 / A / 500 | The stored record equals this one. Skip the replay. |
| t1 / B / 500 | The ID matches but the account differs. Throw `IllegalArgumentException`. |

`putIfAbsent` returns the first record for an existing ID. Record equality checks all fields, so a changed amount also counts as a conflict. Each account’s list retains the order of its accepted events. The outer map has no required order. With expected constant-time hash operations, grouping n inputs takes expected O(n) time.

The totals extension first applies those same rules. Before the conflict in the example, A totals 400 pence. `Math.addExact` throws `ArithmeticException` if a running total exceeds the range of a `long`.

## Route a GET request

The path variable in `GET /accounts/A1` supplies `"A1"` to `AccountController.findAccountLabel`. The controller delegates to `AccountLookup` and returns its string as the response body. The MVC test supplies a mock lookup, requests the URL with `MockMvc`, checks HTTP 200 and the exact body, then verifies the ID passed to the lookup. This exercises routing and conversion of the return value without a listening server.

## Run the reference checks

From this day’s `java/` or `spring/` folder, run:

```sh
./mvnw -Dtest='*ReferenceCheck' test
```

Run `./mvnw test` separately for the setup tests and your own exercise tests.
