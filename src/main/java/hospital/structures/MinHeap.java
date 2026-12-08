package hospital.structures;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Binary min-heap stored in a resizable array. */
public final class MinHeap<T> {
    private final ArrayList<T> items = new ArrayList<>();
    private final Comparator<? super T> order;

    public MinHeap(Comparator<? super T> order) {
        this.order = Objects.requireNonNull(order, "order");
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void offer(T value) {
        Objects.requireNonNull(value, "value");
        int child = items.size();
        items.add(value);
        while (child > 0) {
            int parent = (child - 1) / 2;
            if (order.compare(value, items.get(parent)) >= 0) {
                break;
            }
            items.set(child, items.get(parent));
            child = parent;
        }
        items.set(child, value);
    }

    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        return items.get(0);
    }

    public T poll() {
        T minimum = peek();
        T last = items.remove(items.size() - 1);
        int size = items.size();
        if (size == 0) {
            return minimum;
        }

        int parent = 0;
        while (parent < size / 2) {
            int child = 2 * parent + 1;
            int right = child + 1;
            if (right < size && order.compare(items.get(right), items.get(child)) < 0) {
                child = right;
            }
            if (order.compare(last, items.get(child)) <= 0) {
                break;
            }
            items.set(parent, items.get(child));
            parent = child;
        }
        items.set(parent, last);
        return minimum;
    }
}
