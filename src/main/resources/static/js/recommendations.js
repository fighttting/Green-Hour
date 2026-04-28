/* ─────────────────────────────────────────────
   Green Hour – recommendations.js
   ───────────────────────────────────────────── */

async function loadRecommendations() {
    showLoading('recTableContainer');
    try {
        const recs = await apiGet(`users/${CURRENT_USER_ID}/recommendations`);
        renderTable(recs);
    } catch (e) {
        showError('alertArea', 'Failed to load recommendations: ' + e.message);
        document.getElementById('recTableContainer').innerHTML = '';
    }
}

function renderTable(recs) {
    if (recs.length === 0) {
        document.getElementById('recTableContainer').innerHTML = `
            <div class="text-center py-5 text-muted">
                <i class="bi bi-lightbulb fs-1"></i>
                <p class="mt-2">No recommendations yet. Go to
                <a href="devices.html">Devices</a> and click
                <strong><i class="bi bi-lightbulb"></i></strong> to generate one.</p>
            </div>`;
        return;
    }

    const rows = recs.map(r => {
        const overrideLabel = r.manualOverride
            ? `<span class="badge bg-info">Manual: ${formatDateTime(r.overrideStartTime)}</span>`
            : '';
        const costSaving = r.costSavingDkk != null ? r.costSavingDkk.toFixed(3) : '—';
        const co2Saving  = r.co2SavingGrams != null ? Math.round(r.co2SavingGrams) : '—';
        return `
        <tr>
            <td><strong>${r.deviceName}</strong></td>
            <td>${formatDateTime(r.recommendedStartTime)}</td>
            <td>${r.estimatedCostDkk != null ? r.estimatedCostDkk.toFixed(3) + ' DKK' : '—'}</td>
            <td>${r.estimatedCo2Grams != null ? Math.round(r.estimatedCo2Grams) + ' g' : '—'}</td>
            <td>
                <span class="text-success fw-semibold">${costSaving} DKK</span><br>
                <small class="text-muted">${co2Saving} gCO₂</small>
            </td>
            <td>${overrideLabel || '<span class="text-muted">—</span>'}</td>
            <td>
                <button class="btn btn-sm btn-outline-secondary"
                        onclick="openOverride(${r.id})">
                    <i class="bi bi-clock"></i> Override
                </button>
            </td>
        </tr>`;
    }).join('');

    document.getElementById('recTableContainer').innerHTML = `
        <div class="table-responsive">
            <table class="table table-hover mb-0">
                <thead class="table-dark">
                    <tr>
                        <th>Device</th>
                        <th>Suggested Start</th>
                        <th>Est. Cost</th>
                        <th>Est. CO₂</th>
                        <th>Savings vs Now</th>
                        <th>Override</th>
                        <th></th>
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        </div>`;
}

function openOverride(recId) {
    document.getElementById('overrideRecId').value = recId;
    // default to now + 1 hour
    const d = new Date(Date.now() + 3600000);
    document.getElementById('overrideTime').value =
        d.toISOString().substring(0, 16);
    new bootstrap.Modal(document.getElementById('overrideModal')).show();
}

async function submitOverride() {
    const id   = document.getElementById('overrideRecId').value;
    const time = document.getElementById('overrideTime').value;
    if (!time) { alert('Please choose a time.'); return; }

    try {
        await apiPatch(`recommendations/${id}/override`, {
            chosenStartTime: time + ':00'
        });
        bootstrap.Modal.getInstance(document.getElementById('overrideModal')).hide();
        showSuccess('alertArea', 'Override saved. You will be reminded when your window opens.');
        loadRecommendations();
    } catch (e) {
        showError('alertArea', 'Could not save override: ' + e.message);
    }
}

document.addEventListener('DOMContentLoaded', loadRecommendations);
