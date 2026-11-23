package training.day06.exercise;

/** A small recursion drill. Complete only countNodes. */
public final class RecursionWarmups {
    private RecursionWarmups() {}

    public static final class Node {
        public final int value;
        public Node left;
        public Node right;

        public Node(int value) {
            this.value = value;
        }
    }

    public static int countNodes(Node root) {
        throw new UnsupportedOperationException("Implement countNodes");
    }
}
