/**
 * Student Attendance Management System — Client-side JavaScript
 * Provides Fetch API wrappers, toast notifications, and page-specific logic.
 */

// ══════════════════════════════════════════════════════════════════════
//  API UTILITIES
// ══════════════════════════════════════════════════════════════════════

const API = {
    /**
     * GET request returning parsed JSON.
     */
    async get(url) {
        const res = await fetch(url);
        if (!res.ok) {
            const err = await res.json().catch(() => ({ error: res.statusText }));
            throw new Error(err.error || 'Request failed');
        }
        return res.json();
    },

    /**
     * POST request with JSON body, returning parsed JSON.
     */
    async post(url, body) {
        const res = await fetch(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body),
        });
        const data = await res.json().catch(() => ({}));
        if (!res.ok) {
            throw new Error(data.error || 'Request failed');
        }
        return data;
    },

    /**
     * DELETE request, returning parsed JSON.
     */
    async delete(url) {
        const res = await fetch(url, { method: 'DELETE' });
        const data = await res.json().catch(() => ({}));
        if (!res.ok) {
            throw new Error(data.error || 'Request failed');
        }
        return data;
    }
};

// ══════════════════════════════════════════════════════════════════════
//  TOAST NOTIFICATIONS
// ══════════════════════════════════════════════════════════════════════

function getOrCreateToastContainer() {
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    return container;
}

/**
 * Show a toast notification.
 * @param {string} message - The message to display
 * @param {'success'|'error'|'info'} type - Toast type
 * @param {number} duration - Milliseconds before auto-dismiss (default 4000)
 */
function showToast(message, type = 'info', duration = 4000) {
    const container = getOrCreateToastContainer();

    const icons = {
        success: '✅',
        error: '❌',
        info: 'ℹ️'
    };

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `
        <span class="toast-icon">${icons[type] || icons.info}</span>
        <span class="toast-message">${escapeHtml(message)}</span>
    `;

    container.appendChild(toast);

    // Auto-remove after duration
    setTimeout(() => {
        toast.style.animation = 'fadeOut 0.4s ease forwards';
        setTimeout(() => toast.remove(), 400);
    }, duration);
}

// ══════════════════════════════════════════════════════════════════════
//  UTILITY HELPERS
// ══════════════════════════════════════════════════════════════════════

/**
 * Escapes HTML entities to prevent XSS in dynamic content.
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Formats a YYYY-MM-DD date string to a human-readable format.
 */
function formatDate(dateStr) {
    if (!dateStr) return '';
    const [year, month, day] = dateStr.split('-');
    const date = new Date(year, month - 1, day);
    return date.toLocaleDateString('en-US', {
        weekday: 'short',
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    });
}

/**
 * Returns today's date as YYYY-MM-DD.
 */
function getTodayDate() {
    const d = new Date();
    return d.getFullYear() + '-' +
        String(d.getMonth() + 1).padStart(2, '0') + '-' +
        String(d.getDate()).padStart(2, '0');
}

/**
 * Get a CSS class for an attendance percentage value.
 */
function getPercentageClass(pct) {
    if (pct >= 75) return 'high';
    if (pct >= 50) return 'medium';
    return 'low';
}

/**
 * Get initials from a student name (for avatar).
 */
function getInitials(name) {
    if (!name) return '?';
    const parts = name.trim().split(/\s+/);
    if (parts.length >= 2) {
        return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
    }
    return parts[0].substring(0, 2).toUpperCase();
}

// ══════════════════════════════════════════════════════════════════════
//  MOBILE MENU TOGGLE
// ══════════════════════════════════════════════════════════════════════

function initMobileMenu() {
    const btn = document.querySelector('.mobile-menu-btn');
    const links = document.querySelector('.navbar-links');
    if (btn && links) {
        btn.addEventListener('click', () => {
            links.classList.toggle('open');
        });
    }
}

