/* ─────────────────────────────────────────────
   Green Hour – shared utilities (api.js)
   Loaded by every page before its own script.
   ───────────────────────────────────────────── */

// Hardcoded test user for Milestone 3 – replaced by auth in a later milestone
const CURRENT_USER_ID = 1;
const DEFAULT_ZONE    = 'DK1';

// ── API fetch helpers ────────────────────────────────────────────────────────

/**
 * GET /api/<path>  → parsed JSON
 */
async function apiGet(path) {
    const response = await fetch('/api/' + path);
    if (!response.ok) {
        const err = await response.json().catch(() => ({}));
        throw new Error(err.message || `HTTP ${response.status}`);
    }
    return response.json();
}

/**
 * POST /api/<path> with JSON body → parsed JSON
 */
async function apiPost(path, body) {
    const response = await fetch('/api/' + path, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
        body: JSON.stringify(body)
    });
    if (!response.ok) {
        const err = await response.json().catch(() => ({}));
        throw new Error(err.message || `HTTP ${response.status}`);
    }
    return response.json();
}

/**
 * PATCH /api/<path> with JSON body → parsed JSON
 */
async function apiPatch(path, body) {
    const response = await fetch('/api/' + path, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
        body: JSON.stringify(body)
    });
    if (!response.ok) {
        const err = await response.json().catch(() => ({}));
        throw new Error(err.message || `HTTP ${response.status}`);
    }
    return response.json();
}

/**
 * DELETE /api/<path> → true on success
 */
async function apiDelete(path) {
    const response = await fetch('/api/' + path, { method: 'DELETE' });
    if (!response.ok) {
        const err = await response.json().catch(() => ({}));
        throw new Error(err.message || `HTTP ${response.status}`);
    }
    return true;
}

// ── UI helpers ───────────────────────────────────────────────────────────────

/** Show an error alert inside a container element */
function showError(containerId, message) {
    const el = document.getElementById(containerId);
    if (el) {
        el.innerHTML = `
          <div class="alert alert-danger d-flex align-items-center" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>
            <span>${message}</span>
          </div>`;
    }
}

/** Show a success alert inside a container element */
function showSuccess(containerId, message) {
    const el = document.getElementById(containerId);
    if (el) {
        el.innerHTML = `
          <div class="alert alert-success d-flex align-items-center" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i>
            <span>${message}</span>
          </div>`;
        setTimeout(() => { el.innerHTML = ''; }, 3500);
    }
}

/** Show a loading spinner inside a container element */
function showLoading(containerId) {
    const el = document.getElementById(containerId);
    if (el) {
        el.innerHTML = `
          <div class="text-center py-4">
            <div class="spinner-border spinner-gh" role="status">
              <span class="visually-hidden">Loading…</span>
            </div>
          </div>`;
    }
}

/** Format a LocalDateTime string to a readable local time */
function formatDateTime(isoString) {
    if (!isoString) return '—';
    return new Date(isoString).toLocaleString('da-DK', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    });
}

/** Format a price in DKK */
function formatDkk(value) {
    if (value == null) return '—';
    return value.toFixed(4) + ' DKK/kWh';
}

/** Format CO₂ in grams */
function formatCo2(value) {
    if (value == null) return '—';
    return Math.round(value) + ' gCO₂/kWh';
}

/** Return a Bootstrap badge HTML for a traffic light value */
function trafficBadge(light) {
    const icons = { GREEN: '🟢', YELLOW: '🟡', RED: '🔴' };
    const labels = { GREEN: 'Green', YELLOW: 'Yellow', RED: 'Red' };
    return `<span class="badge badge-${light}">${icons[light] || ''} ${labels[light] || light}</span>`;
}

// ── Navbar active-link highlight ─────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    const current = window.location.pathname.split('/').pop() || 'index.html';
    document.querySelectorAll('.nav-link').forEach(link => {
        const href = link.getAttribute('href');
        if (href && href.includes(current)) {
            link.classList.add('active');
        }
    });
});
