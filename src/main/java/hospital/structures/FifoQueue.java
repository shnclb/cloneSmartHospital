package hospital.structures;

import java.util.NoSuchElementException;
import java.util.Objects;

/** FIFO queue backed by singly linked nodes with front and back pointers. */
public final class FifoQueue<T> {
    private static final class Node<T> {
        final T value;
        Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> front;
    private Node<T> back;
    private int size;

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public void offer(T value) {
        Node<T> node = new Node<>(Objects.requireNonNull(value, "value"));
        if (isEmpty()) {
            front = node;
        } else {
            back.next = node;
        }
        back = node;
        size++;
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }
        return front.value;
    }

    public T poll() {
        T value = peek();
        front = front.next;
        if (front == null) {
            back = null;
        }
        size--;
        return value;
    }
}