// ══════════════════════════════════════════════════════════════════════
//  DASHBOARD PAGE
// ══════════════════════════════════════════════════════════════════════

async function initDashboard() {
    try {
        // Fetch student count
        const students = await API.get('api/students');
        const totalStudentsEl = document.getElementById('totalStudents');
        if (totalStudentsEl) {
            animateCounter(totalStudentsEl, students.length);
        }

        // Fetch attendance dates
        const dates = await API.get('api/attendance?dates=true');
        const totalDatesEl = document.getElementById('totalDates');
        if (totalDatesEl) {
            animateCounter(totalDatesEl, dates.length);
        }

        // Fetch today's attendance (if any)
        const today = getTodayDate();
        const todayRecords = await API.get('api/attendance?date=' + today);
        const todayPctEl = document.getElementById('todayPercentage');
        if (todayPctEl) {
            if (todayRecords.length > 0 && todayRecords[0].records) {
                const present = todayRecords[0].records.filter(r => r.status === 'PRESENT').length;
                const total = todayRecords[0].records.length;
                const pct = total > 0 ? Math.round((present / total) * 100) : 0;
                animateCounter(todayPctEl, pct, '%');
            } else {
                todayPctEl.textContent = '—';
            }
        }
    } catch (err) {
        console.error('Dashboard init error:', err);
    }
}

function animateCounter(element, target, suffix = '') {
    let current = 0;
    const duration = 1200; // ms
    const step = target / (duration / 16);

    function update() {
        current += step;
        if (current >= target) {
            element.textContent = target + suffix;
            return;
        }
        element.textContent = Math.floor(current) + suffix;
        requestAnimationFrame(update);
    }

    if (target === 0) {
        element.textContent = '0' + suffix;
    } else {
        requestAnimationFrame(update);
    }
}

// ══════════════════════════════════════════════════════════════════════
//  ADD STUDENT PAGE
// ══════════════════════════════════════════════════════════════════════

async function initAddStudent() {
    loadStudentTable();

    const form = document.getElementById('addStudentForm');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const name = document.getElementById('studentName').value.trim();
        const rollNumber = document.getElementById('rollNumber').value.trim();
        const department = document.getElementById('department').value;

        if (!name || !rollNumber || !department) {
            showToast('Please fill in all fields.', 'error');
            return;
        }

        const submitBtn = form.querySelector('button[type="submit"]');
        const originalText = submitBtn.innerHTML;
        submitBtn.innerHTML = '<span class="spinner"></span> Adding...';
        submitBtn.disabled = true;

        try {
            await API.post('api/students', { name, rollNumber, department });
            showToast(`Student "${name}" added successfully!`, 'success');
            form.reset();
            loadStudentTable();
        } catch (err) {
            showToast(err.message, 'error');
        } finally {
            submitBtn.innerHTML = originalText;
            submitBtn.disabled = false;
        }
    });
}

async function loadStudentTable() {
    const tbody = document.getElementById('studentTableBody');
    if (!tbody) return;

    tbody.innerHTML = `
        <tr><td colspan="5" class="loading-overlay">
            <span class="spinner"></span> Loading students...
        </td></tr>
    `;

    try {
        const students = await API.get('api/students');

        if (students.length === 0) {
            tbody.innerHTML = `
                <tr><td colspan="5">
                    <div class="empty-state">
                        <div class="empty-icon">👥</div>
                        <h3>No students yet</h3>
                        <p>Add your first student using the form above.</p>
                    </div>
                </td></tr>
            `;
            return;
        }

        tbody.innerHTML = students.map((s, i) => `
            <tr style="animation: fadeInUp 0.4s ease ${i * 0.05}s both;">
                <td>
                    <div style="display:flex;align-items:center;gap:10px;">
                        <span class="attendance-row" style="padding:0;border:0;">
                            <span class="student-avatar" style="width:32px;height:32px;font-size:0.75rem;">${getInitials(s.name)}</span>
                        </span>
                        <span style="color:var(--text-primary);font-weight:500;">${escapeHtml(s.name)}</span>
                    </div>
                </td>
                <td style="font-family:monospace;color:var(--accent-cyan);">${escapeHtml(s.rollNumber)}</td>
                <td><span class="badge badge-dept">${escapeHtml(s.department)}</span></td>
                <td style="color:var(--text-muted);font-size:0.82rem;">${s.createdAt ? new Date(s.createdAt).toLocaleDateString() : '—'}</td>
                <td>
                    <button class="btn btn-danger btn-sm" onclick="deleteStudent('${escapeHtml(s.rollNumber)}')">
                        🗑️ Delete
                    </button>
                </td>
            </tr>
        `).join('');
    } catch (err) {
        tbody.innerHTML = `<tr><td colspan="5" style="color:var(--accent-rose);text-align:center;padding:24px;">
            Failed to load students: ${escapeHtml(err.message)}</td></tr>`;
    }
}

