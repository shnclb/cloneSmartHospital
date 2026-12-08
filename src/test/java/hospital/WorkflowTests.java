package hospital;

import hospital.algorithms.RecordSorts;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static hospital.Checks.contains;
import static hospital.Checks.equal;
import static hospital.Checks.throwsType;

final class WorkflowTests {
    private WorkflowTests() {
    }

    static void run() {
        waitingAndTransfers();
        recordsAndUndo();
        heuristic();
        console();
    }

    private static void waitingAndTransfers() {
        HospitalSimulator simulator = new HospitalSimulator();
        equal(null, simulator.serveNext(Department.GENERAL_CARE));
        equal(List.of(), simulator.priorityPreview());
        equal(List.of(), simulator.discharges());
        throwsType(IllegalArgumentException.class, () -> simulator.serveNext(Department.REGISTRATION));

        enqueue(simulator, 5, 5, Department.GENERAL_CARE);
        enqueue(simulator, 2, 2, Department.GENERAL_CARE);
        enqueue(simulator, 4, 4, Department.GENERAL_CARE);
        enqueue(simulator, 7, 2, Department.GENERAL_CARE);
        enqueue(simulator, 1, 1, Department.GENERAL_CARE);
        enqueue(simulator, 9, 1, Department.LAB);
        equal(List.of(1, 9, 2, 7), ids(simulator.priorityPreview()));
        equal(List.of(1, 9, 2, 7), ids(simulator.priorityPreview()));
        equal(3, simulator.priorityCount(Department.GENERAL_CARE));
        equal(2, simulator.routineCount(Department.GENERAL_CARE));
        throwsType(IllegalStateException.class, () -> simulator.discharge(1, "Still waiting"));
        throwsType(IllegalStateException.class, () -> simulator.route(1, Department.LAB));
        throwsType(IllegalStateException.class, () -> simulator.triage(1, 5));

        equal(1, simulator.serveNext(Department.GENERAL_CARE).id);
        equal(2, simulator.serveNext(Department.GENERAL_CARE).id);
        equal(7, simulator.serveNext(Department.GENERAL_CARE).id);
        equal(5, simulator.serveNext(Department.GENERAL_CARE).id);
        equal(4, simulator.serveNext(Department.GENERAL_CARE).id);
        equal(null, simulator.serveNext(Department.GENERAL_CARE));
        equal(List.of(9), ids(simulator.priorityPreview()));
        throwsType(IllegalArgumentException.class, () -> simulator.route(1, Department.GENERAL_CARE));
        throwsType(IllegalArgumentException.class, () -> simulator.route(1, Department.REGISTRATION));
        equal(List.of(Department.GENERAL_CARE, Department.LAB), simulator.route(1, Department.LAB));
        equal(9, simulator.serveNext(Department.LAB).id);
        equal(1, simulator.serveNext(Department.LAB).id);
        throwsType(IllegalArgumentException.class, () -> simulator.discharge(1, " "));
        HospitalSimulator.Discharge discharge = simulator.discharge(1, "Visit complete");
        equal(Department.LAB, discharge.department);
        equal("Visit complete", discharge.note);
        equal(1, discharge.visit);
        equal(List.of(discharge), simulator.discharges());
        throwsType(IllegalStateException.class, () -> simulator.discharge(1, "Duplicate discharge"));
        simulator.rename(1, "Changed after discharge");
        equal("Sample 1", discharge.name);

        Patient returning = simulator.readmit(1);
        equal(2, returning.visit);
        equal(0, returning.rank);
        equal(Patient.Status.REGISTERED, returning.status);
        equal(Department.REGISTRATION, returning.location);
        equal("Visit 2 | Registered at Registration", returning.history.get(returning.history.size() - 1));
        equal(List.of(discharge), simulator.discharges());
        throwsType(IllegalStateException.class, () -> simulator.readmit(1));
        throwsType(IllegalStateException.class, () -> simulator.route(1, Department.LAB));
        throwsType(IllegalArgumentException.class, () -> simulator.triage(1, 0));
        throwsType(IllegalArgumentException.class, () -> simulator.triage(1, 6));
        equal(Patient.Status.REGISTERED, returning.status);
    }

    private static void recordsAndUndo() {
        HospitalSimulator simulator = new HospitalSimulator();
        equal(0, simulator.report(RecordSorts.Method.MERGE, false).length);
        equal(false, simulator.undoAdminChange());
        throwsType(IllegalArgumentException.class, () -> simulator.register(0, "Invalid ID"));
        throwsType(IllegalArgumentException.class, () -> simulator.register(99, " "));
        throwsType(IllegalArgumentException.class, () -> simulator.readmit(99));
        Patient first = simulator.register(30, "  Zoe Sample  ");
        simulator.register(10, "Alex Sample");
        simulator.register(20, "alex sample");
        simulator.register(5, "Ben Sample");
        equal("Zoe Sample", first.name);
        throwsType(IllegalArgumentException.class, () -> simulator.register(30, "Duplicate"));
        throwsType(IllegalArgumentException.class, () -> simulator.rename(30, " "));
        throwsType(IllegalArgumentException.class, () -> simulator.updateAdminNote(30, null));

        for (HospitalSimulator.SearchMethod method : HospitalSimulator.SearchMethod.values()) {
            equal(first, simulator.find(30, method));
            equal(null, simulator.find(999, method));
            throwsType(IllegalArgumentException.class, () -> simulator.find(-1, method));
        }
        for (RecordSorts.Method method : RecordSorts.Method.values()) {
            equal(List.of(5, 10, 20, 30), ids(Arrays.asList(simulator.report(method, false))));
            equal(List.of(10, 20, 5, 30), ids(Arrays.asList(simulator.report(method, true))));
        }

        simulator.rename(30, "Zoe Corrected");
        simulator.updateAdminNote(30, "First note");
        simulator.updateAdminNote(30, "Second note");
        equal("Zoe Corrected", first.name);
        equal("Second note", first.administrativeNote);
        equal(true, simulator.undoAdminChange());
        equal("First note", first.administrativeNote);
        equal(true, simulator.undoAdminChange());
        equal("", first.administrativeNote);
        equal(true, simulator.undoAdminChange());
        equal("Zoe Sample", first.name);
        equal(false, simulator.undoAdminChange());
        equal("Visit 1 | Undid administrative name change; name restored to Zoe Sample",
            first.history.get(first.history.size() - 1));
    }

