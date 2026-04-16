package com.attendance.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * POJO representing a student entity.
 * Serialized/deserialized to/from students.json via Gson.
 */
public class Student {

    private String id;
    private String name;
    private String rollNumber;
    private String department;
    private String createdAt;

    /** No-arg constructor for Gson deserialization */
    public Student() {
    }

    public Student(String name, String rollNumber, String department) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.rollNumber = rollNumber;
        this.department = department;
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    // ── Getters & Setters ────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", rollNumber='" + rollNumber + '\'' +
                ", department='" + department + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
