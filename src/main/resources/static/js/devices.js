/* ─────────────────────────────────────────────
   Green Hour – devices.js
   CRUD operations for devices using fetch()
   ───────────────────────────────────────────── */

async function loadDevices() {
    showLoading('deviceTableContainer');
    try {
        const devices = await apiGet(`users/${CURRENT_USER_ID}/devices`);
        renderDeviceTable(devices);
    } catch (e) {
        showError('alertArea', 'Failed to load devices: ' + e.message);
        document.getElementById('deviceTableContainer').innerHTML = '';
    }
}

function renderDeviceTable(devices) {
    if (devices.length === 0) {
        document.getElementById('deviceTableContainer').innerHTML = `
            <div class="text-center py-5 text-muted">
                <i class="bi bi-plug fs-1"></i>
                <p class="mt-2">No devices yet. Click <strong>Add Device</strong> to get started.</p>
            </div>`;
        return;
    }

    const rows = devices.map(d => `
        <tr>
            <td><strong>${d.name}</strong></td>
            <td>${d.type.replace(/_/g, ' ')}</td>
            <td>${d.estimatedEnergyKwh != null ? d.estimatedEnergyKwh + ' kWh' : '—'}</td>
            <td>${d.estimatedDurationMinutes != null ? d.estimatedDurationMinutes + ' min' : '—'}</td>
            <td>
                ${d.flexWindowStart ? d.flexWindowStart.substring(0,5) : '—'}
                – 
                ${d.flexWindowEnd ? d.flexWindowEnd.substring(0,5) : '—'}
            </td>
            <td>
                <button class="btn btn-sm btn-outline-success me-1"
                        onclick="openEditModal(${d.id}, '${d.name}', ${d.estimatedEnergyKwh}, ${d.estimatedDurationMinutes}, '${d.flexWindowStart || ''}', '${d.flexWindowEnd || ''}')">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-sm btn-outline-primary me-1"
                        onclick="generateRecommendation(${d.id}, '${d.name}')">
                    <i class="bi bi-lightbulb"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger"
                        onclick="deleteDevice(${d.id}, '${d.name}')">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>`).join('');

    document.getElementById('deviceTableContainer').innerHTML = `
        <div class="table-responsive">
            <table class="table table-hover mb-0">
                <thead class="table-dark">
                    <tr>
                        <th>Name</th>
                        <th>Type</th>
                        <th>Energy/use</th>
                        <th>Duration</th>
                        <th>Flex Window</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>${rows}</tbody>
            </table>
        </div>`;
}

async function createDevice() {
    const name     = document.getElementById('inputName').value.trim();
    const type     = document.getElementById('inputType').value;
    const kwh      = parseFloat(document.getElementById('inputKwh').value) || null;
    const duration = parseInt(document.getElementById('inputDuration').value)  || null;
    const winStart = document.getElementById('inputWindowStart').value || null;
    const winEnd   = document.getElementById('inputWindowEnd').value   || null;

    if (!name || !type) {
        showError('modalAlert', 'Please fill in at least Name and Type.');
        return;
    }

    try {
        await apiPost(`users/${CURRENT_USER_ID}/devices`, {
            name, type,
            estimatedEnergyKwh: kwh,
            estimatedDurationMinutes: duration,
            flexWindowStart: winStart,
            flexWindowEnd:   winEnd
        });

        bootstrap.Modal.getInstance(document.getElementById('addDeviceModal')).hide();
        showSuccess('alertArea', `Device "${name}" added successfully.`);
        loadDevices();
    } catch (e) {
        showError('modalAlert', 'Could not add device: ' + e.message);
    }
}

function openEditModal(id, name, kwh, duration, winStart, winEnd) {
    document.getElementById('editDeviceId').value      = id;
    document.getElementById('editName').value          = name;
    document.getElementById('editKwh').value           = kwh || '';
    document.getElementById('editDuration').value      = duration || '';
    document.getElementById('editWindowStart').value   = winStart ? winStart.substring(0,5) : '';
    document.getElementById('editWindowEnd').value     = winEnd   ? winEnd.substring(0,5)   : '';
    new bootstrap.Modal(document.getElementById('editDeviceModal')).show();
}

async function saveDevice() {
    const id       = document.getElementById('editDeviceId').value;
    const name     = document.getElementById('editName').value.trim();
    const kwh      = parseFloat(document.getElementById('editKwh').value)      || null;
    const duration = parseInt(document.getElementById('editDuration').value)    || null;
    const winStart = document.getElementById('editWindowStart').value || null;
    const winEnd   = document.getElementById('editWindowEnd').value   || null;

    try {
        await apiPatch(`users/${CURRENT_USER_ID}/devices/${id}`, {
            name,
            estimatedEnergyKwh:      kwh,
            estimatedDurationMinutes: duration,
            flexWindowStart: winStart,
            flexWindowEnd:   winEnd
        });
        bootstrap.Modal.getInstance(document.getElementById('editDeviceModal')).hide();
        showSuccess('alertArea', 'Device updated successfully.');
        loadDevices();
    } catch (e) {
        showError('alertArea', 'Could not update device: ' + e.message);
    }
}

async function deleteDevice(id, name) {
    if (!confirm(`Delete device "${name}"? This cannot be undone.`)) return;
    try {
        await apiDelete(`users/${CURRENT_USER_ID}/devices/${id}`);
        showSuccess('alertArea', `Device "${name}" deleted.`);
        loadDevices();
    } catch (e) {
        showError('alertArea', 'Could not delete device: ' + e.message);
    }
}

async function generateRecommendation(deviceId, name) {
    try {
        await apiPost(`devices/${deviceId}/recommendations`, {});
        showSuccess('alertArea', `Recommendation generated for "${name}". View it on the Recommendations page.`);
    } catch (e) {
        showError('alertArea', 'Could not generate recommendation: ' + e.message);
    }
}

document.addEventListener('DOMContentLoaded', loadDevices);
