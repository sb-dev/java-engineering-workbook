package training.day06.solution;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Unbalanced key/value BST. Each recursive put returns its updated subtree root. */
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
        if (value == null) {
            throw new IllegalArgumentException("value must not be null");
        }
        root = put(root, key, value);
    }

    private Node put(Node node, int key, String value) {
        if (node == null) {
            count++;
            return new Node(key, value);
        }
        if (key < node.key) {
            node.left = put(node.left, key, value);
        } else if (key > node.key) {
            node.right = put(node.right, key, value);
        } else {
            node.value = value;
        }
        return node;
    }

    public Optional<String> get(int key) {
        return get(root, key);
    }

    private Optional<String> get(Node node, int key) {
        if (node == null) {
            return Optional.empty();
        }
        if (key < node.key) {
            return get(node.left, key);
        }
        if (key > node.key) {
            return get(node.right, key);
        }
        return Optional.of(node.value);
    }

    public int size() {
        return count;
    }

    public List<Integer> keysInOrder() {
        List<Integer> keys = new ArrayList<>(count);
        appendInOrder(root, keys);
        return keys;
    }

    private void appendInOrder(Node node, List<Integer> keys) {
        if (node == null) {
            return;
        }
        appendInOrder(node.left, keys);
        keys.add(node.key);
        appendInOrder(node.right, keys);
    }
}
