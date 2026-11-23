# Day 6 solutions

**Java**  
[BinarySearchTree](java/src/main/java/training/day06/solution/BinarySearchTree.java) · [RecursionWarmups](java/src/main/java/training/day06/solution/RecursionWarmups.java) · [TimelineIndex](java/src/main/java/training/day06/solution/TimelineIndex.java)

**Spring**  
[TransactionController](spring/src/main/java/training/day06/spring/solution/TransactionController.java) · [TransactionErrorAdvice](spring/src/main/java/training/day06/spring/solution/TransactionErrorAdvice.java)

## Count nodes and maintain a search tree

A missing subtree contributes zero to `countNodes`. A present node contributes one plus the counts from both children. A root with two leaves returns three. Each of n nodes is visited once. The recursive call stack holds at most one root-to-leaf path.

In `BinarySearchTree.put`, follow the left link for a smaller key and the right link for a larger one. Each call returns its updated subtree root. Assigning that return value to the parent’s link attaches a new node. On an equal key, replace the value in the existing node. For inserts 5, 3, 8 and 3 again, size stays at three and key 3 returns the latest value.

`get` follows the same comparisons and returns empty at a missing link. Lookup and insertion take O(h) time and recursive space for tree height h. Inserting sorted keys into this unbalanced tree can make h grow linearly. The optional traversal visits left subtree, current key, then right subtree. It returns `[3, 5, 8]` in O(n) time.

For the ordered-map typing drill, store 2, 5 and 9. For query key 7, `floorKey` gives 5 and `ceilingKey` gives 9. The view `subMap(2, true, 9, false)` includes keys 2 and 5.

## Index events by timestamp

The `TreeMap` orders distinct timestamps. Each timestamp maps to an insertion-ordered list. Adding B then C at 10:05 keeps both, even when their IDs match. The range `[10:00, 10:10)` includes 10:00 and excludes 10:10.

`between` copies the selected buckets into a new list. Clearing the returned list cannot erase stored events. With u distinct timestamps and r returned events, lookup and copying cost O(log u + r). The latest-event extension uses `floorEntry` to find the most recent eligible bucket and returns its last item. If no bucket qualifies, it returns empty.

## Map exceptions to HTTP responses

The controller delegates to the service. The advice handles `TransactionNotFoundException` as HTTP 404 with code `TRANSACTION_NOT_FOUND`. An invalid ID produces HTTP 400 with code `INVALID_REQUEST`. Both handlers construct a fixed response message. The MVC test makes the mock service throw each exception, then checks the status and JSON, including the absence of internal details.

For the optional discussion, a well-formed request can conflict with the resource’s current state. Attempting to cancel a transaction already settled is an example where HTTP 409 can describe the failure. The two implemented handlers cover only the Day 6 contract.

## Run the reference checks

From this day’s `java/` or `spring/` folder, run:

```sh
./mvnw -Dtest='*ReferenceCheck' test
```

Run `./mvnw test` separately for the setup tests and your own exercise tests.
