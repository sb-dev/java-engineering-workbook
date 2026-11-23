# Day 5 solutions

**Java**  
[HeapDrills](java/src/main/java/training/day05/solution/HeapDrills.java) · [Partition](java/src/main/java/training/day05/solution/Partition.java) · [TopK](java/src/main/java/training/day05/solution/TopK.java) · [TopKTracker](java/src/main/java/training/day05/solution/TopKTracker.java)

**Spring**  
[ReferenceTransactionRepository](spring/src/main/java/training/day05/solution/ReferenceTransactionRepository.java)

## Order a heap and partition an array

`HeapDrills` adds each value to a priority queue. Polling a natural-order queue gives ascending values. A reverse-order comparator gives descending values. Iterating a heap does not guarantee either order. The two drain methods leave the input unchanged. The swap drill uses a temporary variable and changes the array in place.

`Partition.partition` saves the first element as the pivot. The region from `low + 1` up to, but excluding, `nextSmaller` contains only values below the pivot. When the scan finds another smaller value, swap it into that region and advance its boundary. Finally swap the pivot into `nextSmaller - 1`. Equal values belong on the right. For `[4, 2, 7, 4, 1]`, the pivot finishes at index 2. The scan takes linear time in the range length and constant extra space.

The quicksort extension excludes the placed pivot from both subranges. A fixed first pivot on sorted or all-equal input leaves one side empty on every partition. The entire sort then takes O(n²) time. Recursing on the smaller side and looping over the larger one bounds call-stack depth by O(log n).

## Keep the largest k values

Once the min-heap holds k values, the head is the smallest value worth keeping. For k = 3, the retained values after 7, 2, 9 are 2, 7, 9. Receiving 4 replaces 2. Receiving another 9 replaces 4. Receiving 1 changes nothing. Poll and reverse to return `[9, 9, 7]`.

For n inputs and positive k, the batch algorithm uses O(n log(k + 1)) time including output ordering, and O(k) space. When k = 0 the batch method returns immediately. The streaming extension keeps the same heap between calls to `add`. Its `largest()` sorts a copy, so callers can take a snapshot and continue adding values.

## Verify the derived repository query

Spring Data reads `findByAccountIdOrderByCreatedAtDesc` as an equality filter on `accountId` followed by descending order on `createdAt`. The entity supplies both property names. Equal timestamps have no specified tie order.

The reference test persists an early A row, a late B row and a late A row. A query for A returns the late A row first and excludes B. Flushing sends the pending writes to H2. Clearing detaches the managed entities, so the query must load its result again. A second test asks for an unknown account and expects an empty list.

## Run the reference checks

From this day’s `java/` or `spring/` folder, run:

```sh
./mvnw -Dtest='*ReferenceCheck' test
```

Run `./mvnw test` separately for the setup tests and your own exercise tests.
