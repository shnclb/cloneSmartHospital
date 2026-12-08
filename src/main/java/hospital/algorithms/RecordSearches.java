package hospital.algorithms;

import java.util.Objects;
import java.util.function.ToIntFunction;

/** Searches return a matching index, or -1 when the key is absent. */
public final class RecordSearches {
    private RecordSearches() {
    }

    public static <T> int sequential(T[] records, int id, ToIntFunction<? super T> idOf) {
        Objects.requireNonNull(records, "records");
        Objects.requireNonNull(idOf, "idOf");
        for (int i = 0; i < records.length; i++) {
            if (idOf.applyAsInt(records[i]) == id) {
                return i;
            }
        }
        return -1;
    }

    /** The input must already be sorted by ascending ID. */
    public static <T> int binaryIterative(T[] sorted, int id, ToIntFunction<? super T> idOf) {
        Objects.requireNonNull(sorted, "sorted");
        Objects.requireNonNull(idOf, "idOf");
        int low = 0;
        int high = sorted.length - 1;
        while (low <= high) {
            int middle = low + (high - low) / 2;
            int comparison = Integer.compare(idOf.applyAsInt(sorted[middle]), id);
            if (comparison == 0) {
                return middle;
            }
            if (comparison < 0) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return -1;
    }

    /** The input must already be sorted by ascending ID. */
    public static <T> int binaryRecursive(T[] sorted, int id, ToIntFunction<? super T> idOf) {
        Objects.requireNonNull(sorted, "sorted");
        Objects.requireNonNull(idOf, "idOf");
        return binaryRecursive(sorted, id, idOf, 0, sorted.length - 1);
    }

    private static <T> int binaryRecursive(T[] sorted, int id, ToIntFunction<? super T> idOf,
                                           int low, int high) {
        if (low > high) {
            return -1;
        }
        int middle = low + (high - low) / 2;
        int comparison = Integer.compare(idOf.applyAsInt(sorted[middle]), id);
        if (comparison == 0) {
            return middle;
        }
        if (comparison < 0) {
            return binaryRecursive(sorted, id, idOf, middle + 1, high);
        }
        return binaryRecursive(sorted, id, idOf, low, middle - 1);
    }
}
