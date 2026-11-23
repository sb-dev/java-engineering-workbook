# Day 06 — Trees and Ordered Queries

Selected Princeton Algorithms §3.1–3.3, geometric search, Java 21, and Spring MVC

Goal: build a binary search tree using recursion, select ordered Java collections for range queries, and return consistent HTTP errors.

## 1. Java essentials: nodes and recursion

A node is an object that holds a value and references to other nodes. In a binary tree, each node can have a left child and a right child. A child reference can be null. Null means there is no child at that position.

```java
final class Node {
    int key;
    Node left;
    Node right;
    Node(int key) { this.key = key; }
}
```

Recursion means a method calls itself on a smaller part of the problem. Every recursive method needs a base case that finishes without another call. Otherwise the calls can continue until the stack runs out of space.

Example: calculate the maximum number of nodes on a root-to-leaf path.

```java
static int depth(Node node) {
    if (node == null) return 0;
    return 1 + Math.max(depth(node.left), depth(node.right));
}
```

For an empty tree, depth is zero. For a root with two leaf children, depth is two. Each call examines one node and asks the same question about smaller subtrees. The temporary call stack uses memory proportional to the tree height.

In today's warmup, use the same reasoning to **count** nodes rather than find the longest path. Write your own base case and recursive combination.

## 2. Symbol tables and ordered maps

A symbol table stores key-value pairs. A key identifies one value. Adding an existing key replaces the associated value. Examples include mapping an account ID to a balance or a transaction ID to its state.

An unordered map supports finding a value by its exact key. An ordered symbol table also compares keys, so it can answer questions such as "What is the greatest key at or below this value?" or "Which keys lie in this interval?"

Java's HashMap is useful for fast exact lookup. Its iteration order is not a key-sorting guarantee. TreeMap keeps keys ordered by natural order or a supplied comparator. It is implemented with a red-black tree and gives guaranteed O(log n) get, put, remove, and containsKey operations.

```java
TreeMap<Integer, String> names = new TreeMap<>();
names.put(5, "A");
names.put(2, "B");
names.put(9, "C");
Integer floor = names.floorKey(7);   // 5
Integer ceiling = names.ceilingKey(7); // 9
```

Floor means the greatest stored key less than or equal to the query key. Ceiling means the smallest stored key greater than or equal to it. Either method returns null when no matching key exists. This is why a lookup for a missing boundary must be handled explicitly.

## 3. Binary search trees (BSTs)

An ordinary BST stores a key and value in each node. Every key in a node's left subtree is smaller than that node's key. Every key in its right subtree is larger. This ordering rule applies recursively at every node.

Worked insertion trace: insert 5, then 3, 8, 1, 4, 7, and 9\.

1. Insert 5 as the root because the tree is empty.  
2. For 3, compare with 5. Since 3 is smaller, follow the left link and insert there.  
3. For 8, follow the root's right link and insert there.  
4. For 1, compare with 5, then with 3. Follow left twice.  
5. For 4, compare with 5, then with 3. Follow left, then right.  
6. For 7, compare with 5, then with 8. Follow right, then left.  
7. For 9, compare with 5, then with 8. Follow right twice.

Lookup uses the same comparisons. To find 7, inspect 5, then 8, then 7. To find 6, inspect 5, then 8, then 7, and then a missing left link. The missing link proves 6 is absent under the BST ordering rule.

When inserting an existing key, update the value of its current node. Do not add a duplicate node. Count only distinct keys when reporting the tree size.

Correctness depends on an invariant: the ordering rule must remain true before and after every insertion. The recursive insert helper can return the updated root of a subtree. Its caller assigns that root to the correct child link.

## 4. Height, cost and balancing

Tree height is the length of the longest root-to-leaf path, measured in nodes here. Search and insertion visit at most one path, so they take O(h) time for height h. Their recursive stack also uses O(h) space.

For a reasonably balanced tree, h is O(log n). For a completely skewed tree, h is O(n). Inserting 1, 2, 3, 4, 5 into an ordinary BST creates a chain of right children; finding 5 then visits every node.

A balanced search tree adjusts its shape to prevent such long chains. A rotation changes a few parent-child links while keeping the keys in their original sorted order.

Rotation trace: suppose node 3 has left child 2, and node 2 has left child 1. A right rotation at 3 makes 2 the root of that small subtree. Node 1 remains on the left; node 3 moves to the right. The key order 1, 2, 3 is unchanged, but the longest path is shorter.

Red-black trees use color rules and rotations to keep height proportional to log n. Java's TreeMap performs the balancing for you. In the coding challenge you will implement an **unbalanced** BST to understand lookup and insertion; you do not need to write rotations.

