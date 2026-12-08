package hospital.structures;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Unbalanced binary search tree keyed by unique integer IDs. */
public final class IdTree<T> {
    private static final class Node<T> {
        final int id;
        final T value;
        Node<T> left;
        Node<T> right;

        Node(int id, T value) {
            this.id = id;
            this.value = value;
        }
    }

    private Node<T> root;
    private int size;

    public int size() {
        return size;
    }

    /** Returns false for a duplicate key and leaves the original value in place. */
    public boolean insert(int id, T value) {
        Objects.requireNonNull(value, "value");
        if (root == null) {
            root = new Node<>(id, value);
            size++;
            return true;
        }

        Node<T> node = root;
        while (true) {
            if (id == node.id) {
                return false;
            }
            if (id < node.id) {
                if (node.left == null) {
                    node.left = new Node<>(id, value);
                    break;
                }
                node = node.left;
            } else {
                if (node.right == null) {
                    node.right = new Node<>(id, value);
                    break;
                }
                node = node.right;
            }
        }
        size++;
        return true;
    }

    /** Returns null for a missing key. */
    public T find(int id) {
        Node<T> node = root;
        while (node != null) {
            if (id == node.id) {
                return node.value;
            }
            node = id < node.id ? node.left : node.right;
        }
        return null;
    }

    /** Returns a snapshot in ascending key order. */
    public List<T> valuesInOrder() {
        List<T> values = new ArrayList<>(size);
        UndoStack<Node<T>> pending = new UndoStack<>();
        Node<T> node = root;
        while (node != null || !pending.isEmpty()) {
            while (node != null) {
                pending.push(node);
                node = node.left;
            }
            node = pending.pop();
            values.add(node.value);
            node = node.right;
        }
        return values;
    }
}
