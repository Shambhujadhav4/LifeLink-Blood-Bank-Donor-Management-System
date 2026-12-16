# LifeLink LabInsight AI — Laboratory Report Intelligence System
## Comprehensive Architectural Specification & Implementation Plan (Phase 0)

> **Document Version:** 1.0.0  
> **Target System:** LifeLink — Blood Bank & Donor Management System  
> **New Extension:** LifeLink LabInsight AI (Clinical Decision-Support & Cross-Laboratory Intelligence)  
> **Status:** ⏳ ARCHITECTURAL DESIGN & IMPLEMENTATION PLAN AWAITING REVIEW  

---

## 1. EXECUTIVE SUMMARY & CLINICAL GOVERNANCE

### 1.1 Objective & Clinical Scope
The **LifeLink LabInsight AI** module extends the existing LifeLink enterprise healthcare platform with intelligent laboratory report processing, normalization, longitudinal trend comparison, and evidence-based clinical decision-support. 

Patients and healthcare providers frequently receive laboratory results from disparate diagnostic providers (e.g., Quest Diagnostics, LabCorp, hospital pathology labs, local diagnostic centers). These reports differ drastically in formatting, nomenclature (e.g., "Hb" vs. "HGB" vs. "Haemoglobin"), measurement units (e.g., mg/dL vs. mmol/L), reference ranges, and analytical methods. 

LabInsight AI bridges these disparities by:
1. Extracting structured data from digital PDFs, scanned documents, and images.
2. Standardizing test nomenclature to canonical clinical terms (LOINC mapped).
3. Normalizing compatible measurement units (UCUM standard).
4. Evaluating values against the originating laboratory's reference intervals.
5. Providing cross-laboratory longitudinal comparisons and trend analysis.
6. Generating dual-audience explanations: plain-language summaries for patients and structured, evidence-grounded insights for qualified clinicians.
7. Facilitating formal human-in-the-loop clinician reviews.

### 1.2 Clinical Decision-Support & Non-Diagnostic Principle
```
+---------------------------------------------------------------------------------------------------+
|                                  CRITICAL CLINICAL NOTICE                                         |
| LifeLink LabInsight AI functions strictly as a Clinical Decision-Support (CDS) and laboratory     |
| report interpretation tool. It is NOT an autonomous medical diagnostic device.                    |
|                                                                                                   |
| 1. The software NEVER issues a definitive medical diagnosis.                                      |
| 2. The software NEVER prescribes, recommends, or modifies pharmaceutical therapy or treatment.    |
| 3. All AI-generated insights represent probabilistic associations grounded in approved literature |
|    and require formal clinical correlation by a licensed physician.                              |
| 4. Incomplete or uncertain laboratory extractions mandate manual human review.                    |
+---------------------------------------------------------------------------------------------------+
```

---

## 2. EXISTING REPOSITORY ARCHITECTURE & INTEGRATION BOUNDARIES

### 2.1 Current Codebase Audit
| Architectural Layer | Existing Technology Stack | Repository Location | Existing Responsibilities |
| :--- | :--- | :--- | :--- |
| **Frontend Presentation** | React 18.3.1, Vite 6.0.1, React Router v6.28.0, Axios 1.7.9, Lucide React | `frontend/src/` | SPA with role-based routing (`ADMIN`, `DONOR`, `HOSPITAL`), token storage, responsive dashboards |
| **Backend Application** | Java 21, Spring Boot 3.4.1, Spring Security 6, Spring Data JPA, Hibernate, Flyway | `backend/src/main/` | Layered monolith: Auth, Donor, Hospital, Appointment, Screening, Donation, Inventory, Requisitions |
| **Database & Persistence**| PostgreSQL 16 (Flyway V1 schema, 17 tables), HikariCP pool | `backend/src/main/resources/db/migration/` | Relational tables, ACID transactions, UUID primary keys, pessimistic row-level locks |
| **Container & Networking**| Docker, Docker Compose, Nginx (Alpine) | `docker-compose.yml`, `frontend/Dockerfile`, `backend/Dockerfile` | 3-service topology: `postgres:5432`, `backend:8080`, `frontend:80` on `lifelink-net` bridge network |

### 2.2 Integration Principles & Non-Destructive Invariants
1. **Preserve All Existing Workflows:** Blood donation screening, phlebotomy, component separation, quarantine release, inventory reservation, and hospital requisition workflows remain completely untouched.
2. **Spring Boot Remains Master of Identity & Authority:** The Python AI service will **never** have direct external internet exposure or public endpoints. It communicates exclusively within the private Docker bridge network (`lifelink-net`) as a downstream worker for Spring Boot.
3. **Stateless JWT Security Consistency:** All LabInsight endpoints enforce Spring Security role authorization and tenant ownership checks.

---

## 3. PROPOSED SYSTEM ARCHITECTURE & TOPOLOGY

