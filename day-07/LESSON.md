# Day 07 — Union-Find and Connectivity

## Princeton Algorithms §1.5 · Java 21 · Spring Boot configuration and integration tests

Goal: implement connected-component tracking, explain weighting and path compression, and test Spring-managed configuration.

## 1. Java essentials: arrays and mutable state

An int\[\] stores a fixed number of integers. New int-array entries begin at zero. Use an index loop to set each position. A constructor prepares an object's state before methods use it.

```java
int[] parent = new int[n];
int[] size = new int[n];
for (int i = 0; i < n; i++) {
    parent[i] = i;
    size[i] = 1;
}
```

Each node starts as its own parent. Each component initially contains one node. Keep these arrays private because callers must not change parent links directly. Validate the requested size before allocating: a negative size is invalid. For node access, reject an index outside \[0, n).

A for-loop is useful for initialization. A while-loop is useful when you do not know how many parent links you must follow. The condition root \!= parent\[root\] means the current node is not yet a root.

## 2. What a connected component means

Treat each node as a vertex in an undirected network. Connecting 0–1 and 1–2 makes 0 and 2 connected, even if they have no direct edge. A connected component is the set of nodes reachable from one another through connections. Union-Find maintains these groups when new connections arrive.

Its three main operations are find(node), union(a, b), and connected(a, b). find returns a representative root of the group. union merges groups. connected compares roots. The representative is an internal label; it does not have to be the smallest node.

## 3. From Quick-Find to weighted Union-Find

Quick-Find stores one component label per node. Finding the label is fast, but union may scan and relabel the whole array: O(n).

Quick-Union stores a parent link per node. A root points to itself. Finding a root follows a chain of links. Union connects one root to another. Without care, these trees can become chains, so a find may take O(n).

Weighted Union-Find limits tree height. Keep size\[root\] for each component. When roots differ, attach the smaller component's root to the larger component's root. Update the larger root's size. This makes the height O(log n) before path compression.

A union is a no-op when both inputs already have the same root. Return false and do not reduce the component count. A self-connection is also a no-op.

## 4. Worked trace: union by size

Start with six nodes. Parent links are \[0, 1, 2, 3, 4, 5\], sizes are \[1, 1, 1, 1, 1, 1\], and components \= 6. For ties, choose the first argument's root as the new root in this worked example. Other valid implementations can choose differently.

union(0, 1): set parent\[1\] \= 0 and size\[0\] \= 2. Components \= 5\.

union(2, 3): set parent\[3\] \= 2 and size\[2\] \= 2. Components \= 4\.

union(1, 2): find(1) \= 0; find(2) \= 2. The sizes tie. Set parent\[2\] \= 0 and size\[0\] \= 4. Components \= 3\.

union(4, 4): both roots are 4. No merge. Components stays 3\.

union(3, 5): find(3) follows 3 → 2 → 0. Root 0 has four nodes; root 5 has one. Set parent\[5\] \= 0 and size\[0\] \= 5. Components \= 2\.

After these events, the component counts are \[5, 4, 3, 3, 2\]. Every event produces one result, including events that do not merge groups.

## 5. Path compression

Path compression changes links during find so later searches are shorter. First follow parent links until you reach the root. Then walk the same path again and set every visited node's parent directly to that root.

```java
int root = node;
while (root != parent[root]) root = parent[root];
int current = node;
while (current != root) {
    int next = parent[current];
    parent[current] = root;
    current = next;
}
```

Example: before find(3), the path is 3 → 2 → 0. After it, parent\[3\] becomes 0. The members of the component do not change, only the path used to reach the root. Always save the old next link before overwriting it.

With union by size and path compression, a sequence of operations has O(α(n)) amortised time per operation, where α is the inverse Ackermann function and grows extremely slowly. Amortised means the average cost across a series of operations. Initialising n nodes takes O(n) time and space. Component size is stored at roots; do not use stale sizes at child nodes.

## 6. When to use Union-Find

Use Union-Find when connections only accumulate and you need connectivity, component sizes, or component counts. For example, decide when all services in an undirected dependency grouping become connected. Union-Find does not return the path between two nodes. It also does not efficiently support arbitrary edge deletion. Use graph search (BFS or DFS) when you need a path or must rebuild connectivity after deletions.

Interview checks: What does union return for a repeated edge? Why must union compare roots rather than original nodes? Which parent links change during find? Why does the number of components never increase when only new edges arrive?

## 7. Spring Boot: bind configuration into a record

A configuration property lets an application change behavior without changing its source code. The exercise uses reconciliation.max-attempts=3 and reconciliation.timeout=2s in application.properties.

```java
@ConfigurationProperties(prefix = "reconciliation")
public record ReconciliationProperties(
    int maxAttempts, Duration timeout) {}
```

Spring Boot can bind those values to a record: maxAttempts becomes 3; timeout becomes Duration.ofSeconds(2). Java records supply a constructor and accessor methods. A record with one constructor does not need @ConstructorBinding.

```java
@Configuration(proxyBeanMethods = false)
@Profile("exercise")
@EnableConfigurationProperties(ReconciliationProperties.class)
class ExerciseConfiguration {
    @Bean
    ReconciliationPolicy policy(ReconciliationProperties p) {
        return new ReconciliationPolicy(p.maxAttempts(), p.timeout());
    }
}
```

@EnableConfigurationProperties registers the record for binding. @Bean registers the policy in the application context so another class or test can inject it. The project uses the exercise Spring profile for your work and a separate reference profile for the completed solution.

An @SpringBootTest loads a Spring application context. Use @ActiveProfiles("exercise") to select your configuration. Autowire ReconciliationProperties and ReconciliationPolicy. Verify the bound values and that the policy allows a retry after two failed attempts but not after three.

The supplied policy code is already complete. Your work is the annotations, bean registration, and test assertions. No database or HTTP server is needed. A passing reference test only checks the independent reference configuration; it does not test your exercise.

## 8. Check understanding aloud

Explain what a root represents and why a specific root number is not part of the public contract.

Explain how weighted union changes size\[root\] and component counts.

Trace find(3) on 3 → 2 → 0 before and after compression.

Explain why Union-Find is better than sorting pairs for incremental connectivity.

State what a SpringBootTest verifies that a direct constructor test does not.

## Sources — optional follow-up

Princeton §1.5 Union-Find: https://algs4.cs.princeton.edu/15uf/

Java 21 arrays and language basics: https://docs.oracle.com/javase/specs/jls/se21/html/jls-10.html

Spring Boot configuration properties: https://docs.spring.io/spring-boot/3.5/reference/features/external-config.html

Spring Boot testing: https://docs.spring.io/spring-boot/3.5/reference/testing/spring-boot-applications.html
