package com.attendance.controller;

import com.attendance.dao.JsonFileDAO;
import com.attendance.model.Student;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * REST-style controller for student CRUD operations.
 * 
 * GET  /api/students          → returns JSON array of all students
 * POST /api/students          → creates a new student from JSON body
 * DELETE /api/students?roll=X → deletes student with given roll number
 */
@WebServlet("/api/students")
public class StudentServlet extends HttpServlet {

    private static final Gson gson = new Gson();
    private JsonFileDAO dao;

    @Override
    public void init() throws ServletException {
        // Initialize the DAO with the external data directory
        String dataDir = "d:" + java.io.File.separator + "Student_Management_System"
                + java.io.File.separator + "data";
        dao = JsonFileDAO.getInstance(dataDir);
    }

    // ── GET: Retrieve all students ───────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        List<Student> students = dao.getAllStudents();
        resp.getWriter().write(gson.toJson(students));
    }

    // ── POST: Add a new student ──────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            // Parse incoming JSON
            JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);

            String name = body.has("name") ? body.get("name").getAsString().trim() : "";
            String rollNumber = body.has("rollNumber") ? body.get("rollNumber").getAsString().trim() : "";
            String department = body.has("department") ? body.get("department").getAsString().trim() : "";

            // Validate
            if (name.isEmpty() || rollNumber.isEmpty() || department.isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                JsonObject error = new JsonObject();
                error.addProperty("error", "All fields (name, rollNumber, department) are required.");
                resp.getWriter().write(gson.toJson(error));
                return;
            }

            Student student = new Student(name, rollNumber, department);
            Student saved = dao.addStudent(student);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(gson.toJson(saved));

        } catch (IllegalArgumentException e) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            JsonObject error = new JsonObject();
            error.addProperty("error", e.getMessage());
            resp.getWriter().write(gson.toJson(error));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject error = new JsonObject();
            error.addProperty("error", "Internal server error: " + e.getMessage());
            resp.getWriter().write(gson.toJson(error));
        }
    }

    // ── DELETE: Remove a student by roll number ──────────────────────

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String rollNumber = req.getParameter("roll");

        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonObject error = new JsonObject();
            error.addProperty("error", "Query parameter 'roll' is required.");
            resp.getWriter().write(gson.toJson(error));
            return;
        }

        boolean removed = dao.deleteStudent(rollNumber.trim());

        if (removed) {
            resp.setStatus(HttpServletResponse.SC_OK);
            JsonObject msg = new JsonObject();
            msg.addProperty("message", "Student with roll number '" + rollNumber + "' deleted.");
            resp.getWriter().write(gson.toJson(msg));
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            JsonObject error = new JsonObject();
            error.addProperty("error", "No student found with roll number '" + rollNumber + "'.");
            resp.getWriter().write(gson.toJson(error));
        }
    }
}
