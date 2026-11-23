package training.day06.exercise;

import java.util.List;
import java.util.Optional;

/** An ordinary, unbalanced BST. Complete the public methods and add recursive helpers. */
public final class BinarySearchTree {
    private Node root;
    private int count;

    private static final class Node {
        private final int key;
        private String value;
        private Node left;
        private Node right;

        private Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    public void put(int key, String value) {
        throw new UnsupportedOperationException("Implement put");
    }

    public Optional<String> get(int key) {
        throw new UnsupportedOperationException("Implement get");
    }

    public int size() {
        throw new UnsupportedOperationException("Implement size");
    }

    public List<Integer> keysInOrder() {
        throw new UnsupportedOperationException("Optional in-order traversal");
    }
}
