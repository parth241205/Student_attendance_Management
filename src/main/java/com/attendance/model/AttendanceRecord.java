package com.attendance.model;

import java.util.List;
import java.util.UUID;

/**
 * POJO representing a single day's attendance record.
 * Each record contains the date and a list of per-student attendance entries.
 */
public class AttendanceRecord {

    private String id;
    private String date;           // yyyy-MM-dd
    private List<StudentAttendance> records;

    /** No-arg constructor for Gson */
    public AttendanceRecord() {
    }

    public AttendanceRecord(String date, List<StudentAttendance> records) {
        this.id = UUID.randomUUID().toString();
        this.date = date;
        this.records = records;
    }

    // ── Getters & Setters ────────────────────────────────────────────

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<StudentAttendance> getRecords() {
        return records;
    }

    public void setRecords(List<StudentAttendance> records) {
        this.records = records;
    }

    // ── Inner class: per-student attendance entry ────────────────────

    public static class StudentAttendance {
        private String rollNumber;
        private String studentName;
        private String status;     // "PRESENT" or "ABSENT"

        public StudentAttendance() {
        }

        public StudentAttendance(String rollNumber, String studentName, String status) {
            this.rollNumber = rollNumber;
            this.studentName = studentName;
            this.status = status;
        }

        public String getRollNumber() {
            return rollNumber;
        }

        public void setRollNumber(String rollNumber) {
            this.rollNumber = rollNumber;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        @Override
        public String toString() {
            return rollNumber + " (" + studentName + "): " + status;
        }
    }

    @Override
    public String toString() {
        return "AttendanceRecord{" +
                "id='" + id + '\'' +
                ", date='" + date + '\'' +
                ", entries=" + (records != null ? records.size() : 0) +
                '}';
    }
}
