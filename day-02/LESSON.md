# Day 2 — Stacks, queues and Java generics

Selected notes for the Day 2 exercises. Read this before the hand trace, then close it for the coding challenge.

## 1. Choose by removal order

A stack is last-in, first-out (LIFO): the newest item leaves first. Think of undo operations or nested brackets.

A queue is first-in, first-out (FIFO): the oldest item leaves first. Think of jobs waiting for processing.

* Stack: push adds at the top; pop removes the top; peek reads it without removal.  
* Queue: enqueue adds at the tail; dequeue removes from the head.

Stack trace: push A, push B, pop → B; the stack still contains A.

Queue trace: add A, add B, remove → A; the queue still contains B.

## 2. Linked nodes and resizing arrays

A linked stack stores a reference to its top node. Each node stores a value and the next node. Push links a new node to the old top. Pop moves the top reference to the next node.

For a linked stack, push, pop, peek, isEmpty and size take O(1) worst-case time when size is maintained as a field. n stored elements use O(n) memory.

An array-backed stack uses adjacent slots. Indexing the last slot is cheap. When the array fills, copying all items into a larger array costs O(n) for that operation.

If capacity grows by a fixed factor, such as doubling, repeated pushes cost O(1) amortized time per push. Amortized means the expensive copies are spread over many cheap operations; it does not mean every individual push is O(1).

Trade-off: linked nodes add per-item references and allocations; arrays use compact storage but sometimes copy elements. You do not need to implement resizing today.

## 3. Generics and iteration

LinkedStack\<T\> lets callers choose an element type. LinkedStack\<String\> accepts strings; LinkedStack\<Integer\> accepts boxed integers. Java generics do not take primitive type arguments such as int.

For a static nested Node\<T\>, declare \<T\> on the node as well as on the outer stack. An instance field can then use Node\<T\>. The compiler checks element types before the program runs.

An iterator visits items one at a time through hasNext() and next(). A LIFO stack iterator normally visits the most recent item first. An iterator is useful for traversal, but it is not part of today's required stack API.

## 4. ArrayDeque: one type, two uses

ArrayDeque implements Deque. Prefer the Deque interface for a local variable: Deque\<Character\> open \= new ArrayDeque\<\>();

* As a stack: push(x), pop(), peek(). Push and pop use the front. pop on empty throws NoSuchElementException; peek on empty returns null.  
* As a queue: addLast(x), removeFirst(), peekFirst(). New items enter at the tail; removeFirst takes the oldest. removeFirst on empty throws NoSuchElementException.  
* ArrayDeque rejects null elements. This makes null a poor sentinel for a stored item. Check empty explicitly when empty is not a valid result.

A deque is not synchronized. Today's methods are local to one call, so no concurrent access is involved.

## 5. The delimiter invariant

For well-nested brackets, store every unmatched opener in a stack. When a closer appears, it must match the top opener. A different top means incorrect nesting; an empty stack means no opener exists.

Example: (\[{}\])

Read (, \[, and { in order: push each opener. Read }, \], and ) in order: pop and match the top opener each time. The stack ends empty, so the text is balanced.

Example: (\[)\]

After ( and \[, the top is \[. The next character ) expects (. It fails immediately because the most recent opener is \[.

Invariant: before each character, the stack holds precisely the unmatched openers from the valid prefix, newest on top. Each character requires constant work. For n characters, the scan costs O(n) time and at most O(n) extra space. At any point, the actual stack size is the current nesting depth.

Quotes and backslashes do not change bracket meaning in this exercise. The task is a delimiter check, not a full language parser.

## 6. Test and Spring reminders

Test ordinary behaviour, invalid input, empty input, wrong nesting, and repeated operations. Check exception types, not only that an exception happened.

```java
assertThatThrownBy(stack::pop).isInstanceOf(NoSuchElementException.class);
```

A direct unit test creates a service with new and supplies its dependencies. A Mockito mock replaces a collaborator, allowing the test to choose its return value and verify a call.

Mockito pattern: mock → when(...).thenReturn(...) → invoke → verify(...).

Constructor injection puts required dependencies in the constructor. Spring can supply a dependency to an @Bean method in a @Configuration class; that method returns the object managed by Spring.

A direct Mockito test checks service logic without starting Spring. A small application-context test separately checks that the configuration creates and wires the bean. They test different things.

## Sources for further study (not required during the session)

[Princeton Algorithms, §1.3 — Bags, Queues and Stacks](https://algs4.cs.princeton.edu/13stacks/)

[Oracle Java 21 — Deque and ArrayDeque APIs](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ArrayDeque.html)

[Spring Framework — @Bean and @Configuration](https://docs.spring.io/spring-framework/reference/core/beans/java/basic-concepts.html)

[Mockito API — mock, when, and verify](https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html)