    private static void heuristic() {
        HospitalSimulator simulator = new HospitalSimulator();
        simulator.register(10, "Routine Sample");
        throwsType(IllegalStateException.class, () -> simulator.recommendRoutine(10));
        simulator.triage(10, 4);
        HospitalSimulator.Recommendation empty = simulator.recommendRoutine(10);
        equal(Department.GENERAL_CARE, empty.destination);
        equal(1L, empty.score);
        equal(List.of(Department.REGISTRATION, Department.GENERAL_CARE), empty.route);

        enqueue(simulator, 11, 1, Department.GENERAL_CARE);
        equal(Department.OUTPATIENT_CARE, simulator.recommendRoutine(10).destination);
        enqueue(simulator, 12, 4, Department.OUTPATIENT_CARE);
        enqueue(simulator, 13, 5, Department.OUTPATIENT_CARE);
        HospitalSimulator.Recommendation tied = simulator.recommendRoutine(10);
        equal(Department.GENERAL_CARE, tied.destination);
        equal(1, tied.priorityWaiting);
        equal(0, tied.routineWaiting);
        equal(3L, tied.score);
        equal(Patient.Status.TRIAGED, simulator.requirePatient(10).status);
        simulator.register(20, "Priority Sample");
        simulator.triage(20, 1);
        throwsType(IllegalStateException.class, () -> simulator.recommendRoutine(20));
    }

    private static void console() {
        String sample = runMenu(new String[0], "abc",
            "4", "9", "1", "109", "4", "2", "5", "2", "0", // Search and sort
            "3", "2", "1", "6", "3", "106", "0",           // Graph and recommendation
            "2", "3", "4", "2", "9", "2", "1", "0",        // Waiting lines, preview, and call next
            "1", "3", "103", "Sample complete", "0",       // Discharge
            "4", "3", "0",                                // Discharge records
            "5", "1", "105", "2", "Admin example", "2", "0", // Edit and undo a note
            "1", "4", "105", "2", "102", "0",              // History and return visit
            "2", "1", "102", "5", "0",                     // Triage the returning patient
            "3", "1", "102", "2", "0", "0");               // Route, then exit
        contains(sample, "Academic simulation only.");
        contains(sample, String.join(System.lineSeparator(), "Main menu",
            "1  Patient visits", "2  Triage & waiting lines", "3  Department routing",
            "4  Search & reports", "5  Administration", "0  Exit"));
        contains(sample, "0  Back to main menu");
        contains(sample, "Enter a whole number from 0 to 5");
        contains(sample, "Enter a whole number from 0 to 3");
        contains(sample, "109 | Jordan Sample");
        contains(sample, "BFS visit order:");
        contains(sample, "DFS visit order:");
        contains(sample, "Shortest transfer path: Registration -> General Care -> Lab -> Observation");
        contains(sample, "Suggested routine desk: Outpatient Care");
        contains(sample, "Enter a whole number from 1 to 5");
        contains(sample, "Priority  Routine");
        contains(sample, "Called 103 | Riley Sample");
        contains(sample, "| General Care | Sample complete");
        contains(sample, "105 | Drew Sample | visit 1 | REGISTERED");
        contains(sample, "Administrative edit undone.");
        contains(sample, "Visit 1 | Undid administrative note change");
        contains(sample, "102 | Taylor Sample | visit 2 | REGISTERED");
        contains(sample, "Rank assigned.");
        contains(sample, "Joined waiting line via Registration -> Outpatient Care");
        contains(sample, "Choose an option> Simulator closed.");

        String empty = runMenu(new String[]{"--empty"},
            "2", "4", "0", "4", "3", "0", "5", "2", "0", "1", "1");
        contains(empty, "Starting with an empty hospital.");
        contains(empty, "No priority cases waiting.");
        contains(empty, "No discharge records.");
        contains(empty, "There is no administrative edit to undo.");
        contains(empty, "Input ended. Simulator closed.");
    }

    private static void enqueue(HospitalSimulator simulator, int id, int rank, Department destination) {
        simulator.register(id, "Sample " + id);
        simulator.triage(id, rank);
        simulator.route(id, destination);
    }

    private static List<Integer> ids(List<Patient> patients) {
        return patients.stream().map(patient -> patient.id).collect(Collectors.toList());
    }

    private static String runMenu(String[] args, String... lines) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        byte[] script = String.join("\n", lines).getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream capture = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(capture, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(script));
            System.setOut(output);
            Main.main(args);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
        return capture.toString(StandardCharsets.UTF_8);
    }
}
