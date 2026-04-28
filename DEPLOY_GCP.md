# Green Hour – Google Cloud Deployment Guide

## Prerequisites
1. Install [Google Cloud CLI](https://cloud.google.com/sdk/docs/install)
2. Redeem your coupon at https://console.cloud.google.com/billing
3. Java 21 + Maven installed locally

---

## Step 1 – Set up Google Cloud project

```bash
# Login
gcloud auth login

# Create a new project (or reuse one)
gcloud projects create greenhour-app --name="Green Hour"
gcloud config set project greenhour-app

# Enable billing: go to https://console.cloud.google.com/billing
# and link your coupon code 0UFW-AJN9-D7MK-T1C3

# Enable required APIs
gcloud services enable appengine.googleapis.com
gcloud services enable sqladmin.googleapis.com
```

---

## Step 2 – Create PostgreSQL database (Cloud SQL)

```bash
# Create a PostgreSQL 16 instance (~2-3 min)
gcloud sql instances create greenhour-db \
  --database-version=POSTGRES_16 \
  --tier=db-f1-micro \
  --region=europe-west1

# Set the postgres user password
gcloud sql users set-password postgres \
  --instance=greenhour-db \
  --password=YourSecurePassword123

# Create the database
gcloud sql databases create greenhour --instance=greenhour-db

# Get the public IP of your Cloud SQL instance
gcloud sql instances describe greenhour-db --format="value(ipAddresses[0].ipAddress)"
```

---

## Step 3 – Update app.yaml

Edit `app.yaml` and replace:
- `REPLACE_WITH_CLOUD_SQL_IP` → the IP from Step 2
- `REPLACE_WITH_DB_PASSWORD` → `YourSecurePassword123`

Also authorize your Cloud SQL instance to accept connections:
```bash
# Get your current IP
curl ifconfig.me

# Authorize it in Cloud SQL
gcloud sql instances patch greenhour-db \
  --authorized-networks=YOUR_IP/32
```

---

## Step 4 – Build and deploy

```bash
# Build the fat JAR
mvn clean package -DskipTests

# Initialize App Engine (choose europe-west1 or europe-west3)
gcloud app create --region=europe-west1

# Deploy!
gcloud app deploy

# Open in browser
gcloud app browse
```

Your app will be live at: `https://greenhour-app.ew.r.appspot.com`

---

## Step 5 – Trigger first data poll

Once deployed, open Swagger UI at:
`https://greenhour-app.ew.r.appspot.com/swagger-ui.html`

Then call:
`POST /api/energy/poll`

---

## Cost estimate (with €300 free credit from coupon)
| Service | Estimated cost |
|---|---|
| App Engine F2 (1 instance) | ~€0.05/hour |
| Cloud SQL db-f1-micro | ~€0.02/hour |
| **Total for demo** | **<€5 for a weekend** |

The €300 credit expires 10/30/2026 — plenty of time.

---

## Useful commands
```bash
# View live logs
gcloud app logs tail -s default

# Stop all instances (to save credit)
gcloud app versions stop v1

# Re-deploy after code changes
mvn clean package -DskipTests && gcloud app deploy
```
