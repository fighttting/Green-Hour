# Green Hour – Testing Guide

## Prerequisites

Make sure the app is running:
```bash
docker compose up db        # start the database
# then run from VS Code: "GreenHour (local – Docker DB)"
```

Open the app at: **http://localhost:8080**  
Open Swagger UI at: **http://localhost:8080/swagger-ui.html**

---

## Step 1 – Seed the database (first run only)

The demo user (ID=1) is created automatically on startup.
You can verify this in Swagger UI:

```
GET /api/users/1
```
Expected: `200 OK` with `demo@greenhour.dk`

---

## Step 2 – Trigger a data poll

This loads real energy data from EnergiDataService into the database.

In Swagger UI:
```
POST /api/energy/poll
```
Expected: `200 OK` – `"Poll triggered successfully."`

Then verify data was stored:
```
GET /api/energy/current?zone=DK1
```
Expected: `200 OK` with a JSON object containing `spotPriceDkkKwh`, `co2IntensityGKwh`, `trafficLight`.

---

## Step 3 – Test the Dashboard (index.html)

1. Open **http://localhost:8080**
2. ✅ Four stat cards should show: Price, CO₂, Wind Share, Traffic Light
3. ✅ "My Devices" card shows "No devices yet" (correct for first run)
4. ✅ "Recommendations" card shows "No recommendations yet" (correct)
5. Switch zone from DK1 → DK2 and click Refresh
6. ✅ Stats update for DK2

---

## Step 4 – Test Device Management (devices.html)

1. Open **http://localhost:8080/devices.html**
2. ✅ Page loads with empty device list

### Add a device
3. Click **Add Device**
4. Fill in:
   - Name: `Washing Machine`
   - Type: `Washing Machine`
   - Energy/use: `0.9`
   - Duration: `60`
   - Flex window: `18:00` → `23:00`
5. Click **Add Device**
6. ✅ Modal closes, success alert appears, device appears in table

### Edit a device
7. Click the ✏️ pencil icon on the device
8. Change name to `Upstairs Washing Machine`
9. Click **Save Changes**
10. ✅ Table updates with new name

### Generate a recommendation
11. Click the 💡 lightbulb icon on the device
12. ✅ Success message: "Recommendation generated"

### Delete a device
13. Add a second test device (e.g. `Test EV Charger`)
14. Click the 🗑️ trash icon on it
15. Click OK in the confirm dialog
16. ✅ Device disappears from the table

---

## Step 5 – Test the Forecast (forecast.html)

1. Open **http://localhost:8080/forecast.html**
2. ✅ A Chart.js bar+line chart renders with coloured bars (green/yellow/red)
3. ✅ The hourly table below shows rows colour-coded by traffic light
4. Switch to DK2 and click Refresh
5. ✅ Chart and table update

---

## Step 6 – Test Recommendations (recommendations.html)

1. Open **http://localhost:8080/recommendations.html**
2. ✅ The recommendation you generated in Step 4 appears
3. Verify columns: Device, Suggested Start, Est. Cost, CO₂, Savings

### Override a recommendation
4. Click the **Override** button on a recommendation
5. Pick any date/time in the modal
6. Click **Confirm Override**
7. ✅ Row updates to show "Manual: [your time]" badge

---

## Step 7 – Test the Profile (profile.html)

1. Open **http://localhost:8080/profile.html**
2. ✅ Form loads with `Demo User`, `demo@greenhour.dk`, zone `DK1`
3. Change:
   - First Name to your name
   - Preference Mode to `Eco Friendly`
4. Click **Save Changes**
5. ✅ Green success alert: "Profile updated successfully!"
6. Refresh the page
7. ✅ Your changes are still there (persisted in DB)

---

## Step 8 – Test error handling

1. Open the browser DevTools (F12 → Console tab)
2. ✅ No red JS errors on any page
3. In Swagger UI, try:
   ```
   GET /api/users/999
   ```
   Expected: `404 Not Found` with JSON error body

---

## Step 9 – Test navigation

1. Click every navbar link
2. ✅ Active page is highlighted in the navbar
3. ✅ All pages load without errors
4. ✅ Footer appears on every page

---

## Quick Swagger smoke test (all endpoints)

| Method | Path | Expected |
|--------|------|----------|
| GET | /api/users/1 | 200 – demo user |
| GET | /api/users/1/devices | 200 – device list |
| GET | /api/energy/current?zone=DK1 | 200 – snapshot (after poll) |
| GET | /api/energy/forecast?zone=DK1 | 200 – list of snapshots |
| GET | /api/users/1/recommendations | 200 – recommendation list |
| POST | /api/energy/poll | 200 – "Poll triggered" |
| GET | /api/users/999 | 404 – "User not found" |
| POST | /api/users/1/devices (empty body) | 400 – validation error |

---

## Common issues

| Symptom | Fix |
|---------|-----|
| Dashboard shows "—" for all stats | Run `POST /api/energy/poll` in Swagger first |
| Forecast page shows "No forecast data" | Same — trigger a poll first |
| `No snapshot for DK1 at ...` in logs | Expected before first poll — trigger it |
| Port 8080 already in use | `lsof -i :8080` then `kill -9 <PID>` |
| DB connection refused | Make sure `docker compose up db` is running |
