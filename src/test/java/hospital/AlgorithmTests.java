package hospital;

import hospital.algorithms.RecordSearches;
import hospital.algorithms.RecordSorts;
import hospital.graph.DepartmentGraph;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static hospital.Checks.equal;
import static hospital.Checks.throwsType;

final class AlgorithmTests {
    private static final Comparator<Integer> NATURAL = Comparator.naturalOrder();

    private AlgorithmTests() {
    }

    static void run() {
        sorts();
        searches();
        graph();
    }

    private static void sorts() {
        for (RecordSorts.Method method : RecordSorts.Method.values()) {
            compareSort(method, new Integer[0], NATURAL);
            compareSort(method, new Integer[]{1}, NATURAL);
            compareSort(method, new Integer[]{1, 2, 3, 4, 5}, NATURAL);
            compareSort(method, new Integer[]{5, 4, 3, 2, 1}, NATURAL);
            compareSort(method, new Integer[]{7, 7, 7, 7, 7}, NATURAL);
            compareSort(method, new Integer[]{3, 0, 3, -2, 9, -1}, Comparator.reverseOrder());

            Random random = new Random(841L);
            for (int size = 2; size < 70; size++) {
                Integer[] values = new Integer[size];
                Arrays.setAll(values, index -> random.nextInt(11) - 5);
                compareSort(method, values, NATURAL);
            }
            throwsType(NullPointerException.class, () -> RecordSorts.sort(null, NATURAL, method));
            throwsType(NullPointerException.class, () -> RecordSorts.sort(new Integer[0], null, method));
        }
        throwsType(NullPointerException.class, () -> RecordSorts.sort(new Integer[0], NATURAL, null));

        Comparator<String> byFirstLetter = Comparator.comparingInt(value -> value.charAt(0));
        for (RecordSorts.Method stable : List.of(RecordSorts.Method.BUBBLE,
            RecordSorts.Method.INSERTION, RecordSorts.Method.MERGE)) {
            String[] values = {"b1", "a1", "b2", "a2"};
            RecordSorts.sort(values, byFirstLetter, stable);
            equal(List.of("a1", "a2", "b1", "b2"), Arrays.asList(values));
        }

        Integer[] large = new Integer[20_000];
        Arrays.setAll(large, index -> large.length - index);
        compareSort(RecordSorts.Method.QUICK, large, NATURAL);
    }

    private static void compareSort(RecordSorts.Method method, Integer[] input, Comparator<Integer> order) {
        Integer[] expected = input.clone();
        Integer[] actual = input.clone();
        Arrays.sort(expected, order);
        RecordSorts.sort(actual, order, method);
        equal(-1, Arrays.mismatch(expected, actual));
    }

    private static void searches() {
        Integer[] unsorted = {8, 4, -1, 2, 4};
        equal(0, RecordSearches.sequential(unsorted, 8, Integer::intValue));
        equal(1, RecordSearches.sequential(unsorted, 4, Integer::intValue));
        equal(3, RecordSearches.sequential(unsorted, 2, Integer::intValue));
        equal(-1, RecordSearches.sequential(unsorted, 10, Integer::intValue));
        equal(-1, RecordSearches.sequential(new Integer[0], 8, Integer::intValue));
        equal(0, RecordSearches.sequential(new Integer[]{8}, 8, Integer::intValue));

        Integer[] sorted = {Integer.MIN_VALUE, -1, 2, 4, 8, Integer.MAX_VALUE};
        for (int i = 0; i < sorted.length; i++) {
            equal(i, RecordSearches.binaryIterative(sorted, sorted[i], Integer::intValue));
            equal(i, RecordSearches.binaryRecursive(sorted, sorted[i], Integer::intValue));
        }
        equal(-1, RecordSearches.binaryIterative(sorted, 3, Integer::intValue));
        equal(-1, RecordSearches.binaryRecursive(sorted, 3, Integer::intValue));
        Integer[] one = {8};
        equal(0, RecordSearches.binaryIterative(one, 8, Integer::intValue));
        equal(0, RecordSearches.binaryRecursive(one, 8, Integer::intValue));
        equal(-1, RecordSearches.binaryIterative(one, 7, Integer::intValue));
        equal(-1, RecordSearches.binaryRecursive(one, 9, Integer::intValue));
        equal(-1, RecordSearches.binaryIterative(new Integer[0], 8, Integer::intValue));
        equal(-1, RecordSearches.binaryRecursive(new Integer[0], 8, Integer::intValue));
        Integer[] duplicates = {1, 1, 1, 2};
        equal(1, duplicates[RecordSearches.binaryIterative(duplicates, 1, Integer::intValue)]);
        equal(1, duplicates[RecordSearches.binaryRecursive(duplicates, 1, Integer::intValue)]);

        throwsType(NullPointerException.class, () -> RecordSearches.sequential(null, 0, Integer::intValue));
        throwsType(NullPointerException.class, () -> RecordSearches.binaryIterative(null, 0, Integer::intValue));
        throwsType(NullPointerException.class, () -> RecordSearches.binaryRecursive(null, 0, Integer::intValue));
        throwsType(NullPointerException.class, () -> RecordSearches.sequential(unsorted, 0, null));
        throwsType(NullPointerException.class, () -> RecordSearches.binaryIterative(sorted, 0, null));
        throwsType(NullPointerException.class, () -> RecordSearches.binaryRecursive(sorted, 0, null));
    }

    private static void graph() {
        DepartmentGraph<String> graph = new DepartmentGraph<>();
        throwsType(IllegalArgumentException.class, () -> graph.breadthFirst("A"));
        throwsType(IllegalArgumentException.class, () -> graph.depthFirst("A"));
        for (String department : List.of("A", "B", "C", "D", "E")) {
            graph.addDepartment(department);
        }
        graph.connect("A", "B");
        graph.connect("A", "C");
        graph.connect("B", "D");
        graph.connect("D", "C");
        graph.connect("B", "A");
        graph.addDepartment("B");
        equal(List.of("A", "B", "C", "D"), graph.breadthFirst("A"));
        equal(List.of("A", "B", "D", "C"), graph.depthFirst("A"));
        equal(List.of("A", "B", "D"), graph.shortestRoute("A", "D"));
        equal(List.of("B", "A"), graph.shortestRoute("B", "A"));
        equal(List.of("E"), graph.breadthFirst("E"));
        equal(List.of("E"), graph.depthFirst("E"));
        equal(List.of("E"), graph.shortestRoute("E", "E"));
        equal(List.of(), graph.shortestRoute("A", "E"));
        throwsType(IllegalArgumentException.class, () -> graph.connect("A", "A"));
        throwsType(IllegalArgumentException.class, () -> graph.connect("X", "B"));
        throwsType(IllegalArgumentException.class, () -> graph.shortestRoute("A", "X"));
        throwsType(IllegalArgumentException.class, () -> graph.shortestRoute("X", "A"));
        throwsType(NullPointerException.class, () -> graph.addDepartment(null));
    }
}
