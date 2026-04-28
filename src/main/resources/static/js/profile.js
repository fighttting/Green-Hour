/* ─────────────────────────────────────────────
   Green Hour – profile.js
   ───────────────────────────────────────────── */

async function loadProfile() {
    try {
        const user = await apiGet(`users/${CURRENT_USER_ID}`);
        renderForm(user);
    } catch (e) {
        showError('alertArea',
            'Could not load profile. Make sure a user with ID 1 exists. ' +
            'You can create one via <code>POST /api/users</code> in Swagger UI.');
        document.getElementById('profileForm').innerHTML = '';
    }
}

function renderForm(user) {
    document.getElementById('profileForm').innerHTML = `
        <div class="row g-3">
            <div class="col-md-6">
                <label class="form-label fw-semibold">First Name</label>
                <input type="text" class="form-control" id="pfFirstName" value="${user.firstName || ''}">
            </div>
            <div class="col-md-6">
                <label class="form-label fw-semibold">Last Name</label>
                <input type="text" class="form-control" id="pfLastName" value="${user.lastName || ''}">
            </div>
            <div class="col-12">
                <label class="form-label fw-semibold">Email</label>
                <input type="email" class="form-control" value="${user.email}" disabled>
                <small class="text-muted">Email cannot be changed here.</small>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-semibold">Energy Zone</label>
                <select class="form-select" id="pfZone">
                    <option value="DK1" ${user.energyZone === 'DK1' ? 'selected' : ''}>DK1 – West Denmark</option>
                    <option value="DK2" ${user.energyZone === 'DK2' ? 'selected' : ''}>DK2 – East Denmark</option>
                </select>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-semibold">Preference Mode</label>
                <select class="form-select" id="pfMode">
                    <option value="COST_SAVING"  ${user.preferenceMode === 'COST_SAVING'  ? 'selected' : ''}>💰 Cost Saving</option>
                    <option value="ECO_FRIENDLY" ${user.preferenceMode === 'ECO_FRIENDLY' ? 'selected' : ''}>🌿 Eco Friendly</option>
                </select>
            </div>
            <div class="col-12">
                <label class="form-label fw-semibold">Electricity Provider</label>
                <input type="text" class="form-control" id="pfProvider" value="${user.electricityProvider || ''}" placeholder="e.g. Ørsted">
            </div>
            <div class="col-12 mt-3">
                <button class="btn btn-gh" onclick="saveProfile()">
                    <i class="bi bi-save"></i> Save Changes
                </button>
            </div>
        </div>`;
}

async function saveProfile() {
    const patch = {
        firstName:           document.getElementById('pfFirstName').value.trim() || null,
        lastName:            document.getElementById('pfLastName').value.trim()  || null,
        energyZone:          document.getElementById('pfZone').value,
        preferenceMode:      document.getElementById('pfMode').value,
        electricityProvider: document.getElementById('pfProvider').value.trim() || null
    };

    try {
        await apiPatch(`users/${CURRENT_USER_ID}`, patch);
        showSuccess('alertArea', 'Profile updated successfully!');
    } catch (e) {
        showError('alertArea', 'Could not save profile: ' + e.message);
    }
}

document.addEventListener('DOMContentLoaded', loadProfile);
