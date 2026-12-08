package hospital.structures;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Append-only singly linked list. Iteration walks the nodes in insertion order. */
public final class VisitList<T> implements Iterable<T> {
    private static final class Node<T> {
        final T value;
        Node<T> next;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public int size() {
        return size;
    }

    public void append(T value) {
        Node<T> node = new Node<>(Objects.requireNonNull(value, "value"));
        if (tail == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    public T get(int index) {
        Objects.checkIndex(index, size);
        Node<T> node = head;
        for (int i = 0; i < index; i++) {
            node = node.next;
        }
        return node.value;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> next = head;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("End of visit history");
                }
                T value = next.value;
                next = next.next;
                return value;
            }
        };
    }
}
