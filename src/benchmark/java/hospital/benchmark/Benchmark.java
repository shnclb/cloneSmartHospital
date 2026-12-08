package hospital.benchmark;

import hospital.algorithms.RecordSearches;
import hospital.algorithms.RecordSorts;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Random;

public final class Benchmark {
    private static final int[] SIZES = {256, 1024, 4096};
    private static final int WARMUP = 6;
    private static final int TRIALS = 9;
    private static final int QUERY_COUNT = 2048;
    private static final long SEED = 271828L;
    private static final Comparator<Integer> BY_ID = Comparator.naturalOrder();
    private static final RecordSorts.Method[] SORTS = RecordSorts.Method.values();

    private enum Search {
        SEQUENTIAL, BINARY_ITERATIVE, BINARY_RECURSIVE;

        int index(Integer[] records, int id) {
            switch (this) {
                case SEQUENTIAL:
                    return RecordSearches.sequential(records, id, Integer::intValue);
                case BINARY_ITERATIVE:
                    return RecordSearches.binaryIterative(records, id, Integer::intValue);
                case BINARY_RECURSIVE:
                    return RecordSearches.binaryRecursive(records, id, Integer::intValue);
                default:
                    throw new AssertionError(this);
            }
        }
    }

    private Benchmark() {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        System.out.printf("JDK %s (%s) | %s %s (%s) | %d JVM-visible CPUs%n",
            System.getProperty("java.version"), System.getProperty("java.vendor"),
            System.getProperty("os.name"), System.getProperty("os.version"),
            System.getProperty("os.arch"), Runtime.getRuntime().availableProcessors());
        System.out.printf("Sizes: %s | seed: %d | %d warm-up rounds at largest size | %d trials per size%n",
            Arrays.toString(SIZES), SEED, WARMUP, TRIALS);
        System.out.printf("Data: shuffled unique even IDs; %d queries (50%% hits).%n", QUERY_COUNT);

        Dataset largest = new Dataset(SIZES[SIZES.length - 1]);
        measureSorts(largest, WARMUP);
        measureSearches(largest, WARMUP);
        for (int size : SIZES) {
            Dataset dataset = new Dataset(size);
            long[][] sortTimes = measureSorts(dataset, TRIALS);
            long[][] searchTimes = measureSearches(dataset, TRIALS);

            System.out.printf("%nRecords: %d%n", size);
            for (int i = 0; i < SORTS.length; i++) {
                System.out.printf("  %-17s %12.3f us/sort%n", SORTS[i], median(sortTimes[i]) / 1_000.0);
            }
            for (Search method : Search.values()) {
                System.out.printf("  %-17s %12.2f ns/query%n", method,
                    median(searchTimes[method.ordinal()]) / (double) QUERY_COUNT);
            }
        }
    }

    private static long[][] measureSorts(Dataset dataset, int trials) {
        long[][] times = new long[SORTS.length][trials];
        for (int trial = 0; trial < trials; trial++) {
            for (int offset = 0; offset < SORTS.length; offset++) {
                int method = (offset + trial) % SORTS.length;
                Integer[] copy = dataset.shuffled.clone();
                long start = System.nanoTime();
                RecordSorts.sort(copy, BY_ID, SORTS[method]);
                times[method][trial] = System.nanoTime() - start;
                if (!Arrays.equals(copy, dataset.sorted)) {
                    throw new AssertionError("Wrong output from " + SORTS[method]);
                }
            }
        }
        return times;
    }

    private static long[][] measureSearches(Dataset dataset, int trials) {
        Search[] methods = Search.values();
        long[][] times = new long[methods.length][trials];
        for (int trial = 0; trial < trials; trial++) {
            for (int offset = 0; offset < methods.length; offset++) {
                int index = (offset + trial) % methods.length;
                Search method = methods[index];
                Integer[] input = method == Search.SEQUENTIAL ? dataset.shuffled : dataset.sorted;
                long checksum = 0;
                long start = System.nanoTime();
                for (int query : dataset.queries) {
                    int match = method.index(input, query);
                    checksum += match < 0 ? -1 : input[match];
                }
                times[index][trial] = System.nanoTime() - start;
                if (checksum != dataset.expectedChecksum) {
                    throw new AssertionError("Wrong batch result from " + method);
                }
            }
        }
        return times;
    }

    private static long median(long[] values) {
        Arrays.sort(values);
        return values[values.length / 2];
    }

    private static final class Dataset {
        final Integer[] sorted;
        final Integer[] shuffled;
        final int[] queries = new int[QUERY_COUNT];
        final long expectedChecksum;

        Dataset(int size) {
            Random random = new Random(SEED + size);
            sorted = new Integer[size];
            for (int i = 0; i < size; i++) {
                sorted[i] = 2 * (i + 1);
            }
            shuffled = sorted.clone();
            for (int i = size - 1; i > 0; i--) {
                int other = random.nextInt(i + 1);
                Integer temporary = shuffled[i];
                shuffled[i] = shuffled[other];
                shuffled[other] = temporary;
            }

            long checksum = 0;
            for (int i = 0; i < queries.length; i += 2) {
                queries[i] = sorted[random.nextInt(size)];
                queries[i + 1] = 2 * random.nextInt(size) + 1;
                checksum += queries[i] - 1L;
            }
            expectedChecksum = checksum;
        }
    }
}
