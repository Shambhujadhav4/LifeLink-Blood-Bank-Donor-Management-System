# Software Requirements Specification (SRS)
## LifeLink — Blood Bank & Donor Management System

**Standard:** IEEE Std 830-1998 Format  
**Version:** 1.0.0  
**Status:** Approved Blueprint  
**Authors:** Senior Full Stack Java Architect & Project Engineering Team  
**Date:** 2026-11-23  

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) document details the functional, non-functional, behavioral, and architectural requirements for **LifeLink — Blood Bank & Donor Management System**, Version 1.0. This specification serves as the formal technical agreement governing system design, database implementation, application development, automated verification, and internship evaluation.

### 1.2 Document Conventions
- **Requirement Identifiers:** 
  - `FR-<MODULE>-<NUMBER>`: Functional Requirements.
  - `NFR-<CATEGORY>-<NUMBER>`: Non-Functional Requirements.
- **Priority Classifications:**
  - `MUST (High)`: Critical core requirement without which the system cannot function.
  - `SHOULD (Medium)`: Significant requirement to be fulfilled in v1.0.
  - `MAY (Low)`: Desirable enhancement or v2.0 candidate.
- **Typographical Conventions:** Database entity and table names are formatted in `snake_case` (e.g. `blood_unit`), REST endpoints in `kebab-case` with `/api/v1` prefix, and Java types in `PascalCase`.

### 1.3 Intended Audience
- **Internship Evaluators & Academic Reviewers:** To verify adherence to full-stack Java, Spring Boot, React, and database design competencies.
- **Lead Architect & Developers:** To guide implementation, package design, transaction boundaries, and component interaction.
- **Quality Assurance & Security Engineers:** To construct automated testing suites, verify concurrency invariants, and validate role-based access control.

### 1.4 Project Scope
LifeLink is a centralized, role-based web application connecting voluntary blood donors, authorized blood bank administrators/clinicians, and licensed medical hospitals. The application manages the end-to-end biological lifecycle:
1. Donor registration, medical screening, and phlebotomy collection.
2. Individual blood unit fractionation, quarantine storage, and authorized quality release.
3. Hospital licensing verification and multi-item blood product requisitions.
4. Concurrency-safe, pessimistic reservation of blood units (`SELECT FOR UPDATE`).
5. Controlled issuance, automated expiry/wastage monitoring, and comprehensive audit logging.

---

## 2. Overall Description

### 2.1 Product Perspective
LifeLink operates as a standalone, layered monolithic enterprise web system. It does not introduce distributed microservice complexity, ensuring high transactional integrity, deterministic locking, and straightforward deployment.
- **Presentation Layer:** React 18 Single Page Application (SPA) driven by Vite.
- **API & Application Layer:** Spring Boot 3.4.x application exposing secure RESTful endpoints.
- **Persistence Layer:** PostgreSQL 16+ relational database governed by Flyway schema migrations.

```mermaid
graph TD
    subgraph Client Tier
        Browser[Modern Web Browser / Client]
        ReactSPA[React 18 SPA + React Router + Context]
    end

    subgraph Backend Monolith Tier
        Security[Spring Security 6 + JwtFilter]
        Controllers[Spring MVC REST Controllers]
        Services[Spring Transactional Business Services]
        Repositories[Spring Data JPA Repositories]
    end

    subgraph Data Tier
        Postgres[(PostgreSQL 16 Database)]
        Flyway[Flyway Migration Engine]
    end

    Browser -->|HTTPS / REST API| ReactSPA
    ReactSPA -->|Axios JSON + Bearer JWT| Security
    Security --> Controllers
    Controllers --> Services
    Services --> Repositories
    Repositories --> Postgres
    Flyway -.->|App Startup DDL| Postgres
```

### 2.2 User Roles & Permissions
The system enforces exactly three distinct operational roles:
1. **ADMIN (Blood Bank Staff & Clinicians):** Manages donors, verifies hospitals, schedules appointments, conducts screening, logs donations, manages inventory units, executes unit release decisions, approves requisitions, reserves units, records issuance, monitors expiry, and accesses audit reports. Public registration is strictly prohibited.
2. **DONOR (Voluntary Blood Donors):** Registers an account, manages profile details, views eligibility status, requests donation appointments, tracks donation history, and receives in-app notifications.
3. **HOSPITAL (Licensed Medical Facilities):** Registers an account (starts in `PENDING`), submits institutional blood requests with urgency ratings upon administrative verification, tracks requisition fulfilment status, and inspects aggregated available stock.

