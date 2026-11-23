# Day 4 — Progressive hints

Open one level at a time. Write your own answer before reading the next level. Record the highest level used in `REVIEW.md`.

## 1. Comparator drill

### Level 1

A comparator returns a negative result when its first argument should come first. Choose priority as the primary key and ID as the tie-breaker.

### Level 2

Use `Comparator.comparingInt(Event::priority).thenComparing(Event::id)`. Copy the input before sorting it.

### Level 3 — syntax

```java
List<Event> result = new ArrayList<>(events);
result.sort(Comparator.comparingInt(Event::priority).thenComparing(Event::id));
```

Validate the input list and records before this code. Sorting a copy preserves the caller's list.

## 2. Merge two sorted lists

### Level 1 — state the invariant

The result contains the smallest items already seen from both inputs, in sorted order. Two indexes point at the next unused items.

### Level 2 — choose the next item

Compare `left.get(i)` and `right.get(j)`. Append the smaller item and advance only that index. When one list is exhausted, append the rest of the other list.

### Level 3 — stability rule

```java
if (comparator.compare(left.get(i), right.get(j)) <= 0) {
    result.add(left.get(i++));
} else {
    result.add(right.get(j++));
}
```

`<= 0` chooses the left item when keys are equal. That choice preserves the original order across the two halves.

## 3. Top-down mergesort

### Level 1

Lists with zero or one item are already sorted. Divide a longer list into two halves and sort each half before merging.

### Level 2

Let `mid = values.size() / 2`. Recursively sort `values.subList(0, mid)` and `values.subList(mid, values.size())`, then call your merge method. Never sort a view in place.

### Level 3 — complexity

The recursion has about log₂(n) levels. Each level processes at most n items while merging. That gives O(n log n) time. Temporary merge lists use O(n) peak additional space.

## 4. Optional bottom-up mergesort

### Level 1

Instead of recursion, merge sorted runs of width 1, then 2, then 4, until the run width covers the input.

### Level 2

For each width, copy two adjacent runs into the next output list. Keep the same left-first rule for equal keys. Handle an incomplete final run.

## 5. Spring POST validation

### Level 1

Annotate the controller with `@RestController`. Map a POST method. Add `@Valid @RequestBody` to its request parameter.

### Level 2

Put `@NotBlank` on `accountId` and `@Positive` on `amountPence`. Return `ResponseEntity.status(HttpStatus.CREATED).body(id)` after calling `TransferService.create(...)`.

### Level 3 — MVC test shape

```java
@WebMvcTest(TransferController.class)
class MyTransferControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean TransferService service;
    // Perform POST /transfers with JSON, assert 201 or 400.
}
```

`@Valid` rejects invalid request data before the controller calls the service. Test invalid requests with `verifyNoInteractions(service)`.

## 6. Optional exception advice

If the service throws `IllegalStateException`, handle it with `@RestControllerAdvice` and `@ExceptionHandler`. Return HTTP 409 with body `transfer rejected`. Test this as a separate case after core validation works.
