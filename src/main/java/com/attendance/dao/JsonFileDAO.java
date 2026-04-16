package com.attendance.dao;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.AttendanceRecord.StudentAttendance;
import com.attendance.model.Student;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Thread-safe singleton Data Access Object that reads/writes JSON files.
 * 
 * All public methods that touch the filesystem are synchronized on FILE_LOCK
 * to prevent data corruption from concurrent Tomcat threads.
 */
public class JsonFileDAO {

    // ── Singleton ────────────────────────────────────────────────────
    private static JsonFileDAO instance;

    /** Thread-safe lazy singleton accessor */
    public static synchronized JsonFileDAO getInstance(String dataDir) {
        if (instance == null) {
            instance = new JsonFileDAO(dataDir);
        }
        return instance;
    }

    /** Accessor when already initialized */
    public static synchronized JsonFileDAO getInstance() {
        if (instance == null) {
            throw new IllegalStateException("JsonFileDAO not yet initialized. Call getInstance(dataDir) first.");
        }
        return instance;
    }

    // ── Fields ───────────────────────────────────────────────────────

    private static final Object FILE_LOCK = new Object();
    private final Gson gson;
    private final String studentsFilePath;
    private final String attendanceFilePath;

    private static final Type STUDENT_LIST_TYPE =
            new TypeToken<ArrayList<Student>>() {}.getType();
    private static final Type ATTENDANCE_LIST_TYPE =
            new TypeToken<ArrayList<AttendanceRecord>>() {}.getType();

    // ── Constructor ──────────────────────────────────────────────────

