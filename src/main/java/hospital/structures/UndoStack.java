package hospital.structures;

import java.util.NoSuchElementException;
import java.util.Objects;

/** LIFO stack backed by singly linked nodes. */
public final class UndoStack<T> {
    private static final class Node<T> {
        final T value;
        final Node<T> next;

        Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<T> top;
    private int size;

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public void push(T value) {
        top = new Node<>(Objects.requireNonNull(value, "value"), top);
        size++;
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
        return top.value;
    }

    public T pop() {
        T value = peek();
        top = top.next;
        size--;
        return value;
    }
}