### 3.1 Multi-Tier Component Topology
```
                                        +---------------------------------------+
                                        |          End User Browser             |
                                        | (Patient, Doctor, Hospital, Admin)    |
                                        +---------------------------------------+
                                                            |
                                                   HTTPS / JSON (Port 80/443)
                                                            v
+---------------------------------------------------------------------------------------------------------------+
| Nginx Reverse Proxy (Frontend Container)                                                                     |
|   ├── Static React 18 SPA Delivery (/index.html, /assets/*)                                                   |
|   └── Reverse Proxy to Backend API (/api/v1/* -> backend:8080)                                               |
+---------------------------------------------------------------------------------------------------------------+
                                                            |
                                                            v
+---------------------------------------------------------------------------------------------------------------+
| Spring Boot 3.4.1 Application Server (Backend Container: 8080)                                               |
|   ├── Spring Security 6 (Stateless JWT Filter, RBAC Enforcement)                                              |
|   ├── LabInsight Controller Layer (/api/v1/lab-reports/**, /api/v1/lab-analyses/**)                           |
|   ├── Private Storage Service (Local / Secure Object Store for encrypted raw report PDFs/Images)             |
|   ├── Lab Report & Clinical Review Service (Workflow orchestration, approval state machine)                  |
|   └── Asynchronous REST Client / Analysis Dispatcher                                                         |
+---------------------------------------------------------------------------------------------------------------+
                |                                                               |
    JDBC / SQL (Port 5432)                                       HTTP Internal Private REST (Port 8001)
                v                                                               v
+-----------------------------------------------+       +-------------------------------------------------------+
| PostgreSQL 16 Database                        |       | Python FastAPI AI Processing Service (8001)           |
| (Existing 17 Tables + 7 LabInsight Tables)   |       |   ├── Document Processor (PyMuPDF / PDF text extractor)
|   ├── app_user (Expanded Roles)               |       |   ├── OCR Engine (OpenCV + Tesseract / PaddleOCR)     |
|   ├── lab_report & lab_test_result            |       |   ├── Test Standardizer (LOINC Canonical Map)         |
|   ├── lab_analysis & analysis_finding         |       |   ├── Unit Converter (UCUM Dimensional Normalizer)    |
|   ├── lab_comparison & clinician_review       |       |   ├── Reference Range Engine (Deterministic Bounds)   |
|   └── data_consent & audit_log                |       |   ├── Cross-Lab Comparator (Delta & Trend Engine)     |
+-----------------------------------------------+       |   ├── Clinical Rules Engine (Guideline Verification)  |
                                                        |   └── RAG Interpreter (Curated Medical Evidence Base) |
                                                        +-------------------------------------------------------+
```

### 3.2 End-to-End Operational Sequence
```mermaid
sequenceDiagram
    autonumber
    actor User as Patient / Doctor
    participant React as React Frontend
    participant SB as Spring Boot Backend
    participant Storage as Private File Storage
    participant DB as PostgreSQL 16
    participant AI as Python AI Service

    User->>React: Upload Lab Report (PDF / Image) & Select Patient
    React->>SB: POST /api/v1/lab-reports (Multipart) with JWT
    SB->>SB: Validate file type, size, MIME & patient ownership
    SB->>Storage: Store file in private directory (UUID named)
    SB->>DB: Insert lab_report (Status: UPLOADED)
    SB->>AI: POST /internal/v1/process-report (file_path, patient_id)
    Note over AI: 1. Extract digital text / OCR<br/>2. Standardize tests (LOINC)<br/>3. Normalize units (UCUM)<br/>4. Evaluate reference ranges
    AI-->>SB: Return Extracted Raw & Normalized Results with Confidence
    SB->>DB: Save lab_test_result entries (Status: EXTRACTED)
    SB-->>React: Return Report ID & Extracted Results
    React->>User: Display Verification UI (Show raw vs extracted, flags)
    User->>React: Confirm or Correct Extracted Fields
    React->>SB: PUT /api/v1/lab-reports/{id}/results (Confirm Data)
    SB->>DB: Update confirmed values (Status: VERIFIED)
    SB->>AI: POST /internal/v1/analyze-report (report_id, verified_results)
    Note over AI: 1. Clinical Rules Check<br/>2. Longitudinal Trend Delta<br/>3. RAG Evidence Retrieval
    AI-->>SB: Structured Findings, Sources & Possible Associations
    SB->>DB: Save lab_analysis & analysis_finding (Status: ANALYZED)
    SB-->>React: Analysis Ready Notification
    React->>User: Render Patient & Doctor Views
```

---

## 4. IDENTITY, ROLES & PERMISSIONS MAPPING

### 4.1 Role Model Expansion
The existing system defines three roles in `app_user`: `ADMIN`, `DONOR`, `HOSPITAL`.
To accommodate laboratory workflows without breaking existing assumptions:
1. **Extend `Role` Enum:** Add `PATIENT` and `DOCTOR`.
2. **Support Hybrid Donors:** A registered `DONOR` is inherently an individual patient who undergoes blood screening. The system will allow `DONOR` users to access LabInsight AI patient features seamlessly.
3. **Support Hospital Doctors:** A `HOSPITAL` institution can have associated medical officers (`DOCTOR`), or licensed individual practitioners can register directly as `DOCTOR`.

```
                    +---------------------------+
                    |          Role             |
                    +---------------------------+
                    | ADMIN                     |
                    | DONOR (Implicit Patient)  |
                    | HOSPITAL (Institution)    |
                    | PATIENT (Direct Patient)  |
                    | DOCTOR (Clinician Review) |
                    +---------------------------+
```

### 4.2 Role & Permission Matrix
| Capability / Endpoint | DONOR / PATIENT | DOCTOR | HOSPITAL | ADMIN |
| :--- | :---: | :---: | :---: | :---: |
| Upload Personal Lab Report (`POST /api/v1/lab-reports`) | ✅ (Self only) | ✅ (Assigned) | ✅ (Admitted) | ✅ (All) |
| View Own Lab Reports (`GET /api/v1/lab-reports`) | ✅ (Own records) | ✅ (Assigned) | ✅ (Hospital) | ✅ (All) |
| Verify & Correct Extracted Fields | ✅ (Self) | ✅ | ✅ | ✅ |
| Trigger Analysis (`POST /api/v1/lab-reports/{id}/analyze`) | ✅ | ✅ | ✅ | ✅ |
| View Patient-Friendly Summary | ✅ | ✅ | ✅ | ✅ |
| View Doctor Clinical Explanation & Sources | ❌ | ✅ | ✅ | ✅ |
| Record Clinician Assessment (`POST .../review`) | ❌ | ✅ (Licensed) | ❌ (Staff) | ✅ (Chief) |
| Compare Multi-Lab Reports (`POST /compare`) | ✅ (Own) | ✅ (Assigned) | ✅ | ✅ |
| Manage System Test Dictionary & RAG Evidence | ❌ | ❌ | ❌ | ✅ |

