package hospital.algorithms;

import java.util.Comparator;
import java.util.Objects;

/** In-place sorting entry points for arrays of non-null records. */
public final class RecordSorts {
    public enum Method {
        BUBBLE, SELECTION, INSERTION, MERGE, QUICK
    }

    private RecordSorts() {
    }

    public static <T> void sort(T[] records, Comparator<? super T> order, Method method) {
        Objects.requireNonNull(records, "records");
        Objects.requireNonNull(order, "order");
        Objects.requireNonNull(method, "method");
        switch (method) {
            case BUBBLE:
                bubble(records, order);
                break;
            case SELECTION:
                selection(records, order);
                break;
            case INSERTION:
                insertion(records, order);
                break;
            case MERGE:
                merge(records, records.clone(), 0, records.length, order);
                break;
            case QUICK:
                quick(records, 0, records.length - 1, order);
                break;
            default:
                throw new AssertionError(method);
        }
    }

    private static <T> void bubble(T[] records, Comparator<? super T> order) {
        for (int end = records.length - 1; end > 0; end--) {
            boolean swapped = false;
            for (int i = 0; i < end; i++) {
                if (order.compare(records[i], records[i + 1]) > 0) {
                    swap(records, i, i + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                return;
            }
        }
    }

    private static <T> void selection(T[] records, Comparator<? super T> order) {
        for (int start = 0; start < records.length - 1; start++) {
            int smallest = start;
            for (int i = start + 1; i < records.length; i++) {
                if (order.compare(records[i], records[smallest]) < 0) {
                    smallest = i;
                }
            }
            if (smallest != start) {
                swap(records, start, smallest);
            }
        }
    }

    private static <T> void insertion(T[] records, Comparator<? super T> order) {
        for (int i = 1; i < records.length; i++) {
            T record = records[i];
            int position = i;
            while (position > 0 && order.compare(records[position - 1], record) > 0) {
                records[position] = records[position - 1];
                position--;
            }
            records[position] = record;
        }
    }

    private static <T> void merge(T[] records, T[] buffer, int start, int end,
                                  Comparator<? super T> order) {
        if (end - start < 2) {
            return;
        }
        int middle = start + (end - start) / 2;
        merge(records, buffer, start, middle, order);
        merge(records, buffer, middle, end, order);
        System.arraycopy(records, start, buffer, start, end - start);
        int left = start;
        int right = middle;
        for (int output = start; output < end; output++) {
            if (left < middle && (right == end || order.compare(buffer[left], buffer[right]) <= 0)) {
                records[output] = buffer[left++];
            } else {
                records[output] = buffer[right++];
            }
        }
    }

    private static <T> void quick(T[] records, int start, int end, Comparator<? super T> order) {
        while (start < end) {
            T pivot = records[start + (end - start) / 2];
            int left = start;
            int right = end;
            while (left <= right) {
                while (order.compare(records[left], pivot) < 0) {
                    left++;
                }
                while (order.compare(records[right], pivot) > 0) {
                    right--;
                }
                if (left <= right) {
                    swap(records, left++, right--);
                }
            }

            // Recurse only on the smaller partition to bound stack use.
            if (right - start < end - left) {
                quick(records, start, right, order);
                start = left;
            } else {
                quick(records, left, end, order);
                end = right;
            }
        }
    }

    private static <T> void swap(T[] records, int first, int second) {
        T temporary = records[first];
        records[first] = records[second];
        records[second] = temporary;
    }
}
