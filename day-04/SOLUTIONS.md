# Day 4 solutions

**Java**  
[SortWarmups](java/src/main/java/training/day04/solution/SortWarmups.java) · [StableMergeSort](java/src/main/java/training/day04/solution/StableMergeSort.java)

**Spring**  
[TransferAdvice](spring/src/main/java/training/day04/spring/solution/TransferAdvice.java) · [TransferController](spring/src/main/java/training/day04/spring/solution/TransferController.java) · [TransferRequest](spring/src/main/java/training/day04/spring/solution/TransferRequest.java)

## Choose the comparison rule

The warmup copies the input into an `ArrayList` before sorting. `comparingInt(Event::priority)` compares priorities without subtraction overflow. `thenComparing(Event::id)` breaks a priority tie by ID. In the stability challenge, compare by **priority alone**. Tied IDs can then show whether the algorithm preserved encounter order.

## Merge without losing a tie

Start with `[L1:2, L2:4]` and `[R1:2, R2:3]`. Compare the two front items. Both have priority 2, so take L1. R1 and R2 both come before L2. Append the remaining L2. The result is `[L1, R1, R2, L2]`.

Each comparison consumes one item. Once a side is empty, its counterpart is already sorted. This gives O(m + n) time and space for input lengths m and n. The reference copies sequential lists into arrays before using index cursors. Repeated indexed reads on a linked list could otherwise make a merge quadratic.

## Build the sort from merges

Top-down mergesort splits the list until each half has at most one item. Each return merges two sorted halves. Taking the left item on equality keeps earlier equal items first at every level. Each level processes O(n) items across O(log n) levels. Peak extra storage is O(n), including the merge buffers.

The bottom-up extension starts with sorted runs of one item and merges neighbouring runs of width 1, 2, 4, and so on. A final short run is valid. Each pass writes a new list, so the caller’s list stays unchanged.

## Validate the transfer before calling the service

`@RequestBody` reads the JSON into a `TransferRequest`. `@Valid` applies `@NotBlank` to the account ID and `@Positive` to the amount. A valid request reaches the service and returns HTTP 201 with the transfer ID. Invalid input returns HTTP 400 before the method calls the service. The MVC test checks the response and the mock interactions. In the optional extension, a service rejection throws `IllegalStateException` and the advice returns HTTP 409 with body `transfer rejected`.

## Run the reference checks

From this day’s `java/` or `spring/` folder, run:

```sh
./mvnw -Dtest='*ReferenceCheck' test
```

Run `./mvnw test` separately for the setup tests and your own exercise tests.
