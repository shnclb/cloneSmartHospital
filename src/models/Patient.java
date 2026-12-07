
package models;

import java.time.LocalDateTime;
import structures.CustomLinkedList;

public class Patient {
    private final int id;
    private String name;
    private int age;
    private String gender;
    private int priority;
    private String department;
    private String status;
    private final LocalDateTime registrationTime;
    private LocalDateTime dischargeTime;
    private final CustomLinkedList visitHistory;

    public Patient(int id, String name, int age, String gender) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.priority = 0;
        this.department = "Registration";
        this.status = "Registered";
        this.registrationTime = LocalDateTime.now();
        this.dischargeTime = null;
        this.visitHistory = new CustomLinkedList();
    }

    public Patient(int id, String name, int age) {
        this(id, name, age, "Unspecified");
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

    public String getGender() {
        return gender;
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

    public LocalDateTime getRegistrationTime() {
        return registrationTime;
    }

    public LocalDateTime getDischargeTime() {
        return dischargeTime;
    }

    public CustomLinkedList getVisitHistory() {
        return visitHistory;
    }
    
    public void setPriority(int priority) {
        if (priority < 0 || priority > 3) {
            throw new IllegalArgumentException("Invalid priority.");
        }

        this.priority = priority;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDischargeTime(LocalDateTime dischargeTime) {
        this.dischargeTime = dischargeTime;
    }

    @Override
    public String toString() {
        return id + " | " + name
                + " | " + age
                + " | " + gender
                + " | " + priority
                + " | " + department
                + " | " + status;
    }
}