---

## 5. DATABASE DESIGN & FLYWAY MIGRATION SPECIFICATION

A new versioned Flyway migration `V2__labinsight_ai_schema.sql` will be introduced. It leaves all 17 existing tables intact and adds 7 specialized entities with full relational integrity and audit trails.

### 5.1 Entity Relationship Diagram (LabInsight Schema)
```mermaid
erDiagram
    app_user ||--o{ lab_report : "owns / uploads"
    app_user ||--o{ clinician_review : "conducts review"
    app_user ||--o{ data_consent : "grants consent"
    lab_report ||--|{ lab_test_result : "contains"
    lab_report ||--o| lab_analysis : "generates"
    lab_analysis ||--|{ analysis_finding : "produces"
    lab_analysis ||--o{ clinician_review : "receives"
    lab_report ||--o{ lab_comparison : "base report"
    lab_report ||--o{ lab_comparison : "target report"

    lab_report {
        UUID id PK
        UUID patient_id FK
        UUID uploaded_by FK
        VARCHAR laboratory_name
        VARCHAR report_identifier
        DATE collection_date
        DATE report_date
        VARCHAR file_storage_path
        VARCHAR file_checksum_sha256
        VARCHAR status
        DECIMAL extraction_confidence
        TIMESTAMPTZ created_at
    }

    lab_test_result {
        UUID id PK
        UUID report_id FK
        VARCHAR raw_test_name
        VARCHAR canonical_test_code
        VARCHAR loinc_code
        VARCHAR raw_value
        DECIMAL numeric_value
        VARCHAR raw_unit
        DECIMAL normalized_value
        VARCHAR normalized_unit
        DECIMAL ref_range_low
        DECIMAL ref_range_high
        VARCHAR ref_range_text
        VARCHAR flag
        BOOLEAN is_manually_corrected
        DECIMAL confidence_score
    }

    lab_analysis {
        UUID id PK
        UUID report_id FK
        VARCHAR model_version
        VARCHAR ruleset_version
        VARCHAR overall_risk_level
        TEXT executive_summary_patient
        TEXT executive_summary_clinician
        TIMESTAMPTZ created_at
    }

    analysis_finding {
        UUID id PK
        UUID analysis_id FK
        UUID test_result_id FK
        VARCHAR finding_type
        VARCHAR severity
        TEXT interpretation_patient
        TEXT interpretation_clinician
        JSONB possible_clinical_associations
        JSONB evidence_sources
        TIMESTAMPTZ created_at
    }

    clinician_review {
        UUID id PK
        UUID analysis_id FK
        UUID reviewer_id FK
        VARCHAR review_status
        TEXT clinical_assessment
        TEXT internal_notes
        TIMESTAMPTZ reviewed_at
    }

    lab_comparison {
        UUID id PK
        UUID patient_id FK
        UUID baseline_report_id FK
        UUID comparative_report_id FK
        JSONB matching_tests_delta
        JSONB significant_discrepancies
        TIMESTAMPTZ created_at
    }

    data_consent {
        UUID id PK
        UUID patient_id FK
        VARCHAR consent_type
        BOOLEAN is_granted
        VARCHAR ip_address
        TIMESTAMPTZ granted_at
        TIMESTAMPTZ revoked_at
    }
```

