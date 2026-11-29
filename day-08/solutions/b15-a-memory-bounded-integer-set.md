# B15 — A memory-bounded integer set

## Address one bit in one word

Allocate `(universeSize + 63L) / 64` words and keep a separate count of present values. For a valid non-negative value, `value >>> 6` selects the word and `1L << (value & 63)` selects the bit inside it. Use a `long` literal so bit 63 is available. Validate the value before either calculation.

Check the mask to answer membership. For `add`, use bitwise OR and increment the count only when the bit was clear. For `remove`, use AND with the inverted mask and decrement only when the bit was set. Return the payload as `8L * words.length`.

## Trace a word boundary

For universe 65, the array has two words and reports 16 payload bytes. Adding 0 sets the low bit of word 0. Adding 63 sets its high bit. Adding 64 sets the low bit of word 1. A second add of 64 returns false. Removing 63 clears only that bit and leaves 0 and 64 present. An attempt to use 65 or -1 throws `IndexOutOfBoundsException` before accessing a word.

Test the empty universe and both boundary values. Then compare operation results and sizes with a seeded `HashSet<Integer>` under the same valid universe. Each membership operation is O(1). Storage is O(ceil(universeSize / 64)) words. JVM object headers are outside the reported payload.

## Choose a representation for sparse IDs

A fixed bit position for each possible 64-bit ID would need space proportional to the whole range. A hash set uses space proportional to present IDs and supports online changes. A compressed bitmap can work when IDs cluster and the representation encodes the required range. An external sort can use bounded working memory for batch deduplication, with disk reads and writes. Choose using the density, access pattern and memory budget.

## Reference

[Exercise brief](../java/exercises/b15-a-memory-bounded-integer-set.md) · [Reference implementation](../java/src/main/java/training/day08/solution/boundedset/BoundedIntSet.java) · [Reference check](../java/src/test/java/training/day08/solution/boundedset/BoundedIntSetReferenceCheck.java)
