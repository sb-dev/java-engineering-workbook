package training.day06.solution;

/** Independent reference implementation. Open after your attempt. */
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
        if (root == null) {
            return 0;
        }
        return 1 + countNodes(root.left) + countNodes(root.right);
    }
}