### 5.2 Flyway Schema Migration: `V2__labinsight_ai_schema.sql`
```sql
-- LifeLink Flyway Migration: V2__labinsight_ai_schema.sql
-- Module: LifeLink LabInsight AI

-- 1. Safely update app_user role check constraint
ALTER TABLE app_user DROP CONSTRAINT IF EXISTS chk_app_user_role;
ALTER TABLE app_user ADD CONSTRAINT chk_app_user_role 
CHECK (role IN ('ADMIN', 'DONOR', 'HOSPITAL', 'PATIENT', 'DOCTOR'));

-- 2. Patient Profile (For independent patients not registered as blood donors)
CREATE TABLE patient_profile (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    emergency_contact VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_patient_profile_user UNIQUE (user_id),
    CONSTRAINT fk_patient_profile_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE,
    CONSTRAINT chk_patient_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER'))
);

CREATE INDEX idx_patient_user ON patient_profile(user_id);

-- 3. Doctor Profile (For medical practitioners reviewing lab analyses)
CREATE TABLE doctor_profile (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    hospital_id UUID,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    medical_license_number VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_doctor_profile_user UNIQUE (user_id),
    CONSTRAINT uq_doctor_license UNIQUE (medical_license_number),
    CONSTRAINT fk_doctor_profile_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_doctor_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profile(id) ON DELETE SET NULL
);

-- 4. Lab Report Entity
CREATE TABLE lab_report (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL,
    uploaded_by UUID NOT NULL,
    laboratory_name VARCHAR(255),
    report_identifier VARCHAR(100),
    collection_date DATE,
    report_date DATE,
    specimen_type VARCHAR(50),
    file_storage_path VARCHAR(500) NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    file_mime_type VARCHAR(100) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    file_checksum_sha256 VARCHAR(64) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'UPLOADED',
    extraction_confidence DECIMAL(4,3) DEFAULT 0.000,
    processing_error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lab_report_user FOREIGN KEY (patient_id) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT fk_lab_report_uploader FOREIGN KEY (uploaded_by) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT chk_lab_report_status CHECK (status IN (
        'UPLOADED', 'PROCESSING', 'EXTRACTED', 'VERIFIED', 'ANALYZED', 'FAILED', 'ARCHIVED'
    ))
);

CREATE INDEX idx_lab_report_patient ON lab_report(patient_id);
CREATE INDEX idx_lab_report_status ON lab_report(status);
CREATE INDEX idx_lab_report_date ON lab_report(collection_date);

-- 5. Lab Test Result (Granular Line Items)
CREATE TABLE lab_test_result (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_id UUID NOT NULL,
    raw_test_name VARCHAR(255) NOT NULL,
    canonical_test_code VARCHAR(100),
    loinc_code VARCHAR(20),
    raw_value VARCHAR(100) NOT NULL,
    numeric_value DECIMAL(12,4),
    raw_unit VARCHAR(50),
    normalized_value DECIMAL(12,4),
    normalized_unit VARCHAR(50),
    ref_range_low DECIMAL(12,4),
    ref_range_high DECIMAL(12,4),
    ref_range_text VARCHAR(255),
    original_lab_flag VARCHAR(20),
    computed_flag VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN_REFERENCE_RANGE',
    testing_method VARCHAR(150),
    is_manually_corrected BOOLEAN NOT NULL DEFAULT FALSE,
    confidence_score DECIMAL(4,3) NOT NULL DEFAULT 1.000,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lab_test_report FOREIGN KEY (report_id) REFERENCES lab_report(id) ON DELETE CASCADE,
    CONSTRAINT chk_test_computed_flag CHECK (computed_flag IN (
        'LOW', 'NORMAL', 'HIGH', 'CRITICAL_REVIEW_REQUIRED', 
        'UNKNOWN_REFERENCE_RANGE', 'MANUAL_REVIEW_REQUIRED'
    ))
);

CREATE INDEX idx_lab_test_report ON lab_test_result(report_id);
CREATE INDEX idx_lab_test_canonical ON lab_test_result(canonical_test_code);
CREATE INDEX idx_lab_test_flag ON lab_test_result(computed_flag);

-- 6. Lab Analysis (AI & Ruleset Output)
CREATE TABLE lab_analysis (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    report_id UUID NOT NULL,
    model_version VARCHAR(50) NOT NULL,
    ruleset_version VARCHAR(50) NOT NULL,
    overall_risk_level VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    abnormal_count INT NOT NULL DEFAULT 0,
    critical_count INT NOT NULL DEFAULT 0,
    executive_summary_patient TEXT,
    executive_summary_clinician TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_lab_analysis_report UNIQUE (report_id),
    CONSTRAINT fk_lab_analysis_report FOREIGN KEY (report_id) REFERENCES lab_report(id) ON DELETE CASCADE,
    CONSTRAINT chk_analysis_risk CHECK (overall_risk_level IN ('NORMAL', 'ATTENTION_REQUIRED', 'CRITICAL_ATTENTION'))
);

CREATE INDEX idx_lab_analysis_report ON lab_analysis(report_id);

-- 7. Analysis Finding (Evidence-Grounded Findings per Analyte)
CREATE TABLE analysis_finding (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    analysis_id UUID NOT NULL,
    test_result_id UUID NOT NULL,
    finding_type VARCHAR(50) NOT NULL,
    severity VARCHAR(30) NOT NULL DEFAULT 'MODERATE',
    interpretation_patient TEXT NOT NULL,
    interpretation_clinician TEXT NOT NULL,
    possible_clinical_associations JSONB NOT NULL DEFAULT '[]',
    evidence_sources JSONB NOT NULL DEFAULT '[]',
    uncertainty_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_finding_analysis FOREIGN KEY (analysis_id) REFERENCES lab_analysis(id) ON DELETE CASCADE,
    CONSTRAINT fk_finding_test_result FOREIGN KEY (test_result_id) REFERENCES lab_test_result(id) ON DELETE CASCADE,
    CONSTRAINT chk_finding_severity CHECK (severity IN ('INFORMATIONAL', 'MILD', 'MODERATE', 'SEVERE', 'CRITICAL'))
);

CREATE INDEX idx_finding_analysis ON analysis_finding(analysis_id);

-- 8. Clinician Review (Formal Doctor Verification & Assessment)
CREATE TABLE clinician_review (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    analysis_id UUID NOT NULL,
    reviewer_id UUID NOT NULL,
    review_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    clinical_assessment TEXT,
    recommendations_for_patient TEXT,
    internal_notes TEXT,
    reviewed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_analysis FOREIGN KEY (analysis_id) REFERENCES lab_analysis(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT chk_review_status CHECK (review_status IN ('PENDING', 'APPROVED', 'REJECTED', 'CORRECTION_REQUESTED'))
);

CREATE INDEX idx_review_analysis ON clinician_review(analysis_id);
CREATE INDEX idx_review_reviewer ON clinician_review(reviewer_id);

-- 9. Lab Comparison (Cross-Laboratory Delta Engine)
CREATE TABLE lab_comparison (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL,
    baseline_report_id UUID NOT NULL,
    comparative_report_id UUID NOT NULL,
    matching_tests_count INT NOT NULL DEFAULT 0,
    matching_tests_delta JSONB NOT NULL DEFAULT '[]',
    significant_discrepancies JSONB NOT NULL DEFAULT '[]',
    clinical_divergence_summary TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comparison_patient FOREIGN KEY (patient_id) REFERENCES app_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_comparison_baseline FOREIGN KEY (baseline_report_id) REFERENCES lab_report(id) ON DELETE CASCADE,
    CONSTRAINT fk_comparison_comparative FOREIGN KEY (comparative_report_id) REFERENCES lab_report(id) ON DELETE CASCADE
);

CREATE INDEX idx_comparison_patient ON lab_comparison(patient_id);

-- 10. Data Consent & Privacy Tracking
CREATE TABLE data_consent (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id UUID NOT NULL,
    consent_type VARCHAR(50) NOT NULL,
    is_granted BOOLEAN NOT NULL DEFAULT FALSE,
    ip_address VARCHAR(45),
    user_agent TEXT,
    granted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMPTZ,
    CONSTRAINT fk_consent_patient FOREIGN KEY (patient_id) REFERENCES app_user(id) ON DELETE CASCADE
);

CREATE INDEX idx_consent_patient ON data_consent(patient_id, consent_type);
```

