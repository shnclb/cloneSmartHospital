
package models;

public class Patient {
    private final int id;
    private String name;
    private int age;
    private int priority;
    private String department;
    private String status;

    public Patient(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.priority = 0;
        this.department = "Unassigned";
        this.status = "Registered";
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public int getPriority() {
        return priority;
    }

    public String getDepartment() {
        return department;
    }

    public String getStatus() {
        return status;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return id + " | " + name + " | " + age
                + " | " + priority
                + " | " + department
                + " | " + status;
    }
}

