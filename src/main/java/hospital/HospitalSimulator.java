package hospital;

import hospital.algorithms.RecordSearches;
import hospital.algorithms.RecordSorts;
import hospital.graph.DepartmentGraph;
import hospital.structures.FifoQueue;
import hospital.structures.IdTree;
import hospital.structures.MinHeap;
import hospital.structures.UndoStack;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

final class HospitalSimulator {
    enum SearchMethod {
        TREE, SEQUENTIAL, BINARY_ITERATIVE, BINARY_RECURSIVE
    }

    private static final int FIRST_ROUTINE_RANK = 4;

    static final class WaitingCase {
        final Patient patient;
        final int rank;
        final long sequence;

        WaitingCase(Patient patient, long sequence) {
            this.patient = patient;
            this.rank = patient.rank;
            this.sequence = sequence;
        }
    }

    static final class Discharge {
        final int patientId;
        final int visit;
        final String name;
        final Department department;
        final String note;
        final Instant time;

        Discharge(Patient patient, String note) {
            patientId = patient.id;
            visit = patient.visit;
            name = patient.name;
            department = patient.location;
            this.note = note;
            time = Instant.now();
        }

        @Override
        public String toString() {
            return time + " | " + patientId + " | " + name + " | visit " + visit + " | "
                + department + " | " + note;
        }
    }

    static final class Recommendation {
        final Department destination;
        final List<Department> route;
        final int priorityWaiting;
        final int routineWaiting;
        final long score;

        Recommendation(Department destination, List<Department> route, WaitingLine line) {
            this.destination = destination;
            this.route = List.copyOf(route);
            priorityWaiting = line.priority.size();
            routineWaiting = line.routine.size();
            score = route.size() - 1L + 2L * priorityWaiting + routineWaiting;
        }

        int hops() {
            return route.size() - 1;
        }
    }

