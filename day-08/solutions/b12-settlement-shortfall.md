# B12 — Settlement shortfall

## Validate the inputs before comparing money

Build an index by transfer ID. Validate each transfer and reject duplicate definitions even when an entry is unrelated to this line. Walk the line's member IDs in the supplied order. Use a set to reject repeated membership. Resolve each member in the index and require the same account and currency labels.

Sum valid members in integer minor units using exact addition. Let `difference = expected - received`. A positive difference is a shortfall and its negative is a surplus. Take the positive part in each direction and preserve an immutable copy of the original member order.

## Work through both directions

Suppose account A has GBP transfers of 100 and 200 and an unrelated valid GBP transfer of 500. Matching the first two IDs gives expected 300. A received amount of 280 yields shortfall 20 and surplus 0. A received amount of 320 yields surplus 20 and shortfall 0. Passing the first ID twice must fail before it can inflate the total. Set one member amount to `Long.MAX_VALUE` and add another positive member to test overflow.

The reference runs in expected O(n + m) time for n defined transfers and m line members, with O(n + m) extra space for the index and membership checks. No result is stored between calls.

## Handle repeated imports and currencies

In a durable import, retain the provider's line identity and a fingerprint of its matched membership and amount. Apply the line effect and record its identity in one transaction. An identical replay returns the prior result. Route changed content under the same identity for investigation. Keep account and currency totals separate. When conversion is required, record the quote, rate direction, currency units and rounding policy explicitly with the conversion.

## Reference

[Exercise brief](../java/exercises/b12-settlement-shortfall.md) · [Reference implementation](../java/src/main/java/training/day08/solution/settlement/SettlementMatcher.java) · [Reference check](../java/src/test/java/training/day08/solution/settlement/SettlementMatcherReferenceCheck.java)
