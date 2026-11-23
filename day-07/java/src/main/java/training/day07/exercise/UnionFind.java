package training.day07.exercise;

/** Exercise: union by component size and full path compression. */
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
        // TODO: make each node its own parent; set its size to 1.
    }

    public int find(int node) {
        // TODO: reject invalid node indices; follow parent links to the root.
        //       Compress every visited node's path to that root.
        throw new UnsupportedOperationException("Implement find");
    }

    public boolean union(int a, int b) {
        // TODO: link the smaller component's root to the larger one's root.
        //       Return false if already connected; update size and component count.
        throw new UnsupportedOperationException("Implement union");
    }

    public boolean connected(int a, int b) {
        // TODO: compare representative roots.
        throw new UnsupportedOperationException("Implement connected");
    }

    public int componentSize(int node) {
        // TODO: return the size stored at the node's root.
        throw new UnsupportedOperationException("Implement componentSize");
    }

    public int components() {
        // TODO: return the current number of components.
        throw new UnsupportedOperationException("Implement components");
    }
}
