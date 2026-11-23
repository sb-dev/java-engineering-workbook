# Day 7 — Progressive hints

Open one level at a time. Run your own tests after each hint.

## 1. Arrays and loops

**Level 1.** The initial parent of node `i` is `i` itself.

**Level 2.** Use `new int[n]`. Iterate indices `0` to `n - 1`. Count matches with a separate counter.

**Level 3.** Validate before allocating; then use `for (int i = 0; i < n; i++) parents[i] = i;`.

## 2. Finding roots and compressing paths

**Level 1.** Each node points to another node or to itself. A self-parent is a root.

**Level 2.** Follow parent links to find the root. Then walk the path again to update every visited parent link.

**Level 3.** First loop: `while (root != parent[root]) root = parent[root];`. Second loop: save `next = parent[current]`, set `parent[current] = root`, then visit `next`.

## 3. Weighted union and component sizes

**Level 1.** Compare component roots, not the original nodes.

**Level 2.** If the roots match, return `false`. Otherwise link the smaller root to the larger one and update the larger root's stored size.

**Level 3.** Update `parent[smallRoot]`, add `size[smallRoot]` to `size[largeRoot]`, decrement the component count, and return `true`.

## 4. Connection event processing

**Level 1.** Each connection changes the component count by either zero or one.

**Level 2.** Create one `UnionFind`. For every event, call `union` and record `components()`.

**Level 3.** Validate the list and each entry. Append the count even if `union()` returns `false`. Return a new `ArrayList<Integer>`.

## 5. Spring binding and test

**Level 1.** A record needs an annotation that names the configuration prefix. It must also be registered as a bindable properties type.

**Level 2.** Add `@ConfigurationProperties` to the record and `@EnableConfigurationProperties` to the profile-scoped configuration. Create a `@Bean` from the bound values.

**Level 3.** In a test with `@ActiveProfiles("exercise")`, use `@SpringBootTest(classes = Day07Application.class)` and `@Autowired` for both the record and `ReconciliationPolicy`. Assert `Duration.ofSeconds(2)` and the retry boundary at 3.

## Optional extension

Track the zero-based event index while processing. As soon as `components()` becomes `1`, return that index. `0` and `1` nodes are already connected before the event stream.
