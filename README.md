# Green Hour – Developer Setup

## Prerequisites
- Java 21
- Maven 3.9+
- Docker Desktop

---

## Option A: Full Docker stack (API + DB + pgAdmin)

```bash
docker compose up --build
```

| URL | What |
|-----|------|
| http://localhost:8080/swagger-ui.html | Swagger UI |
| http://localhost:8080/api-docs | Raw OpenAPI JSON |
| http://localhost:5050 | pgAdmin (admin@greenhour.dk / admin) |

To stop:
```bash
docker compose down
```
To stop AND wipe the database:
```bash
docker compose down -v
```

---

## Option B: DB in Docker, app in VS Code

**Step 1 — start only the database:**
```bash
docker compose up db
```

**Step 2 — run from VS Code:**
- Open the Run & Debug panel (Cmd+Shift+D)
- Select **"GreenHour (local – Docker DB)"**
- Press the green ▶ button

The `local` Spring profile is pre-configured in `.vscode/launch.json`.
It connects to `localhost:5432` where Docker exposes PostgreSQL.

**Swagger UI is at:** http://localhost:8080/swagger-ui.html

---

## Stopping things

| What to stop | Command |
|---|---|
| Docker containers | `docker compose down` |
| Kill port 8080 if stuck | `lsof -i :8080` then `kill -9 <PID>` |
| Check what Docker is running | `docker compose ps` |
| See API logs in Docker | `docker compose logs -f api` |

---

## CO2 Signal API key (optional)

Without a key the app still works — it falls back to EnergiDataService CO₂ data.
To add the key once you have it:

**Docker:** set it in `docker-compose.yml`:
```yaml
GREENHOUR_API_CO2SIGNAL_API_KEY: "your-key-here"
```

**VS Code:** add it to `application-local.properties`:
```properties
greenhour.api.co2signal.api-key=your-key-here
```

Get a free key at https://www.co2signal.com
