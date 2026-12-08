package hospital;

final class SampleData {
    private SampleData() {
    }

    static void load(HospitalSimulator simulator) {
        enqueue(simulator, 104, "Morgan Sample", 5, Department.GENERAL_CARE);
        enqueue(simulator, 101, "Avery Sample", 2, Department.GENERAL_CARE);
        enqueue(simulator, 109, "Jordan Sample", 2, Department.GENERAL_CARE);
        enqueue(simulator, 103, "Riley Sample", 1, Department.GENERAL_CARE);
        enqueue(simulator, 107, "Casey Sample", 4, Department.GENERAL_CARE);

        enqueue(simulator, 102, "Taylor Sample", 4, Department.LAB);
        simulator.serveNext(Department.LAB);
        simulator.discharge(102, "Completed sample visit");

        simulator.register(106, "Frankie Sample");
        simulator.triage(106, 4);
        simulator.register(105, "Drew Sample");
    }

    private static void enqueue(HospitalSimulator simulator, int id, String name, int rank,
                                Department department) {
        simulator.register(id, name);
        simulator.triage(id, rank);
        simulator.route(id, department);
    }
}