### 2.3 Operating Environment
- **Server OS:** Ubuntu Linux 22.04 LTS / Alpine Linux (via Docker containers) or Windows 10/11 for local development.
- **Java Runtime:** OpenJDK 21 LTS (64-bit).
- **Node.js Environment:** Node.js v20+ LTS / v22.
- **Database Engine:** PostgreSQL 16.
- **Client Browsers:** Modern evergreen browsers (Google Chrome 110+, Mozilla Firefox 110+, Apple Safari 16+, Microsoft Edge 110+).

### 2.4 Design and Implementation Constraints
1. **Monolithic Architecture:** All backend business logic must reside in a single modular Spring Boot deployment unit.
2. **Strict Concurrency Control:** Simultaneous blood unit reservations must be protected against race conditions using PostgreSQL row-level locks (`SELECT FOR UPDATE`) and database-level partial unique indexes.
3. **No Automated Medical Engine:** Blood compatibility and product release decisions must remain under human clinical authority.
4. **Data Minimization:** No real patient or confidential hospital clinical records are to be utilized; all demonstration datasets must be synthetic.
5. **Stateless API:** HTTP sessions must be stateless; authentication is carried out via cryptographic JWT access tokens and HttpOnly refresh cookies.

---

## 3. Specific System Features & Functional Requirements

### 3.1 Module 1: Authentication & Authorization (AUTH)
- `FR-AUTH-01 (MUST):` The system shall provide distinct registration endpoints for Donors and Hospitals.
- `FR-AUTH-02 (MUST):` The system shall prohibit public registration for the `ADMIN` role. Administrator accounts must be provisioned via migration scripts or secure administrative seeding.
- `FR-AUTH-03 (MUST):` The system shall authenticate users using email and salted password (hashed using BCrypt with a minimum cost factor of 12).
- `FR-AUTH-04 (MUST):` Upon successful authentication, the system shall issue a signed HMAC-SHA256 JWT access token with a 15-minute expiration time.
- `FR-AUTH-05 (MUST):` The system shall issue an opaque refresh token stored in an `HttpOnly`, `Secure`, `SameSite=Strict` cookie with a 7-day expiration time.
- `FR-AUTH-06 (MUST):` The system shall rotate the refresh token upon each refresh request, invalidating the previous token in the database.
- `FR-AUTH-07 (MUST):` The system shall provide a `/auth/logout` endpoint that revokes the active refresh token in the database and clears the client cookie.
- `FR-AUTH-08 (MUST):` The system shall enforce role-based access control (RBAC) at the Spring Security filter chain and method level (`@PreAuthorize`).
- `FR-AUTH-09 (MUST):` The system shall apply rate-limiting to the `/auth/login` endpoint (maximum 5 failed attempts per minute per IP address).

### 3.2 Module 2: Donor Management (DON)
- `FR-DON-01 (MUST):` Donors shall be able to view and edit their profile (phone, address, emergency contact).
- `FR-DON-02 (MUST):` Donors shall be able to inspect their current eligibility status (`ELIGIBLE`, `TEMPORARILY_DEFERRED`, `PERMANENTLY_DEFERRED`).
- `FR-DON-03 (MUST):` The system shall compute the next eligible donation date based on donor's last donation date (minimum 56-day gap for whole blood).
- `FR-DON-04 (MUST):` Administrators shall be able to search, filter, and paginate through donor records.
- `FR-DON-05 (MUST):` Administrators shall have the authority to manually adjust a donor's eligibility status with mandatory documented clinical justification.

