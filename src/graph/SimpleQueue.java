package graph;
import java.util.NoSuchElementException;

/**
 * SimpleQueue.java
 * A small custom FIFO queue (singly linked nodes) used by BFS in HospitalGraph.
 * No java.util.Queue / ArrayDeque is used.
 *
 * Swap this for Person B's RoutineQueue later if theirs is generic.
 */

public class SimpleQueue<T> {

    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;  // front: where items leave
    private Node<T> tail;  // back: where items join
    private int size;

    /** Add an item to the back. O(1) */
    public void enqueue(T item) {
        Node<T> node = new Node<>(item);
        if (tail == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** Remove and return the front item. O(1) */
    public T dequeue() {
        if (head == null) {
            throw new NoSuchElementException("Queue is empty.");
        }
        T item = head.data;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return item;
    }

    /** Look at the front item without removing it. O(1) */
    public T peek() {
        if (head == null) {
            throw new NoSuchElementException("Queue is empty.");
        }
        return head.data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
