# Day 7 solutions

**Java**  
[ArrayWarmups](java/src/main/java/training/day07/solution/ArrayWarmups.java) · [ConnectionProcessor](java/src/main/java/training/day07/solution/ConnectionProcessor.java) · [UnionFind](java/src/main/java/training/day07/solution/UnionFind.java)

**Spring**  
[ReconciliationProperties](spring/src/main/java/training/day07/spring/solution/ReconciliationProperties.java) · [ReferenceConfiguration](spring/src/main/java/training/day07/spring/solution/ReferenceConfiguration.java)

## Initialise one component per node

`ArrayWarmups.initializeParents(n)` sets `parent[i] = i`. A freshly allocated integer array contains zeros, so leaving it untouched would give every nonzero node the same parent. `countMatches` scans the array once and increments only on equality. It returns zero for an empty array.

`UnionFind` also sets each root’s size to one and starts the component count at n. Only the size stored at a root describes a whole component. `componentSize(node)` therefore reads `size[find(node)]`.

## Connect components efficiently

`find` first walks from the node to a root. Its second walk saves each old parent before redirecting the node to the root. On the path 3 → 2 → 0, both 3 and 2 then point to 0. Connectivity and sizes stay the same.

`union` finds both roots. Equal roots return false and leave the count unchanged. Otherwise it attaches the smaller root to the larger, adds their sizes, and reduces the count by one. With weighting alone, the component containing a node at least doubles each time that node’s depth increases. Path compression shortens future searches. For n nodes the arrays use O(n) space. After O(n) initialisation, operations take O(α(n)) amortised time, where α grows extremely slowly.

## Report every event

| Connection | Change | Components left (start with 6) |
| --- | --- | ---: |
| (0, 1) | Join two singletons | 5 |
| (2, 3) | Join two singletons | 4 |
| (1, 2) | Join the two pairs | 3 |
| (4, 4) | Same component | 3 |
| (3, 5) | Attach node 5 | 2 |

`componentCounts` appends after every event. The fourth event still contributes a result. `firstFullyConnected` instead returns the zero-based index as soon as one component remains. In this example it returns empty because node 4 stays separate. Appending (4, 0) would return index 5. An empty or single-node network has no event that first connects it.

## Bind configuration and test the resulting policy

`@ConfigurationProperties` binds the two `reconciliation` properties to a record. `@EnableConfigurationProperties` registers that record. The bean method receives it and passes its values to `ReconciliationPolicy`. The exercise and reference configurations have different profiles so each test can select its own configuration.

With `max-attempts=3` and `timeout=2s`, check the bound integer and `Duration.ofSeconds(2)`. Then call the policy: two failures allow a retry, three do not. The first assertions check binding. The second pair checks that the registered policy uses the bound limit.

## Run the reference checks

From this day’s `java/` or `spring/` folder, run:

```sh
./mvnw -Dtest='*ReferenceCheck' test
```

Run `./mvnw test` separately for the setup tests and your own exercise tests.
