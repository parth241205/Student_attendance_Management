<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Mark daily student attendance with present/absent toggles.">
    <title>Mark Attendance | Student Attendance System</title>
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
                <li><a href="add-student.jsp">➕ Add Student</a></li>
                <li><a href="mark-attendance.jsp" class="active">✅ Mark Attendance</a></li>
                <li><a href="view-attendance.jsp">📊 Reports</a></li>
            </ul>
        </div>
    </nav>

    <div class="container page-wrapper">

        <!-- ── Section Header ─────────────────────────────────── -->
        <div class="section-header">
            <div class="icon-box" style="background:rgba(16,185,129,0.12);">✅</div>
            <div>
                <h2>Mark Attendance</h2>
                <span class="subtitle">Toggle each student as present or absent</span>
            </div>
        </div>

        <form id="markAttendanceForm">
            <div class="glass-card mb-3">

                <!-- Date selector + bulk actions -->
                <div class="flex-between mb-3" style="flex-wrap:wrap;gap:16px;">
                    <div class="date-selector" style="margin-bottom:0;">
                        <label for="attendanceDate">📅 Date:</label>
                        <input type="date" 
                               id="attendanceDate" 
                               class="form-control" 
                               style="width:auto;min-width:180px;"
                               required>
                    </div>
                    <div class="btn-group">
                        <button type="button" class="btn btn-success btn-sm" onclick="markAll(true)">
                            ✅ Mark All Present
                        </button>
                        <button type="button" class="btn btn-danger btn-sm" onclick="markAll(false)">
                            ❌ Mark All Absent
                        </button>
                    </div>
                </div>

                <!-- Student list with toggles -->
                <div id="attendanceStudentList" 
                     style="border:1px solid var(--border-color);border-radius:var(--radius-md);overflow:hidden;">
                    <div class="loading-overlay">
                        <span class="spinner"></span> Loading students...
                    </div>
                </div>
            </div>

            <button type="submit" id="submitAttendanceBtn" class="btn btn-primary btn-lg btn-block">
                💾 Save Attendance
            </button>
        </form>

    </div>

    <script src="js/app.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', initMarkAttendance);
    </script>
</body>
</html>
