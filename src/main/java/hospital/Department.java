package hospital;

enum Department {
    REGISTRATION("Registration"),
    GENERAL_CARE("General Care"),
    OUTPATIENT_CARE("Outpatient Care"),
    LAB("Lab"),
    IMAGING("Imaging"),
    OBSERVATION("Observation");

    private final String label;

    Department(String label) {
        this.label = label;
    }

    boolean hasWaitingLine() {
        return this != REGISTRATION;
    }

    @Override
    public String toString() {
        return label;
    }
}