    private JsonFileDAO(String dataDir) {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.studentsFilePath = dataDir + File.separator + "students.json";
        this.attendanceFilePath = dataDir + File.separator + "attendance.json";

        // Ensure the data directory and seed files exist
        try {
            Path dir = Paths.get(dataDir);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            initFileIfMissing(studentsFilePath);
            initFileIfMissing(attendanceFilePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize data directory: " + dataDir, e);
        }
    }

    private void initFileIfMissing(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            Files.writeString(path, "[]", StandardCharsets.UTF_8);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  STUDENT OPERATIONS
    // ══════════════════════════════════════════════════════════════════

    /** Returns all students from students.json */
    public List<Student> getAllStudents() {
        synchronized (FILE_LOCK) {
            return readStudents();
        }
    }

    /** 
     * Adds a new student. Throws IllegalArgumentException if roll number 
     * already exists.
     */
    public Student addStudent(Student student) {
        synchronized (FILE_LOCK) {
            List<Student> students = readStudents();

            // Duplicate roll-number check
            boolean exists = students.stream()
                    .anyMatch(s -> s.getRollNumber().equalsIgnoreCase(student.getRollNumber()));
            if (exists) {
                throw new IllegalArgumentException(
                        "A student with roll number '" + student.getRollNumber() + "' already exists.");
            }

            students.add(student);
            writeStudents(students);
            return student;
        }
    }

    /** Deletes a student by roll number. Returns true if found & removed. */
    public boolean deleteStudent(String rollNumber) {
        synchronized (FILE_LOCK) {
            List<Student> students = readStudents();
            boolean removed = students.removeIf(
                    s -> s.getRollNumber().equalsIgnoreCase(rollNumber));
            if (removed) {
                writeStudents(students);
            }
            return removed;
        }
    }

    /** Returns a single student by roll number, or null. */
    public Student getStudentByRoll(String rollNumber) {
        synchronized (FILE_LOCK) {
            return readStudents().stream()
                    .filter(s -> s.getRollNumber().equalsIgnoreCase(rollNumber))
                    .findFirst()
                    .orElse(null);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  ATTENDANCE OPERATIONS
    // ══════════════════════════════════════════════════════════════════

    /** Returns every attendance record ever saved. */
    public List<AttendanceRecord> getAllAttendance() {
        synchronized (FILE_LOCK) {
            return readAttendance();
        }
    }

    /** Saves (or overwrites) an attendance record for a given date. */
    public AttendanceRecord saveAttendance(AttendanceRecord record) {
        synchronized (FILE_LOCK) {
            List<AttendanceRecord> records = readAttendance();

            // If attendance for this date already exists, replace it
            records.removeIf(r -> r.getDate().equals(record.getDate()));
            records.add(record);

            // Sort so newest date first
            records.sort((a, b) -> b.getDate().compareTo(a.getDate()));
            writeAttendance(records);
            return record;
        }
    }

    /** Returns attendance records filtered by date. */
    public List<AttendanceRecord> getAttendanceByDate(String date) {
        synchronized (FILE_LOCK) {
            return readAttendance().stream()
                    .filter(r -> r.getDate().equals(date))
                    .collect(Collectors.toList());
        }
    }

    /** Returns all unique dates for which attendance has been recorded. */
    public List<String> getRecordedDates() {
        synchronized (FILE_LOCK) {
            return readAttendance().stream()
                    .map(AttendanceRecord::getDate)
                    .distinct()
                    .sorted(Comparator.reverseOrder())
                    .collect(Collectors.toList());
        }
    }

    /**
     * Computes per-student attendance percentage across all recorded dates.
     * Returns a map: rollNumber → { "name": "...", "percentage": 85.0, "present": 17, "total": 20 }
     */
    public Map<String, Map<String, Object>> getAttendanceStats() {
        synchronized (FILE_LOCK) {
            List<AttendanceRecord> allRecords = readAttendance();
            Map<String, Map<String, Object>> stats = new LinkedHashMap<>();

            // Count totals per student
            Map<String, Integer> presentCount = new HashMap<>();
            Map<String, Integer> totalCount = new HashMap<>();
            Map<String, String> nameMap = new HashMap<>();

            for (AttendanceRecord record : allRecords) {
                if (record.getRecords() == null) continue;
                for (StudentAttendance sa : record.getRecords()) {
                    String roll = sa.getRollNumber();
                    nameMap.putIfAbsent(roll, sa.getStudentName());
                    totalCount.merge(roll, 1, Integer::sum);
                    if ("PRESENT".equalsIgnoreCase(sa.getStatus())) {
                        presentCount.merge(roll, 1, Integer::sum);
                    }
                }
            }

            for (String roll : totalCount.keySet()) {
                int present = presentCount.getOrDefault(roll, 0);
                int total = totalCount.get(roll);
                double pct = total > 0 ? (present * 100.0 / total) : 0.0;
                pct = Math.round(pct * 100.0) / 100.0; // 2 decimal places

                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("name", nameMap.getOrDefault(roll, "Unknown"));
                entry.put("rollNumber", roll);
                entry.put("percentage", pct);
                entry.put("present", present);
                entry.put("total", total);
                stats.put(roll, entry);
            }

            return stats;
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  PRIVATE FILE I/O HELPERS  (always called inside synchronized)
    // ══════════════════════════════════════════════════════════════════

    private List<Student> readStudents() {
        try (Reader reader = new InputStreamReader(
                new FileInputStream(studentsFilePath), StandardCharsets.UTF_8)) {
            List<Student> list = gson.fromJson(reader, STUDENT_LIST_TYPE);
            return list != null ? list : new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read " + studentsFilePath, e);
        }
    }

    private void writeStudents(List<Student> students) {
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(studentsFilePath), StandardCharsets.UTF_8)) {
            gson.toJson(students, writer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write " + studentsFilePath, e);
        }
    }

    private List<AttendanceRecord> readAttendance() {
        try (Reader reader = new InputStreamReader(
                new FileInputStream(attendanceFilePath), StandardCharsets.UTF_8)) {
            List<AttendanceRecord> list = gson.fromJson(reader, ATTENDANCE_LIST_TYPE);
            return list != null ? list : new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read " + attendanceFilePath, e);
        }
    }

    private void writeAttendance(List<AttendanceRecord> records) {
        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(attendanceFilePath), StandardCharsets.UTF_8)) {
            gson.toJson(records, writer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write " + attendanceFilePath, e);
        }
    }
}