    private static final Comparator<WaitingCase> PRIORITY_ORDER =
        Comparator.comparingInt((WaitingCase entry) -> entry.rank)
            .thenComparingLong(entry -> entry.sequence);
    private static final Comparator<Patient> BY_ID = Comparator.comparingInt(patient -> patient.id);
    private static final Comparator<Patient> BY_NAME =
        Comparator.comparing((Patient patient) -> patient.name, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(BY_ID);

    private static final class WaitingLine {
        final MinHeap<WaitingCase> priority = new MinHeap<>(PRIORITY_ORDER);
        final FifoQueue<WaitingCase> routine = new FifoQueue<>();

        void add(WaitingCase entry) {
            if (entry.rank < FIRST_ROUTINE_RANK) {
                priority.offer(entry);
            } else {
                routine.offer(entry);
            }
        }

        WaitingCase next() {
            if (!priority.isEmpty()) {
                return priority.poll();
            }
            return routine.isEmpty() ? null : routine.poll();
        }
    }

    private final IdTree<Patient> patientsById = new IdTree<>();
    private final List<Patient> registrationOrder = new ArrayList<>();
    private final UndoStack<Runnable> adminUndo = new UndoStack<>();
    private final List<Discharge> discharges = new ArrayList<>();
    private final Map<Department, WaitingLine> lines = new EnumMap<>(Department.class);
    private final DepartmentGraph<Department> graph = new DepartmentGraph<>();
    private long arrivalSequence;

    HospitalSimulator() {
        for (Department department : Department.values()) {
            graph.addDepartment(department);
            if (department.hasWaitingLine()) {
                lines.put(department, new WaitingLine());
            }
        }
        graph.connect(Department.REGISTRATION, Department.GENERAL_CARE);
        graph.connect(Department.REGISTRATION, Department.OUTPATIENT_CARE);
        graph.connect(Department.GENERAL_CARE, Department.LAB);
        graph.connect(Department.GENERAL_CARE, Department.IMAGING);
        graph.connect(Department.OUTPATIENT_CARE, Department.LAB);
        graph.connect(Department.IMAGING, Department.OBSERVATION);
        graph.connect(Department.LAB, Department.OBSERVATION);
    }

    Patient register(int id, String name) {
        requireId(id);
        Patient patient = new Patient(id, text(name, "Name"));
        if (!patientsById.insert(id, patient)) {
            throw new IllegalArgumentException("Patient ID " + id + " already exists");
        }
        registrationOrder.add(patient);
        patient.beginVisit();
        return patient;
    }

    Patient readmit(int id) {
        Patient patient = requirePatient(id);
        requireStatus(patient, Patient.Status.DISCHARGED);
        patient.beginVisit();
        return patient;
    }

    void triage(int id, int rank) {
        Patient patient = requirePatient(id);
        requireStatus(patient, Patient.Status.REGISTERED);
        if (rank < 1 || rank > 5) {
            throw new IllegalArgumentException("Simulated rank must be between 1 and 5");
        }
        patient.rank = rank;
        patient.status = Patient.Status.TRIAGED;
        patient.log("Assigned simulated rank " + rank);
    }

    List<Department> route(int id, Department destination) {
        Patient patient = requirePatient(id);
        if (patient.status != Patient.Status.TRIAGED && patient.status != Patient.Status.IN_SERVICE) {
            throw new IllegalStateException("Patient must be TRIAGED or IN_SERVICE to route");
        }
        WaitingLine line = requireLine(destination);
        if (patient.location == destination) {
            throw new IllegalArgumentException("Patient is already at " + destination);
        }
        List<Department> path = shortestRoute(patient.location, destination);
        if (path.isEmpty()) {
            throw new IllegalStateException("No transfer route to " + destination);
        }

        WaitingCase entry = new WaitingCase(patient, ++arrivalSequence);
        line.add(entry);
        patient.location = destination;
        patient.status = Patient.Status.WAITING;
        patient.pending = entry;
        patient.log("Routed " + formatRoute(path) + " and joined the waiting line");
        return path;
    }

    Patient serveNext(Department department) {
        WaitingCase entry = requireLine(department).next();
        if (entry == null) {
            return null;
        }
        Patient patient = entry.patient;
        patient.pending = null;
        patient.status = Patient.Status.IN_SERVICE;
        patient.log("Started service at " + department);
        return patient;
    }

    Discharge discharge(int id, String note) {
        Patient patient = requirePatient(id);
        requireStatus(patient, Patient.Status.IN_SERVICE);
        Discharge discharge = new Discharge(patient, text(note, "Discharge note"));
        discharges.add(discharge);
        patient.status = Patient.Status.DISCHARGED;
        patient.log("Discharged from " + discharge.department + " | " + discharge.note);
        return discharge;
    }

    List<Discharge> discharges() {
        return List.copyOf(discharges);
    }

    int priorityCount(Department department) {
        return requireLine(department).priority.size();
    }

    int routineCount(Department department) {
        return requireLine(department).routine.size();
    }

    /** A non-destructive preview of every priority waiting line using Java's PriorityQueue. */
    List<Patient> priorityPreview() {
        PriorityQueue<WaitingCase> preview = new PriorityQueue<>(PRIORITY_ORDER);
        for (Patient patient : registrationOrder) {
            WaitingCase pending = patient.pending;
            if (pending != null && pending.rank < FIRST_ROUTINE_RANK) {
                preview.offer(pending);
            }
        }
        List<Patient> ordered = new ArrayList<>(preview.size());
        while (!preview.isEmpty()) {
            ordered.add(preview.remove().patient);
        }
        return ordered;
    }

    void rename(int id, String newName) {
        Patient patient = requirePatient(id);
        String name = text(newName, "Name");
        String previous = patient.name;
        patient.name = name;
        patient.log("Administrative name change: " + previous + " -> " + name);
        adminUndo.push(() -> {
            patient.name = previous;
            patient.log("Undid administrative name change; name restored to " + previous);
        });
    }

    void updateAdminNote(int id, String newNote) {
        Patient patient = requirePatient(id);
        String note = text(newNote, "Administrative note");
        String previous = patient.administrativeNote;
        patient.administrativeNote = note;
        patient.log("Administrative note: " + note);
        adminUndo.push(() -> {
            patient.administrativeNote = previous;
            patient.log("Undid administrative note change");
        });
    }

    boolean undoAdminChange() {
        if (adminUndo.isEmpty()) {
            return false;
        }
        adminUndo.pop().run();
        return true;
    }

    Patient find(int id, SearchMethod method) {
        requireId(id);
        if (method == SearchMethod.TREE) {
            return patientsById.find(id);
        }
        Patient[] records;
        int index;
        switch (method) {
            case SEQUENTIAL:
                records = registrationOrder.toArray(new Patient[0]);
                index = RecordSearches.sequential(records, id, patient -> patient.id);
                break;
            case BINARY_ITERATIVE:
                records = patientsById.valuesInOrder().toArray(new Patient[0]);
                index = RecordSearches.binaryIterative(records, id, patient -> patient.id);
                break;
            case BINARY_RECURSIVE:
                records = patientsById.valuesInOrder().toArray(new Patient[0]);
                index = RecordSearches.binaryRecursive(records, id, patient -> patient.id);
                break;
            default:
                throw new AssertionError(method);
        }
        return index < 0 ? null : records[index];
    }

    Patient requirePatient(int id) {
        Patient patient = find(id, SearchMethod.TREE);
        if (patient == null) {
            throw new IllegalArgumentException("Patient ID " + id + " was not found");
        }
        return patient;
    }

    Patient[] report(RecordSorts.Method method, boolean byName) {
        Patient[] records = registrationOrder.toArray(new Patient[0]);
        RecordSorts.sort(records, byName ? BY_NAME : BY_ID, method);
        return records;
    }

    List<Department> breadthFirst(Department start) {
        return graph.breadthFirst(start);
    }

    List<Department> depthFirst(Department start) {
        return graph.depthFirst(start);
    }

    List<Department> shortestRoute(Department from, Department to) {
        return graph.shortestRoute(from, to);
    }

    Recommendation recommendRoutine(int id) {
        Patient patient = requirePatient(id);
        requireStatus(patient, Patient.Status.TRIAGED);
        if (patient.rank < FIRST_ROUTINE_RANK) {
            throw new IllegalStateException("This recommendation is for routine ranks 4 and 5");
        }
        Recommendation best = null;
        for (Department candidate : List.of(Department.GENERAL_CARE, Department.OUTPATIENT_CARE)) {
            List<Department> path = shortestRoute(patient.location, candidate);
            if (path.isEmpty()) {
                continue;
            }
            Recommendation option = new Recommendation(candidate, path, requireLine(candidate));
            if (best == null || option.score < best.score
                || (option.score == best.score && option.hops() < best.hops())) {
                best = option;
            }
        }
        if (best == null) {
            throw new IllegalStateException("No routine service desk is reachable");
        }
        return best;
    }

    static String formatRoute(List<Department> path) {
        List<String> labels = new ArrayList<>(path.size());
        for (Department department : path) {
            labels.add(department.toString());
        }
        return String.join(" -> ", labels);
    }

    private WaitingLine requireLine(Department department) {
        WaitingLine line = lines.get(department);
        if (line == null) {
            throw new IllegalArgumentException("Choose a department with a waiting line");
        }
        return line;
    }

    private static void requireId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Patient ID must be a positive integer");
        }
    }

    private static void requireStatus(Patient patient, Patient.Status expected) {
        if (patient.status != expected) {
            throw new IllegalStateException("Patient " + patient.id + " is " + patient.status
                + ". This action requires " + expected);
        }
    }

    private static String text(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
        return value.strip();
    }
}
