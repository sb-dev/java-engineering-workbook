# Day 3 — Progressive hints

Open one level at a time. Type your solution before advancing. Record the highest level in `REVIEW.md`.

Write Java code in `java/src/main/java/training/day03/exercise/` and Spring code in `spring/src/main/java/training/day03/spring/exercise/`. Keep the `solution/` packages closed until after your review.

## 1. Frequency counter

### Level 1

The map stores each distinct value as a key. Its integer value is the count seen so far.

### Level 2

For each value, read the count with a default of zero, add one and put it back. Validate elements before counting.

### Level 3 — syntax

```java
Map<String, Integer> counts = new HashMap<>();
int previous = counts.getOrDefault(value, 0);
counts.put(value, previous + 1);
```

`entrySet()` exposes `Map.Entry<K,V>` pairs for iteration. It does not sort them.

## 2. First-seen distinct values

### Level 1

Keep a set of seen values and a separate output list. The list controls order.

### Level 2

`seen.add(value)` returns `true` only when the set did not already contain the value. Append to the output list only in that case.

### Level 3 — syntax

```java
Set<String> seen = new HashSet<>();
List<String> result = new ArrayList<>();
if (seen.add(value)) {
    result.add(value);
}
```

Do not return `new ArrayList<>(seen)`; hash iteration has no encounter-order guarantee.

## 3. Transaction grouping

### Level 1 — two distinct jobs

One map remembers the first transaction for each ID. A second map holds lists grouped by account. Both are needed: a repeated ID might refer to another account.

### Level 2 — handle three cases

For each validated transaction, look up its ID. If it has no prior record, save it and add it to its account group. If it equals the prior record, skip it. Otherwise throw an exception. `record` provides field-based `equals()`.

### Level 3 — Java map API

```java
Map<String, Transaction> byId = new HashMap<>();
Map<String, List<Transaction>> groups = new HashMap<>();

Transaction first = byId.putIfAbsent(current.transactionId(), current);
if (first == null) {
    groups.computeIfAbsent(current.accountId(), key -> new ArrayList<>())
          .add(current);
} else if (!first.equals(current)) {
    throw new IllegalArgumentException("conflicting transaction ID");
}
```

Before this block, reject null records and null or blank IDs. `putIfAbsent` avoids a second ID lookup. Never append an exact duplicate.

## 4. Optional account totals

### Level 1

Reuse the validated and deduplicated groups. Do not sum the original raw input.

### Level 2

For each account list, start at zero and add `amountPence` with `Math.addExact`. It throws on `long` overflow.

## 5. Spring MVC test

### Level 1

The controller has one dependency and one route. Use constructor injection. The annotation maps a URL variable to a method parameter.

### Level 2

The test starts an MVC slice with `@WebMvcTest(AccountController.class)`. `@MockitoBean` supplies the missing lookup bean. `MockMvc` calls the route without a live server.

### Level 3 — syntax

```java
import training.day03.spring.shared.AccountLookup;

@WebMvcTest(AccountController.class)
class MyAccountControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean AccountLookup lookup;

    // Stub lookup and call:
    // mvc.perform(get("/accounts/A1"))
    //    .andExpect(status().isOk())
    //    .andExpect(content().string("Primary"));
}
```

Use static imports from `MockMvcRequestBuilders` and `MockMvcResultMatchers`. This verifies HTTP mapping and the response body; it does not verify a database.
