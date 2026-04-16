<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Add new students to the attendance management system.">
    <title>Add Student | Student Attendance System</title>
    <link rel="stylesheet" href="css/style.css">
    <link rel="icon" href="data:image/svg+xml,<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 32 32'><text y='28' font-size='28'>📋</text></svg>">
</head>
<body>

    <!-- ── Navigation ─────────────────────────────────────────── -->
    <nav class="navbar">
        <div class="navbar-inner">
            <a href="index.jsp" class="navbar-brand">
                <span class="logo-icon">📋</span>
                AttendTrack
            </a>
            <button class="mobile-menu-btn" aria-label="Toggle menu">☰</button>
            <ul class="navbar-links">
                <li><a href="index.jsp">🏠 Dashboard</a></li>
                <li><a href="add-student.jsp" class="active">➕ Add Student</a></li>
                <li><a href="mark-attendance.jsp">✅ Mark Attendance</a></li>
                <li><a href="view-attendance.jsp">📊 Reports</a></li>
            </ul>
        </div>
    </nav>

    <div class="container page-wrapper">

        <!-- ── Section Header ─────────────────────────────────── -->
        <div class="section-header">
            <div class="icon-box">➕</div>
            <div>
                <h2>Add New Student</h2>
                <span class="subtitle">Register a student to the system</span>
            </div>
        </div>

        <!-- ── Add Student Form ───────────────────────────────── -->
        <div class="glass-card mb-4" style="max-width: 640px;">
            <form id="addStudentForm" autocomplete="off">
                <div class="form-group">
                    <label for="studentName">Full Name <span class="required">*</span></label>
                    <input type="text" 
                           id="studentName" 
                           class="form-control" 
                           placeholder="e.g. Aarav Sharma"
                           required
                           maxlength="100">
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label for="rollNumber">Roll Number <span class="required">*</span></label>
                        <input type="text" 
                               id="rollNumber" 
                               class="form-control" 
                               placeholder="e.g. CSE2024001"
                               required
                               maxlength="30">
                    </div>
                    <div class="form-group">
                        <label for="department">Department <span class="required">*</span></label>
                        <select id="department" class="form-control" required>
                            <option value="">Select department</option>
                            <option value="CSE">Computer Science (CSE)</option>
                            <option value="ECE">Electronics & Comm. (ECE)</option>
                            <option value="EE">Electrical Engineering (EE)</option>
                            <option value="ME">Mechanical Engineering (ME)</option>
                            <option value="CE">Civil Engineering (CE)</option>
                            <option value="IT">Information Technology (IT)</option>
                        </select>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary btn-lg btn-block mt-2">
                    ➕ Add Student
                </button>
            </form>
        </div>

        <!-- ── Student Roster ─────────────────────────────────── -->
        <div class="section-header mt-4">
            <div class="icon-box">👥</div>
            <div>
                <h2>Student Roster</h2>
                <span class="subtitle">Current list of registered students</span>
            </div>
        </div>

        <div class="glass-card">
            <div class="table-wrapper">
                <table class="data-table" id="studentTable">
                    <thead>
                        <tr>
                            <th>Name</th>
                            <th>Roll Number</th>
                            <th>Department</th>
                            <th>Added On</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody id="studentTableBody">
                        <tr>
                            <td colspan="5" class="loading-overlay">
                                <span class="spinner"></span> Loading students...
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>

    </div>

    <script src="js/app.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', initAddStudent);
    </script>
</body>
</html>
