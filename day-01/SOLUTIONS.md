# Day 1 solutions

**Java**  
[BinarySearch](java/src/main/java/training/day01/solution/BinarySearch.java) · [JavaWarmups](java/src/main/java/training/day01/solution/JavaWarmups.java)

**Spring**  
[GreetingService](spring/src/main/java/training/day01/solution/spring/GreetingService.java)

## Java choices

`JavaWarmups` uses static methods because each task has no object state. Its private constructor prevents accidental instances. These utility methods are a syntax drill, not a rule for designing every domain service.

- `countAtLeast`: one pass; O(n) time and O(1) extra space.
- `joinWithComma`: one pass; O(n + L) time and O(L) output space, where L is the number of characters produced. With bounded Java `int` values, L grows at most linearly with n. Add a separator before every value except the first.
- `requireNonNegative`: O(1) time and space. Zero remains valid.

All array methods reject null. The tests do not depend on exception message wording because that wording is not part of the contract.

## Binary search choices

Both methods use inclusive bounds. Before each iteration, any match that has not been ruled out lies between `low` and `high`. Comparing the middle value removes a half that cannot contain the target.

`low = mid + 1` or `high = mid - 1` removes the inspected position. Each non-matching iteration shortens the interval. The search ends when it finds a match or the interval is empty.

`low + (high - low) / 2` avoids adding two large indices. Direct value comparisons avoid overflow from subtracting two `int` values.

For `findAny`, returning immediately on a match satisfies the duplicate contract. A test that requires the first duplicate would test a different contract.

For `firstIndexOf`, a match becomes the best answer so far. Continue searching left with binary search. Walking left through equal values would take O(n) time on an all-equal array.

Both methods use O(log n) worst-case time for nonempty input and O(1) extra space. Empty input is constant time. Neither method sorts or validates ordering because sorted input is a precondition. An O(n) order check inside each lookup would change the operation's complexity.

The deterministic generated tests compare results with a separate linear oracle. Each search suite checks 6,000 generated queries. This adds evidence for behaviour; it does not prove complexity. Complexity also needs inspection of the loop and its progress.

For production code, a standard library method can be appropriate. `Arrays.binarySearch` is excluded here because implementing the algorithm is the learning task. Its absent-key return convention also differs from this exercise's simple `-1` contract.

## Hand-trace answers

Array: `[2, 5, 8, 12, 16, 23, 38]`. Indices are zero-based. The reference uses inclusive bounds.

| Target | Low | High | Mid | Value | Next action |
| ---: | ---: | ---: | ---: | ---: | --- |
| 16 | 0 | 6 | 3 | 12 | Set low to 4 |
| 16 | 4 | 6 | 5 | 23 | Set high to 4 |
| 16 | 4 | 4 | 4 | 16 | Return 4 |
| 15 | 0 | 6 | 3 | 12 | Set low to 4 |
| 15 | 4 | 6 | 5 | 23 | Set high to 4 |
| 15 | 4 | 4 | 4 | 16 | Set high to 3 |
| 15 | 4 | 3 | — | — | Empty interval; return -1 |

A linear scan has O(n) worst-case work. Doubling n roughly doubles that work. Binary search halves its remaining candidates after each non-matching inspection. Doubling n adds about one halving step. Iterative binary search stores only a fixed number of local variables.

## Spring choices

`GreetingService` receives its collaborator through one constructor. The field is final. A single constructor does not require `@Autowired`. `@Service` marks the class for component scanning when a Spring context is used.

The null check precedes `isBlank()` because calling a method on null would throw a different exception. The service validates, then delegates to the supplied formatter. Nonblank input is preserved exactly.

The test instantiates the service directly. This verifies its Java behaviour without starting Spring. It does not verify component scanning, bean wiring, HTTP, persistence, or transactions. No mock is needed for this small, deterministic collaborator.

## Common mistakes to check

- Calling `values.length()` instead of reading `values.length`.
- Using `>` instead of `>=` in the counting drill.
- Adding a trailing comma or forgetting the empty case.
- Starting the upper bound at `length` with an inclusive interval.
- Leaving `mid` in the next interval, so the loop can stop making progress.
- Using `low < high` without separately handling the final candidate.
- Returning the matching value instead of its index.
- Requiring the first duplicate in the core test.
- Running only the supplied environment smoke test and treating that as exercise completion.

## Source scope

The exercises and implementations were written for this training plan. They are not Princeton assignment submissions. Their subject matter follows the [Basic Programming Model](https://algs4.cs.princeton.edu/11model/) and [Analysis of Algorithms](https://algs4.cs.princeton.edu/14analysis/) material. Use those sources for deeper study after the timed session.

## Run the reference checks

From this day’s `java/` or `spring/` folder, run:

```sh
./mvnw -Dtest='*ReferenceCheck' test
```

Run `./mvnw test` separately for the setup tests and your own exercise tests.
