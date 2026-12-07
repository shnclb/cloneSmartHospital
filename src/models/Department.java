/**
 * Department.java
 * Represents one hospital department (a node in the HospitalGraph).
 *
 * ACADEMIC SIMULATION ONLY - not a medical decision tool.
 *
 * NOTE: Once committed to main, treat this class as LOCKED.
 * If you need a new field, message the team first.
 */
package models;
public class Department {

    private String name;
    private String specialty;
    private int capacity;
    private int currentLoad;

    // !! -- Constructors

    public Department(String name, String specialty, int capacity) {
        this(name, specialty, capacity, 0);
    }

    public Department(String name, String specialty, int capacity, int currentLoad) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Department name cannot be empty.");
        }

        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative.");
        } else if (currentLoad < 0 || currentLoad > capacity) {
            throw new IllegalArgumentException("Current load must be between 0 and capacity.");
        }

        this.name = name.trim();
        this.specialty = specialty;
        this.capacity = capacity;
        this.currentLoad = currentLoad;
    }

    // !! -- Getters

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getCurrentLoad() {
        return currentLoad;
    }

    // !! -- Setters

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public void setCapacity(int currentLoad) {
        if (capacity < currentLoad) {
            throw new IllegalArgumentException("Capacity cannot be lower than the current load");
        }
        this.capacity = capacity;
    }

    public void setCurrentLoad(int currentLoad) {
        if (currentLoad < 0 || currentLoad > capacity) {
            throw new IllegalArgumentException("Current load must be between 0 and a capacity.");
        }
        this.currentLoad = currentLoad;
    }

    // !! -- Helpers

    public boolean isFull() {
        return currentLoad >= capacity;
    }

    public int getAvailableBeds() {
        return capacity - currentLoad;
    }

    public double getLoadRatio() {
        if (capacity == 0) {
            return 1.0;
        }
        return (double) currentLoad/ capacity;
    }

    public boolean matchesSpecialty(String neededSpecialty) {
         return specialty != null && neededSpecialty != null
            && specialty.equalsIgnoreCase(neededSpecialty.trim());
    }

    public boolean admit() {
        if (isFull()) {
            return false;
        }

        currentLoad++;
        return true;
    }

    public boolean release() {
        if (currentLoad <= 0) {
            return false;
        }

        currentLoad--;
        return true;
    }

    // !! -- Overrides

    @Override
    public String toString() {
        return String.format("%-10s | Specialty: %-10s | Load: %d/%d (%.0f%%)%s",
                name, specialty, currentLoad, capacity, getLoadRatio() * 100,
                isFull() ? " [FULL]" : "");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department)) return false;
        Department other = (Department) o;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode();
    }

}
