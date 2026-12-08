package hospital;

import hospital.structures.VisitList;

final class Patient {
    enum Status {
        REGISTERED, TRIAGED, WAITING, IN_SERVICE, DISCHARGED
    }

    final int id;
    final VisitList<String> history = new VisitList<>();
    String name;
    String administrativeNote = "";
    int visit;
    int rank;
    Department location;
    Status status;
    HospitalSimulator.WaitingCase pending;

    Patient(int id, String name) {
        this.id = id;
        this.name = name;
    }

    void beginVisit() {
        visit++;
        rank = 0;
        location = Department.REGISTRATION;
        status = Status.REGISTERED;
        log("Registered at " + location);
    }

    void log(String event) {
        history.append("Visit " + visit + " | " + event);
    }

    @Override
    public String toString() {
        String priority = rank == 0 ? "" : " | rank " + rank;
        return id + " | " + name + " | visit " + visit + " | " + status + " | " + location
            + priority;
    }
}
