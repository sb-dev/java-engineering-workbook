# B12 — Settlement shortfall

Start with [`SettlementMatcher`](../src/main/java/training/day08/exercise/settlement/SettlementMatcher.java). Write tests under `src/test/java/training/day08/exercise/settlement/`.

Goal: match one bank settlement line to several transfers without mixing currencies.

Core: 20–30 minutes.

## Task

Implement one calculation for one settlement line. Test both directions of a difference and check that unrelated transfers leave the total unchanged. Describe duplicate file imports and currency conversion as follow-ups.

## API

```java
Result match(List<Transfer> transfers, SettlementLine line)

record Transfer(String id, String account, String currency, long amountMinor) {}
record SettlementLine(String id, String account, String currency,
                      List<String> transferIds, long receivedMinor) {}
record Result(long expectedMinor, long receivedMinor, long shortfallMinor,
              long surplusMinor, List<String> transferIds) {}
```

## Contract

All IDs, account labels and currency labels must be non-blank. Labels compare exactly. Transfer amounts are positive; the received amount is non-negative. A line must list at least one transfer. Every member must exist and match the line's account and currency. Reject nulls, duplicate transfer definitions, duplicate line members or mismatches with `IllegalArgumentException`.

Sum only the named transfers using exact arithmetic. On overflow throw `ArithmeticException`. Set shortfall to `max(0, expected - received)` and surplus to `max(0, received - expected)`. Preserve line order in an independent, unmodifiable ID list. Change no caller inputs. Unlisted valid transfers are ignored.

## Example

GBP transfers 100 and 200 settle for 280. Return expected 300, received 280, shortfall 20 and surplus 0.

## Tests to write

Cover exact match, shortfall, surplus, missing member, duplicate member/definition, wrong account, wrong currency, overflow and input/result isolation.

## Design follow-up

Failure trace: the same settlement file is imported twice. Design question: where should the settlement ID and matched membership be recorded to stop corrections repeating? Change: allocate funding across accounts and currencies. Keep a separate balance per currency; require an explicit exchange quote, rate direction and rounding rule before any conversion. The core matcher does not perform FX or persist deduplication between calls.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b12--settlement-shortfall) · [Detailed solution](../../solutions/b12-settlement-shortfall.md) · [Reference implementation](../src/main/java/training/day08/solution/settlement/SettlementMatcher.java) · [Reference check](../src/test/java/training/day08/solution/settlement/SettlementMatcherReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=SettlementMatcherReferenceCheck test`.