async function deleteStudent(rollNumber) {
    if (!confirm(`Are you sure you want to delete student with roll number "${rollNumber}"?`)) {
        return;
    }

    try {
        await API.delete('api/students?roll=' + encodeURIComponent(rollNumber));
        showToast('Student deleted successfully.', 'success');
        loadStudentTable();
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// ══════════════════════════════════════════════════════════════════════
//  MARK ATTENDANCE PAGE
// ══════════════════════════════════════════════════════════════════════

async function initMarkAttendance() {
    const dateInput = document.getElementById('attendanceDate');
    if (dateInput) {
        dateInput.value = getTodayDate();
    }

    await loadAttendanceStudents();

    const form = document.getElementById('markAttendanceForm');
    if (form) {
        form.addEventListener('submit', submitAttendance);
    }
}

async function loadAttendanceStudents() {
    const container = document.getElementById('attendanceStudentList');
    if (!container) return;

    container.innerHTML = `<div class="loading-overlay"><span class="spinner"></span> Loading students...</div>`;

    try {
        const students = await API.get('api/students');

        if (students.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">📋</div>
                    <h3>No students found</h3>
                    <p>Please add students first before marking attendance.</p>
                </div>
            `;
            return;
        }

        container.innerHTML = students.map((s, i) => `
            <div class="attendance-row" style="animation: fadeInUp 0.4s ease ${i * 0.04}s both;">
                <div class="student-info">
                    <div class="student-avatar">${getInitials(s.name)}</div>
                    <div>
                        <div class="student-name">${escapeHtml(s.name)}</div>
                        <div class="student-roll">${escapeHtml(s.rollNumber)} · <span class="badge badge-dept" style="font-size:0.7rem;padding:2px 8px;">${escapeHtml(s.department)}</span></div>
                    </div>
                </div>
                <div class="toggle-container">
                    <label class="toggle-switch">
                        <input type="checkbox" 
                               data-roll="${escapeHtml(s.rollNumber)}" 
                               data-name="${escapeHtml(s.name)}" 
                               checked
                               onchange="updateToggleLabel(this)">
                        <span class="toggle-slider"></span>
                    </label>
                    <span class="toggle-label present" id="label-${escapeHtml(s.rollNumber)}">Present</span>
                </div>
            </div>
        `).join('');

    } catch (err) {
        container.innerHTML = `<div style="color:var(--accent-rose);text-align:center;padding:24px;">
            Failed to load students: ${escapeHtml(err.message)}</div>`;
    }
}

function updateToggleLabel(checkbox) {
    const label = document.getElementById('label-' + checkbox.dataset.roll);
    if (label) {
        if (checkbox.checked) {
            label.textContent = 'Present';
            label.className = 'toggle-label present';
        } else {
            label.textContent = 'Absent';
            label.className = 'toggle-label absent';
        }
    }
}

function markAll(present) {
    const checkboxes = document.querySelectorAll('#attendanceStudentList input[type="checkbox"]');
    checkboxes.forEach(cb => {
        cb.checked = present;
        updateToggleLabel(cb);
    });
}

async function submitAttendance(e) {
    e.preventDefault();

    const date = document.getElementById('attendanceDate').value;
    if (!date) {
        showToast('Please select a date.', 'error');
        return;
    }

    const checkboxes = document.querySelectorAll('#attendanceStudentList input[type="checkbox"]');
    if (checkboxes.length === 0) {
        showToast('No students to mark attendance for.', 'error');
        return;
    }

    const records = [];
    checkboxes.forEach(cb => {
        records.push({
            rollNumber: cb.dataset.roll,
            studentName: cb.dataset.name,
            status: cb.checked ? 'PRESENT' : 'ABSENT'
        });
    });

    const submitBtn = document.getElementById('submitAttendanceBtn');
    const originalText = submitBtn.innerHTML;
    submitBtn.innerHTML = '<span class="spinner"></span> Saving...';
    submitBtn.disabled = true;

    try {
        await API.post('api/attendance', { date, records });
        showToast(`Attendance for ${formatDate(date)} saved successfully!`, 'success');
    } catch (err) {
        showToast(err.message, 'error');
    } finally {
        submitBtn.innerHTML = originalText;
        submitBtn.disabled = false;
    }
}

// ══════════════════════════════════════════════════════════════════════
//  VIEW ATTENDANCE PAGE
// ══════════════════════════════════════════════════════════════════════

async function initViewAttendance() {
    await loadRecordedDates();
    await loadAttendanceStats();
}

async function loadRecordedDates() {
    const select = document.getElementById('dateFilter');
    if (!select) return;

    try {
        const dates = await API.get('api/attendance?dates=true');
        select.innerHTML = '<option value="">— Select a date —</option>';
        dates.forEach(d => {
            const opt = document.createElement('option');
            opt.value = d;
            opt.textContent = formatDate(d);
            select.appendChild(opt);
        });

        select.addEventListener('change', () => {
            if (select.value) {
                loadAttendanceForDate(select.value);
            } else {
                document.getElementById('dateAttendanceTable').innerHTML = '';
            }
        });
    } catch (err) {
        console.error('Failed to load dates:', err);
    }
}

async function loadAttendanceForDate(date) {
    const container = document.getElementById('dateAttendanceTable');
    if (!container) return;

    container.innerHTML = `<div class="loading-overlay"><span class="spinner"></span> Loading...</div>`;

    try {
        const records = await API.get('api/attendance?date=' + encodeURIComponent(date));

        if (records.length === 0 || !records[0].records) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">📅</div>
                    <h3>No records found</h3>
                    <p>No attendance was recorded for ${formatDate(date)}.</p>
                </div>
            `;
            return;
        }

        const entries = records[0].records;
        const presentCount = entries.filter(e => e.status === 'PRESENT').length;
        const totalCount = entries.length;
        const pct = totalCount > 0 ? Math.round((presentCount / totalCount) * 100) : 0;

        container.innerHTML = `
            <div class="flex-between mb-3" style="flex-wrap:wrap;gap:16px;">
                <h3>📅 ${formatDate(date)}</h3>
                <div style="display:flex;gap:16px;align-items:center;">
                    <span class="badge badge-present">✓ ${presentCount} Present</span>
                    <span class="badge badge-absent">✗ ${totalCount - presentCount} Absent</span>
                    <span style="font-weight:700;color:var(--text-primary);">${pct}%</span>
                </div>
            </div>
            <div class="table-wrapper">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Student</th>
                            <th>Roll Number</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${entries.map((e, i) => `
                            <tr style="animation: fadeInUp 0.3s ease ${i * 0.03}s both;">
                                <td style="color:var(--text-muted);">${i + 1}</td>
                                <td>
                                    <div style="display:flex;align-items:center;gap:10px;">
                                        <span class="student-avatar" style="width:30px;height:30px;font-size:0.7rem;border-radius:50%;background:var(--gradient-primary);display:inline-flex;align-items:center;justify-content:center;color:white;font-weight:700;">${getInitials(e.studentName)}</span>
                                        <span style="color:var(--text-primary);font-weight:500;">${escapeHtml(e.studentName)}</span>
                                    </div>
                                </td>
                                <td style="font-family:monospace;color:var(--accent-cyan);">${escapeHtml(e.rollNumber)}</td>
                                <td><span class="badge ${e.status === 'PRESENT' ? 'badge-present' : 'badge-absent'}">${e.status === 'PRESENT' ? '✓ Present' : '✗ Absent'}</span></td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        `;
    } catch (err) {
        container.innerHTML = `<div style="color:var(--accent-rose);text-align:center;padding:24px;">
            Failed to load attendance: ${escapeHtml(err.message)}</div>`;
    }
}

async function loadAttendanceStats() {
    const container = document.getElementById('statsContainer');
    if (!container) return;

    container.innerHTML = `<div class="loading-overlay"><span class="spinner"></span> Loading statistics...</div>`;

    try {
        const stats = await API.get('api/attendance?stats=true');
        const entries = Object.values(stats);

        if (entries.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">📊</div>
                    <h3>No statistics yet</h3>
                    <p>Mark attendance for at least one day to see statistics.</p>
                </div>
            `;
            return;
        }

        // Overall average
        const avgPct = entries.reduce((sum, e) => sum + e.percentage, 0) / entries.length;

        container.innerHTML = `
            <div class="glass-card mb-3" style="text-align:center;">
                <h4 style="color:var(--text-muted);margin-bottom:8px;">Overall Class Attendance</h4>
                <div style="font-size:3rem;font-weight:800;background:var(--gradient-primary);-webkit-background-clip:text;-webkit-text-fill-color:transparent;background-clip:text;">
                    ${Math.round(avgPct)}%
                </div>
                <div class="progress-bar-wrapper mt-2" style="max-width:300px;margin:12px auto 0;">
                    <div class="progress-bar ${getPercentageClass(avgPct)}" style="width:${avgPct}%;"></div>
                </div>
            </div>
            <div class="table-wrapper">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Student</th>
                            <th>Roll Number</th>
                            <th>Present</th>
                            <th>Total Classes</th>
                            <th>Percentage</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${entries.map((e, i) => `
                            <tr style="animation: fadeInUp 0.3s ease ${i * 0.04}s both;">
                                <td style="color:var(--text-primary);font-weight:500;">${escapeHtml(String(e.name))}</td>
                                <td style="font-family:monospace;color:var(--accent-cyan);">${escapeHtml(String(e.rollNumber))}</td>
                                <td style="color:var(--accent-emerald);font-weight:600;">${e.present}</td>
                                <td>${e.total}</td>
                                <td>
                                    <div style="display:flex;align-items:center;gap:10px;">
                                        <div class="progress-bar-wrapper" style="flex:1;max-width:120px;">
                                            <div class="progress-bar ${getPercentageClass(e.percentage)}" style="width:${e.percentage}%;"></div>
                                        </div>
                                        <span style="font-weight:600;min-width:45px;">${e.percentage}%</span>
                                    </div>
                                </td>
                                <td><span class="badge ${e.percentage >= 75 ? 'badge-present' : 'badge-absent'}">${e.percentage >= 75 ? 'Good' : 'Low'}</span></td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        `;
    } catch (err) {
        container.innerHTML = `<div style="color:var(--accent-rose);text-align:center;padding:24px;">
            Failed to load statistics: ${escapeHtml(err.message)}</div>`;
    }
}

// ══════════════════════════════════════════════════════════════════════
//  INIT ON DOM READY
// ══════════════════════════════════════════════════════════════════════

document.addEventListener('DOMContentLoaded', () => {
    initMobileMenu();
});