---

## 6. PYTHON FASTAPI AI SERVICE MODULAR SPECIFICATION

The AI processing service will live in the `./ai-service` directory.

### 6.1 Package & Module Layout
```
ai-service/
├── app/
│   ├── __init__.py
│   ├── main.py                     # FastAPI application entrypoint & middleware
│   ├── config.py                   # Pydantic Settings & environment variables
│   ├── core/
│   │   ├── __init__.py
│   │   ├── exceptions.py           # Custom exception classes & HTTP error mappings
│   │   └── security.py             # Internal service-to-service HMAC / API Token verification
│   ├── schemas/
│   │   ├── __init__.py
│   │   ├── extraction_schemas.py   # Pydantic schemas for raw & structured report output
│   │   ├── analysis_schemas.py     # Pydantic schemas for findings, evidence, summaries
│   │   └── comparison_schemas.py   # Pydantic schemas for multi-report trend comparison
│   ├── services/
│   │   ├── __init__.py
│   │   ├── document_processor.py   # PDF rendering, digital text extraction (PyMuPDF)
│   │   ├── ocr_service.py          # Image preprocessing (OpenCV) & OCR (Tesseract / PaddleOCR)
│   │   ├── report_extractor.py     # Regex & layout heuristic extraction engine
│   │   ├── test_standardizer.py    # Canonical test dictionary & LOINC resolver
│   │   ├── unit_converter.py       # UCUM-compliant dimensional unit normalization
│   │   ├── reference_range_engine.py# Deterministic interval classification & critical checks
│   │   ├── cross_lab_comparator.py # Multi-report alignment, delta/percentage analysis
│   │   ├── clinical_rules_engine.py# Decision-support rules, clinical flags, safety bounds
│   │   ├── rag_interpreter.py      # Curated medical knowledge retrieval & grounded generation
│   │   └── analysis_orchestrator.py# End-to-end processing pipeline orchestrator
│   ├── knowledge/
│   │   ├── canonical_tests.json    # Verified dictionary of test names, aliases, LOINC, units
│   │   ├── unit_conversions.json   # Exact mathematical factor mappings between unit pairs
│   │   ├── clinical_rules.json     # Verified clinical boundaries, critical threshold triggers
│   │   └── medical_corpus.json     # Curated reference explanations with citations
│   └── tests/
│       ├── __init__.py
│       ├── test_document_processor.py
│       ├── test_standardizer.py
│       ├── test_unit_converter.py
│       ├── test_reference_range.py
│       ├── test_comparator.py
│       ├── test_clinical_rules.py
│       └── test_pipeline_integration.py
├── Dockerfile
├── requirements.txt
└── README.md
```

### 6.2 Module Responsibilities & Specifications

#### 1. `document_processor.py`
- **Engine:** PyMuPDF (`fitz`).
- **Functionality:** 
  - Validates document integrity and inspects metadata.
  - Determines if PDF is digitally native (has selectable text layer) or scanned raster images.
  - Extracts raw text blocks with spatial bounding coordinates `(x0, y0, x1, y1)`.
  - For image-based PDFs, rasterizes pages to 300 DPI images for OCR processing.

#### 2. `ocr_service.py`
- **Engine:** OpenCV (`cv2`) + Tesseract / PaddleOCR.
- **Image Preprocessing Pipeline:**
  1. Grayscale conversion.
  2. Noise reduction via bilateral filter (preserves sharp table edges).
  3. Deskewing via Hough line transform.
  4. Adaptive thresholding (Otsu) to maximize text/background contrast.
- **Output:** Bounding boxes, extracted string tokens, and character-level confidence scores.

#### 3. `report_extractor.py`
- **Functionality:**
  - Identifies Laboratory Header (e.g., Quest, LabCorp, Metropolis, Apollo, Thyrocare, etc.).
  - Extracts Metadata: Patient Name, Report Date, Specimen Collection Date, Report ID.
  - Tabular Data Parsing: Segment tabular rows into columns: `[Test Name]`, `[Result Value]`, `[Unit]`, `[Reference Range]`, `[Original Flag]`.
  - Assigns per-field confidence score based on layout alignment and regex validation.

#### 4. `test_standardizer.py`
- **Functionality:**
  - Resolves noisy laboratory test aliases to a canonical clinical code.
  - Examples:
    - `"HGB"`, `"Hb"`, `"Haemoglobin"`, `"Hemoglobin Whole Blood"` $\rightarrow$ `HEMOGLOBIN` (LOINC `718-7`).
    - `"Platelet Count"`, `"PLT"`, `"Thrombocyte Count"` $\rightarrow$ `PLATELET_COUNT` (LOINC `777-3`).
    - `"WBC"`, `"Total Leukocyte Count"`, `"White Blood Cell Count"` $\rightarrow$ `WBC_COUNT` (LOINC `6690-2`).
    - `"Fasting Blood Sugar"`, `"FBS"`, `"Glucose, Fasting"` $\rightarrow$ `GLUCOSE_FASTING` (LOINC `1558-6`).
  - Maintains strict ambiguity rejection: If a test cannot be mapped with confidence $\ge 0.85$, marks it as `UNKNOWN_TEST` requiring human confirmation.

