package com.attendance.controller;

import com.attendance.dao.JsonFileDAO;
import com.attendance.model.AttendanceRecord;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * REST-style controller for attendance operations.
 * 
 * GET  /api/attendance              → all attendance records
 * GET  /api/attendance?date=X       → records for a specific date
 * GET  /api/attendance?stats=true   → per-student attendance percentages
 * GET  /api/attendance?dates=true   → list of all recorded dates
 * POST /api/attendance              → save attendance for a date
 */
@WebServlet("/api/attendance")
public class AttendanceServlet extends HttpServlet {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private JsonFileDAO dao;

    @Override
    public void init() throws ServletException {
        String dataDir = "d:" + java.io.File.separator + "Student_Management_System"
                + java.io.File.separator + "data";
        dao = JsonFileDAO.getInstance(dataDir);
    }

    // ── GET: Fetch attendance data / stats / dates ───────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String date = req.getParameter("date");
        String stats = req.getParameter("stats");
        String dates = req.getParameter("dates");

        try {
            if ("true".equalsIgnoreCase(stats)) {
                // Return per-student attendance statistics
                Map<String, Map<String, Object>> attendanceStats = dao.getAttendanceStats();
                resp.getWriter().write(gson.toJson(attendanceStats));

            } else if ("true".equalsIgnoreCase(dates)) {
                // Return list of recorded dates
                List<String> recordedDates = dao.getRecordedDates();
                resp.getWriter().write(gson.toJson(recordedDates));

            } else if (date != null && !date.trim().isEmpty()) {
                // Return records for a specific date
                List<AttendanceRecord> records = dao.getAttendanceByDate(date.trim());
                resp.getWriter().write(gson.toJson(records));

            } else {
                // Return all attendance records
                List<AttendanceRecord> allRecords = dao.getAllAttendance();
                resp.getWriter().write(gson.toJson(allRecords));
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject error = new JsonObject();
            error.addProperty("error", "Failed to retrieve attendance data: " + e.getMessage());
            resp.getWriter().write(gson.toJson(error));
        }
    }

    // ── POST: Save attendance for a date ─────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            AttendanceRecord record = gson.fromJson(req.getReader(), AttendanceRecord.class);

            // Validate
            if (record.getDate() == null || record.getDate().trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonObject error = new JsonObject();
                error.addProperty("error", "Date field is required.");
                resp.getWriter().write(gson.toJson(error));
                return;
            }

            if (record.getRecords() == null || record.getRecords().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonObject error = new JsonObject();
                error.addProperty("error", "Attendance records list cannot be empty.");
                resp.getWriter().write(gson.toJson(error));
                return;
            }

            AttendanceRecord saved = dao.saveAttendance(record);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(gson.toJson(saved));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject error = new JsonObject();
            error.addProperty("error", "Failed to save attendance: " + e.getMessage());
            resp.getWriter().write(gson.toJson(error));
        }
    }
}
