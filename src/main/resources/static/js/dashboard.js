/* ─────────────────────────────────────────────
   Green Hour – dashboard.js
   Loads current energy snapshot + devices + recommendations
   ───────────────────────────────────────────── */

async function loadDashboard() {
    const zone = document.getElementById('zoneSelect').value;

    // ── Current energy snapshot ──────────────────────────────────────────────
    try {
        const snapshot = await apiGet(`energy/current?zone=${zone}`);
        document.getElementById('statPrice').textContent =
            snapshot.spotPriceDkkKwh != null ? snapshot.spotPriceDkkKwh.toFixed(4) : '—';
        document.getElementById('statCo2').textContent =
            snapshot.co2IntensityGKwh != null ? Math.round(snapshot.co2IntensityGKwh) : '—';
        document.getElementById('statWind').textContent =
            snapshot.windShareFraction != null
                ? Math.round(snapshot.windShareFraction * 100) + '%' : '—';

        const light = snapshot.trafficLight || 'YELLOW';
        const icons = { GREEN: '🟢 Green', YELLOW: '🟡 Yellow', RED: '🔴 Red' };
        document.getElementById('statLight').textContent = icons[light] || light;

    } catch (e) {
        showError('alertArea',
            'Could not load current energy data. ' +
            'Make sure the scheduler has run at least once, or trigger a manual poll via <code>POST /api/energy/poll</code>.');
    }

    // ── Devices ──────────────────────────────────────────────────────────────
    try {
        const devices = await apiGet(`users/${CURRENT_USER_ID}/devices`);
        const listEl = document.getElementById('deviceList');

        if (devices.length === 0) {
            listEl.innerHTML = `<p class="text-muted">No devices registered yet.
                <a href="devices.html">Add your first device →</a></p>`;
        } else {
            const rows = devices.slice(0, 5).map(d => `
                <div class="d-flex justify-content-between align-items-center py-2 border-bottom">
                    <div>
                        <i class="bi bi-plug-fill text-success"></i>
                        <strong class="ms-1">${d.name}</strong>
                        <small class="text-muted ms-2">${d.type.replace(/_/g, ' ')}</small>
                    </div>
                    <div class="text-end text-muted small">
                        ${d.estimatedEnergyKwh != null ? d.estimatedEnergyKwh + ' kWh' : ''}
                    </div>
                </div>`).join('');
            listEl.innerHTML = rows;
        }
    } catch (e) {
        document.getElementById('deviceList').innerHTML =
            '<p class="text-danger small">Could not load devices.</p>';
    }

    // ── Recommendations ───────────────────────────────────────────────────────
    try {
        const recs = await apiGet(`users/${CURRENT_USER_ID}/recommendations`);
        const recEl = document.getElementById('recList');

        if (recs.length === 0) {
            recEl.innerHTML = `<p class="text-muted">No recommendations yet.
                <a href="recommendations.html">Generate one →</a></p>`;
        } else {
            const rows = recs.slice(0, 4).map(r => `
                <div class="d-flex justify-content-between align-items-center py-2 border-bottom">
                    <div>
                        <i class="bi bi-lightbulb-fill text-warning"></i>
                        <strong class="ms-1">${r.deviceName}</strong>
                    </div>
                    <div class="text-end">
                        <small class="text-muted">${formatDateTime(r.recommendedStartTime)}</small><br>
                        <small class="text-success">Save ${r.costSavingDkk != null ? r.costSavingDkk.toFixed(2) + ' DKK' : '—'}</small>
                    </div>
                </div>`).join('');
            recEl.innerHTML = rows;
        }
    } catch (e) {
        document.getElementById('recList').innerHTML =
            '<p class="text-danger small">Could not load recommendations.</p>';
    }
}

// Load on page ready
document.addEventListener('DOMContentLoaded', loadDashboard);