#### 5. `unit_converter.py`
- **Functionality:**
  - Standardizes units into canonical clinical bases:
    - Glucose: `mg/dL` $\leftrightarrow$ `mmol/L` (Formula: $1\text{ mmol/L} = 18.0182\text{ mg/dL}$).
    - Hemoglobin: `g/dL` $\leftrightarrow$ `g/L` (Formula: $1\text{ g/dL} = 10\text{ g/L}$).
    - Platelets: $10^3/\mu\text{L}$ $\leftrightarrow$ $\text{cells}/\text{mcL}$ (Direct $1:1$ equivalence).
    - Bilirubin, Creatinine, Electrolytes: Dimension-verified stoichiometric formulas.
  - Incompatibility Guard: Strictly prevents unscientific conversions (e.g., attempting to convert $\text{IU/L}$ to $\text{mg/dL}$ without enzyme molar activity is completely rejected and flagged).

#### 6. `reference_range_engine.py`
- **Functionality:**
  - Evaluates numerical result against the originating laboratory's explicit reference bounds:
    $$\text{Flag} = \begin{cases} 
    \text{LOW} & \text{if } \text{Value} < \text{Ref}_{\text{low}} \\
    \text{HIGH} & \text{if } \text{Value} > \text{Ref}_{\text{high}} \\
    \text{NORMAL} & \text{if } \text{Ref}_{\text{low}} \le \text{Value} \le \text{Ref}_{\text{high}} \\
    \text{UNKNOWN\_REFERENCE\_RANGE} & \text{if bounds missing}
    \end{cases}$$
  - Evaluates Panic / Critical Review Triggers:
    - Hemoglobin $< 7.0\text{ g/dL}$ or $> 20.0\text{ g/dL}$ $\rightarrow$ `CRITICAL_REVIEW_REQUIRED`.
    - Platelets $< 20,000/\mu\text{L}$ or $> 1,000,000/\mu\text{L}$ $\rightarrow$ `CRITICAL_REVIEW_REQUIRED`.
    - Fasting Glucose $< 50\text{ mg/dL}$ or $> 400\text{ mg/dL}$ $\rightarrow$ `CRITICAL_REVIEW_REQUIRED`.

#### 7. `cross_lab_comparator.py`
- **Functionality:**
  - Accepts two or more reports from the same patient across different collection dates.
  - Aligns matching tests using canonical identifiers.
  - Evaluates measurement unit compatibility and applies normalization before arithmetic operations.
  - Computes Absolute Change ($\Delta$) and Percentage Change ($\%\Delta$):
    $$\Delta = V_{\text{comparative}} - V_{\text{baseline}}, \quad \%\Delta = \frac{V_{\text{comparative}} - V_{\text{baseline}}}{V_{\text{baseline}}} \times 100$$
  - Flags Potential Inter-Laboratory Methodological Inconsistencies:
    - Displays baseline and comparative reference intervals side-by-side.
    - Warns if different analytical methods (e.g., Immunoassay vs. Mass Spectrometry) explain the numerical delta rather than true physiological progression.

#### 8. `clinical_rules_engine.py`
- **Functionality:**
  - Encapsulates deterministic clinical pattern rules:
    - *Microcytic Anemia Pattern:* Low Hemoglobin + Low MCV + Low MCH $\rightarrow$ Suggests possible iron deficiency or microcytic pattern for clinician investigation.
    - *Infection / Inflammatory Pattern:* Elevated WBC + Elevated Neutrophil percentage $\rightarrow$ Suggests acute inflammatory or reactive response.
    - *Thrombocytopenia Pattern:* Markedly reduced platelet count $\rightarrow$ Identifies bleeding risk caution.
  - Strictly non-diagnostic: All rules output *potential physiological patterns for physician evaluation*.

#### 9. `rag_interpreter.py`
- **Functionality:**
  - Generates evidence-based, plain-language patient explanations and detailed clinician notes.
  - Grounding Corpus: Uses local, curated, versioned medical knowledge extracted from peer-reviewed clinical guidelines, Mayo Clinic Laboratories, and MedlinePlus.
  - Strict Prompt Framing (when optional LLM is enabled):
    ```
    You are a clinical decision-support interpretation assistant.
    Explain the following laboratory findings based EXCLUSIVELY on the provided evidence.
    RULES:
    1. Do NOT make a diagnosis.
    2. Do NOT recommend treatments or medications.
    3. State clearly: "This information is educational and requires review by your doctor."
    4. Cite the provided source IDs.
    ```
  - Fallback Mode: When no LLM is enabled or if network is disabled, uses 100% deterministic template-based explanations generated directly from `clinical_rules.json` and `medical_corpus.json`.

#### 10. `analysis_orchestrator.py`
- Coordinates the complete pipeline: Ingestion $\rightarrow$ OCR $\rightarrow$ Standardization $\rightarrow$ Normalization $\rightarrow$ Reference Check $\rightarrow$ Clinical Rules $\rightarrow$ RAG Explanation $\rightarrow$ Output Assembly.

---

## 7. SPRING BOOT REST API SPECIFICATION

All endpoints adhere to existing LifeLink conventions (`/api/v1/...`, standard `ApiResponse<T>`, RFC-7807 error responses).

### 7.1 Laboratory Report Endpoints
```
POST /api/v1/lab-reports
  Headers: Authorization: Bearer <JWT>, Content-Type: multipart/form-data
  Body: file (PDF/Image), patientId (UUID, optional if patient uploads own)
  Role: DONOR, PATIENT, DOCTOR, HOSPITAL, ADMIN
  Response: 201 Created -> ApiResponse<LabReportSummaryResponse>

GET /api/v1/lab-reports
  Headers: Authorization: Bearer <JWT>
  Query: patientId, status, page, size
  Role: PATIENT/DONOR (own only), DOCTOR, HOSPITAL, ADMIN
  Response: 200 OK -> ApiResponse<Page<LabReportSummaryResponse>>

GET /api/v1/lab-reports/{id}
  Headers: Authorization: Bearer <JWT>
  Role: Owner, Assigned Doctor, Hospital, Admin
  Response: 200 OK -> ApiResponse<LabReportDetailResponse>

PUT /api/v1/lab-reports/{id}/results
  Headers: Authorization: Bearer <JWT>, Content-Type: application/json
  Body: List of verified / corrected test result items
  Role: Owner, Doctor, Hospital, Admin
  Response: 200 OK -> ApiResponse<LabReportDetailResponse>

POST /api/v1/lab-reports/{id}/analyze
  Headers: Authorization: Bearer <JWT>
  Role: Owner, Doctor, Hospital, Admin
  Response: 202 Accepted -> ApiResponse<LabAnalysisJobStatusResponse>

GET /api/v1/lab-reports/{id}/analysis
  Headers: Authorization: Bearer <JWT>
  Role: Owner, Doctor, Hospital, Admin
  Response: 200 OK -> ApiResponse<LabAnalysisDetailResponse>
```