## 5. Timestamp-range queries with TreeMap

Imagine events arriving out of order: A at 10:00, D at 10:10, B and C at 10:05. We need all events from 10:00 inclusive to 10:10 exclusive. The result must be A, B, C. D must be excluded because its timestamp equals the end boundary.

```java
NavigableMap<Instant, List<Event>> byTime = new TreeMap<>();
// Add each event to the list at its timestamp.
var selected = byTime.subMap(start, true, end, false);
```

The boolean values specify the bounds: include the lower key, exclude the upper key. If start equals end, the requested interval is empty. If start is after end, reject it before calling subMap.

One timestamp can identify several events. A TreeMap\<Instant, Event\> would overwrite earlier events at the same timestamp. Use TreeMap\<Instant, List\<Event\>\> to preserve every occurrence. Appending to each timestamp's list preserves tie order.

subMap returns a backed view, not an independent copy. Changes to that view affect the original map. To keep your index safe, copy events from the selected lists into a new result list before returning them.

With u distinct timestamps and r matching events, inserting a timestamp costs O(log u). A range query costs O(log u \+ r) to find and copy the matching events. The index stores O(n) event references for n events.

floorEntry(t) finds the greatest timestamp at or before t. For this exercise's optional latest-event query, choose the final event in that timestamp's insertion-ordered list.

## 6. Geometric applications: two search patterns

An interval search tree stores ranges such as \[10, 20\] and \[30, 50\]. A query for \[18, 35\] overlaps both: the first shares 18–20, and the second shares 30–35. A tree can record the maximum upper endpoint in each subtree. If that maximum is below a query's lower endpoint, the entire subtree can be skipped.

A 2D tree, often called a k-d tree, stores points. A node divides space using one coordinate, such as x. The next level uses y, then the next uses x again. For a rectangular search, a branch can be skipped when its region cannot intersect the rectangle.

These structures show why tree ordering can help with search beyond exact keys. Their efficiency depends on how data is divided. Today, explain one branch-skipping decision for each pattern. Do not implement these trees.

## 7. Spring MVC: error handling

A controller should focus on reading the HTTP request and returning a result. A service can report a missing transaction by throwing a domain exception. A separate advice class maps that exception to a stable HTTP response.

@RestControllerAdvice declares handlers that produce response bodies. @ExceptionHandler selects a method for one or more exception types. ResponseEntity sets both the HTTP status and the JSON body.

```java
@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(UnsupportedOperationException.class)
    ResponseEntity<String> unsupported() {
        return ResponseEntity.status(501).body("Not implemented");
    }
}
```

This example shows the annotation and response pattern without solving today's exercise. In the practice project, map a missing transaction to HTTP 404 and an invalid identifier to HTTP 400. Use an ErrorResponse with fixed code and message fields. Do not return stack traces or internal exception text to clients.

@WebMvcTest starts a focused MVC test context. MockMvc calls the controller without a listening HTTP server. @MockitoBean provides a test double for the service, so each test can choose whether the service returns a transaction or throws an exception.

The practice project keeps exercise and reference controllers in separate Spring profiles. This avoids duplicate routes. The supplied default application includes a working demo service, so constructor injection does not depend on code you have not written.

## 8. Explain aloud

1. Which invariant makes BST lookup correct?  
2. Why does sorted insertion create the worst case for an ordinary BST?  
3. How does a rotation shorten a path without changing sorted order?  
4. When is TreeMap preferable to HashMap? What cost does ordering add?  
5. Why is a timestamp the key of a list rather than the key of one event?  
6. What is the difference between an HTTP 400 and 404 in this exercise?  
7. What does a focused MVC test prove, and what does it not prove?

## Sources (optional follow-up)

Princeton §3.1 Elementary Symbol Tables: [https://algs4.cs.princeton.edu/31elementary/](https://algs4.cs.princeton.edu/31elementary/)

Princeton §3.2 Binary Search Trees: [https://algs4.cs.princeton.edu/32bst/](https://algs4.cs.princeton.edu/32bst/)

Princeton §3.3 Balanced Search Trees: [https://algs4.cs.princeton.edu/33balanced/](https://algs4.cs.princeton.edu/33balanced/)

Princeton Geometric Search: [https://algs4.cs.princeton.edu/92search/](https://algs4.cs.princeton.edu/92search/)

Java 21 TreeMap: [https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/TreeMap.html](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/TreeMap.html)

Spring MVC exceptions: [https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html)

Spring Boot MVC tests: [https://docs.spring.io/spring-boot/3.5/reference/testing/spring-boot-applications.html](https://docs.spring.io/spring-boot/3.5/reference/testing/spring-boot-applications.html)
