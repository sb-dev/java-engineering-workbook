# Day 4 — Sorting and Merging

## Selected Princeton §§2.1–2.2, Java 21, and Spring MVC validation

Goal: Write comparators, explain stable sorting, merge ordered lists, and test a POST endpoint that rejects invalid input.

## 1. Which sorting method fits?

A comparison sort orders items by repeatedly asking which item should come first. The comparator returns a negative number, zero, or a positive number for less than, equal to, or greater than.

### Selection sort

For each position i, scan the remaining entries to find the smallest. Exchange it with the entry at i. Selection sort makes about n²/2 comparisons, even for an already sorted list. Its usual in-place form needs O(1) extra storage and is not stable.  
Why stability can fail: suppose the input is \[A:2, B:2, C:1\], where the number is a priority. Selecting C and swapping it with A produces \[C:1, B:2, A:2\]. The equal-priority items A and B have changed their relative order.

### Insertion sort

Treat the left part as sorted. Take the next item and shift larger items right until it reaches the correct place. Insertion sort needs O(n²) comparisons and moves in the worst case. It can use O(n) time on nearly sorted input. It is stable when equal items are not moved past each other.  
These methods are useful for small inputs and for understanding invariants. For a general large input, mergesort gives a better worst-case comparison bound.

### What stable means

A stable sort keeps the original order of items that compare equal. With \[A:2, X:1, B:2\], sorting by priority only must return \[X:1, A:2, B:2\], not \[X:1, B:2, A:2\]. If you also compare by ID, A and B no longer compare equal; that is a different ordering rule.

## 2. Comparators in Java 21

Java's Comparator\<T\> describes order separately from the type. comparingInt reads an integer key. thenComparing resolves ties with a second key. A method reference such as Event::priority names the getter without a lambda.  

```java
record Event(String id, int priority) {}
Comparator<Event> byPriority = Comparator.comparingInt(Event::priority);
Comparator<Event> byPriorityThenId =
    Comparator.comparingInt(Event::priority).thenComparing(Event::id);
```

byPriority considers A:2 and B:2 equal. byPriorityThenId orders them alphabetically by ID. Use the first comparator to test stability and the second for the warmup's exact sort order.  
To avoid changing the caller's list, copy it first, then sort that copy. Never sort the input list in place when the contract requires it unchanged.  

```java
List<Event> result = new ArrayList<>(events);
result.sort(byPriorityThenId);
```

## 3. Merge two sorted lists

Merging combines two already sorted lists into one sorted list. Keep index i for the left list and j for the right. Compare the two next items, append the smaller item, and advance only its index. When one side ends, append the rest of the other.  
Input, comparing by priority only:  

```text
Left:  [L1:2, L2:4]
Right: [R1:2, R2:3]
```

Trace:  

```text
Compare L1:2 with R1:2 → equal; take L1 from the left.
Compare L2:4 with R1:2 → take R1.
Compare L2:4 with R2:3 → take R2.
Right side empty          → append L2.
Result: [L1:2, R1:2, R2:3, L2:4]
```

Choose the left item when compare(left, right) \<= 0. This tie rule preserves the order between the halves. Choosing right on equality can reverse original equal items and break stability.  
The loop invariant is: the output is sorted and contains exactly the items already consumed. Each index points at the smallest unconsumed item in its list.  
For left length m and right length n, each iteration consumes one item. Merging takes O(m+n) time and O(m+n) extra space for a new output list.

## 4. Top-down mergesort

Divide and conquer means divide the problem into smaller parts, solve each part, then combine their results. Mergesort splits a list into two halves, sorts each half recursively, then merges the two sorted halves.  

```text
Input: [5, 2, 4, 1]
Split: [5, 2] | [4, 1]
Sort:  [2, 5] | [1, 4]
Merge: [1, 2, 4, 5]
```

The base case is a list of zero or one item: it is already sorted. Return a new list for the base case if the method promises not to reuse or change the input.  
Correctness follows by induction: each smaller call returns a sorted, stable list. The merge step produces a sorted list from those two halves and chooses from the left on ties, so it remains stable.

### Time and memory

Each level merges a total of n items, taking O(n) work. Splitting in half creates about log₂ n levels. Thus top-down mergesort takes O(n log n) time even in the worst case. It uses O(n) peak extra storage for copied lists and merging, plus O(log n) recursion frames.  
Unlike insertion sort, mergesort does not become O(n) merely because the input was already sorted in this implementation. Its benefit is predictable worst-case work.

### Bottom-up variant

Bottom-up mergesort does not recurse. Treat each element as a sorted run of width 1. Merge adjacent runs of width 1, then 2, then 4, then 8 until one sorted run remains. An odd final run may have no partner; copy it unchanged in that pass.  
The same left-first tie rule keeps this variant stable. Its worst-case time is O(n log n), and it needs O(n) extra storage when merging into a new list.

## 5. Spring MVC: validated POST

A POST request sends data in its body. @PostMapping connects a controller method to an HTTP POST route. @RequestBody asks Spring MVC to convert JSON into a Java request object. @Valid tells Spring to check validation annotations on that object.  

```java
record TransferRequest(
    @NotBlank String accountId,
    @Positive long amountPence) {}
```

@NotBlank rejects a null, empty, or whitespace-only account ID. @Positive rejects zero and negative amounts. Both annotations come from jakarta.validation.constraints.  

```java
@PostMapping("/transfers")
ResponseEntity<String> create(@Valid @RequestBody TransferRequest request) {
    String id = service.create(request.accountId(), request.amountPence());
    return ResponseEntity.status(HttpStatus.CREATED).body(id);
}
```

Valid JSON {"accountId":"A1","amountPence":250} calls the service once and returns HTTP 201 with its ID. Invalid data returns HTTP 400 before entering the controller method. Bad JSON also returns HTTP 400 when Spring cannot parse the request.

### Test the web layer without a server

@WebMvcTest(TransferController.class) loads MVC components for a focused test. @MockitoBean replaces the service dependency with a mock. MockMvc sends a simulated HTTP request and checks the response; no server socket or database is needed.  

```java
mvc.perform(post("/transfers")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"accountId\":\"A1\",\"amountPence\":250}"))
   .andExpect(status().isCreated());
```

Also test blank account IDs, zero and negative amounts, and malformed JSON. Each must produce 400 and no call to the mocked service. Tests should check both the HTTP boundary and delegation for a valid request.  
Optional: @RestControllerAdvice handles errors across controllers. @ExceptionHandler(IllegalStateException.class) can map a rejected transfer to HTTP 409. Keep this separate from validation errors, which remain 400\.

## 6. Explain aloud

1. Show why a swap makes selection sort unstable, using three tagged events.  
2. When does insertion sort need much less work than selection sort?  
3. Trace the two indices for the L1/L2 and R1/R2 merge. Why must the left item win a tie?  
4. Explain why mergesort is O(n log n) in the worst case and uses O(n) extra storage.  
5. What is different between sorting by priority only and sorting by priority then ID?  
6. Explain why an invalid @RequestBody should return 400 without calling the service.

## Sources

Princeton Algorithms, §2.1 Elementary Sorts: https://algs4.cs.princeton.edu/21elementary/  
Princeton Algorithms, §2.2 Mergesort: https://algs4.cs.princeton.edu/22mergesort/  
Spring Framework, @RequestBody and validation: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestbody.html  
Spring Boot, testing web applications: https://docs.spring.io/spring-boot/3.5/reference/testing/spring-boot-applications.html  
Spring Boot, validation: https://docs.spring.io/spring-boot/3.5/reference/io/validation.html