### 7.2 Comparison & Review Endpoints
```
POST /api/v1/lab-reports/compare
  Headers: Authorization: Bearer <JWT>, Content-Type: application/json
  Body: { "patientId": UUID, "baselineReportId": UUID, "comparativeReportId": UUID }
  Role: Owner, Doctor, Hospital, Admin
  Response: 200 OK -> ApiResponse<LabComparisonResponse>

POST /api/v1/lab-analyses/{analysisId}/review
  Headers: Authorization: Bearer <JWT>, Content-Type: application/json
  Body: { "reviewStatus": "APPROVED"|"REJECTED"|"CORRECTION_REQUESTED", "clinicalAssessment": string, "patientInstructions": string }
  Role: DOCTOR, ADMIN
  Response: 200 OK -> ApiResponse<ClinicianReviewResponse>

GET /api/v1/patients/{patientId}/lab-history
  Headers: Authorization: Bearer <JWT>
  Role: Owner, Doctor, Hospital, Admin
  Response: 200 OK -> ApiResponse<PatientLabHistoryResponse>

POST /api/v1/patients/{patientId}/consent
  Headers: Authorization: Bearer <JWT>, Content-Type: application/json
  Body: { "consentType": "LAB_REPORT_AI_ANALYSIS", "isGranted": true }
  Role: PATIENT, DONOR
  Response: 200 OK -> ApiResponse<ConsentResponse>
```

---

## 8. REACT FRONTEND ARCHITECTURE & PAGES

The frontend will introduce a unified **LabInsight AI** navigation suite seamlessly styled with LifeLink's existing design system (CSS variables, Lucide icons, clean card grids).

### 8.1 Navigation Integration in `Navbar.jsx`
- Add a new top-level link: **LabInsight AI** (`/labinsight/dashboard`).
- Role-sensitive options in submenu:
  - Patients / Donors: *My Lab Reports*, *Upload Report*, *Compare Reports*.
  - Doctors / Hospitals: *Review Queue*, *Patient Reports*, *Clinical Comparisons*.
  - Admins: *All Lab Operations*, *System Accuracy & Audits*.

### 8.2 Page Specifications
```
frontend/src/pages/labinsight/
├── LabInsightDashboard.jsx         # Executive overview (recent uploads, pending reviews, abnormal counters)
├── LabReportUploadPage.jsx         # Drag-and-drop PDF/image upload with validation and progress tracking
├── ExtractedResultsVerifyPage.jsx  # Side-by-side original preview vs. editable extracted test table
├── LabAnalysisDetailPage.jsx       # Dual-tab view: Patient-Friendly Summary vs. Detailed Clinician Findings
├── CrossLabComparisonPage.jsx      # Multi-report selector, delta table with %, and trend visualizer
├── DoctorReviewQueuePage.jsx       # Doctor clinical assessment panel with approve/reject/comment tools
└── PatientReportPrintView.jsx      # Clean printable/downloadable medical summary view
```

#### Page Highlights:
1. **ExtractedResultsVerifyPage (Human-in-the-Loop):**
   - Left side: High-resolution PDF/image viewer with zoom and page navigation.
   - Right side: Editable table showing `[Raw Name]`, `[Canonical Code]`, `[Value]`, `[Unit]`, `[Reference Range]`, `[Confidence Badge]`.
   - Low-confidence fields highlighted in amber; user must review and click "Confirm & Proceed to AI Analysis".
2. **CrossLabComparisonPage (Visual Trend Engine):**
   - Multi-select picker for patient reports.
   - Interactive trend line charting using lightweight SVG/Canvas elements for key markers (e.g. Hemoglobin over time across 3 different labs).
   - Side-by-side reference range callouts highlighting differing lab methodology.
3. **DoctorReviewQueuePage:**
   - Dedicated workflow for licensed clinicians to inspect AI findings, edit clinical impressions, and sign off with their professional license ID.

---

## 9. SECURITY, PRIVACY & COMPLIANCE (HIPAA/GDPR PRINCIPLES)

1. **Private File Storage:**
   - Uploaded PDF and image files are stored in a dedicated directory outside the web root (`./data/lab-reports/`).
   - Files are stored with UUID-derived filenames (e.g. `d3b07384-d113-46d8-9df2-9b2f6ef829a2.dat`), stripping all original file metadata from filesystem paths.
   - Access to raw files requires an authenticated, signed Spring Boot endpoint with ownership validation.
2. **Data De-Identification in AI Service:**
   - The Python AI service receives the report solely with an ephemeral processing token and internal report ID.
   - Sensitive patient PII (Social Security Numbers, national identity cards, exact residential street addresses) is redacted prior to RAG context indexing.
3. **Audit Trail Logging:**
   - Every report upload, field modification, analysis execution, and clinician review event is permanently recorded in `audit_log`.
4. **Consent Management:**
   - Before processing a lab report, the system checks `data_consent` to verify that the patient granted authorization for digital processing and clinical decision-support.

