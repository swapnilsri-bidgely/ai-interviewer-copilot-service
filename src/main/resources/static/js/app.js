/**
 * Global app utilities — sidebar, auth guard, toasts, helpers.
 */

// ── Auth Guard ──────────────────────────────────────────────────────
(function authGuard() {
    const publicPages = ['/login', '/signup'];
    const path = window.location.pathname;
    if (!publicPages.includes(path) && !Api.isLoggedIn()) {
        window.location.href = '/login';
    }
    // Set username in navbar
    const user = Api.getUser();
    const el = document.getElementById('navbar-username');
    if (el && user) el.textContent = user.fullName || user.email || 'HR Team';
})();

// ── Sidebar ─────────────────────────────────────────────────────────
function toggleSidebar() {
    document.getElementById('sidebar').classList.toggle('collapsed');
}

// Highlight active nav link
(function highlightNav() {
    const path = window.location.pathname;
    document.querySelectorAll('.sidebar-link').forEach(link => {
        const href = link.getAttribute('href');
        if (href && path.startsWith(href) && href !== '#') {
            link.classList.add('active');
        }
    });
})();

function logout() {
    Api.clearAuth();
    window.location.href = '/login';
}

// ── Toast ───────────────────────────────────────────────────────────
function showToast(message, type) {
    type = type || 'success';
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const colors = {success:'bg-success',error:'bg-danger',warning:'bg-warning',info:'bg-info'};
    const toast = document.createElement('div');
    toast.className = 'toast show align-items-center text-white ' + (colors[type]||'bg-primary') + ' border-0';
    toast.setAttribute('role', 'alert');
    toast.innerHTML = '<div class="d-flex"><div class="toast-body">' + message +
        '</div><button type="button" class="btn-close btn-close-white me-2 m-auto" onclick="this.parentElement.parentElement.remove()"></button></div>';
    container.appendChild(toast);
    setTimeout(function(){ toast.remove(); }, 4000);
}

// ── Helpers ──────────────────────────────────────────────────────────
function getPathParam(index) {
    var parts = window.location.pathname.split('/').filter(Boolean);
    return parts[index] || null;
}

function formatDate(dateStr) {
    if (!dateStr) return '—';
    var d = new Date(dateStr);
    return d.toLocaleDateString('en-US', { year:'numeric', month:'short', day:'numeric' });
}

function getRecommendationBadge(rec) {
    if (!rec) return '<span class="badge bg-secondary">N/A</span>';
    var r = rec.toUpperCase();
    if (r.indexOf('STRONG') >= 0 || r === 'YES') return '<span class="badge-recommendation badge-strong">Strong Fit</span>';
    if (r.indexOf('MODERATE') >= 0 || r === 'MAYBE') return '<span class="badge-recommendation badge-moderate">Moderate Fit</span>';
    return '<span class="badge-recommendation badge-not-recommended">Not Recommended</span>';
}

function renderSkillTags(skills, cssClass) {
    if (!skills || skills.length === 0) return '<span class="text-muted">None</span>';
    return skills.map(function(s){ return '<span class="skill-tag ' + cssClass + '">' + escapeHtml(s) + '</span>'; }).join('');
}

function escapeHtml(text) {
    var d = document.createElement('div');
    d.textContent = text;
    return d.innerHTML;
}

function showLoading(containerId) {
    var el = document.getElementById(containerId);
    if (el) el.innerHTML = '<div class="loading-spinner"><div class="spinner-border text-primary"></div> Loading...</div>';
}

function showEmpty(containerId, message) {
    var el = document.getElementById(containerId);
    if (el) el.innerHTML = '<div class="empty-state"><i class="bi bi-inbox"></i><p>' + (message || 'No data available') + '</p></div>';
}

// ── Score Gauge Chart ───────────────────────────────────────────────
function createScoreGauge(canvasId, score) {
    var color = score >= 80 ? '#059669' : score >= 60 ? '#d97706' : '#dc2626';
    new Chart(document.getElementById(canvasId), {
        type: 'doughnut',
        data: {
            datasets: [{
                data: [score, 100 - score],
                backgroundColor: [color, '#f1f5f9'],
                borderWidth: 0
            }]
        },
        options: {
            cutout: '78%',
            responsive: true,
            maintainAspectRatio: true,
            plugins: { legend: { display: false }, tooltip: { enabled: false } },
            animation: { animateRotate: true, duration: 1200 }
        }
    });
}
