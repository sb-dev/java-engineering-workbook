package training.day02.solution;

import java.util.NoSuchElementException;

public class LinkedStack<T> {
    private Node<T> top;
    private int size;

    private static final class Node<T> {
        private final T value;
        private final Node<T> next;

        private Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }

    public void push(T value) {
        if (value == null) {
            throw new IllegalArgumentException("value must not be null");
        }
        top = new Node<>(value, top);
        size++;
    }

    public T pop() {
        T value = peek();
        top = top.next;
        size--;
        return value;
    }

    public T peek() {
        if (top == null) {
            throw new NoSuchElementException("stack is empty");
        }
        return top.value;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
