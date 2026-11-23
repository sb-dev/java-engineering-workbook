# Day 6 — Progressive hints

Open one level at a time. Try your tests after each hint.

## 1. Recursion and nodes

**Level 1.** Define what an empty subtree contributes to a node count.

**Level 2.** Each nonempty subtree contributes its root and the counts of its two children.

**Level 3.** Write the null case first. Then return `1 + count(left) + count(right)`.

## 2. BST insertion and lookup

**Level 1.** Compare the requested key against the current node. Only one subtree can contain it.

**Level 2.** For insertion, use a helper that returns the subtree root. Returning a new node at a missing link allows the parent to assign it to `left` or `right`.

**Level 3.** On an equal key, replace the value without incrementing the size. A missing lookup returns `Optional.empty()`; an existing key returns `Optional.of(value)`.

## 3. Timeline index

**Level 1.** A single timestamp can have several events. Choose a map value type that stores all of them.

**Level 2.** `TreeMap<Instant, List<Event>>` keeps keys ordered. `computeIfAbsent` creates the timestamp bucket. `subMap(start, true, end, false)` applies the required bounds.

**Level 3.** Validate the range before calling `subMap`. Iterate through each list in its map-key order, and put events in a fresh output list. Never return the map's backed view or a stored list.

## 4. Spring HTTP errors

**Level 1.** Keep the exception-to-status mapping outside the controller.

**Level 2.** Use one `@ExceptionHandler` per exception type. Each returns `ResponseEntity<ErrorResponse>` with a fixed code and safe message.

**Level 3.** Map `TransactionNotFoundException` to 404 and `IllegalArgumentException` to 400. Verify the JSON with `MockMvc` and assert both status and `$.code`.

## Optional extensions

- In-order traversal: visit left, then node, then right.
- Latest event at/before an instant: inspect the entry returned by `floorEntry` and apply a tie rule to its list.