---

## 10. TEST PLAN & VALIDATION STRATEGY

### 10.1 Eighteen Comprehensive Test Scenarios
| Scenario ID | Test Case Description | Expected Result |
| :--- | :--- | :--- |
| **TC-01** | Valid digital PDF report (Quest Diagnostics CBC) | 100% digital text extraction, 0 OCR errors, confidence $> 0.95$ |
| **TC-02** | Scanned PDF report with minor rotation | OpenCV deskews image; OCR extracts all table rows accurately |
| **TC-03** | Blurry report image (low resolution) | Confidence score falls below 0.60; system flags for mandatory manual verification |
| **TC-04** | Missing test values (e.g., test canceled or pending) | Field recorded as `PENDING_LAB_RESULT`; no numerical comparison attempted |
| **TC-05** | Unknown test names (rare esoteric biomarker) | Test marked as `UNKNOWN_TEST`; preserved raw without erroneous LOINC assignment |
| **TC-06** | Unsupported units (uncommon or archaic unit) | Unit preserved raw; marked as `UNSUPPORTED_UNIT_CONVERSION`; cross-lab delta suppressed |
| **TC-07** | Different units for same test (g/dL vs. g/L for Hemoglobin) | Accurately converted to canonical base; mathematical comparison validated |
| **TC-08** | Different laboratory reference ranges for same analyte | Both original ranges displayed; delta calculated without falsely claiming lab error |
| **TC-09** | Different collection dates | Longitudinal trend chronologically ordered; date delta displayed |
| **TC-10** | Incompatible specimen types (e.g., Serum vs. Whole Blood) | System generates a methodological warning; blocks direct numerical equivalence |
| **TC-11** | Duplicate report upload (identical SHA-256 hash) | System warns user of existing report to avoid duplicate records |
| **TC-12** | Incorrect patient association | Ownership check blocks user from attaching report to unauthorized patient ID |
| **TC-13** | Unauthorized report access attempt | Spring Security returns `403 Forbidden` for non-owners and unauthorized roles |
| **TC-14** | Incorrect OCR extraction corrected by user | User edits test value on verification screen; confirmed value saved to database |
| **TC-15** | Conflicting laboratory results within narrow time window | Cross-lab comparator flags significant divergence; notes potential pre-analytical variation |
| **TC-16** | Analysis failure & retry handling | Failed job marks status `FAILED` with retry button; error logged without crashing backend |
| **TC-17** | Doctor approval and rejection workflow | Clinician records formal assessment; status updates to `APPROVED` or `REJECTED` |
| **TC-18** | Full regression testing of existing LifeLink blood bank | 100% passing tests for blood donation, inventory, reservations, and requisitions |

---

## 11. PHASED IMPLEMENTATION ROADMAP

```mermaid
gantt
    title LifeLink LabInsight AI Implementation Roadmap
    dateFormat  YYYY-MM-DD
    section Phase 0
    Repository Inspection & Architecture Plan       :done,    p0, 2026-11-28, 1d
    section Phase 1
    Flyway DB Migration & Domain Entities          :active,  p1_1, after p0, 2d
    FastAPI AI Service Skeleton & Docker Net       :         p1_2, after p0, 2d
    Spring Boot AI Client Integration              :         p1_3, after p1_1, 2d
    section Phase 2
    Upload & Private Storage Pipeline              :         p2_1, after p1_3, 2d
    PyMuPDF & OCR Processing Engine                :         p2_2, after p1_3, 3d
    Human-in-the-Loop Verification UI              :         p2_3, after p2_2, 2d
    section Phase 3
    Canonical Dictionary & Unit Normalizer         :         p3_1, after p2_3, 2d
    Deterministic Reference Range Engine           :         p3_2, after p3_1, 2d
    Cross-Laboratory Comparison & Trend Visualizer :         p3_3, after p3_2, 2d
    section Phase 4
    Curated RAG Clinical Explanation Engine        :         p4_1, after p3_3, 2d
    Patient Summary & Doctor Review Panels         :         p4_2, after p4_1, 3d
    section Phase 5
    End-to-End Testing (18 Test Scenarios)         :         p5_1, after p4_2, 2d
    Full Docker Compose Integration & Regression   :         p5_2, after p5_1, 2d
    Final Documentation & Release Gate             :         p5_3, after p5_2, 1d
```

### Detailed Phase Deliverables:
- **Phase 0 (Completed):** Comprehensive Architectural Specification & Implementation Plan (`STAGE_LABINSIGHT_IMPLEMENTATION_PLAN.md`).
- **Phase 1 (Foundation):** 
  - Flyway migration `V2__labinsight_ai_schema.sql` (7 tables + updated role check).
  - Spring Boot Entities, Repositories, and DTOs in package `com.lifelink.labinsight`.
  - Python FastAPI container setup in `docker-compose.yml`.
- **Phase 2 (Ingestion & Extraction):**
  - Private filesystem storage service in Spring Boot.
  - Multi-page PDF text extraction + OpenCV/Tesseract image OCR in FastAPI.
  - Human-in-the-loop verification page in React.
- **Phase 3 (Standardization & Comparison):**
  - Canonical LOINC test dictionary + UCUM unit conversion algorithms.
  - Deterministic reference range evaluator + panic threshold triggers.
  - Multi-report cross-laboratory comparison engine and trend graph components.
- **Phase 4 (Clinical Explanations & Doctor Review):**
  - Curated medical corpus & deterministic explanation generator.
  - Dual-view UI: Simple patient summary + clinician diagnostic findings view.
  - Doctor review workflow with digital sign-off and clinical notes.
- **Phase 5 (Verification & Release):**
  - Execution of all 18 test scenarios with synthetic patient reports.
  - Zero-regression test pass across original blood bank modules.
  - Production container build and documentation update.
