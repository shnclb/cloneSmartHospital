package hospital;

public final class AllTests {
    private AllTests() {
    }

    public static void main(String[] args) {
        StructureTests.run();
        System.out.println("PASS custom linked list, stack, queue, heap, and BST");
        AlgorithmTests.run();
        System.out.println("PASS five sorts, three searches, BFS, DFS, and shortest routes");
        WorkflowTests.run();
        System.out.println("PASS hospital workflow, routing heuristic, and console menu");
        System.out.println("All test groups passed (" + Checks.count() + " checks).");
    }
}
