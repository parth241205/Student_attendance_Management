<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Student Attendance Management System — Track attendance, manage students, and view performance analytics.">
    <title>Dashboard | Student Attendance System</title>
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
                <li><a href="index.jsp" class="active">🏠 Dashboard</a></li>
                <li><a href="add-student.jsp">➕ Add Student</a></li>
                <li><a href="mark-attendance.jsp">✅ Mark Attendance</a></li>
                <li><a href="view-attendance.jsp">📊 Reports</a></li>
            </ul>
        </div>
    </nav>

    <!-- ── Hero ───────────────────────────────────────────────── -->
    <section class="hero">
        <h1>Student Attendance System</h1>
        <p class="subtitle">
            Effortlessly track attendance, manage student records, and monitor performance — all in one place.
        </p>
    </section>

    <!-- ── Stats ──────────────────────────────────────────────── -->
    <div class="container">
        <div class="stats-grid">
            <div class="stat-card blue">
                <div class="stat-icon">👥</div>
                <div class="stat-value" id="totalStudents">—</div>
                <div class="stat-label">Total Students</div>
            </div>
            <div class="stat-card green">
                <div class="stat-icon">✅</div>
                <div class="stat-value" id="todayPercentage">—</div>
                <div class="stat-label">Today's Attendance</div>
            </div>
            <div class="stat-card amber">
                <div class="stat-icon">📅</div>
                <div class="stat-value" id="totalDates">—</div>
                <div class="stat-label">Days Recorded</div>
            </div>
        </div>

        <!-- ── Quick Navigation Cards ─────────────────────────── -->
        <div class="nav-cards">
            <a href="add-student.jsp" class="nav-card">
                <div class="card-icon" style="background:rgba(var(--accent-blue-rgb),0.12);">➕</div>
                <h3>Add Students</h3>
                <p>Register new students with their name, roll number, and department. View and manage the full student roster.</p>
                <span class="card-arrow">Get started →</span>
            </a>
            <a href="mark-attendance.jsp" class="nav-card">
                <div class="card-icon" style="background:rgba(16,185,129,0.12);">✅</div>
                <h3>Mark Attendance</h3>
                <p>Quickly mark each student as present or absent with intuitive toggle switches. Supports bulk actions.</p>
                <span class="card-arrow">Mark now →</span>
            </a>
            <a href="view-attendance.jsp" class="nav-card">
                <div class="card-icon" style="background:rgba(var(--accent-violet-rgb),0.12);">📊</div>
                <h3>View Reports</h3>
                <p>Explore attendance history by date, view per-student attendance percentages, and identify low-attendance students.</p>
                <span class="card-arrow">View reports →</span>
            </a>
        </div>
    </div>

    <script src="js/app.js"></script>
    <script>
        document.addEventListener('DOMContentLoaded', initDashboard);
    </script>
</body>
</html>
