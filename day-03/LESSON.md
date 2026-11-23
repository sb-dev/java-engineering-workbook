# Day 3 — Maps, Sets and Hash Tables

## Selected Princeton §§3.4–3.5, Java 21, and Spring MVC

Goal: Use maps and sets to find repeated IDs, preserve event order within groups, and explain the trade-offs of hashing.

## 1. The mental model

A symbol table stores pairs: a key and its value. A map is Java's key–value collection. A set stores unique elements. Hashing is one way to make lookup, insertion and removal fast on average.  
Example: a transaction ID maps to the first complete transaction seen for that ID. An account ID maps to the ordered list of accepted transactions for that account.

### Hash code, equality, and collisions

A key's hashCode() helps the table choose a storage position. Two distinct keys may reach the same position: this is a collision. The table must still use equals() to distinguish keys. A collision does not mean the keys are equal.  
Equality contract: if a.equals(b) is true, a.hashCode() and b.hashCode() must return the same number. Unequal objects may have equal hash codes. Do not use only hashCode() to decide whether two IDs are equal.  
Imagine two different keys, A and B, that both map to bucket 4. This is a collision. Both keys must remain searchable because A.equals(B) is false.  
Separate chaining: bucket 4 holds several entries. To find A or B, the table checks keys in that bucket with equals(). Java HashMap uses buckets; a crowded bucket can change from a linked list to a tree.  
Linear probing: each table slot holds one entry. If slot 4 is occupied, the table checks slots 5, 6, and so on until it finds a free slot. Lookup repeats this sequence. Linear probing is a different design from Java HashMap.  
Both strategies keep distinct keys despite collisions. More collisions mean more checks. A good hash distribution and spare capacity help keep operations fast on average.

### Cost and limits

For a well-distributed hash table, get, put, containsKey and HashSet.contains are normally O(1) average per operation. A scan of n records using a constant number of these operations is O(n) average. Collisions and resizing matter; O(1) is not a worst-case promise.  
HashMap and HashSet do not guarantee iteration order. If the output must keep first-seen order, append accepted elements to a separate ArrayList as the input arrives. A grouped map may have any key order while each account's list keeps encounter order.

## 2. Java 21 map and set APIs

### Frequency counting

```java
Map<String, Integer> count = new HashMap<>();
count.put(word, count.getOrDefault(word, 0) + 1);
```

getOrDefault(key, fallback) returns the mapped value when the key exists, or the fallback when it does not. Use entrySet() to walk keys and counts together. Do not assume the entries appear alphabetically.  

```java
for (Map.Entry<String, Integer> entry : count.entrySet()) {
    System.out.println(entry.getKey() + ": " + entry.getValue());
}
```

### First-seen distinct values

```java
Set<String> seen = new HashSet<>();
List<String> ordered = new ArrayList<>();
if (seen.add(value)) ordered.add(value);
```

HashSet.add(value) returns false for a value already in the set. Append only on true. Iterating seen itself would not preserve encounter order.

### Create a list only for a new account

```java
Map<String, List<Transaction>> groups = new HashMap<>();
groups.computeIfAbsent(accountId, key -> new ArrayList<>()).add(tx);
```

computeIfAbsent evaluates the list-creation function when the key has no mapped value. It then returns the stored list. Use this to group accepted transactions, not to decide whether a transaction ID is an exact repeat.  
putIfAbsent(id, tx) returns the previous record if one exists, or null if it is the first mapping. A Java record generates field-based equals() and hashCode(). Compare the full Transaction record when an ID repeats.

## 3. Hand traces

### Frequency map

Input: A, B, A, C, B. Sorted for display after each input:  

```text
A → {A=1}
B → {A=1, B=1}
A → {A=2, B=1}
C → {A=2, B=1, C=1}
B → {A=2, B=2, C=1}
```

### Distinct values

Input: A, B, A, C, B. Calls to seen.add return true, true, false, true, false. The output list becomes \[A, B, C\], regardless of the set's iteration order.

### Transaction idempotency

Input in order: t1/A/500, t2/B/-100, t3/A/200, t1/A/500. After the first three items, byId holds t1, t2, t3 and groups hold A:\[t1,t3\], B:\[t2\]. The fourth is equal to the first record for t1, so both maps stay unchanged.  
A later t1/B/500 or t1/A/600 is a conflicting use of ID t1. Reject it with IllegalArgumentException. Never quietly group a conflicting record.

### Grouping invariant

After each accepted input, byId holds the first full record for each ID, and every account list contains only first records in original encounter order. An exact repeat changes nothing. This invariant supports the correctness explanation.

## 4. Spring MVC in one small drill

@RestController marks a class whose return values form HTTP response bodies. @GetMapping("/accounts/{accountId}") maps a GET route. @PathVariable reads the ID from the URL. Constructor injection passes AccountLookup into the controller.  

```java
@GetMapping("/accounts/{accountId}")
public String findAccountLabel(@PathVariable String accountId) {
    return lookup.findLabel(accountId);
}
```

@WebMvcTest(AccountController.class) loads a focused web-layer slice rather than the full application. @MockitoBean supplies a mock AccountLookup. MockMvc sends a simulated request through MVC mapping and checks status and body without a listening server.  

```java
mvc.perform(get("/accounts/A1"))
   .andExpect(status().isOk())
   .andExpect(content().string("Primary"));
```

This test checks the HTTP route and controller delegation. It does not check database access, persistence, or an external server. Do not add those concerns to today's 10-minute drill.

## 5. Explain aloud before coding

1. Why can different keys share a hash code but remain distinct?  
2. Why do equal keys require equal hash codes?  
3. Why is this batch grouping O(n) on average, not a strict worst-case bound?  
4. How does the two-map design handle a repeated transaction ID?  
5. What does an MVC slice test cover that a direct controller unit test does not?

## Sources and further detail

Princeton, Algorithms (4th ed.), §§3.4 Hash Tables and 3.5 Searching Applications: https://algs4.cs.princeton.edu/34hash/ and https://algs4.cs.princeton.edu/35applications/  
Oracle Java SE 21 API: HashMap, HashSet, Map, and Object equality contracts: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/HashMap.html  
Spring Boot 3.5, Testing Spring Boot Applications: https://docs.spring.io/spring-boot/3.5/reference/testing/spring-boot-applications.html
