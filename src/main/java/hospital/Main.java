package hospital;

import hospital.algorithms.RecordSorts;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

public final class Main {
    private enum Action {
        REGISTER("Register a patient"),
        READMIT("Start a return visit"),
        DISCHARGE("Discharge a patient"),
        HISTORY("View visit history"),
        TRIAGE("Set simulated triage rank"),
        CALL_NEXT("Call next patient"),
        WAITING_LINES("View waiting lines"),
        PRIORITY_PREVIEW("Preview priority cases"),
        ROUTE("Route or transfer a patient"),
        GRAPH("Explore department graph"),
        RECOMMEND("Recommend a routine desk"),
        FIND("Find a patient"),
        SORT_REPORT("Sort patient report"),
        DISCHARGE_RECORDS("View discharge records"),
        EDIT_ADMIN("Edit patient name or admin note"),
        UNDO_ADMIN("Undo last admin edit");

        private final String label;

        Action(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private enum Section {
        PATIENT_VISITS("Patient visits Hi testing.", Action.REGISTER, Action.READMIT, Action.DISCHARGE, Action.HISTORY),
        TRIAGE_AND_LINES("Triage & waiting lines", Action.TRIAGE, Action.CALL_NEXT, Action.WAITING_LINES,
            Action.PRIORITY_PREVIEW),
        ROUTING("Department routing", Action.ROUTE, Action.GRAPH, Action.RECOMMEND),
        REPORTS("Search & reports", Action.FIND, Action.SORT_REPORT, Action.DISCHARGE_RECORDS),
        ADMINISTRATION("Administration", Action.EDIT_ADMIN, Action.UNDO_ADMIN);

        private final String title;
        private final List<Action> actions;

        Section(String title, Action... actions) {
            this.title = title;
            this.actions = List.of(actions);
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private static final List<Section> SECTIONS = List.of(Section.values());
    private static final Department[] DEPARTMENTS = Department.values();

    private final HospitalSimulator simulator;
    private final Scanner input;
    private final PrintStream output;

    private Main(HospitalSimulator simulator, Scanner input, PrintStream output) {
        this.simulator = simulator;
        this.input = input;
        this.output = output;
    }

    public static void main(String[] args) {
        if (args.length == 1 && "--help".equals(args[0])) {
            System.out.println("Usage: hospital.Main [--empty]");
            return;
        }
        boolean empty = args.length == 1 && "--empty".equals(args[0]);
        if (args.length > 0 && !empty) {
            System.err.println("Usage: hospital.Main [--empty]");
            System.exit(2);
        }
        HospitalSimulator simulator = new HospitalSimulator();
        if (!empty) {
            SampleData.load(simulator);
        }
        try (Scanner input = new Scanner(System.in)) {
            new Main(simulator, input, System.out).run(empty);
        }
    }

    private void run(boolean empty) {
        output.println("Hospital Workflow Simulator");
        output.println("Academic simulation only. Do not use as a medical decision tool.");
        output.println(empty ? "Starting with an empty hospital." : "Fictional sample data loaded.");
        try {
            Section section;
            while ((section = choose("Main menu", SECTIONS, "Exit")) != null) {
                openSection(section);
            }
            output.println("Simulator closed.");
        } catch (EndOfInput end) {
            output.println();
            output.println("Input ended. Simulator closed.");
        }
    }

    private void openSection(Section section) {
        Action action;
        while ((action = choose(section.title, section.actions, "Back to main menu")) != null) {
            try {
                act(action);
            } catch (IllegalArgumentException | IllegalStateException exception) {
                output.println("Error: " + exception.getMessage());
            }
        }
    }

    private <T> T choose(String title, List<T> options, String zeroLabel) {
        output.println();
        output.println(title);
        for (int i = 0; i < options.size(); i++) {
            output.println((i + 1) + "  " + options.get(i));
        }
        output.println("0  " + zeroLabel);
        while (true) {
            try {
                int selection = number("Choose an option", 0, options.size());
                return selection == 0 ? null : options.get(selection - 1);
            } catch (IllegalArgumentException exception) {
                output.println("Error: " + exception.getMessage());
            }
        }
    }

    private void act(Action action) {
        switch (action) {
            case REGISTER:
                output.println(simulator.register(id(), line("Fictional patient name")));
                break;
            case READMIT:
                output.println(simulator.readmit(id()));
                break;
            case TRIAGE:
                simulator.triage(id(), number("Simulated priority rank (1-5)", 1, 5));
                output.println("Rank assigned.");
                break;
            case ROUTE:
                List<Department> route = simulator.route(id(), department("Destination", false));
                output.println("Joined waiting line via " + HospitalSimulator.formatRoute(route));
                break;
            case CALL_NEXT:
                Patient next = simulator.serveNext(department("Call from", false));
                output.println(next == null ? "This waiting line is empty." : "Called " + next);
                break;
            case DISCHARGE:
                output.println(simulator.discharge(id(), line("Simulated discharge note")));
                break;
            case WAITING_LINES:
                showWaitingLines();
                break;
            case PRIORITY_PREVIEW:
                printRows(simulator.priorityPreview(), "No priority cases waiting.");
                break;
            case FIND:
                findPatient();
                break;
            case HISTORY:
                Patient patient = simulator.requirePatient(id());
                output.println(patient);
                printRows(patient.history, "No visit history recorded.");
                break;
            case SORT_REPORT:
                sortReport();
                break;
            case DISCHARGE_RECORDS:
                printRows(simulator.discharges(), "No discharge records.");
                break;
            case GRAPH:
                exploreGraph();
                break;
            case RECOMMEND:
                recommend();
                break;
            case EDIT_ADMIN:
                editAdminFields();
                break;
            case UNDO_ADMIN:
                output.println(simulator.undoAdminChange() ? "Administrative edit undone."
                    : "There is no administrative edit to undo.");
                break;
            default:
                throw new AssertionError(action);
        }
    }

    private void showWaitingLines() {
        output.printf("%-19s %8s %8s%n", "Department", "Priority", "Routine");
        for (Department department : DEPARTMENTS) {
            if (department.hasWaitingLine()) {
                output.printf("%-19s %8d %8d%n", department, simulator.priorityCount(department),
                    simulator.routineCount(department));
            }
        }
    }

    private void findPatient() {
        int patientId = id();
        output.println("1 BST | 2 Sequential | 3 Iterative Binary | 4 Recursive Binary");
        int method = number("Search method", 1, HospitalSimulator.SearchMethod.values().length);
        Patient patient = simulator.find(patientId, HospitalSimulator.SearchMethod.values()[method - 1]);
        if (patient == null) {
            output.println("Patient ID " + patientId + " was not found.");
            return;
        }
        output.println(patient);
        if (!patient.administrativeNote.isEmpty()) {
            output.println("Administrative note: " + patient.administrativeNote);
        }
    }

    private void sortReport() {
        output.println("1 Bubble | 2 Selection | 3 Insertion | 4 Merge | 5 Quick");
        int method = number("Sorting algorithm", 1, RecordSorts.Method.values().length);
        output.println("1 ID | 2 Name");
        boolean byName = number("Sort by", 1, 2) == 2;
        Patient[] records = simulator.report(RecordSorts.Method.values()[method - 1], byName);
        printRows(List.of(records), "No registered patients.");
    }

    private void exploreGraph() {
        Department start = department("Start department", true);
        output.println("BFS visit order: " + HospitalSimulator.formatRoute(simulator.breadthFirst(start)));
        output.println("DFS visit order: " + HospitalSimulator.formatRoute(simulator.depthFirst(start)));
        List<Department> path = simulator.shortestRoute(start, department("End department", true));
        output.println(path.isEmpty() ? "No transfer path."
            : "Shortest transfer path: " + HospitalSimulator.formatRoute(path));
    }

    private void recommend() {
        HospitalSimulator.Recommendation result = simulator.recommendRoutine(id());
        output.println("Suggested routine desk: " + result.destination);
        output.println("Route: " + HospitalSimulator.formatRoute(result.route));
        output.printf("Score %d = %d hops + 2 x %d priority waiting + %d routine waiting%n",
            result.score, result.hops(), result.priorityWaiting, result.routineWaiting);
    }

    private void editAdminFields() {
        int patientId = id();
        output.println("1 Correct name | 2 Update administrative note");
        int field = number("Field to edit", 1, 2);
        if (field == 1) {
            simulator.rename(patientId, line("New fictional name"));
        } else {
            simulator.updateAdminNote(patientId, line("New administrative note"));
        }
        output.println("Administrative field updated.");
    }

    private Department department(String prompt, boolean includeRegistration) {
        int first = includeRegistration ? 0 : 1;
        for (int i = first; i < DEPARTMENTS.length; i++) {
            output.println((i - first + 1) + "  " + DEPARTMENTS[i]);
        }
        return DEPARTMENTS[first + number(prompt, 1, DEPARTMENTS.length - first) - 1];
    }

    private int id() {
        return number("Patient ID", 1, Integer.MAX_VALUE);
    }

    private int number(String prompt, int minimum, int maximum) {
        String value = line(prompt);
        int parsed;
        try {
            parsed = Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a whole number from " + minimum + " to " + maximum);
        }
        if (parsed < minimum || parsed > maximum) {
            throw new IllegalArgumentException("Enter a whole number from " + minimum + " to " + maximum);
        }
        return parsed;
    }

    private String line(String prompt) {
        output.print(prompt + "> ");
        output.flush();
        if (!input.hasNextLine()) {
            throw new EndOfInput();
        }
        return input.nextLine().strip();
    }

    private void printRows(Iterable<?> rows, String emptyMessage) {
        boolean printed = false;
        for (Object row : rows) {
            output.println(row);
            printed = true;
        }
        if (!printed) {
            output.println(emptyMessage);
        }
    }

    private static final class EndOfInput extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