### 3.3 Module 3: Hospital Management (HOS)
- `FR-HOS-01 (MUST):` Hospitals shall supply legal name, official state medical license number, contact details, and facility address upon registration.
- `FR-HOS-02 (MUST):` New hospital accounts shall default to `PENDING` verification status.
- `FR-HOS-03 (MUST):` Unverified hospitals shall be strictly prevented from creating operational blood requests.
- `FR-HOS-04 (MUST):` Administrators shall be able to verify or reject pending hospital registrations, supplying mandatory rejection notes when rejecting.
- `FR-HOS-05 (MUST):` Verified hospitals shall be able to view an aggregated summary of currently `AVAILABLE` blood inventory.

### 3.4 Module 4: Appointment Management (APT)
- `FR-APT-01 (MUST):` Donors shall be able to request appointments by selecting a preferred future date and time slot.
- `FR-APT-02 (MUST):` Donors shall be able to cancel an appointment provided the scheduled time is greater than 24 hours away.
- `FR-APT-03 (MUST):` Administrators shall review pending appointment requests, confirming, rescheduling, or rejecting them.
- `FR-APT-04 (MUST):` The system shall transition appointment states: `REQUESTED` -> `CONFIRMED` -> `COMPLETED` (or `CANCELLED` / `NO_SHOW`).

### 3.5 Module 5: Pre-Donation Screening Management (SCR)
- `FR-SCR-01 (MUST):` Authorized staff shall record physical vitals: Hemoglobin level (g/dL), Systolic/Diastolic BP (mmHg), Pulse (bpm), Weight (kg), and Body Temperature (°C).
- `FR-SCR-02 (MUST):` Authorized staff shall record the clinical outcome: `PASS`, `FAIL`, or `DEFERRED`.
- `FR-SCR-03 (MUST):` If the outcome is `FAIL` or `DEFERRED`, the system shall require a detailed clinical reason.
- `FR-SCR-04 (MUST):` Recording a screening shall link 1-to-1 with the confirmed appointment and automatically mark the appointment as `COMPLETED`.

### 3.6 Module 6: Blood Donation Management (DNT)
- `FR-DNT-01 (MUST):` Phlebotomy collection can only be recorded for a screening that has an outcome of `PASS`.
- `FR-DNT-02 (MUST):` The system shall record collection date, volume in mL (200-600 mL), donation type, and staff identity.
- `FR-DNT-03 (MUST):` Recording a successful donation shall automatically update the donor's `last_donation_date` and increment `total_donations`.
- `FR-DNT-04 (MUST):` Recording a donation shall trigger the automatic creation of one or more `blood_unit` records initialized to `QUARANTINED` status.

### 3.7 Module 7: Blood Inventory & Unit Release Management (INV & REL)
- `FR-INV-01 (MUST):` Every physical blood unit shall have a unique UUID, collection date, expiry date, storage location, component type, and ABO/Rh classification.
- `FR-INV-02 (MUST):` All newly created blood units shall start in `QUARANTINED` status.
- `FR-REL-01 (MUST):` Authorized clinical staff shall record an official release review for quarantined units (`RELEASE`, `REJECT`, or `HOLD`).
- `FR-REL-02 (MUST):` Only units with a recorded `RELEASE` decision shall transition to `AVAILABLE` status. Units with a `REJECT` decision shall transition to `DISCARDED`.
- `FR-INV-03 (MUST):` Expired or discarded units shall never be eligible for reservation or issuance.
- `FR-INV-04 (MUST):` Total available inventory numbers shall be dynamically computed from active unit records (`COUNT(*)` where `status = 'AVAILABLE'`).

### 3.8 Module 8: Hospital Blood Requests, Reservations & Issuance (REQ, RES, ISS)
- `FR-REQ-01 (MUST):` Verified hospitals shall create blood requests specifying urgency (`NORMAL`, `URGENT`, `EMERGENCY`), required-by date, and multiple line items (component, ABO/Rh, quantity).
- `FR-REQ-02 (MUST):` Administrators shall review requisitions, marking them `APPROVED`, `PARTIALLY_APPROVED`, or `REJECTED`.
- `FR-RES-01 (MUST):` Administrators shall reserve specific `AVAILABLE` units against approved request items.
- `FR-RES-02 (CRITICAL):` The reservation transaction shall lock candidate `blood_unit` rows using `SELECT FOR UPDATE` to prevent concurrent double-booking.
- `FR-RES-03 (CRITICAL):` A database partial unique index on `blood_reservation (blood_unit_id) WHERE status = 'ACTIVE'` shall guarantee that no unit can hold multiple active reservations.
- `FR-RES-04 (MUST):` Reserving a unit shall atomically update its status from `AVAILABLE` to `RESERVED`.
- `FR-RES-05 (MUST):` Cancelling a reservation shall return the associated unit back to `AVAILABLE` status.
- `FR-ISS-01 (MUST):` Authorized staff shall record physical blood issuance, specifying recipient courier reference and clinical notes.
- `FR-ISS-02 (MUST):` Recording issuance shall update the unit status from `RESERVED` to `ISSUED` and increment the item's `quantity_fulfilled`.

