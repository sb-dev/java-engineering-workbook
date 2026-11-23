package training.day07.solution;

/** Weighted quick-union with full path compression. */
public final class UnionFind {
    private final int[] parent;
    private final int[] size;
    private int components;

    public UnionFind(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be non-negative");
        }
        parent = new int[n];
        size = new int[n];
        components = n;
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
    }

    public int find(int node) {
        validate(node);
        int root = node;
        while (root != parent[root]) {
            root = parent[root];
        }
        // Compress all nodes on the visited path.
        int current = node;
        while (current != root) {
            int next = parent[current];
            parent[current] = root;
            current = next;
        }
        return root;
    }

    public boolean union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return false;
        }
        if (size[rootA] < size[rootB]) {
            parent[rootA] = rootB;
            size[rootB] += size[rootA];
        } else {
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
        components--;
        return true;
    }

    public boolean connected(int a, int b) {
        return find(a) == find(b);
    }

    public int componentSize(int node) {
        return size[find(node)];
    }

    public int components() {
        return components;
    }

    private void validate(int node) {
        if (node < 0 || node >= parent.length) {
            throw new IndexOutOfBoundsException("Invalid node: " + node);
        }
    }
}
