# LifeLink — Blood Bank & Donor Management System

![Java 21](https://img.shields.io/badge/Java-21_LTS-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.1-green.svg)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16_Alpine-blue.svg)
![React](https://img.shields.io/badge/React-18.3-cyan.svg)
![Vite](https://img.shields.io/badge/Vite-6.0-purple.svg)
![FastAPI](https://img.shields.io/badge/FastAPI-0.115-009688.svg)
![Python](https://img.shields.io/badge/Python-3.11+-3776AB.svg)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED.svg)

LifeLink is a production-grade, layered monolithic Blood Bank & Donor Management System designed for hospital networks and regional blood transfusion centers. The platform orchestrates the complete donor lifecycle, vital signs screening, phlebotomy tracking, multi-component inventory governance, and hospital supply requisitions with **pessimistic concurrency reservation** and zero double-allocation guarantees.

---

## Architecture Overview

```mermaid
graph TD
    Client["React 18 SPA (Vite 6 / Port 3000)"]
    Nginx["Nginx Reverse Proxy & Static Server"]
    Gateway["Spring Security 6 (Stateless JWT Filter)"]
    Controllers["Spring Boot 3.4.1 REST Controllers"]
    Services["Business Service Layer (Transactional)"]
    LockEngine["Pessimistic Concurrency Engine (SELECT FOR UPDATE)"]
    Postgres[("PostgreSQL 16 Relational Database")]
    Scheduler["Spring Schedulers (Daily Expiry & Stock Audits)"]
    AIService["Python FastAPI AI Service (Port 8001 / LabInsight AI)"]
    PrivateStorage["Private File Storage (/data/lab-reports)"]

    Client -->|HTTP / SPA| Nginx
    Nginx -->|Reverse Proxy /api/| Gateway
    Gateway --> Controllers
    Controllers --> Services
    Services --> LockEngine
    LockEngine --> Postgres
    Services --> Postgres
    Services -->|Multipart Stream / Internal API Key| AIService
    Services -->|UUID Storage + SHA-256 Checksum| PrivateStorage
    Scheduler -->|Background Cron| Services
```

---

## Key Clinical Features & Capabilities

1. **Role-Based Portals:**
   - **Administrator:** Live stock matrix, quarantine lab release console, requisition dispatch console, hospital approvals, donor registry, and RFC-4180 CSV reports.
   - **Blood Donor:** ABO/Rh profile badge, live 56-day rest window countdown progress bar, appointment booking/cancellation (>24h notice), donation history log, and self-screening checklist.
   - **Hospital Facility:** Facility verification credentials, read-only live central bank inventory browser, multi-item emergency requisition builder, and real-time fulfillment tracker.

2. **Pessimistic Concurrency Reservation:**
   - Atomic unit reservation using `@Lock(LockModeType.PESSIMISTIC_WRITE)` executes SQL `SELECT ... FOR UPDATE` on `blood_unit`.
   - First-Expired, First-Out (FEFO) allocation algorithm prioritizes units nearing expiration.
   - Storage-level partial unique index `idx_active_unit_reservation` guarantees that competing emergency orders cannot claim the same blood unit simultaneously.

3. **Multi-Component Inventory Governance:**
   - Automated component shelf-life calculation upon phlebotomy:
     - **Platelets:** 5 days
     - **Whole Blood:** 35 days
     - **Packed Red Blood Cells (RBC):** 42 days
     - **Fresh Frozen Plasma (FFP):** 365 days
     - **Cryoprecipitate:** 365 days
   - Clinical lab release review (`RELEASE` &rarr; `AVAILABLE`, `REJECT` &rarr; `DISCARDED`, `HOLD`).
   - Manual discard with mandatory clinical justification audit.

4. **Automated Schedulers & Real-Time Alerts:**
   - **Nightly Expiry Sweep (01:00 AM):** Auto-transitions units exceeding shelf-life to `EXPIRED` status and alerts administrators.
   - **Morning Threshold Audit (06:00 AM):** Compares available units against configurable `StockThreshold` minimums and issues warnings.
   - In-app notification center with real-time polling unread badge.

5. **LifeLink LabInsight AI — Laboratory Report Intelligence & Decision Support:**
   - **Document Extraction (PyMuPDF / OCR):** Ingests digital PDFs and scanned blood reports (PNG/JPEG), extracting analyte names, measured values, units, and laboratory reference ranges.
   - **LOINC Standardization & UCUM Unit Normalization:** Resolves varied laboratory naming conventions to canonical clinical identifiers and converts compatible measurement units (e.g., $1\text{ mmol/L} = 18.0182\text{ mg/dL}$ glucose; $1\text{ g/dL} = 10\text{ g/L}$ hemoglobin).
   - **Deterministic Reference Range Engine:** Flags values (`LOW`, `NORMAL`, `HIGH`, `CRITICAL_REVIEW_REQUIRED`) using originating laboratory bounds and clinical panic thresholds.
   - **Longitudinal Cross-Laboratory Delta Engine:** Aligns multi-center reports from the same patient across dates, calculating absolute changes ($\Delta$) and percentage changes ($\%\Delta$) with automated warnings for methodological differences.
   - **Rule-Based Clinical Decision Support with Curated Citations:** Non-diagnostic, plain-language patient summaries alongside clinician diagnostic briefs citing approved medical sources (NIH/NHLBI, MedlinePlus, Mayo Clinic Laboratories, American Society of Hematology, American Diabetes Association).
   - **Human-in-the-Loop & Doctor Sign-Off:** Interactive split-screen document verification and formal clinician review workflow with digital sign-off and license recording.

---

## Live Demo Personas & Credentials

The application initializes on startup with pre-seeded demo accounts:

| Role | Email | Password | Persona & Initial State |
|---|---|---|---|
| **ADMIN** | `admin@lifelink.org` | `Admin@12345` | System Administrator (Full platform governance) |
| **DONOR** | `donor@lifelink.org` | `Donor@12345` | John Doe (O+ blood type, 3 past donations, eligible now) |
| **DONOR (Gold)** | `sarah.j@example.com` | `Donor@12345` | Sarah Jenkins (A+ blood type, 5 past donations) |
| **DONOR (Deferred)** | `david.k@example.com` | `Donor@12345` | David Kim (B- blood type, temporary 20-day dental deferral) |
| **HOSPITAL (Verified)**| `hospital@lifelink.org` | `Hospital@12345` | Metro General Hospital (Verified partner, active emergency order) |
| **HOSPITAL (Pending)** | `clinic@stjude.org` | `Hospital@12345` | St. Jude Regional Clinic (Awaiting admin license verification) |

---

## Quick Start (Development & Local Run)

### Prerequisites
- **Java 21 LTS** (Temurin recommended)
- **Node.js 20+** and **npm**
- **Docker** and **Docker Compose** (for PostgreSQL)

### Step 1: Start PostgreSQL Database
```bash
docker compose up -d postgres
```

### Step 2: Start Spring Boot Backend
```bash
cd backend
# Set DB_USER=lifelink_user DB_PASSWORD=lifelink_pass (matching docker-compose defaults)
./gradlew.bat bootRun    # Windows
./gradlew bootRun        # Linux/macOS
```
*Backend runs on `http://localhost:8080`. Flyway automatically applies migrations, and synthetic seed data initializes on first launch.*

### Step 3: Start Python AI & LabInsight Service
```bash
cd ai-service
pip install -r requirements.txt
uvicorn app.main:app --port 8001
```
*AI service runs on `http://localhost:8001` providing OCR, LOINC standardizer, unit converter, and RAG interpretation.*

### Step 4: Start React Frontend
```bash
cd frontend
npm install
npm run dev
```
*Frontend runs on `http://localhost:3000` with automated reverse-proxying to `http://localhost:8080`.*

---

## One-Command Production Run (Docker Compose)

To run the complete 4-tier containerized stack (PostgreSQL + Spring Boot + Python AI Service + Nginx React):
```bash
docker compose up --build
```
- **Web Application:** `http://localhost:3000`
- **Backend API:** `http://localhost:8080`
- **AI Service (Health / Docs):** `http://localhost:8001/health`
- **Swagger / OpenAPI Documentation:** `http://localhost:8080/swagger-ui.html`

---

## Test Execution & Verification

### Run Spring Boot Backend Test Suite
```bash
cd backend
./gradlew.bat test       # Windows
./gradlew test           # Linux/macOS
```
*Runs all 22 tests, including pessimistic locking concurrency tests, storage security, duplicate detection, and LabInsight services.*

### Run Python AI Service Unit & Scenario Tests
```bash
cd ai-service
pytest tests/
```
*Runs all 15 unit and scenario test cases for LOINC mapping, unit conversion, reference range evaluation, and cross-lab comparisons.*

### Verify Frontend Production Build
```bash
cd frontend
npm run build
```

---

## Project Documentation Index

- [Implementation Plan (Stage 0)](./STAGE_0_IMPLEMENTATION_PLAN.md)
- [LabInsight AI Implementation Plan](./STAGE_LABINSIGHT_IMPLEMENTATION_PLAN.md)
- [IEEE 830 Software Requirements Specification (SRS)](./docs/SRS_DOCUMENT.md)
- [Database Schema Design & ER Diagram](./docs/DATABASE_DESIGN.md)
- [REST API Specification](./docs/API_SPECIFICATION.md)
- [Academic Syllabus to Codebase Mapping](./docs/SYLLABUS_MAPPING.md)
- [Viva & Technical Interview Q&A Cheatsheet](./docs/VIVA_CHEATSHEET.md)