### 3.9 Module 9: Expiry & Low Stock Monitoring (EXP & STK)
- `FR-EXP-01 (MUST):` A scheduled background process (`@Scheduled`) shall identify all units whose `expiry_date < CURRENT_DATE` and transition their status to `EXPIRED`.
- `FR-EXP-02 (MUST):` The expiry job shall be idempotent and notify administrators of newly expired inventory.
- `FR-STK-01 (MUST):` The system shall maintain configurable stock thresholds per blood group/component combination.
- `FR-STK-02 (MUST):` A scheduled monitoring process shall compare active available stock against minimum thresholds and raise `LOW_STOCK` notifications when deficits occur.

### 3.10 Module 10: In-App Notifications (NOT)
- `FR-NOT-01 (MUST):` The system shall create in-app notifications for appointment status changes, hospital verification decisions, request approvals, and critical inventory alerts.
- `FR-NOT-02 (MUST):` Users shall be able to list their notifications, view unread counts, and mark individual or all notifications as read.

### 3.11 Module 11: Audit Logging (AUD)
- `FR-AUD-01 (MUST):` The system shall record an append-only, immutable audit entry for every security, clinical, and inventory state modification.
- `FR-AUD-02 (MUST):` Audit logs shall record timestamp, operator user ID, action name, target entity type, entity UUID, client IP, and serialized previous/new state payloads.

---

## 4. Non-Functional Requirements (NFR)

### 4.1 Security Requirements (NFR-SEC)
- `NFR-SEC-01:` Passwords must be hashed using BCrypt (strength 12). Plaintext passwords must never be stored, logged, or returned in API responses.
- `NFR-SEC-02:` JWT access tokens must have a maximum lifetime of 15 minutes.
- `NFR-SEC-03:` Refresh tokens must be transmitted strictly via `HttpOnly`, `Secure`, `SameSite=Strict` cookies.
- `NFR-SEC-04:` All endpoints except public authentication routes must require cryptographic token validation.
- `NFR-SEC-05:` All client input must be sanitized and validated using Bean Validation (`@Valid`, `@NotNull`, `@Size`, `@Pattern`).
- `NFR-SEC-06:` CORS must be explicitly configured to permit requests solely from designated frontend origins.

### 4.2 Performance Requirements (NFR-PERF)
- `NFR-PERF-01:` Standard API read operations (profile, inventory summary) must respond within 200 ms under normal load.
- `NFR-PERF-02:` Heavy paginated queries must execute in under 500 ms using dedicated B-Tree indexes.
- `NFR-PERF-03:` All entity relationships must default to `FetchType.LAZY` to prevent N+1 query performance degradation.

### 4.3 Reliability & Concurrency (NFR-REL)
- `NFR-REL-01:` Inventory state transitions and unit allocations must execute within `@Transactional` service boundaries with `READ_COMMITTED` isolation.
- `NFR-REL-02:` In concurrent unit reservation attempts, exactly one transaction must succeed while competing transactions receive a deterministic `409 Conflict` error without data corruption.

### 4.4 Data Integrity & Privacy (NFR-DAT)
- `NFR-DAT-01:` All timestamps must be stored in UTC utilizing PostgreSQL `TIMESTAMPTZ`.
- `NFR-DAT-02:` Relational referential integrity must be enforced via foreign keys with explicit cascade restrictions (`ON DELETE RESTRICT` for clinical data).
- `NFR-DAT-03:` All demonstration data must be synthetic. Real patient identifiable health information must never be committed to repository code or databases.
