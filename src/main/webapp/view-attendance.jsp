<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="View attendance reports, per-student statistics, and historical records.">
    <title>Attendance Reports | Student Attendance System</title>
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
                <li><a href="mark-attendance.jsp">✅ Mark Attendance</a></li>
                <li><a href="view-attendance.jsp" class="active">📊 Reports</a></li>
            </ul>
        </div>
    </nav>

    <div class="container page-wrapper">

        <!-- ═══════════════════════════════════════════════════════
             Section 1: Attendance by Date
             ═══════════════════════════════════════════════════════ -->
        <div class="section-header">
            <div class="icon-box" style="background:rgba(var(--accent-violet-rgb),0.12);">📅</div>
            <div>
                <h2>Attendance by Date</h2>
                <span class="subtitle">Select a date to view that day's attendance records</span>
            </div>
        </div>

        <div class="glass-card mb-4">
            <div class="date-selector mb-3">
                <label for="dateFilter">📅 Select Date:</label>
                <select id="dateFilter" class="form-control" style="width:auto;min-width:240px;">
                    <option value="">— Loading dates... —</option>
                </select>
            </div>

            <div id="dateAttendanceTable">
                <div class="empty-state">
                    <div class="empty-icon">📅</div>
                    <h3>Select a date above</h3>
                    <p>Choose a recorded date to view attendance details.</p>
                </div>
            </div>
        </div>

        <!-- ═══════════════════════════════════════════════════════
             Section 2: Overall Statistics
             ═══════════════════════════════════════════════════════ -->
        <div class="section-header mt-4">
            <div class="icon-box" style="background:rgba(var(--accent-blue-rgb),0.12);">📊</div>
            <div>
                <h2>Student Attendance Statistics</h2>
                <span class="subtitle">Per-student performance across all recorded classes</span>
            </div>
        </div>

        <div class="glass-card">
            <div id="statsContainer">
                <div class="loading-overlay">
                    <span class="spinner"></span> Loading statistics...
                </div>
            </div>
        </div>

    </div>

    <script src="js/app.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', initViewAttendance);
    </script>
</body>
</html>
