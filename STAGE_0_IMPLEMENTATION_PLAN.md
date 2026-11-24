# LifeLink — Blood Bank & Donor Management System
# Stage 0: Requirement Analysis & Implementation Plan

> **Project Type:** Full Stack Java Web Application  
> **Architecture:** Modular Layered Monolith (React + Spring Boot 3.4 + PostgreSQL 16)  
> **Development Model:** Stage-by-Stage with Review Gates  
> **Status:** ⏳ AWAITING REVIEW & APPROVAL  

---


# SECTION A: REQUIREMENT ANALYSIS

## A.1 Project Scope Summary

The LifeLink Blood Bank & Donor Management System is an enterprise-grade, centralized web application engineered to bridge communication, logistics, and data transparency among voluntary blood donors, blood bank administrative and clinical personnel, and healthcare institutions (hospitals). By modernizing traditional, siloed blood banking operations into a unified digital platform, LifeLink mitigates life-threatening shortages, prevents stock expiration through predictive monitoring, eliminates clerical recording errors, and enforces strict chain-of-custody tracking from donation to transfusion.

### Technical Architecture Overview
The system is built on a decoupled, three-tier enterprise architecture:
*   **Frontend Presentation Tier:** Single Page Application (SPA) developed with React 18, Vite, React Router v6, Tailwind CSS, and Axios. It provides role-tailored, responsive user interfaces for desktop and tablet environments.
*   **Backend Application Tier:** Stateless, layered REST API built with Java 21, Spring Boot 3.x, Spring Data JPA, Spring Security 6.x (OAuth2 Resource Server / Stateless JWT Filter), and Jakarta Bean Validation.
*   **Database & Persistence Tier:** PostgreSQL 16 relational database management system, managed via Flyway versioned schema migrations, utilizing ACID-compliant transactional boundaries, explicit indexing, and pessimistic row-level locking for high-contention inventory operations.

### System Actors & Role-Based Access Model
Access control is governed by three primary security principals:
1.  **ADMIN (Blood Bank Staff & Supervisors):** Elevated operators responsible for donor screening, phlebotomy recording, quarantine release review, inventory tracking, hospital accreditation/verification, requisition fulfillment, reservation allocation, issuance dispatch, system audits, and operational analytics.
2.  **DONOR (Individual Voluntary Donors):** Public users who maintain their personal and medical profiles, review self-reported and verified blood classifications, track eligibility dates, schedule donation appointments, and review historical donation impact.
3.  **HOSPITAL (Accredited Healthcare Institutions):** Institutional representatives who register their clinical facilities, submit emergency or scheduled blood requisitions with granular component line items, monitor real-time fulfillment status, and track historical blood unit dispatches.

### Functional Scope: 17 Core Modules
1.  **Authentication & Authorization:** Secure, token-based authentication with refresh rotation, role-based authorization, and rate-limiting.
2.  **Donor Management:** Profile lifecycle, eligibility calculation, and historical records.
3.  **Hospital Management:** Institutional profiles, clinical licensing verification, and status monitoring.
4.  **Appointment Management:** Donor scheduling, slot management, and status workflows.
5.  **Screening Management:** Pre-donation clinical vitals assessment, eligibility qualification, and deferral logging.
6.  **Donation Management:** Phlebotomy logging, component separation tracking, and unit linkage.
7.  **Blood Inventory Management:** Unit-level serialization, ABO/Rh grouping, component classification, and state transitions.
8.  **Unit Release Management:** Post-donation quarantine, serological test logging, and release-to-available gatekeeping.
9.  **Blood Request Management:** Multi-item hospital requisition workflows with clinical urgency classification.
10. **Reservation Management:** Deterministic, race-condition-safe inventory allocation for approved requisitions.
11. **Issuance Management:** Dispatch verification, physical chain-of-custody transfer, and fulfillment closing.
12. **Expiry Monitoring:** Automated, scheduled detection and segregation of expired units.
13. **Low Stock Monitoring:** Dynamic threshold evaluation and automated administrative warnings.
14. **Notification System:** In-app operational event messaging and priority alert broadcasting.
15. **Dashboard & Analytics:** Real-time role-based operational insights, metrics cards, and inventory distribution charts.
16. **Reporting & Exports:** Tabular audit and analytical reports with dynamic filters and CSV streaming.
17. **Audit Logging:** Tamper-evident, immutable event records capturing principal actions and entity state diffs.

### Five Key Operational Workflows
1.  **Donor Onboarding & Donation Pipeline:** Donor registers and requests an appointment -> Admin confirms slot -> Donor checks in -> Admin records screening vitals (Pass/Fail/Defer) -> If passed, phlebotomy is recorded -> System auto-generates serialized blood units in `QUARANTINED` status.
2.  **Unit Quarantine & Release Pipeline:** Laboratory completes infectious disease testing -> Authorized staff reviews quarantine queue -> Admin records testing outcome (Release/Reject/Hold) -> Released units transition to `AVAILABLE`; rejected units transition to `DISCARDED`.
3.  **Hospital Onboarding & Verification Pipeline:** Hospital registers clinical facility credentials -> Profile enters `PENDING` verification -> Admin audits licensing documentation -> Admin marks profile as `VERIFIED` (enabling requisition privileges) or `REJECTED`.
4.  **Requisition, Allocation & Issuance Pipeline:** Verified Hospital submits multi-line requisition with urgency rating -> Admin reviews and approves/partially approves -> Admin reserves specific `AVAILABLE` units (enforced via row-level locking) -> Units transition to `RESERVED` -> Physical courier arrives -> Admin confirms dispatch -> Units transition to `ISSUED` and requisition line items are fulfilled.
5.  **Inventory Surveillance & Expiry Sweeping Pipeline:** Background cron job scans active stock every hour -> Units exceeding shelf life transition to `EXPIRED` -> System generates critical in-app alerts and flags disposal batches -> Inventory aggregates update dynamically.

### Academic & Professional Context
This system represents an individual capstone internship project demonstrating mastery across the complete Full Stack Java + Spring Boot + React syllabus. It synthesizes relational schema design, transactional integrity, concurrent race-condition prevention, modern RESTful API best practices, secure token lifecycle management, responsive UI design, automated testing, containerization, and automated CI/CD deployment pipelines.

---

## A.2 Functional Requirements

### Module 1: Authentication & Authorization (AUTH)
*   **FR-AUTH-01 (Donor Registration):** The system shall allow public users to self-register as donors by supplying a unique email address, secure password, full name, phone number, date of birth, biological gender, and self-reported blood group.
*   **FR-AUTH-02 (Hospital Registration):** The system shall allow healthcare representatives to register institutional accounts by providing facility name, license number, administrative email, contact phone, physical address, and designated contact person.
*   **FR-AUTH-03 (Restricted Admin Provisioning):** The system shall prohibit public administrative registration; the initial administrator account must be provisioned via database seed scripts or secure internal CLI tools.
*   **FR-AUTH-04 (User Authentication):** The system shall authenticate users against their registered email and encrypted password, returning a short-lived JSON Web Token (JWT) access token upon validation.
*   **FR-AUTH-05 (Refresh Token Issuance):** The system shall issue a cryptographically secure, long-lived refresh token stored exclusively within an `HttpOnly`, `SameSite=Strict`, `Secure` cookie upon successful authentication.
*   **FR-AUTH-06 (Refresh Token Rotation):** The system shall invalidate the used refresh token and issue a new access and refresh token pair upon every invocation of the refresh endpoint, revoking the entire token family if token reuse is detected.
*   **FR-AUTH-07 (User Logout):** The system shall allow users to log out securely by invalidating the refresh token record in the database and clearing the authentication cookie on the client.
*   **FR-AUTH-08 (Current Principal Resolution):** The system shall expose a `/api/v1/auth/me` endpoint allowing authenticated clients to fetch the active principal's identity, role, and profile reference.
*   **FR-AUTH-09 (Email Verification Simulation):** The system shall support a verification token flow that marks accounts as email-verified, simulated via console logging or an administrative auto-verification trigger in non-production profiles.
*   **FR-AUTH-10 (Role-Based Access Control):** The system shall enforce method-level and route-level authorization ensuring access to endpoints is restricted strictly to authorized roles (`ADMIN`, `DONOR`, `HOSPITAL`).
*   **FR-AUTH-11 (Resource Ownership Authorization):** The system shall enforce domain-level ownership checks ensuring donors and hospitals can only view or modify their own profiles, appointments, and requisitions.
*   **FR-AUTH-12 (Authentication Rate Limiting):** The system shall throttle authentication endpoints by IP address and username to a maximum of 5 failed attempts per 15-minute window before triggering a temporary cooldown.
*   **FR-AUTH-13 (Account Administrative Suspension):** The system shall allow administrators to suspend or deactivate any donor or hospital account, instantly rejecting subsequent authentication and token refresh attempts.

### Module 2: Donor Management (DON)
*   **FR-DON-01 (Profile Creation & Fetch):** The system shall automatically instantiate a linked `donor_profile` record upon donor user registration and allow the donor to retrieve their complete record.
*   **FR-DON-02 (Donor Self-Service Updates):** The system shall permit authenticated donors to update non-clinical personal details (contact phone, residential address, emergency contact).
*   **FR-DON-03 (Blood Group & Rh Attribution):** The system shall store the donor's ABO group and Rh factor, marking the field as `UNVERIFIED` until officially confirmed by blood bank staff during an initial laboratory screening.
*   **FR-DON-04 (Eligibility Status Tracking):** The system shall compute and expose the donor's eligibility status (`ELIGIBLE`, `DEFERRED`, `INELIGIBLE`), dynamically determining the next eligible donation date based on component-specific cooldown intervals (e.g., 56 days for Whole Blood).
*   **FR-DON-05 (Donation History Consultation):** The system shall allow donors to view an immutable timeline of their historical donations, including donation dates, component types, quantities, and current disposition status.
*   **FR-DON-06 (Administrative Donor Directory):** The system shall provide administrators with a searchable, paginated directory of all registered donors, filterable by blood group, eligibility status, name, and geographic region.
*   **FR-DON-07 (Administrative Record Override):** The system shall allow authorized administrators to update donor clinical flags, verified blood groups, and manual deferral periods with mandatory audit reason logging.

### Module 3: Hospital Management (HOS)
*   **FR-HOS-01 (Facility Profile Submission):** The system shall instantiate a linked `hospital_profile` record upon hospital user registration, capturing operational category, bed capacity, official accreditation ID, and emergency contact details.
*   **FR-HOS-02 (Hospital Self-Service Profile):** The system shall allow authenticated hospital representatives to maintain their institutional contact details, dispatch address, and primary medical officer information.
*   **FR-HOS-03 (Institutional Verification Workflow):** The system shall initialize new hospital accounts in a `PENDING` state and allow administrators to transition them to `VERIFIED` or `REJECTED` following manual credential review.
*   **FR-HOS-04 (Verified Requisition Enforcement):** The system shall strictly block hospitals whose status is not `VERIFIED` from creating or submitting blood requisitions.
*   **FR-HOS-05 (Administrative Hospital Management):** The system shall provide administrators with an administrative view of all hospitals, supporting full-text search, verification history inspection, and status toggling (e.g., suspending delinquent accounts).

### Module 4: Appointment Management (APT)
*   **FR-APT-01 (Appointment Slot Request):** The system shall permit eligible donors to submit an appointment booking request specifying a target date, preferred time slot, and intended donation component type.
*   **FR-APT-02 (Administrative Appointment Review):** The system shall allow administrators to review incoming `REQUESTED` appointments and transition them to `CONFIRMED` or `REJECTED` with optional administrative comments.
*   **FR-APT-03 (Donor Appointment Inspection):** The system shall allow donors to view all their upcoming and historical appointments along with current statuses and staff instructions.
*   **FR-APT-04 (Donor Appointment Cancellation):** The system shall permit donors to cancel a `CONFIRMED` or `REQUESTED` appointment provided the scheduled time is greater than 24 hours in the future.
*   **FR-APT-05 (Administrative Lifecycle Transitions):** The system shall permit administrators to transition appointment states through the complete lifecycle: `REQUESTED` -> `CONFIRMED` -> `COMPLETED`, `CANCELLED`, or `NO_SHOW`.
*   **FR-APT-06 (Central Appointment Calendar View):** The system shall provide administrators with a consolidated schedule view filterable by date range, appointment status, and assigned phlebotomy station.

### Module 5: Screening Management (SCR)
*   **FR-SCR-01 (Screening Initialization):** The system shall allow administrators to initiate and record a clinical screening session linked directly to an active, checked-in donor appointment.
*   **FR-SCR-02 (Vitals & Biometric Capture):** The system shall record essential clinical metrics: Hemoglobin level (g/dL), Systolic and Diastolic Blood Pressure (mmHg), Pulse Rate (bpm), Body Weight (kg), and Body Temperature (°C).
*   **FR-SCR-03 (Screening Outcome Assessment):** The system shall capture the clinical outcome evaluated by staff: `PASS`, `FAIL`, or `DEFERRED`.
*   **FR-SCR-04 (Deferral Period & Reason Logging):** In the event of a `FAIL` or `DEFERRED` outcome, the system shall mandate the recording of a clinical deferral reason and an optional deferral end date, which automatically updates the donor's profile eligibility.
*   **FR-SCR-05 (Screening-Appointment Coupling):** The system shall automatically update the parent appointment status to `COMPLETED` upon the successful recording and submission of the screening form.

### Module 6: Donation Management (DNT)
*   **FR-DNT-01 (Donation Precondition Enforcement):** The system shall permit donation recording only if an associated screening record exists with an explicit `PASS` outcome.
*   **FR-DNT-02 (Donation Session Capture):** The system shall record phlebotomy session details: collected blood volume (mL), donation type (Whole Blood, Apheresis Platelets, Plasma), collection pack barcode/serial, venipuncture site, phlebotomist staff ID, and completion timestamp.
*   **FR-DNT-03 (Automated Unit Generation):** The system shall automatically generate corresponding `blood_unit` inventory records in a `QUARANTINED` status immediately upon saving a completed donation session.
*   **FR-DNT-04 (Donation Traceability Link):** The system shall persist immutable foreign-key relationships connecting the physical blood units back to the donation session, clinical screening, and donor identity.

### Module 7: Blood Inventory Management (INV)
*   **FR-INV-01 (Unit-Level Serialization):** The system shall assign an immutable, globally unique unit identification number (DIN/UUID) to every individual blood container.
*   **FR-INV-02 (Component Classification):** The system shall categorize each unit into distinct medical component types: `WHOLE_BLOOD`, `PACKED_RED_CELLS`, `FRESH_FROZEN_PLASMA`, `PLATELETS`, and `CRYOPRECIPITATE`.
*   **FR-INV-03 (Blood Group & Rh Categorization):** The system shall index all units according to the standard 8 ABO/Rh classifications: `A_POS`, `A_NEG`, `B_POS`, `B_NEG`, `AB_POS`, `AB_NEG`, `O_POS`, `O_NEG`.
*   **FR-INV-04 (Unit Lifecycle State Enforcement):** The system shall strictly enforce allowed unit state transitions: `QUARANTINED` -> `AVAILABLE` -> `RESERVED` -> `ISSUED`, with terminal transitions from `AVAILABLE` or `RESERVED` to `EXPIRED` or `DISCARDED`.
*   **FR-INV-05 (Physical Storage Location Tracking):** The system shall track the exact physical location for every unit using a structured descriptor (e.g., "Main Refrigerator 02, Shelf C, Bin 4").
*   **FR-INV-06 (Component Shelf-Life Enforcement):** The system shall calculate component-specific expiration timestamps upon unit creation (e.g., Platelets: 5 days; Whole Blood: 35 days; Packed Red Cells: 42 days; Frozen Plasma: 365 days).
*   **FR-INV-07 (Dynamic Stock Level Computation):** The system shall compute real-time stock counts dynamically via SQL aggregation queries grouped by component, blood group, and status.
*   **FR-INV-08 (Transactional State Traceability):** The system shall execute every inventory state change within a transactional boundary, maintaining an immutable ledger record of the transition, timestamp, and acting user ID.

### Module 8: Unit Release Management (REL)
*   **FR-REL-01 (Quarantine Gating):** The system shall place all newly created blood units in a `QUARANTINED` state, rendering them invisible to hospital request matching and allocation engines.
*   **FR-REL-02 (Testing & Review Logging):** The system shall provide an administrative interface to log infectious disease screening results (e.g., HIV, Hepatitis B/C, Syphilis, Malaria) and component separation metrics.
*   **FR-REL-03 (Release Decision Capture):** The system shall require authorized staff to record an explicit decision for each quarantined unit: `RELEASE`, `REJECT`, or `HOLD`.
*   **FR-REL-04 (Automated State Application):** The system shall transition units marked as `RELEASE` directly to `AVAILABLE`, and units marked as `REJECT` directly to `DISCARDED` with mandatory rejection notes.
*   **FR-REL-05 (Authorization Audit Trail):** The system shall permanently bind the reviewer's staff ID, timestamp, and review remarks to the release review entity.

### Module 9: Blood Request Management (REQ)
*   **FR-REQ-01 (Multi-Item Requisition Submission):** The system shall allow verified hospitals to submit blood requisitions containing one or more line items, each specifying blood component type, ABO/Rh group, and requested quantity (units).
*   **FR-REQ-02 (Urgency Classification):** The system shall require the hospital to designate an operational urgency level for the requisition: `NORMAL`, `URGENT`, or `EMERGENCY`.
*   **FR-REQ-03 (Clinical Target Date & Notes):** The system shall record the required-by date/time, patient medical indication, and receiving hospital delivery instructions.
*   **FR-REQ-04 (Administrative Request Review):** The system shall allow administrators to evaluate submitted requisitions and mark them as `APPROVED`, `PARTIALLY_APPROVED`, or `REJECTED`.
*   **FR-REQ-05 (Request Lifecycle Management):** The system shall track requisition state transitions: `SUBMITTED` -> `APPROVED` / `PARTIALLY_APPROVED` -> `FULFILLED` or `CANCELLED`.
*   **FR-REQ-06 (Hospital Requisition Tracking):** The system shall allow hospitals to view real-time status updates, approved quantities, allocated unit IDs, and fulfillment progress for their requisitions.

### Module 10: Reservation Management (RES)
*   **FR-RES-01 (Specific Unit Allocation):** The system shall enable administrators to match and allocate specific `AVAILABLE` units against approved requisition line items.
*   **FR-RES-02 (Concurrency & Race-Condition Prevention):** The system shall enforce database-level pessimistic locking (`SELECT ... FOR UPDATE`) and a database partial unique index on unit allocation to guarantee that no blood unit can be reserved by two concurrent administrative processes.
*   **FR-RES-03 (Unit Transition to Reserved):** The system shall transition allocated units from `AVAILABLE` to `RESERVED` within the same atomic transaction that creates the reservation record.
*   **FR-RES-04 (Reservation Revocation):** The system shall allow administrators to cancel active reservations prior to issuance, atomically reverting the associated blood units back to `AVAILABLE`.
*   **FR-RES-05 (Reservation Audit Capture):** The system shall log the reserving administrator's ID, allocation timestamp, and target hospital requisition ID.

### Module 11: Issuance Management (ISS)
*   **FR-ISS-01 (Physical Dispatch Execution):** The system shall permit administrators to record the physical handover and dispatch of all `RESERVED` units assigned to an approved requisition.
*   **FR-ISS-02 (Terminal Issued Transition):** The system shall atomically transition reserved units from `RESERVED` to `ISSUED`, marking the units as terminally consumed and non-revertible.
*   **FR-ISS-03 (Dispatch Verification Metadata):** The system shall record the issuing administrator ID, dispatch timestamp, recipient courier name, vehicle/cooler temperature verification, and recipient hospital acknowledgement.
*   **FR-ISS-04 (Requisition Fulfillment Reconciliation):** The system shall automatically recalculate line item fulfilled quantities upon issuance, marking the parent requisition as `FULFILLED` once all approved quantities are dispatched.

### Module 12: Expiry Monitoring (EXP)
*   **FR-EXP-01 (Automated Scheduled Expiry Sweeping):** The system shall execute a scheduled background job at regular intervals (e.g., hourly) to query all active units (`AVAILABLE`, `RESERVED`, `QUARANTINED`) whose expiration timestamp is less than or equal to current system time.
*   **FR-EXP-02 (Automated Expiry Transition):** The system shall automatically update the status of identified units to `EXPIRED` within a single batch transaction.
*   **FR-EXP-03 (Automated Expiration Alert Broadcast):** The system shall generate high-priority in-app notification alerts to administrators summarizing the batch count and component breakdown of newly expired units.
*   **FR-EXP-04 (Dashboard Expiration Horizon Warnings):** The system shall expose inventory metrics identifying units nearing expiration within 24, 48, and 72 hours on the administrative dashboard.

### Module 13: Low Stock Monitoring (STK)
*   **FR-STK-01 (Configurable Stock Thresholds):** The system shall allow administrators to configure and update minimum safety stock thresholds for every permutation of blood component and ABO/Rh blood group.
*   **FR-STK-02 (Scheduled Depletion Evaluation):** The system shall execute a scheduled background task that compares current `AVAILABLE` inventory totals against configured minimum thresholds.
*   **FR-STK-03 (Low-Stock Alert Generation):** The system shall automatically generate persistent administrative alert notifications whenever any component/group stock level drops below its defined threshold.
*   **FR-STK-04 (Dashboard Stock Warning Badges):** The system shall visually highlight deficient blood groups with warning badges on the administrative dashboard overview.

### Module 14: Notification System (NOT)
*   **FR-NOT-01 (In-App Notification Pipeline):** The system shall maintain an asynchronous in-app notification store, capturing user notifications with a title, body, priority (`INFO`, `WARNING`, `CRITICAL`), target user ID, read status, and creation timestamp.
*   **FR-NOT-02 (Donor Notification Events):** The system shall dispatch automated notifications to donors upon appointment status changes (confirmation, rejection, cancellation) and when returning to eligible status.
*   **FR-NOT-03 (Hospital Notification Events):** The system shall dispatch automated notifications to hospitals upon account verification, account rejection, requisition approval, and unit issuance dispatch.
*   **FR-NOT-04 (Administrator Operational Alerts):** The system shall dispatch alerts to all active administrators for pending hospital verifications, emergency requisitions, inventory expiry events, and low-stock warnings.
*   **FR-NOT-05 (Notification State Management):** The system shall expose endpoints for authenticated users to retrieve paginated notifications, count unread items, mark single notifications as read, and mark all notifications as read.

### Module 15: Dashboard & Analytics (DSH)
*   **FR-DSH-01 (Administrator Overview Dashboard):** The system shall aggregate and display real-time operational KPIs for administrators: Total Active Stock, Total Donors, Verified Hospitals, Pending Verifications, Pending Appointments, and Pending Requisitions.
*   **FR-DSH-02 (Inventory Distribution Analytics):** The system shall provide visual aggregations of available stock segmented by ABO/Rh group and component type, accompanied by expiry horizon projections.
*   **FR-DSH-03 (Actionable Administrative Queues):** The system shall display actionable priority tables on the admin dashboard for units requiring quarantine review and requisitions flagged as `EMERGENCY`.
*   **FR-DSH-04 (Donor Portal Dashboard):** The system shall display a personalized dashboard for authenticated donors featuring their verified blood group, eligibility countdown badge, upcoming appointment card, and lifetime donation counter.
*   **FR-DSH-05 (Hospital Portal Dashboard):** The system shall display a dedicated portal for authenticated hospitals summarizing their account accreditation status, active requisition statuses, recent dispatches, and a real-time summary of publicly available inventory.

### Module 16: Reporting & Exports (RPT)
*   **FR-RPT-01 (Donation Analytical Reports):** The system shall generate comprehensive donation reports detailing total collections, donor demographics, phlebotomy volumes, and screening deferral rates.
*   **FR-RPT-02 (Inventory & Wastage Reports):** The system shall generate inventory turnover reports detailing total units processed, currently available units, expired wastage counts, and discard causes.
*   **FR-RPT-03 (Hospital Requisition Reports):** The system shall generate hospital fulfillment reports summarizing total requested vs. issued units, average turnaround time, and emergency request frequencies.
*   **FR-RPT-04 (Dynamic Report Filtering):** The system shall allow administrators to filter all report datasets by custom date ranges, blood groups, component types, and hospital identifiers.
*   **FR-RPT-05 (CSV Export Streaming):** The system shall stream generated report data to the client in standard CSV format with appropriate HTTP content disposition headers for local spreadsheet analysis.

### Module 17: Audit Logging (AUD)
*   **FR-AUD-01 (Security & Mutation Interception):** The system shall intercept and record all state-altering operations across the domain (authentication, user profile updates, screening results, inventory transitions, reservations, issuances).
*   **FR-AUD-02 (Audit Record Content):** The system shall persist structured audit entries containing the acting principal ID, role, client IP address, action verb (e.g., `RESERVE_UNIT`), target entity name, target entity ID, execution timestamp, and serialized JSON representations of previous vs. updated states.
*   **FR-AUD-03 (Immutable Append-Only Storage):** The system shall enforce database-level append-only rules for the audit log table, prohibiting updates or deletions even by administrative principals.
*   **FR-AUD-04 (Administrative Audit Inspection):** The system shall expose a paginated, filterable audit log interface for administrators to perform compliance checks, forensic tracing, and security investigations.

---

## A.3 Non-Functional Requirements

### 1. Security Requirements
*   **NFR-SEC-01 (Role-Based Authorization):** The system shall enforce strict Role-Based Access Control (RBAC) across all REST endpoints and services using Spring Security 6 annotations (`@PreAuthorize`), ensuring users cannot access resources outside their designated role (`ADMIN`, `DONOR`, `HOSPITAL`).
*   **NFR-SEC-02 (Stateless JWT Authentication):** The system shall utilize stateless JWT access tokens signed with HMAC-SHA256 (minimum 256-bit key length), configured with a short lifespan (15 minutes).
*   **NFR-SEC-03 (Password Hashing):** All user credentials shall be salted and hashed using the BCrypt adaptive hashing algorithm with a minimum work factor (strength) of 12 prior to database persistence.
*   **NFR-SEC-04 (Transport Layer Security):** All client-to-server and inter-service communications in production environments shall mandate HTTPS utilizing TLS 1.3 encryption; non-secure HTTP requests shall be permanently redirected.
*   **NFR-SEC-05 (Strict Input Validation & Sanitization):** The system shall validate all inbound API payloads against rigid DTO constraints using Jakarta Bean Validation (`@Valid`, `@NotNull`, `@Size`, `@Pattern`) and sanitize inputs to prevent SQL Injection (SQLi) and Cross-Site Scripting (XSS).
*   **NFR-SEC-06 (CORS Policy Configuration):** Cross-Origin Resource Sharing (CORS) shall be locked down strictly to explicit, white-listed client origins, disallowing wildcard (`*`) origins on authenticated credential-bearing endpoints.
*   **NFR-SEC-07 (Brute-Force & Denial-of-Service Protection):** The system shall enforce API rate limiting on authentication and sensitive public endpoints using an in-memory or Redis-backed bucket-token algorithm.
*   **NFR-SEC-08 (Secrets Management):** No API keys, JWT secret signing keys, or database credentials shall be committed to source control; all sensitive configuration must be injected via environment variables at runtime.

### 2. Performance Requirements
*   **NFR-PERF-01 (Server-Side Pagination):** All endpoints returning collections (inventory, donors, appointments, requests, audit logs) shall enforce mandatory server-side pagination with a default page size of 20 and a maximum cap of 100 records.
*   **NFR-PERF-02 (Database Indexing Strategy):** The database schema shall maintain explicit B-tree indexes on foreign keys, status enumeration columns, unique identification fields, and combined filter criteria (e.g., `blood_group` + `component_type` + `status`).
*   **NFR-PERF-03 (Eager/Lazy Loading Optimization):** All JPA entity associations shall default to lazy loading (`FetchType.LAZY`) to eliminate Hibernate N+1 query execution problems, using explicit `JOIN FETCH` or entity graphs where associations are required.
*   **NFR-PERF-04 (API Latency Benchmarks):** Under standard operating load (up to 50 concurrent active users), 95% of standard CRUD API requests shall exhibit a server response time of less than 300 milliseconds.
*   **NFR-PERF-05 (Frontend Responsiveness & Asset Budget):** Initial application bundle load time on standard broadband connections shall not exceed 2.0 seconds, maintaining a lightweight JavaScript production bundle size under 500 KB gzipped.

### 3. Reliability & Integrity Requirements
*   **NFR-REL-01 (ACID Transaction Boundaries):** All multi-step state mutations (such as donation unit generation, requisition reservation, and physical issuance) shall execute within strict Spring `@Transactional` boundaries with rollback on all unchecked exceptions.
*   **NFR-REL-02 (Pessimistic Concurrency Locking):** Critical inventory allocation paths shall employ database-level pessimistic locking (`PessimisticLockMode.PESSIMISTIC_WRITE`) alongside partial unique database indexes to guarantee zero double-allocation occurrences.
*   **NFR-REL-03 (Inventory Ledger Consistency):** The aggregate count of blood units across the system must mathematically equal the sum of discrete unit records at all times; no floating inventory balances are permitted.
*   **NFR-REL-04 (Global Exception Interception):** The backend shall handle all runtime exceptions gracefully via a centralized `@ControllerAdvice`, suppressing internal stack traces and returning standardized, machine-readable error responses.
*   **NFR-REL-05 (Idempotent Scheduled Jobs):** All scheduled background tasks (expiry sweeping, low-stock evaluation) shall be strictly idempotent, ensuring repeated executions within the same time window produce identical, consistent system states.

### 4. Maintainability & Code Quality Requirements
*   **NFR-MAINT-01 (Layered Architecture Packaging):** The backend codebase shall strictly enforce a clean, decoupled layered architecture: Controller -> Service -> Repository -> Entity, isolated with strict Data Transfer Object (DTO) boundaries.
*   **NFR-MAINT-02 (Zero Entity Exposure):** Database JPA entities shall never be accepted as request bodies or returned directly as API responses; all external communications must pass through dedicated, versioned DTOs.
*   **NFR-MAINT-03 (Schema Migration Versioning):** All database schema modifications must be recorded, tracked, and versioned strictly through sequential Flyway SQL migration scripts.
*   **NFR-MAINT-04 (Automated Code Quality & Formatting):** The codebase shall adhere to standard Java (Google Java Style) and JavaScript (ESLint/Prettier) standards, verified automatically via pre-commit hooks and build scripts.
*   **NFR-MAINT-05 (OpenAPI Specification):** The backend shall automatically generate and expose an interactive Swagger UI/OpenAPI 3.0 specification documenting all endpoints, request schemas, response codes, and authentication headers.

### 5. Monitoring & Observability Requirements
*   **NFR-MON-01 (Structured Application Logging):** The backend shall utilize SLF4J with Logback to output standardized JSON structured logs incorporating timestamp, log level, correlation ID, thread name, logger class, and contextual message.
*   **NFR-MON-02 (Health & Metrics Endpoints):** The application shall expose Spring Boot Actuator endpoints (`/actuator/health`, `/actuator/metrics`) to facilitate automated container health probes and system resource monitoring.
*   **NFR-MON-03 (Error Rate Alerting):** Unhandled 5xx server errors shall be captured with complete contextual diagnostic data in application logs at `ERROR` level for immediate administrative identification.
*   **NFR-MON-04 (Audit Trail Queryability):** The audit logging infrastructure shall provide indexed search capabilities over actor, timestamp, and target entity to support operational post-mortems and compliance verification.

### 6. Data Privacy & Compliance Requirements
*   **NFR-PRIV-01 (Data Minimization):** The system shall collect and persist only the clinical and personal data strictly necessary to validate donor eligibility and execute safe blood transfusion logistics.
*   **NFR-PRIV-02 (Synthetic Academic Data Sandbox):** All demonstration, staging, and development environments shall populate exclusively synthetic, generated donor and patient data; no real protected health information (PHI) shall ever be utilized.
*   **NFR-PRIV-03 (Sanitized Logging Standards):** Application logs, metrics, and error payloads shall strictly redact passwords, raw JWT tokens, government identification numbers, and specific donor medical vitals.
*   **NFR-PRIV-04 (Role-Restricted PII Visibility):** Donors' personal contact information and medical screening records shall be accessible solely to authorized administrators and the individual donor; hospitals shall have zero visibility into donor identities.

### 7. Usability & Accessibility Requirements
*   **NFR-USE-01 (Responsive Multi-Device Layout):** The frontend web interface shall provide fully responsive, fluid layouts supporting desktop monitors (1920x1080, 1366x768) and standard tablet viewports (768x1024).
*   **NFR-USE-02 (Consistent Healthcare Design System):** The UI shall adhere to a clean, professional healthcare visual palette utilizing modern neutral tones accented with medical crimson/slate indicators, compliant with WCAG 2.1 Level AA contrast ratios.
*   **NFR-USE-03 (Deterministic State Feedback):** Every user action triggering an asynchronous network request shall provide explicit visual feedback via loading skeletons, disabled button spinners, empty state illustrations, and toast notification alerts.
*   **NFR-USE-04 (Client-Side Form Validation):** All forms shall execute immediate client-side validation on field blur, displaying clear, human-readable error messages alongside invalid input fields before submission.
*   **NFR-USE-05 (Destructive Action Confirmation):** All destructive, terminal, or irreversible operations (such as rejecting a hospital, discarding blood units, or cancelling approved requisitions) shall mandate explicit confirmation dialogs.

---

## A.4 Assumptions

1.  **Single-Facility Operational Scope:** The initial release (v1.0) is scoped exclusively for a single centralized blood bank repository with dedicated phlebotomy and storage facilities; multi-branch inventory transfers and inter-center logistics are out of scope.
2.  **Monolingual User Interface:** The entire user interface, system notifications, report exports, and error messages are implemented exclusively in English (locale `en-US`).
3.  **Synthetic Clinical Testbed:** Because this application serves as an academic and internship demonstration platform, all donor records, hospital facilities, clinical vitals, and blood inventories represent synthetic mock data.
4.  **No Automated Clinical Transfusion Decision-Making:** The application does not function as an automated medical diagnostic tool or clinical decision support system; all blood crossmatching, component compatibility assessments, and release authorizations are executed by qualified human personnel.
5.  **Administrative Account Seeding:** System administrators cannot be registered via public web forms; initial administrative accounts must be pre-seeded into the database via Flyway migrations or environment initialization scripts.
6.  **Simulated Asynchronous Services:** Outbound transactional email delivery and SMS verification gateways are simulated in local and testing environments via backend logger output and mock verification endpoints.
7.  **Variable Component Yield per Donation:** A single whole-blood donation session can physically yield between one and five distinct, individually tracked blood units following laboratory component separation (e.g., Red Cells, Plasma, Platelets, Cryoprecipitate).
8.  **Self-Reported vs. Verified Blood Group:** The ABO group and Rh factor submitted by a donor during initial registration are treated as unverified preliminary data until confirmed by laboratory staff during their first physical screening session.
9.  **Human-Driven Compatibility Verification:** Blood request matching relies on human administrative selection of compatible units; automated immunohematology rule engines and electronic crossmatching algorithms are omitted from v1.0.
10. **In-App Messaging Channel:** All operational, transactional, and status notifications are persisted strictly within the internal database and delivered via in-app UI badges and alert feeds.
11. **Standardized Currency & Regional Locale:** All operational metrics, numeric standards, and date formats conform to standard international conventions (ISO 8601 timestamps, metric volumes in mL, weights in kg).
12. **Free-Tier Cloud Deployment Target:** The initial deployment architecture targets cloud PaaS free-tier environments (e.g., Render, Railway, Neon PostgreSQL, Vercel), with memory footprints optimized for resource-constrained containers.
13. **Educational Exemption from Regulatory Frameworks:** Formal compliance certifications (such as HIPAA, FDA 21 CFR Part 11, or EU GDPR legal guarantees) are not formally required for this academic capstone implementation.
14. **Modern Evergreen Browser Baseline:** Client-side compatibility is restricted to modern evergreen desktop and tablet browsers (Google Chrome, Mozilla Firefox, Apple Safari, Microsoft Edge) supporting ECMAScript 2022+.
15. **Universal UTC Persistence Standard:** All internal database timestamps, scheduled cron expressions, and server audit records are persisted in Universal Coordinated Time (UTC) and converted to client local time within the React presentation layer.

---

## A.5 Ambiguities and Clarification Decisions

1.  **Donation-to-Unit Cardinality & Component Separation:**
    *   *Ambiguity:* Does one blood donation session correspond to exactly one physical inventory unit, or can multiple units originate from a single collection event?
    *   *Architectural Decision:* A one-to-many relationship (`donation` 1:N `blood_unit`) is implemented. A single phlebotomy event records the whole blood volume collected, from which laboratory staff can generate distinct component units (e.g., 1 Packed Red Blood Cells unit + 1 Fresh Frozen Plasma unit + 1 Platelet unit), each possessing its own unique unit ID, component classification, shelf-life, and storage location.
2.  **Reservation Inactivity & Auto-Release Timeouts:**
    *   *Ambiguity:* Should reserved blood units automatically revert to `AVAILABLE` status if a hospital fails to pick them up within a specific time window?
    *   *Architectural Decision:* In v1.0, automatic reservation timeouts will not be implemented to prevent unexpected inventory churn during emergency logistics. Administrators maintain the exclusive authority to manually review and cancel stale reservations. Automated TTL-based reservation expiration is formally scheduled for v2.0.
3.  **Definition & Mechanics of "Partially Approved" Requisitions:**
    *   *Ambiguity:* What operational state governs a requisition when the blood bank possesses sufficient stock for some, but not all, requested items?
    *   *Architectural Decision:* The system introduces a discrete `PARTIALLY_APPROVED` status on the parent requisition. Administrators can set approved quantities lower than requested quantities at the line-item level. Fulfillment and issuance proceed for approved quantities, while unfulfilled quantities remain flagged for hospital visibility.
4.  **Donor Appointment Cancellation Constraints:**
    *   *Ambiguity:* Can a donor cancel a confirmed appointment at any time, including minutes before the scheduled slot?
    *   *Architectural Decision:* The system enforces a business validation rule within the service layer allowing donors to cancel appointments up to 24 hours prior to the scheduled start time. Cancellations within the 24-hour window must be executed administratively by blood bank staff to prevent wasted phlebotomist slot allocations.
5.  **Workflow Progression on Screening "FAIL" Outcome:**
    *   *Ambiguity:* How does the system handle an appointment and donor status when pre-donation screening reveals an abnormal vital (e.g., low hemoglobin)?
    *   *Architectural Decision:* The screening record is saved with an outcome of `FAIL`. The associated appointment is transitioned to `COMPLETED` (signifying the clinical interaction has concluded). No donation record is created, no blood units are generated, and the donor receives an in-app notification explaining the temporary medical disqualification.
6.  **Workflow Progression on Screening "DEFERRED" Outcome:**
    *   *Ambiguity:* What differentiates a screening `FAIL` from a `DEFERRED` outcome?
    *   *Architectural Decision:* A `FAIL` represents an acute, immediate disqualification for the day (e.g., elevated blood pressure), whereas a `DEFERRED` outcome represents a mandatory clinical waiting period (e.g., recent travel, tattoo, medication). When `DEFERRED` is selected, staff must input a deferral end date, which automatically updates the donor's profile status to `DEFERRED` and prevents appointment booking until that date passes.
7.  **Authorized Principals for Clinical Screening:**
    *   *Ambiguity:* Should there be a separate clinical role (e.g., `NURSE` or `DOCTOR`) distinct from `ADMIN` to record screening and phlebotomy?
    *   *Architectural Decision:* To maintain a clean three-role security model (`ADMIN`, `DONOR`, `HOSPITAL`) appropriate for the internship project scope, all blood bank internal personnel (receptionists, nurses, phlebotomists, lab techs) operate under the `ADMIN` role. Specific staff identifiers are captured within records for auditability.
8.  **Notification Transmission Architecture:**
    *   *Ambiguity:* How are notifications transported to users without external paid SMS/email infrastructure?
    *   *Architectural Decision:* All notifications are stored in a dedicated PostgreSQL table (`notification`) and fetched via REST endpoints by the React client. Critical events trigger in-app banner alerts. Real-time WebSocket delivery and external email/SMS gateways are deferred to v2.0.
9.  **Analytical Report Export Formats:**
    *   *Ambiguity:* Must reports be rendered as formatted PDF documents or structured spreadsheets?
    *   *Architectural Decision:* In v1.0, report exports will be generated exclusively as RFC 4180-compliant Comma-Separated Values (CSV) files streamed directly through HTTP response headers. Visual PDF generation (via iText/JasperReports) is deferred to v2.0.
10. **Storage Location Modeling:**
    *   *Ambiguity:* Should physical storage (refrigerators, shelves, trays) be modeled as a relational hierarchy of entities with capacity tracking?
    *   *Architectural Decision:* For v1.0, storage location is represented as a structured string attribute on the `blood_unit` entity (e.g., "Ref-01 / Shelf-B / Slot-12"). Full hierarchical storage location management with volumetric constraints is designated as a v2.0 enhancement.
11. **Immutability of Terminal Unit States:**
    *   *Ambiguity:* Can a blood unit marked as `ISSUED`, `EXPIRED`, or `DISCARDED` ever be edited or transitioned back to active inventory?
    *   *Architectural Decision:* Terminal states are strictly immutable. Once a unit enters `ISSUED`, `EXPIRED`, or `DISCARDED`, any API attempt to alter its status or attributes is rejected with a 422 Unprocessable Entity error by the business service layer.
12. **Concurrent Multi-Device User Sessions:**
    *   *Ambiguity:* Should logging in from a second browser invalidate previous active sessions?
    *   *Architectural Decision:* The system allows concurrent sessions across multiple devices. Each authentication event generates a unique refresh token family record. Logging out from one device invalidates only that device's active refresh token, preserving other sessions unless an administrative account revocation is triggered.

---

## A.6 Features Deferred to v2.0

1.  **Native Mobile Applications:** Dedicated iOS and Android client applications developed with React Native or Flutter.
2.  **External Push Notification Gateways:** Direct SMS delivery via Twilio and transactional email delivery via SendGrid/AWS SES.
3.  **Real-Time WebSocket Communication:** Bi-directional real-time event streaming via STOMP/WebSocket for instant dashboard metric updates and live notification badging without polling.
4.  **Multi-Center & Multi-Branch Architecture:** Support for regional blood distribution networks, inter-center unit transfers, and distributed inventory pooling.
5.  **Hardware Barcode & QR Code Integration:** Physical barcode scanning via optical USB scanners and mobile cameras for rapid DIN identification, tube labeling, and verification.
6.  **Automated Immunohematology Compatibility Engine:** Rule-based algorithm executing automated ABO/Rh compatibility matrices, crossmatch validation, and antigen-negative unit matching.
7.  **Blood Drive & Mobile Camp Management:** Campaign management module supporting mobile donation drives, venue coordination, corporate sponsor portals, and offsite registration.
8.  **Donor Gamification & Loyalty Rewards:** Engagement subsystem featuring donation milestone badges, digital certificates of appreciation, loyalty points, and community leaderboard tracking.
9.  **Pixel-Perfect PDF Report Compilation:** Server-side PDF document generation for official blood donation certificates, laboratory release manifests, and hospital dispatch bills.
10. **Automated Reservation Expiration (TTL Sweeper):** Configurable background scheduler that automatically cancels approved reservations and releases units back to `AVAILABLE` if not dispatched within a defined window.
11. **Two-Factor Authentication (2FA / MFA):** Time-based One-Time Password (TOTP) multi-factor authentication via Google Authenticator or hardware security keys for administrative personnel.
12. **Theme Customization & Dark Mode:** Accessible high-contrast and dark theme toggles within the React frontend interface.

---

# SECTION B: COMPLETE IMPLEMENTATION PLAN

### Stage 0: Requirement Analysis & Project Planning

**Objective:**
Thoroughly analyze and formalize the functional and non-functional requirements, evaluate technical risks, resolve system ambiguities, and construct the detailed master project schedule and architectural blueprint.

**Tasks:**
1. Review the full scope of blood bank operations, donor scheduling, laboratory testing, and hospital requisition logistics.
2. Define all 17 functional modules and enumerate comprehensive Functional Requirement (FR) identifiers.
3. Establish measurable Non-Functional Requirements (NFR) spanning security, performance, reliability, maintainability, monitoring, privacy, and usability.
4. Formulate explicit architectural decisions resolving all identified domain ambiguities.
5. Categorize advanced operational capabilities into a deferred v2.0 scope backlog.
6. Produce the complete implementation stage roadmap outlining effort estimation, sequence dependencies, and verification criteria.
7. Conduct technical risk assessment focusing on inventory race conditions, token rotation security, and transactional boundaries.

**Dependencies:**
None.

**Deliverables:**
*   Comprehensive Requirement Analysis and Project Plan document (this document).
*   Master development task schedule and stage sequence matrix.
*   Risk mitigation matrix addressing technical and logistical bottlenecks.

**Acceptance Criteria:**
*   All 17 functional modules are exhaustively detailed with individual FR codes.
*   All 7 NFR categories contain measurable, verifiable engineering criteria.
*   All identified operational ambiguities have definitive default architectural resolutions documented.
*   Every implementation stage has explicit objectives, tasks, deliverables, acceptance criteria, and effort estimates.

**Testing:**
Peer and architectural review of the requirement specifications against the Full Stack Java + Spring Boot + React academic syllabus.

**Estimated Effort:**
2 developer-days.

**Prerequisites:**
Initial domain briefing, stakeholder user persona definitions, and development toolchain availability.

---

### Stage 1: SRS, Architecture & Database Design Finalization

**Objective:**
Formalize the Software Requirements Specification (SRS), finalize the complete three-tier architectural diagrams, design the normalized PostgreSQL relational schema (17 entities), document entity-relationship constraints, and design the complete REST API endpoint catalog.

**Tasks:**
1. Author the formal Software Requirements Specification (SRS) conforming to IEEE 830 standards.
2. Draft high-level system architecture diagrams illustrating client, API gateway/controller layer, service orchestration, persistence, and external boundaries.
3. Design the fully normalized (3NF) relational database schema comprising all 17 domain entities (`app_user`, `donor_profile`, `hospital_profile`, `appointment`, `donation_screening`, `donation`, `blood_unit`, `unit_release_review`, `blood_request`, `blood_request_item`, `blood_reservation`, `blood_issue`, `stock_threshold`, `notification`, `audit_log`, `auth_refresh_token`, `email_verification_token`).
4. Define exact PostgreSQL column types, primary keys (UUID/bigint), foreign keys with referential actions, unique constraints, and check constraints.
5. Design indexing strategy covering foreign keys, status filters, and composite lookup columns.
6. Design concurrency prevention strategy specifying pessimistic locking mechanics (`SELECT FOR UPDATE`) and partial unique indexes for unit reservations.
7. Construct the comprehensive REST API endpoint catalog specifying HTTP verbs, resource paths, role requirements, request payload structures, and response schemas.

**Dependencies:**
Stage 0.

**Deliverables:**
*   Formal IEEE 830-compliant SRS Document.
*   Complete Database Entity-Relationship (ER) Diagram.
*   Data Dictionary specifying tables, columns, constraints, and data types.
*   REST API Endpoint Specification Catalog.

**Acceptance Criteria:**
*   All 17 domain entities are fully modeled with validated primary/foreign key relationships.
*   Database schema enforces referential integrity, domain constraints, and indexing for high-frequency queries.
*   Concurrency strategy eliminates potential race conditions during simultaneous unit reservations.
*   API catalog maps 100% of functional requirements to concrete REST routes and methods.

**Testing:**
Relational schema validation using database design tools; peer architectural review of API routes and transaction boundaries.

**Estimated Effort:**
4 developer-days.

**Prerequisites:**
Sign-off on Stage 0 Requirement Analysis.

---

### Stage 2: Dev Environment & Project Scaffolding

**Objective:**
Initialize the local development environment, establish source control repositories, scaffold the Spring Boot backend and React Vite frontend applications, and configure local containerized database services with Flyway baseline migrations.

**Tasks:**
1. Install and verify Java 21 LTS JDK, Node.js 20 LTS, npm, and Docker Desktop on development machines.
2. Initialize a Git repository with standard branch protections, `.gitignore` rules for Java/Node/IDE configurations, and an initial project `README.md`.
3. Scaffold the Spring Boot 3.x project using Gradle, configuring pinned dependencies: Spring Web, Spring Data JPA, Spring Security, PostgreSQL Driver, Flyway Core, Validation, Lombok, and MapStruct.
4. Scaffold the React frontend application using Vite with modern JavaScript/JSX, configuring Tailwind CSS, PostCSS, and Autoprefixer.
5. Create a `docker-compose.yml` file defining a local PostgreSQL 16 service with persistent volume mounts, exposed ports, and healthcheck configurations.
6. Integrate Flyway into the Spring Boot project and author `V1__initial_schema_baseline.sql` verifying automated execution against the local PostgreSQL container.
7. Verify bi-directional connectivity between the Spring Boot application and the containerized database instance.

**Dependencies:**
Stage 1.

**Deliverables:**
*   Configured Git repository with verified branch structure.
*   Working Spring Boot 3.x Gradle project skeleton.
*   Working React + Vite frontend project skeleton.
*   `docker-compose.yml` for local PostgreSQL database service.
*   Initial Flyway migration executing clean schema initialization.

**Acceptance Criteria:**
*   Gradle build completes with zero errors and executes an initial context load test successfully.
*   Vite development server starts and renders default page at local development port.
*   Docker Compose starts PostgreSQL and accepts external database connections.
*   Flyway successfully executes schema baseline migration on application startup.

**Testing:**
Execute `./gradlew build`; execute `npm run build`; execute `docker compose up -d` followed by a database connection ping.

**Estimated Effort:**
2 developer-days.

**Prerequisites:**
Hardware and operating system satisfying Java 21, Node 20, and Docker virtualization requirements.

---

### Stage 3: Backend Foundation & Common Infrastructure

**Objective:**
Construct the core cross-cutting infrastructure of the Spring Boot application, including package hierarchy, configuration profiles, global exception handling, unified API response formatting, CORS policies, OpenAPI/Swagger documentation, audit persistence, and health monitoring.

**Tasks:**
1. Establish modular package architecture: `config`, `controller`, `service`, `repository`, `entity`, `dto`, `exception`, `security`, and `audit`.
2. Configure externalized `application.yml` files supporting distinct environment profiles: `dev`, `test`, and `prod`.
3. Implement `ApiResponse<T>` unified response envelope encapsulating status code, success boolean, timestamp, payload data, and error details.
4. Implement `PageResponse<T>` wrapper encapsulating paginated content, page number, page size, total elements, and total pages.
5. Author `GlobalExceptionHandler` leveraging `@RestControllerAdvice` to intercept validation errors, resource not found, unauthorized access, and unhandled server errors.
6. Create an abstract `BaseEntity` mapped superclass providing auto-generated `id`, `created_at`, and `updated_at` attributes with JPA auditing listeners.
7. Configure Cross-Origin Resource Sharing (CORS) filter supporting configurable allowed origins, methods, and credentials.
8. Integrate Springdoc-OpenAPI for automated Swagger UI generation at `/swagger-ui.html`.
9. Configure structured logging with SLF4J and Logback, including correlation IDs via Mapped Diagnostic Context (MDC).
10. Configure Spring Boot Actuator exposing `/actuator/health` and basic system operational metrics.

**Dependencies:**
Stage 2.

**Deliverables:**
*   Standardized Java package hierarchy and layered project scaffolding.
*   `ApiResponse<T>` and `PageResponse<T>` generic data envelopes.
*   `GlobalExceptionHandler` handling domain and system exceptions.
*   `BaseEntity` with automated JPA timestamp auditing.
*   OpenAPI / Swagger UI interactive documentation page.
*   Configured CORS, structured logging, and Actuator health endpoints.

**Acceptance Criteria:**
*   All controllers return uniform, structured `ApiResponse` payloads.
*   Validation errors trigger HTTP 400 Bad Request with field-level diagnostic messages in standard envelope format.
*   Actuator `/actuator/health` endpoint returns HTTP 200 `{"status": "UP"}`.
*   Swagger UI renders correctly and displays operational server metadata.

**Testing:**
Unit tests for `ApiResponse` serialization; integration tests verifying `GlobalExceptionHandler` responses for intentional 400, 404, and 500 scenarios.

**Estimated Effort:**
4 developer-days.

**Prerequisites:**
Stage 2 project skeletons and active database connection.

---

### Stage 4: Authentication, JWT & Role-Based Access

**Objective:**
Implement an enterprise-grade authentication and authorization subsystem featuring BCrypt password hashing, stateless JWT access tokens, rotating refresh tokens stored in HttpOnly cookies, rate-limiting, and method-level Role-Based Access Control.

**Tasks:**
1. Create `app_user` JPA entity, repository, and custom Spring Security `UserDetailsService` implementation.
2. Create Flyway migration script `V2__create_auth_tables.sql` generating `app_user`, `auth_refresh_token`, and `email_verification_token` tables.
3. Configure `SecurityFilterChain` bean disabling CSRF (stateless API), setting session management to `STATELESS`, and configuring public vs. secured route rules.
4. Implement `JwtTokenProvider` utility component to sign, parse, and validate JWT access tokens (15-minute expiration) with HMAC-SHA256.
5. Implement `JwtAuthenticationFilter` intercepting incoming requests, extracting bearer tokens, validating claims, and populating the `SecurityContext`.
6. Implement registration endpoints for Donors and Hospitals enforcing strong password policies, duplicate email checks, and role assignment.
7. Implement `/api/v1/auth/login` validating credentials and returning the access token in the response body while dispatching the refresh token via a secure `HttpOnly` cookie.
8. Implement `/api/v1/auth/refresh` executing refresh token rotation: validating the incoming cookie, revoking the token, issuing a new pair, and detecting token theft.
9. Implement `/api/v1/auth/logout` revoking the refresh token record in the database and clearing the client cookie.
10. Implement `/api/v1/auth/me` endpoint returning the authenticated user's profile and granted authorities.
11. Implement IP/username-based authentication rate limiting interceptor to prevent brute-force attacks.
12. Enforce global method security enabling `@PreAuthorize("hasRole('ADMIN')")`, etc.

**Dependencies:**
Stage 3.

**Deliverables:**
*   Flyway migration for authentication tables and foreign key relations.
*   Spring Security 6 configuration with stateless JWT filter pipeline.
*   `JwtTokenProvider` handling signing, parsing, and claims validation.
*   REST endpoints for Register, Login, Refresh, Logout, and Current User (`/me`).
*   In-memory or filter-based rate-limiting mechanism on login routes.

**Acceptance Criteria:**
*   Users can register as `DONOR` or `HOSPITAL`; public registration for `ADMIN` is strictly rejected.
*   Login validates password with BCrypt and returns a valid 15-minute access token.
*   Refresh token rotation revokes old tokens upon use; reuse of an invalidated token revokes the entire user token family.
*   Endpoints protected with `@PreAuthorize` reject unauthorized callers with HTTP 403 Forbidden.
*   Unauthenticated calls to secured routes return HTTP 401 Unauthorized with standardized JSON error payloads.

**Testing:**
Integration tests using MockMvc for registration, login, refresh rotation, and logout; unit tests for JWT creation/validation; negative tests verifying 401 and 403 status codes.

**Estimated Effort:**
7 developer-days.

**Prerequisites:**
Stage 3 common backend infrastructure and database connectivity.

---

### Stage 5: Donor & Hospital Management

**Objective:**
Implement complete domain services, repositories, and REST controllers for Donor and Hospital profile management, including profile lifecycle CRUD, self-service updates, and the administrative hospital credential verification workflow.

**Tasks:**
1. Create Flyway migration `V3__create_donor_and_hospital_tables.sql` defining `donor_profile` and `hospital_profile` tables with constraints and foreign keys to `app_user`.
2. Create JPA entities, Spring Data repositories, service interfaces, and controller classes for Donor Profile.
3. Create JPA entities, Spring Data repositories, service interfaces, and controller classes for Hospital Profile.
4. Implement donor endpoints: retrieve own profile (`GET /api/v1/donors/me`), update personal details (`PUT /api/v1/donors/me`), and view personal donation history.
5. Implement administrative donor endpoints: search/filter donors with pagination (`GET /api/v1/admin/donors`), inspect single donor record, and override clinical/eligibility flags.
6. Implement hospital endpoints: retrieve own institutional profile (`GET /api/v1/hospitals/me`) and update contact details (`PUT /api/v1/hospitals/me`).
7. Implement hospital verification workflow: administrative endpoints to list pending facilities (`GET /api/v1/admin/hospitals/pending`), verify hospital (`POST /api/v1/admin/hospitals/{id}/verify`), and reject hospital (`POST /api/v1/admin/hospitals/{id}/reject`) with reason.
8. Enforce business rule: only hospitals with `VERIFIED` status can access subsequent requisition submission APIs.
9. Construct dedicated request/response DTOs using Jakarta Bean Validation to validate phone numbers, license IDs, and blood group enumerations.

**Dependencies:**
Stage 4.

**Deliverables:**
*   Flyway migration scripts for donor and hospital domain tables.
*   `DonorProfile` and `HospitalProfile` entities, repositories, and services.
*   `DonorController` and `HospitalController` exposing self-service endpoints.
*   `AdminDonorController` and `AdminHospitalController` exposing administrative management and verification APIs.
*   Request/response DTOs with thorough field-level validation annotations.

**Acceptance Criteria:**
*   Donors can view and edit their own profiles, but cannot alter another donor's record.
*   Admins can search all donors using multi-parameter filters (blood group, status, city).
*   Hospital profiles are initialized in `PENDING` state and successfully transition to `VERIFIED` or `REJECTED` upon admin action.
*   Unverified hospitals attempting to invoke restricted actions receive HTTP 403 Forbidden with descriptive error codes.

**Testing:**
MockMvc integration tests covering donor self-service, admin donor search pagination, hospital registration profile binding, and the complete hospital verification state transition.

**Estimated Effort:**
5 developer-days.

**Prerequisites:**
Stage 4 authentication and RBAC foundation.

---

### Stage 6: Appointment & Donation Management

**Objective:**
Implement the complete donor scheduling, clinical vitals screening, and phlebotomy donation recording subsystems, enforcing strict medical gating rules between appointment, screening, and donation.

**Tasks:**
1. Create Flyway migration `V4__create_appointment_screening_donation_tables.sql` defining `appointment`, `donation_screening`, and `donation` tables.
2. Implement `Appointment` entity, repository, service, and controller:
   * Donor appointment booking (`POST /api/v1/appointments`).
   * Donor appointment cancellation (`DELETE /api/v1/appointments/{id}`) with 24-hour business rule validation.
   * Donor personal appointment listing (`GET /api/v1/appointments/my`).
   * Admin appointment calendar search and status transitions (`CONFIRMED`, `REJECTED`, `COMPLETED`, `CANCELLED`, `NO_SHOW`).
3. Implement `DonationScreening` entity, repository, service, and controller:
   * Clinical vitals recording endpoint (`POST /api/v1/admin/screenings`) capturing Hemoglobin, BP, Pulse, Weight, and Temperature.
   * Business logic evaluating screening outcome (`PASS`, `FAIL`, `DEFERRED`).
   * Deferral logic setting deferral dates and automatically synchronizing donor eligibility status.
   * Coupling logic transitioning parent appointment to `COMPLETED` upon screening submission.
4. Implement `Donation` entity, repository, service, and controller:
   * Donation session recording endpoint (`POST /api/v1/admin/donations`) validating prerequisite screening with `PASS` outcome.
   * Capture collection volume, bag serial, phlebotomist identifier, and donation type.
   * Pre-hook triggering automated blood unit creation in inventory module.
5. Create comprehensive validation DTOs enforcing physiological boundaries on vitals (e.g., Hemoglobin between 5.0 and 25.0 g/dL, Weight >= 45 kg).

**Dependencies:**
Stage 5.

**Deliverables:**
*   Flyway migration defining appointment, screening, and donation tables.
*   Complete domain layer (entities, repos, services, controllers) for appointments.
*   Complete domain layer for clinical vitals screening and deferral management.
*   Complete domain layer for phlebotomy donation recording.
*   Service-layer business rules enforcing pre-donation screening pass gates.

**Acceptance Criteria:**
*   Donors cannot book appointments if their current eligibility status is `DEFERRED` or `INELIGIBLE`.
*   Donors cannot cancel appointments scheduled within 24 hours of the current timestamp.
*   A donation record cannot be saved unless linked to an active screening with an explicit `PASS` outcome.
*   Screening with `FAIL` or `DEFERRED` outcome updates donor profile eligibility and halts the donation creation workflow.

**Testing:**
Unit tests for eligibility calculation and screening validation rules; MockMvc integration tests for appointment booking, cancellation restriction checks, and end-to-end appointment-to-donation pipeline.

**Estimated Effort:**
6 developer-days.

**Prerequisites:**
Stage 5 donor management subsystem.

---

### Stage 7: Blood Inventory & Unit Release Management

**Objective:**
Implement the unit-level blood inventory management engine and the laboratory release review workflow, ensuring that all blood units are tracked individually through discrete lifecycle states with full component-level expiration tracking.

**Tasks:**
1. Create Flyway migration `V5__create_inventory_and_release_tables.sql` defining `blood_unit`, `unit_release_review`, and `stock_threshold` tables with comprehensive indexes on status, component type, and blood group.
2. Implement `BloodUnit` entity, repository, service, and controller:
   * Implement automated unit instantiation triggered upon donation recording, placing units in `QUARANTINED` status with unique DIN barcodes.
   * Calculate component-specific expiration timestamps based on donation date and component type.
   * Implement unit query endpoints supporting filtering by blood group, component type, status, and storage location.
   * Implement dynamic stock aggregation queries calculating available totals across the 8 ABO/Rh groups and 5 component categories.
3. Implement `UnitReleaseReview` entity, repository, service, and controller:
   * Expose administrative quarantine review queue (`GET /api/v1/admin/inventory/quarantine`).
   * Implement release decision recording (`POST /api/v1/admin/inventory/release-reviews`) capturing test metrics and decision (`RELEASE`, `REJECT`, `HOLD`).
   * Atomically transition units marked `RELEASE` to `AVAILABLE`, and units marked `REJECT` to `DISCARDED`.
4. Implement `StockThreshold` entity, repository, service, and controller:
   * CRUD endpoints for managing minimum safety threshold configurations per blood group and component.
5. Configure database indexes on `(status, blood_group, component_type)` to optimize high-volume inventory queries.

**Dependencies:**
Stage 6.

**Deliverables:**
*   Flyway migrations for inventory, release review, and threshold tables.
*   `BloodUnit` entity with complete lifecycle state machine.
*   Automated unit creation logic linked to phlebotomy completion.
*   Quarantine release review service and administrative endpoints.
*   Inventory stock aggregation queries and public/administrative inventory views.
*   Stock threshold configuration endpoints.

**Acceptance Criteria:**
*   New blood units are generated automatically following donation and initialize strictly in `QUARANTINED` status.
*   Quarantined units are completely excluded from public or hospital inventory availability views.
*   Submitting a `RELEASE` decision transitions the unit to `AVAILABLE`; submitting a `REJECT` decision transitions it to `DISCARDED` with mandatory remarks.
*   Inventory aggregation accurately reflects unit state transitions without drift.

**Testing:**
Integration tests verifying unit creation upon donation; lifecycle state transition tests verifying invalid transitions are rejected; performance tests on aggregated inventory SQL queries.

**Estimated Effort:**
6 developer-days.

**Prerequisites:**
Stage 6 donation management subsystem.

---

### Stage 8: Hospital Requests, Reservations & Issuance

**Objective:**
Implement the core hospital requisition, unit reservation, and physical dispatch workflows, incorporating database-level pessimistic locking (`SELECT FOR UPDATE`) and partial unique indexes to guarantee zero race conditions during concurrent blood unit allocations.

**Tasks:**
1. Create Flyway migration `V6__create_request_reservation_issuance_tables.sql` defining `blood_request`, `blood_request_item`, `blood_reservation`, and `blood_issue` tables.
2. Author database partial unique index in Flyway ensuring no single `blood_unit_id` can appear more than once in an active reservation status.
3. Implement `BloodRequest` and `BloodRequestItem` entities, repositories, services, and controllers:
   * Hospital requisition submission endpoint (`POST /api/v1/requests`) validating verified hospital status, capturing line items and urgency level (`NORMAL`, `URGENT`, `EMERGENCY`).
   * Hospital requisition tracking endpoints (`GET /api/v1/requests/my`, `GET /api/v1/requests/{id}`).
   * Administrative requisition review endpoints (`POST /api/v1/admin/requests/{id}/approve`, `/reject`, `/partially-approve`).
4. Implement `BloodReservation` entity, repository, service, and controller:
   * Unit reservation endpoint (`POST /api/v1/admin/requests/{id}/reserve`) accepting specific unit IDs for approved request line items.
   * Implement pessimistic locking query (`SELECT u FROM BloodUnit u WHERE u.id IN :ids FOR UPDATE`) ensuring atomic acquisition of units.
   * Atomically transition acquired units from `AVAILABLE` to `RESERVED` and persist reservation records within the same transaction.
   * Implement reservation cancellation endpoint (`POST /api/v1/admin/reservations/{id}/cancel`), atomically reverting unit status to `AVAILABLE`.
5. Implement `BloodIssue` entity, repository, service, and controller:
   * Physical issuance dispatch endpoint (`POST /api/v1/admin/requests/{id}/issue`) confirming handover of reserved units.
   * Atomically transition units from `RESERVED` to `ISSUED` (terminal state).
   * Update request item fulfilled quantities and transition parent request to `FULFILLED` once all approved quantities are issued.
   * Capture courier verification details, dispatch temperature, and administrative notes.

**Dependencies:**
Stage 7.

**Deliverables:**
*   Flyway migration for requests, line items, reservations, and issuance tables, including partial unique index.
*   `BloodRequest` domain subsystem with multi-item requisition processing.
*   `BloodReservation` service featuring pessimistic locking and race-condition prevention.
*   `BloodIssue` service managing physical dispatch and terminal lifecycle closing.
*   Transactional boundary definitions ensuring data consistency across multi-table operations.

**Acceptance Criteria:**
*   Only verified hospitals can submit blood requisitions.
*   Admins can approve, partially approve, or reject incoming requisitions.
*   Concurrent reservation attempts targeting the identical blood unit result in exactly one successful reservation and a graceful concurrency failure for the competing thread.
*   Issued units transition to immutable `ISSUED` status and cannot be re-reserved or modified.
*   Parent request transitions to `FULFILLED` automatically when all line item quantities are satisfied.

**Testing:**
Multi-threaded concurrency tests using Java `ExecutorService` and `CountDownLatch` simulating 10 simultaneous threads attempting to reserve the same blood unit; MockMvc integration tests for request creation, partial approval, reservation, cancellation, and issuance.

**Estimated Effort:**
8 developer-days.

**Prerequisites:**
Stage 7 blood inventory subsystem.

---

### Stage 9: Notifications, Expiry Monitoring & Reports

**Objective:**
Implement asynchronous event-driven in-app notifications, automated scheduled background jobs for inventory expiration sweeping and low-stock detection, and tabular operational reporting with CSV streaming.

**Tasks:**
1. Create Flyway migration `V7__create_notification_tables.sql` defining the `notification` table with indexes on recipient, read status, and creation timestamp.
2. Implement `Notification` entity, repository, service, and controller:
   * Create internal `NotificationService` dispatching in-app notifications on key domain events (appointment updates, requisition status changes, verification results).
   * User notification endpoints: retrieve paginated user notifications (`GET /api/v1/notifications`), fetch unread count, mark single as read, mark all as read.
3. Implement `ExpiryMonitoringScheduler` leveraging Spring `@Scheduled`:
   * Implement idempotent cron job scanning all active units (`AVAILABLE`, `RESERVED`, `QUARANTINED`) exceeding expiration timestamps.
   * Atomically update expired units to `EXPIRED` status in batch.
   * Dispatch high-priority administrative alert notifications summarizing expired stock counts.
4. Implement `LowStockMonitoringScheduler`:
   * Implement scheduled job comparing real-time `AVAILABLE` stock against configured `StockThreshold` records.
   * Generate administrative warning notifications whenever a blood group/component drops below threshold.
5. Implement `ReportingService` and `AdminReportController`:
   * Implement donation analytical queries (donations over time, deferral rates, component yields).
   * Implement inventory wastage queries (turnover rate, discard reasons, expired units).
   * Implement hospital requisition fulfillment queries (turnaround times, requested vs. issued quantities).
   * Implement CSV streaming endpoints leveraging `HttpServletResponse` output streams for efficient memory usage.

**Dependencies:**
Stage 8.

**Deliverables:**
*   Flyway migration for notification schema.
*   `NotificationService` and user notification REST controllers.
*   Automated, idempotent `@Scheduled` expiry detection background task.
*   Automated `@Scheduled` low-stock threshold evaluation background task.
*   Reporting service generating donation, inventory, and requisition statistics.
*   CSV export streaming endpoints with dynamic date range filtering.

**Acceptance Criteria:**
*   Operational actions trigger corresponding in-app notifications delivered to appropriate user accounts.
*   The expiry scheduler correctly detects expired units, transitions their status to `EXPIRED`, and creates an admin notification without duplicating records on subsequent runs.
*   Low-stock scheduler correctly identifies depleted blood groups and generates actionable admin warnings.
*   CSV reports stream data cleanly with proper HTTP headers (`text/csv`) and match raw database counts.

**Testing:**
Unit tests for scheduler logic using mock timestamps; integration tests for notification creation and read-status toggling; integration tests verifying CSV stream output format and data integrity.

**Estimated Effort:**
5 developer-days.

**Prerequisites:**
Stage 8 complete request and reservation subsystem.

---

### Stage 10: React Frontend Foundation & Auth UI

**Objective:**
Establish the React client architecture, configure client-side routing, establish centralized authentication state with automatic token refresh, design the reusable healthcare design system component library, and implement public authentication views.

**Tasks:**
1. Configure Vite project directory structure: `assets`, `components`, `context`, `hooks`, `layouts`, `pages`, `services`, `utils`.
2. Configure Axios client instance with request/response interceptors:
   * Request interceptor automatically attaching the Bearer access token from memory.
   * Response interceptor catching HTTP 401 errors, queuing failed requests, invoking the `/auth/refresh` endpoint to rotate tokens, and retrying original requests seamlessly.
3. Implement `AuthContext` using React `useReducer` to manage global authentication state: `user`, `role`, `isAuthenticated`, and `isLoading`.
4. Implement `ProtectedRoute` component enforcing authentication checks and role-based route gating (redirecting unauthorized users).
5. Build the core healthcare UI component library utilizing Tailwind CSS:
   * `Button` (primary, secondary, danger, outline, with loading spinner state).
   * `Input`, `Select`, `Textarea` (with accessible labels and validation error messages).
   * `Card`, `Modal` (dialog overlay with backdrop click and escape key handling).
   * `Table` (responsive, striped, with sortable headers).
   * `Pagination` (page numbers, prev/next buttons, page size selector).
   * `LoadingSpinner`, `SkeletonLoader`, `EmptyState`, and `ErrorBoundary`.
6. Implement Public Layout (header with logo, navigation links, login CTA, and footer).
7. Implement Login page with client-side form validation, error banners, and redirect to appropriate role dashboard upon success.
8. Implement Donor Registration page capturing personal and self-reported medical details.
9. Implement Hospital Registration page capturing institutional and accreditation details.
10. Configure React Router v6 defining all public, donor, hospital, and admin route trees.

**Dependencies:**
Stage 4 (Backend Auth APIs).

**Deliverables:**
*   Configured React + Vite application architecture.
*   Axios instance with automated JWT bearer attachment and 401 refresh interceptors.
*   `AuthContext` and `ProtectedRoute` role-guarding components.
*   Reusable UI design system component library.
*   Responsive Public Layout, Login page, Donor Register page, and Hospital Register page.
*   React Router v6 declarative routing configuration.

**Acceptance Criteria:**
*   Users can log in and are automatically routed to `/admin`, `/donor`, or `/hospital` based on their assigned role.
*   Unauthenticated users attempting to access protected routes are redirected to `/login` with return URL preservation.
*   Access token expiration during an active session triggers silent token refresh without disrupting the user experience.
*   Form inputs validate data on blur and display accessible, clear error states.

**Testing:**
Component unit tests using React Testing Library for `Button`, `Input`, `Modal`, and `ProtectedRoute`; manual integration testing of login, registration, and token refresh workflows.

**Estimated Effort:**
6 developer-days.

**Prerequisites:**
Stage 4 backend authentication endpoints deployed locally.

---

### Stage 11: Admin Dashboard & Management UI

**Objective:**
Develop the comprehensive administrative portal interface, providing blood bank staff with interactive dashboard analytics, operational queues, and management pages for donors, hospitals, appointments, screening, phlebotomy, inventory, requests, reservations, issuance, and reporting.

**Tasks:**
1. Implement `AdminLayout` featuring a collapsible sidebar navigation, top bar with user profile dropdown, and notification bell widget.
2. Implement Admin Dashboard Overview (`/admin/dashboard`):
   * Key metric KPI summary cards (Total Available Units, Pending Appointments, Pending Requests, Low Stock Alerts).
   * Real-time inventory bar/pie charts displaying stock by blood group and component.
   * Actionable priority queue tables for emergency requests and quarantine reviews.
3. Implement Donor Management views (`/admin/donors`):
   * Paginated directory with search bar and blood group/status filters.
   * Detailed donor drawer/modal displaying personal profile, eligibility badge, and donation timeline.
   * Status override and manual deferral modal with reason logging.
4. Implement Hospital Management views (`/admin/hospitals`):
   * Tabbed interface separating `Pending Verification`, `Verified`, and `Rejected` facilities.
   * Verification review modal allowing administrators to inspect credentials and click `Approve` or `Reject`.
5. Implement Appointment & Phlebotomy views (`/admin/appointments`):
   * Calendar and list views of incoming appointment bookings.
   * Status action triggers (`Confirm`, `Cancel`, `No-Show`, `Check-In`).
   * Clinical Screening Form modal capturing vitals, computing pass/fail/defer, and transitioning to phlebotomy.
   * Donation Recording modal capturing collected volume and bag serial, automatically generating unit records.
6. Implement Blood Inventory & Release views (`/admin/inventory`):
   * Full inventory directory with multi-facet filters (group, component, status, location).
   * Quarantine Review tab allowing batch inspection and `Release` / `Reject` execution.
   * Stock threshold management modal for configuring minimum safety levels.
7. Implement Request, Reservation & Issuance views (`/admin/requests`):
   * Requisition list flagged with urgency badges (`EMERGENCY` highlighted in high-contrast red).
   * Request Detail view showing line items and fulfillment progress bars.
   * Unit Allocation Modal displaying compatible `AVAILABLE` units with checkbox selection for reservation.
   * Dispatch & Issuance Modal capturing courier details and confirming final unit handover.
8. Implement Reports & Audit views (`/admin/reports`, `/admin/audit`):
   * Analytical report view with date range pickers and "Export to CSV" streaming buttons.
   * Searchable, paginated audit log table displaying actor, action, timestamp, and JSON state diffs.

**Dependencies:**
Stage 10 (Frontend Foundation) and Stages 5–9 (Backend APIs).

**Deliverables:**
*   Complete administrative frontend module with dedicated responsive layout.
*   Admin dashboard with real-time operational KPI cards and visual inventory charts.
*   Full CRUD and workflow interfaces for Donors, Hospitals, Appointments, Screening, and Donation.
*   Interactive Inventory management interface with quarantine release review queue.
*   Complete Requisition, Reservation, and Issuance administrative workflow views.
*   Reporting interface with CSV export triggers and compliance audit log viewer.

**Acceptance Criteria:**
*   Admins can smoothly navigate between all operational modules via the responsive sidebar.
*   Screening modal correctly enforces vital limits and dynamically switches between donation initiation and deferral modes.
*   The reservation interface only displays available, compatible units and prevents double-submission.
*   Audit log viewer allows inspection of state diffs for sensitive actions.
*   All data tables provide loading skeletons, empty states, and pagination controls.

**Testing:**
End-to-end user workflow testing across all administrative screens; component testing of complex modals (Screening, Allocation, Verification); visual regression checks.

**Estimated Effort:**
8 developer-days.

**Prerequisites:**
Stage 10 React foundation and backend administrative APIs operational.

---

### Stage 12: Donor Portal UI

**Objective:**
Develop the self-service Donor Portal frontend, enabling voluntary donors to review personal records, track donation eligibility, schedule appointments, view historical donation impact, and manage in-app notifications.

**Tasks:**
1. Implement `DonorLayout` featuring a simplified, clean navigation header, notification bell, and user profile menu.
2. Implement Donor Dashboard (`/donor/dashboard`):
   * Welcome hero banner displaying verified blood group and eligibility status badge.
   * Interactive countdown timer / visual progress bar displaying days remaining until next eligible donation date.
   * Upcoming appointment summary card with quick action to cancel or view instructions.
   * Lifetime donation impact statistics (Total Donations, Total Blood Volume Contributed, Estimated Lives Impacted).
3. Implement Donor Profile view (`/donor/profile`):
   * Personal details card allowing inline editing of phone number, address, and emergency contact.
   * Read-only clinical information panel displaying verified ABO/Rh blood group and registration date.
4. Implement Appointment Scheduling view (`/donor/appointments`):
   * Booking form allowing selection of preferred date, time slot, and donation type.
   * Form-level validation preventing booking if the donor is currently ineligible or deferred.
   * Active and past appointment lists with status indicators (`REQUESTED`, `CONFIRMED`, `COMPLETED`, `CANCELLED`).
   * Confirmation dialog for appointment cancellation enforcing the 24-hour business restriction.
5. Implement Donation History view (`/donor/history`):
   * Timeline visualization of past donation events, displaying collection dates, component types, quantities, and completion badges.
6. Implement Donor Notifications view (`/donor/notifications`):
   * Paginated list of notifications with unread indicators and "Mark All as Read" action.

**Dependencies:**
Stage 10 (Frontend Foundation) and Stages 5–6 (Backend APIs).

**Deliverables:**
*   Dedicated Donor Portal responsive layout.
*   Donor Dashboard with eligibility countdown and personal impact metrics.
*   Self-service profile editing interface.
*   Appointment booking and cancellation management interface.
*   Historical donation impact timeline.
*   Donor in-app notification center.

**Acceptance Criteria:**
*   Eligible donors can successfully submit appointment booking requests; ineligible donors see clear explanatory messaging and disabled booking controls.
*   Donors can cancel eligible appointments, while appointments within 24 hours display a notice directing the user to contact the facility.
*   Donors can view their personal donation history but have zero access to administrative or hospital interfaces.
*   Layout adapts smoothly across mobile, tablet, and desktop viewports.

**Testing:**
React Testing Library tests for the appointment booking form and eligibility countdown component; user workflow testing verifying route protections.

**Estimated Effort:**
4 developer-days.

**Prerequisites:**
Stage 10 React foundation and backend donor/appointment endpoints operational.

---

### Stage 13: Hospital Portal UI

**Objective:**
Develop the dedicated Hospital Portal frontend, allowing verified healthcare facilities to monitor accreditation status, view available blood inventory summaries, submit and track multi-item blood requisitions, inspect issuance dispatches, and manage institutional alerts.

**Tasks:**
1. Implement `HospitalLayout` featuring hospital institutional branding, operational navigation links, and notification center.
2. Implement Hospital Dashboard (`/hospital/dashboard`):
   * Accreditation verification status banner (`PENDING` warning with guidance, `VERIFIED` active badge, or `REJECTED` alert).
   * Operational summary cards (Active Requisitions, Units Received This Month, Pending Dispatches).
   * Quick-access button to create an Emergency Requisition.
3. Implement Hospital Profile view (`/hospital/profile`):
   * Facility profile view displaying official license number, bed capacity, address, and primary medical contact.
   * Editable contact phone and dispatch delivery instructions.
4. Implement Available Inventory Summary view (`/hospital/inventory`):
   * Read-only aggregate view of currently `AVAILABLE` blood stock grouped by component and blood group, providing visibility into supply levels.
5. Implement Blood Requisition views (`/hospital/requests`):
   * Multi-line Requisition Creation Form: dynamic item rows allowing selection of component type, blood group, and unit quantity, along with urgency selection (`NORMAL`, `URGENT`, `EMERGENCY`) and required-by date.
   * Requisition List view displaying submission dates, urgency badges, and status progression pills (`SUBMITTED`, `APPROVED`, `PARTIALLY_APPROVED`, `FULFILLED`, `REJECTED`).
   * Requisition Detail view displaying line-item fulfillment ratios, approved allocations, and physical dispatch tracking details.
6. Implement Hospital Notifications view (`/hospital/notifications`):
   * Targeted notification feed alerting hospital staff to requisition approvals, partial allocations, and dispatch shipments.

**Dependencies:**
Stage 10 (Frontend Foundation) and Stages 5, 8 (Backend APIs).

**Deliverables:**
*   Dedicated Hospital Portal responsive layout.
*   Hospital Dashboard displaying accreditation status and active requisition metrics.
*   Facility profile management view.
*   Read-only available inventory summary grid.
*   Dynamic multi-line blood requisition creation form with urgency selectors.
*   Requisition tracking and fulfillment inspection views.
*   Hospital notification center.

**Acceptance Criteria:**
*   Hospitals with `PENDING` or `REJECTED` status are strictly prohibited from submitting requisitions, displaying clear alert messaging.
*   Verified hospitals can dynamically add/remove line items when creating a requisition and submit successfully.
*   Requisition detail view accurately reflects approved vs. requested quantities and shows real-time status transitions.
*   All views render responsively and cleanly on tablet and desktop screens.

**Testing:**
Component testing for the dynamic multi-item requisition form; end-to-end integration testing of requisition creation, status polling, and notification receipt.

**Estimated Effort:**
4 developer-days.

**Prerequisites:**
Stage 10 React foundation and backend hospital/request endpoints operational.

---

### Stage 14: Full Integration, Polish & E2E Testing

**Objective:**
Integrate frontend and backend subsystems across all 17 modules, conduct end-to-end workflow verification, refine UI consistency and responsive layouts, inject accessible confirmation dialogs, and create an automated realistic demo database seeding script.

**Tasks:**
1. Execute comprehensive end-to-end testing across the five primary operational workflows:
   * Donor Onboarding -> Appointment -> Screening -> Phlebotomy -> Unit Creation.
   * Quarantine Inspection -> Serological Testing -> Release to Available / Discard.
   * Hospital Registration -> Admin Verification -> Account Activation.
   * Hospital Requisition -> Admin Review -> Allocation (Pessimistic Lock) -> Dispatch / Issuance.
   * Expiry Background Sweeping -> Notification Broadcast -> Low-Stock Alerting.
2. Conduct user interface audit to ensure consistent typography, spacing, color palette, button states, and badge styling across all layouts.
3. Integrate toast notification library (e.g., React Hot Toast) for non-blocking success and error feedback on all mutation actions.
4. Implement accessible confirmation dialog modals for all destructive and irreversible actions (account rejections, appointment cancellations, unit discards).
5. Improve client-side form validation error messaging, ensuring clear feedback on invalid inputs.
6. Conduct cross-browser testing on modern evergreen browsers (Chrome, Firefox, Safari, Edge) and verify responsiveness on mobile and tablet viewports.
7. Author a comprehensive demo data seeding script (`V99__seed_demo_data.sql` or Spring Boot runner) populating realistic synthetic records:
   * 1 Admin account, 15 Donors (various groups/eligibility states), 5 Hospitals (pending, verified, rejected).
   * 30 Blood Units across all 8 ABO/Rh groups and 5 components in diverse lifecycle states (`AVAILABLE`, `QUARANTINED`, `RESERVED`, `EXPIRED`).
   * Historical appointments, completed screenings, approved requisitions, and audit log entries.
8. Identify, isolate, and resolve functional edge cases and integration defects.

**Dependencies:**
Stages 11, 12, and 13.

**Deliverables:**
*   Fully integrated, polished full-stack application.
*   Global toast notification feedback system.
*   Consistent confirmation modals for all destructive domain actions.
*   Cross-browser and responsive layout verification report.
*   Comprehensive demo data seeding script populating rich test scenarios.

**Acceptance Criteria:**
*   All five core operational workflows complete end-to-end through the web UI without manual database interventions.
*   Toast notifications appear reliably on successful actions and display helpful error messages on failures.
*   Demo seeding script initializes the system into a rich, fully populated state ready for live demonstrations.
*   Zero broken layouts or horizontal overflow issues across standard desktop (1920x1080) and tablet (768x1024) resolutions.

**Testing:**
End-to-end manual and automated UI testing traversing complete multi-role journeys (Donor -> Admin -> Hospital).

**Estimated Effort:**
5 developer-days.

**Prerequisites:**
Stages 11, 12, and 13 frontend portals connected to active backend APIs.

---

### Stage 15: Testing, Security Hardening & Optimization

**Objective:**
Perform deep technical verification, comprehensive automated testing across backend and frontend layers, security hardening against OWASP Top 10 vulnerabilities, database query optimization, and concurrency stress testing.

**Tasks:**
1. Author comprehensive backend unit tests using JUnit 5 and Mockito covering service-layer business logic (eligibility calculations, screening validations, requisition approvals).
2. Author backend integration tests using Spring Boot Test and Testcontainers (spinning up real containerized PostgreSQL instances) covering transactional persistence and repository queries.
3. Author MockMvc controller layer tests validating request validation rules, HTTP response codes, and `@PreAuthorize` security constraints.
4. Author frontend unit and integration tests using Vitest and React Testing Library verifying core UI components, auth contexts, and form submissions.
5. Execute multi-threaded concurrency stress testing on the unit reservation service, validating that concurrent requests for the same blood unit never produce double-allocation.
6. Conduct security audit checking against OWASP Top 10 vulnerabilities:
   * Verify SQL injection prevention via parameterized JPA queries.
   * Verify XSS sanitization on user input fields.
   * Verify CORS restrictions and CSRF defenses.
   * Verify that sensitive data (passwords, tokens, vitals) is never exposed in logs.
   * Verify brute-force rate-limiting on authentication endpoints.
7. Profile database queries using Hibernate statistics and p6spy to identify and eliminate N+1 select queries, adding `JOIN FETCH` clauses and entity graphs where necessary.
8. Verify that all foreign keys, status enumerations, and search query columns possess active database indexes.
9. Review all transaction boundaries to guarantee minimal lock duration during pessimistic locking operations.

**Dependencies:**
Stage 14.

**Deliverables:**
*   Backend test suite (JUnit 5, Mockito, Testcontainers) achieving >80% service-layer code coverage.
*   Frontend test suite (Vitest, React Testing Library) covering core workflows and components.
*   Concurrency test suite proving race-condition safety under concurrent reservation pressure.
*   Security audit report confirming OWASP Top 10 mitigation.
*   Optimized database query log demonstrating zero N+1 queries.

**Acceptance Criteria:**
*   Entire automated test suite executes and passes cleanly during build execution (`./gradlew test` and `npm run test`).
*   Concurrency stress test proves that under 20 concurrent reservation attempts for a single available unit, exactly 1 succeeds and 19 fail gracefully without data corruption.
*   Hibernate query logs confirm zero N+1 queries across all dashboard and list views.
*   Security checks verify that unauthenticated or unauthorized users are strictly blocked from sensitive operations.

**Testing:**
Automated execution of `./gradlew check`, `npm run test:run`, and custom multi-threaded concurrency test suites.

**Estimated Effort:**
6 developer-days.

**Prerequisites:**
Stage 14 fully integrated application codebase.

---

### Stage 16: Docker, CI/CD & Cloud Deployment

**Objective:**
Containerize the Spring Boot backend and React frontend applications, establish automated continuous integration and continuous deployment (CI/CD) pipelines via GitHub Actions, provision cloud infrastructure, and deploy the system to production with SSL encryption.

**Tasks:**
1. Author multi-stage `Dockerfile` for the Spring Boot application (using Eclipse Temurin 21 JDK for build and JRE for lightweight production image).
2. Author multi-stage `Dockerfile` for the React application (using Node.js for Vite build and Nginx Alpine for high-performance static serving with client-side routing fallback).
3. Update `docker-compose.yml` to support full local production emulation running backend, frontend, and PostgreSQL containers on a unified bridge network.
4. Set up GitHub Actions CI workflow executing on all pull requests:
   * Backend job: checkout, setup Java 21, run Gradle build, execute tests.
   * Frontend job: checkout, setup Node 20, run linting, execute tests, run production build.
5. Provision production cloud infrastructure:
   * Managed PostgreSQL instance (e.g., Neon / Supabase / Railway).
   * Backend web service container host (e.g., Render / Railway).
   * Frontend static site hosting (e.g., Vercel / Netlify).
6. Configure production environment variables on cloud platforms (database connection strings, JWT signing secrets, CORS allowed origins).
7. Configure production SSL/TLS termination ensuring all traffic is served exclusively over HTTPS.
8. Execute Flyway schema migrations against the production database and run the synthetic demo data seeding script.
9. Perform post-deployment smoke testing verifying authentication, dashboard loading, and requisition workflows in the live environment.
10. Author deployment guide detailing environment variables, container commands, and provisioning steps.

**Dependencies:**
Stage 15.

**Deliverables:**
*   Optimized production `Dockerfile` for Spring Boot backend.
*   Optimized production `Dockerfile` and Nginx configuration for React frontend.
*   Complete `docker-compose.prod.yml` specification.
*   GitHub Actions CI/CD workflow configuration files (`.github/workflows/ci.yml`).
*   Live, publicly accessible production deployment of the full-stack system over HTTPS.
*   Production Deployment and Configuration Guide.

**Acceptance Criteria:**
*   GitHub Actions pipeline automatically triggers on push/PR and completes build and testing stages successfully.
*   Backend container starts cleanly in cloud production and establishes connection to managed PostgreSQL instance.
*   Frontend application loads over HTTPS, cleanly proxies API requests to backend, and handles client-side route refreshes without 404 errors.
*   Live smoke test confirms full functionality of login, inventory queries, and requisition flows.

**Testing:**
Automated execution of CI/CD workflows; live production smoke testing using browser developer tools to verify HTTPS headers, CORS compliance, and API response latencies.

**Estimated Effort:**
5 developer-days.

**Prerequisites:**
Stage 15 hardened codebase and active cloud platform accounts.

---

### Stage 17: Final Documentation & Presentation

**Objective:**
Compile all technical documentation, author the comprehensive internship project report, map syllabus concepts to architectural implementations, prepare an interview defense briefing, and conduct final code cleanup.

**Tasks:**
1. Finalize repository root `README.md` containing architecture overview, tech stack badges, system features, local setup instructions (with and without Docker), environment variable definitions, and API documentation links.
2. Compile formal Software Requirements Specification (SRS) document integrating all final functional and non-functional specifications.
3. Finalize complete System Architecture Documentation featuring high-level block diagrams, package designs, and security filter chain diagrams.
4. Finalize relational Database Documentation containing full Entity-Relationship (ER) diagrams and data dictionary tables.
5. Export and format complete REST API Documentation via OpenAPI/Swagger specifications.
6. Author formal Internship Project Report detailing problem statement, architectural methodology, module breakdown, challenges encountered (e.g., concurrency control), and future work.
7. Construct Syllabus-to-Implementation Mapping document explicitly correlating internship course topics (Spring Boot, Spring Data JPA, Spring Security, Hibernate, PostgreSQL, Flyway, React, REST, Docker) to specific source code packages and files.
8. Author Technical Interview Q&A Defense Guide addressing architectural rationale, design trade-offs, pessimistic locking mechanics, JWT refresh rotation, and scalability considerations.
9. Create executive presentation slide deck summarizing project scope, architecture, key workflows, live demonstration screenshots, and business value.
10. Conduct final repository cleanup: remove temporary scratch files, verify code formatting, and tag release version `v1.0.0`.

**Dependencies:**
Stage 16.

**Deliverables:**
*   Comprehensive, polished repository `README.md`.
*   Complete formal Project Report and SRS Document.
*   Final System Architecture and Database ER Documentation.
*   Syllabus-to-Implementation Traceability Matrix.
*   Technical Interview Defense Guide and presentation slide deck.
*   Clean, tagged `v1.0.0` Git release commit.

**Acceptance Criteria:**
*   All documentation is professionally formatted in clean, standard Markdown.
*   Syllabus mapping explicitly references concrete architectural implementations for every academic subject area.
*   Interview defense guide thoroughly addresses all technical design choices and edge cases.
*   Repository is cleanly organized, free of dead code or temporary assets, and ready for academic submission and evaluation.

**Testing:**
Comprehensive review of all documentation artifacts against university and internship evaluation rubrics.

**Estimated Effort:**
4 developer-days.

**Prerequisites:**
Stage 16 cloud deployment and complete working software delivery.

---

### Project Effort Summary
*   **Stage 0:** 2 developer-days
*   **Stage 1:** 4 developer-days
*   **Stage 2:** 2 developer-days
*   **Stage 3:** 4 developer-days
*   **Stage 4:** 7 developer-days
*   **Stage 5:** 5 developer-days
*   **Stage 6:** 6 developer-days
*   **Stage 7:** 6 developer-days
*   **Stage 8:** 8 developer-days
*   **Stage 9:** 5 developer-days
*   **Stage 10:** 6 developer-days
*   **Stage 11:** 8 developer-days
*   **Stage 12:** 4 developer-days
*   **Stage 13:** 4 developer-days
*   **Stage 14:** 5 developer-days
*   **Stage 15:** 6 developer-days
*   **Stage 16:** 5 developer-days
*   **Stage 17:** 4 developer-days
*   **Total Master Schedule Effort:** **91 developer-days** (~18 calendar weeks).

---

# SECTION C: STAGE DEPENDENCY MAP

```mermaid
flowchart TD
    S0["S0: Requirement Analysis"] ==> S1["S1: SRS & DB Design"]
    S1 ==> S2["S2: Dev Environment Setup"]
    S2 ==> S3["S3: Backend Foundation"]
    S3 ==> S4["S4: Auth & JWT"]
    S4 ==> S5["S5: Donor & Hospital Mgmt"]
    S4 --> S10["S10: React Foundation & Auth UI"]
    S5 ==> S6["S6: Appointments & Donations"]
    S6 ==> S7["S7: Inventory & Release"]
    S7 ==> S8["S8: Requests & Reservations"]
    S8 ==> S9["S9: Notifications & Reports"]
    S10 --> S11["S11: Admin Dashboard"]
    S10 --> S12["S12: Donor Dashboard"]
    S10 --> S13["S13: Hospital Dashboard"]
    S5 --> S11
    S5 --> S12
    S6 --> S11
    S6 --> S12
    S7 --> S11
    S8 --> S11
    S8 --> S13
    S9 --> S11
    S9 --> S12
    S9 --> S13
    S9 ==> S14["S14: Integration & Polish"]
    S11 --> S14
    S12 --> S14
    S13 --> S14
    S14 ==> S15["S15: Security & Optimization"]
    S15 ==> S16["S16: Docker & Deployment"]
    S16 ==> S17["S17: Documentation"]
```

### Critical Path Analysis
The critical path is represented by the heavy bold arrows (`==>`) spanning 14 sequential stages:
$$\text{S0} \longrightarrow \text{S1} \longrightarrow \text{S2} \longrightarrow \text{S3} \longrightarrow \text{S4} \longrightarrow \text{S5} \longrightarrow \text{S6} \longrightarrow \text{S7} \longrightarrow \text{S8} \longrightarrow \text{S9} \longrightarrow \text{S14} \longrightarrow \text{S15} \longrightarrow \text{S16} \longrightarrow \text{S17}$$

1. **Foundational Pre-requisites (S0–S4):**
   - **S0 & S1:** Domain rules, relational schemas, database constraints, and SRS must be finalized before configuring local runtimes.
   - **S2 & S3:** Local infrastructure (Docker containers, Gradle runtime) precedes core Spring Boot bootstrapping (base entities, response envelopes, Flyway scripts).
   - **S4:** Authentication, role hierarchies (`ROLE_ADMIN`, `ROLE_DONOR`, `ROLE_HOSPITAL`), and JWT infrastructure gate all secure endpoints.

2. **Core Domain Chain (S5–S9):**
   - Blood banking enforces strict real-world business cascades:
     - Donors and Hospitals (**S5**) must exist to schedule appointments and execute donations (**S6**).
     - Completed donations generate lab-tested, verified blood bags that populate blood inventory (**S7**).
     - Blood inventory must be queryable and lockable before hospitals can place requests or claim reservations (**S8**).
     - Aggregate metrics, transactional summaries, and alert dispatches (**S9**) rely on active data from S5 through S8.

3. **Convergence, Hardening, and Delivery (S14–S17):**
   - End-to-end integration (**S14**) unifies backend APIs and frontend dashboards.
   - Non-functional audit, penetration testing, index tuning (**S15**), containerized deployment (**S16**), and architectural handover documentation (**S17**) conclude the lifecycle.

### Parallelization Opportunities
- **Early Frontend Decoupling (S10):** As soon as **S4 (Auth & JWT)** is completed, the frontend team can immediately bootstrap the Vite React SPA (**S10**), implement the token refresh interceptor, authentication context, and login/registration views.
- **Contract-First Concurrent Dashboard Development (S11–S13):**
  - **S11 (Admin Dashboard):** Can be built incrementally against mock JSON contracts while S5, S6, S7, S8, and S9 are implemented in the backend. Live integration occurs progressively as each backend milestone passes acceptance.
  - **S12 (Donor Dashboard):** Requires only S5 (Profile) and S6 (Appointments/Donation History); can be finalized without waiting for hospital inventory (S7) or allocation (S8) features.
  - **S13 (Hospital Dashboard):** Depends on S5 (Hospital Profile) and S8 (Blood Requests/Reservations); development proceeds concurrently with S6 and S7 backend builds.
- **Schedule Compression:** Decoupling the frontend track from backend persistence via OpenAPI/Swagger stubs shortens the critical delivery window by roughly 30–35% compared to a purely waterfall sequence.

---

# SECTION D: TECHNICAL ARCHITECTURE

## D.1 System Architecture Overview

```mermaid
flowchart TD
    subgraph ClientTier["Client Tier (Presentation)"]
        Browser["User Browser (Desktop / Mobile)"]
        ReactApp["React 18 SPA (Vite / Vanilla CSS / Lucide)"]
        AuthCtx["AuthContext & Axios Interceptors"]
        Browser --> ReactApp
        ReactApp --- AuthCtx
    end

    subgraph APIGateway["Transport & Security Boundary"]
        HTTPS["HTTPS (Port 443) / REST API JSON"]
        CORS["CORS Filter & Rate Limiter (Bucket4j)"]
        JWTFilter["JwtAuthFilter (OncePerRequestFilter)"]
        AuthCtx -->|Bearer JWT / HttpOnly Cookie| HTTPS
        HTTPS --> CORS
        CORS --> JWTFilter
    end

    subgraph BackendTier["Application Tier (Spring Boot 3.4.x / Java 21)"]
        OpenAPI["Springdoc OpenAPI / Swagger UI"]
        Controllers["REST Controllers (@RestController)"]
        Services["Domain Services (@Service + @Transactional)"]
        Repos["Spring Data JPA Repositories"]
        Scheduler["Spring Task Scheduler (@Scheduled)"]
        ExpiryTask["Blood Expiry Checker Task"]
        StockTask["Low Stock Alert Task"]

        JWTFilter --> Controllers
        OpenAPI -.-> Controllers
        Controllers --> Services
        Services --> Repos
        Scheduler --> ExpiryTask
        Scheduler --> StockTask
        ExpiryTask --> Services
        StockTask --> Services
    end

    subgraph DataTier["Data Persistence Tier"]
        HikariCP["HikariCP Connection Pool"]
        Flyway["Flyway Migration Engine"]
        Postgres[("PostgreSQL 16 Database Engine")]

        Repos --> HikariCP
        HikariCP --> Postgres
        Flyway -->|Schema Migrations on Startup| Postgres
    end
```

### Architectural Principles and Component Interaction
- **Client Tier:** A single-page application (SPA) built with React 18 and bundled via Vite. State management isolates authentication and token synchronization within an `AuthContext`, dispatching requests via an Axios client configured with automatic request/response interceptors.
- **Edge & Transport Tier:** Communication occurs strictly over HTTPS using standard REST semantics and JSON payloads. The perimeter enforces CORS whitelisting, IP-based login rate limiting, and stateless JWT verification before passing requests down the filter chain.
- **Backend Application Tier:** Structured as an idiomatic Spring Boot 3.4.x system running on Java 21 LTS. Domain boundaries enforce separation of concerns:
  - `Controllers` handle request unmarshalling, HTTP status mapping, and JSR-380 Bean Validation (`@Valid`).
  - `Services` encapsulate transactional domain workflows (`@Transactional`), business invariants, and entity state transitions.
  - `Repositories` extend `JpaRepository` to provide database access using derived queries and optimized JPQL.
  - `@Scheduled` background worker routines trigger automated inventory audits (purging or marking expired units, dispatching low-inventory threshold notifications).
  - `Springdoc-OpenAPI` exposes interactive Swagger UI documentation directly from runtime annotations.
- **Persistence Tier:** PostgreSQL 16 serves as the relational system of record, managed under strict schema versioning through Flyway migrations. Connection lifecycle and statement pooling are handled by HikariCP.

---

## D.2 Frontend Architecture

### Technology Stack & Rationale
- **Core Runtime:** React 18.3.x using modern JavaScript/JSX (ES2023+). Adheres strictly to standard JavaScript rather than TypeScript to align with academic and production baseline environments while eliminating compilation overhead.
- **Build System:** Vite 6.x. Selected over legacy Webpack / Create-React-App for near-instant Hot Module Replacement (HMR) powered by native ES modules and Rollup-optimized production bundling.
- **Iconography:** Lucide React (`0.460.x`), providing accessible, lightweight SVG vector icons with zero CSS runtime footprint.
- **Styling Architecture:** Pure modular CSS utilizing CSS Custom Properties (CSS variables) for theme isolation, fluid typography, responsive flex/grid layouts, and zero external runtime dependencies (no Tailwind, Bootstrap, or Material UI).

### Frontend Folder Structure
```text
lifelink-frontend/
├── index.html
├── package.json
├── vite.config.js
├── public/
│   ├── favicon.ico
│   └── assets/
│       └── images/
│           ├── logo.svg
│           └── blood-drop-hero.svg
└── src/
    ├── main.jsx
    ├── App.jsx
    ├── index.css
    ├── assets/
    │   └── styles/
    │       ├── variables.css
    │       ├── reset.css
    │       ├── typography.css
    │       └── layout.css
    ├── api/
    │   ├── axiosClient.js
    │   ├── authApi.js
    │   ├── donorApi.js
    │   ├── hospitalApi.js
    │   ├── inventoryApi.js
    │   ├── appointmentApi.js
    │   ├── requestApi.js
    │   └── reportApi.js
    ├── context/
    │   ├── AuthContext.jsx
    │   └── authReducer.js
    ├── routes/
    │   ├── AppRoutes.jsx
    │   ├── ProtectedRoute.jsx
    │   └── RoleBasedRoute.jsx
    ├── hooks/
    │   ├── useAuth.js
    │   ├── useFetch.js
    │   └── useNotification.js
    ├── components/
    │   ├── common/
    │   │   ├── Navbar.jsx
    │   │   ├── Sidebar.jsx
    │   │   ├── Footer.jsx
    │   │   ├── Button.jsx
    │   │   ├── Modal.jsx
    │   │   ├── Table.jsx
    │   │   ├── Badge.jsx
    │   │   ├── Loader.jsx
    │   │   ├── Alert.jsx
    │   │   └── Card.jsx
    │   └── forms/
    │       ├── FormInput.jsx
    │       ├── FormSelect.jsx
    │       └── FormError.jsx
    ├── pages/
    │   ├── public/
    │   │   ├── HomePage.jsx
    │   │   ├── LoginPage.jsx
    │   │   ├── RegisterDonorPage.jsx
    │   │   ├── RegisterHospitalPage.jsx
    │   │   └── NotFoundPage.jsx
    │   ├── admin/
    │   │   ├── AdminDashboard.jsx
    │   │   ├── InventoryManagementPage.jsx
    │   │   ├── DonorDirectoryPage.jsx
    │   │   ├── HospitalDirectoryPage.jsx
    │   │   ├── BloodRequestsApprovalPage.jsx
    │   │   └── ReportsAnalyticsPage.jsx
    │   ├── donor/
    │   │   ├── DonorDashboard.jsx
    │   │   ├── AppointmentBookingPage.jsx
    │   │   ├── DonationHistoryPage.jsx
    │   │   └── DonorProfilePage.jsx
    │   └── hospital/
    │       ├── HospitalDashboard.jsx
    │       ├── RequestBloodPage.jsx
    │       ├── TrackRequestsPage.jsx
    │       └── HospitalProfilePage.jsx
    └── utils/
        ├── constants.js
        ├── tokenStorage.js
        ├── formatters.js
        └── validators.js
```

### State Management Strategy
1. **Global Authentication State (`AuthContext` + `useReducer`):**
   - Centralizes session lifecycle: `isAuthenticated`, `currentUser` (decoded claims: `id`, `email`, `role`, `fullName`), `token` (in-memory access token), and `authStatus` (`IDLE`, `AUTHENTICATING`, `AUTHENTICATED`, `UNAUTHENTICATED`).
   - Prevents prop drilling across nested layout shells and protected routes.
2. **Local Component State (`useState`):**
   - Managed locally within form components for input binding, field-level validation errors, and toggle states (modals, dropdown menus, pagination indexes).
3. **Server State & Data Fetching (`useEffect` + Custom Hooks):**
   - Data fetching is mediated via dedicated custom hooks (e.g., `useFetch`) encapsulating loading states, error boundaries, abort controller cancellation signals, and payload caching.

### Routing & Role-Based Access Control
- **Engine:** React Router v6 (`createBrowserRouter` / `<BrowserRouter>` with nested `<Routes>` and `<Route>`).
- **Route Guards (`ProtectedRoute` & `RoleBasedRoute`):**
  - High-Order Component wrappers inspect `AuthContext`.
  - Unauthenticated users attempting to access protected paths are immediately redirected to `/login`, preserving the intended target URL via query parameters (`?redirect=/admin/inventory`).
  - Authenticated users lacking the required authority (e.g., a `DONOR` attempting to access `/admin/*`) are routed to a `403 Forbidden` view or their designated dashboard root.

### API Communication Layer & Interceptors
- **Client Configuration:** A centralized `axios` instance (`axiosClient.js`) configured with `baseURL: '/api/v1'`, `timeout: 15000`, and `withCredentials: true` (ensuring HttpOnly refresh cookies are sent on auth-related requests).
- **Request Interceptor:**
  - Evaluates in-memory access token storage.
  - Automatically injects the HTTP header `Authorization: Bearer <accessToken>` when a token exists.
- **Response Interceptor & Concurrency-Safe Silent Token Refresh:**
  - Catches HTTP `401 Unauthorized` responses.
  - Automatically defers queued downstream requests while dispatching a single call to `POST /api/v1/auth/refresh`.
  - Upon successful rotation, the in-memory token is updated, and failed requests are retried seamlessly.
  - If refresh token rotation fails (expired session), the interceptor flushes client memory, resets `AuthContext`, and redirects to `/login`.

### Styling & Design System Specification
Implemented entirely using pure CSS Custom Properties (CSS variables) defined in `variables.css`, ensuring zero bundle overhead and maximum rendering performance:
```css
/* LifeLink Design Tokens (variables.css) */
:root {
  --primary-red: #D32F2F;
  --primary-red-hover: #B71C1C;
  --primary-red-light: #FFEBEE;
  
  --secondary-crimson: #880E4F;
  --accent-blue: #1976D2;
  
  --success-green: #2E7D32;
  --warning-amber: #ED6C02;
  --danger-red: #C62828;
  --info-cyan: #0288D1;
  
  --white: #FFFFFF;
  --neutral-50: #FAFAFA;
  --neutral-100: #F5F5F5;
  --neutral-200: #EEEEEE;
  --neutral-300: #E0E0E0;
  --neutral-600: #757575;
  --neutral-800: #424242;
  --neutral-900: #212121;
  
  --font-family-base: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
  --border-radius-sm: 4px;
  --border-radius-md: 8px;
  --border-radius-lg: 16px;
  --shadow-sm: 0 1px 3px rgba(0,0,0,0.12), 0 1px 2px rgba(0,0,0,0.24);
  --shadow-md: 0 4px 6px -1px rgba(0,0,0,0.1), 0 2px 4px -1px rgba(0,0,0,0.06);
  --shadow-lg: 0 10px 15px -3px rgba(0,0,0,0.1), 0 4px 6px -2px rgba(0,0,0,0.05);
}
```
- **Breakpoints:** Media queries enforce responsive layouts across three explicit target viewports: Mobile (`< 768px`), Tablet (`768px - 1024px`), and Desktop (`> 1024px`).

---

## D.3 Backend Architecture

### Core Platform & Framework Selection
- **Java 21 LTS:** 
  - Standardized on the current enterprise Long-Term Support release.
  - **Pattern Matching for `switch` and `instanceof`:** Eliminates defensive typecasting across event handlers and exception handlers.
  - **Records:** Provides immutable data transfer objects (DTOs) with zero boilerplate.
  - **Sealed Classes:** Enforces strict domain hierarchies for blood status and user roles.
  - **Virtual Threads (Project Loom compatibility):** Enables high-throughput concurrency for blocking I/O (database, SMTP, external APIs) without complex reactive programming.
- **Spring Boot 3.4.x:**
  - Modern baseline running on Spring Framework 6.2 and Jakarta EE 10.
  - Native GraalVM AOT-readiness, improved observability metrics via Micrometer, and enhanced configuration validation.
- **Gradle 8.11 with Kotlin DSL (`build.gradle.kts`):**
  - Modern, type-safe build authoring with IDE auto-completion, deterministic dependency resolution, and fast incremental builds via build caching and parallel task execution.

### Architectural Layering
The system enforces strict unidirectional dependencies from presentation to data storage:
1. **Controller Layer (`@RestController`):**
   - Accepts incoming HTTP traffic, enforces content negotiation (`application/json`), validates inbound payloads using standard Bean Validation (`@Valid`), and maps service results to standard response wrappers (`ApiResponse<T>`). No business logic resides here.
2. **Service Interface & Implementation Layer (`@Service`):**
   - Decoupled interface-driven design (e.g., `DonationService` interface implemented by `DonationServiceImpl`).
   - Encapsulates domain invariants, orchestrates multiple repository calls, dispatches internal notifications, and manages transactional boundaries (`@Transactional(readOnly = true/false)`).
3. **Repository Layer (`@Repository`):**
   - Extends Spring Data JPA's `JpaRepository`. Encapsulates database queries, derived entity lookups, and specialized native/JPQL bulk operations.
4. **Entity Layer (`@Entity`):**
   - Encapsulates Jakarta Persistence mappings with relational constraints, foreign keys, auditing fields (via `AuditableEntity`), and optimistic locking (`@Version`).

### Cross-Cutting Concerns
- **Centralized Exception Handling (`@RestControllerAdvice`):**
  - An application-wide `GlobalExceptionHandler` intercepts unchecked domain exceptions (`ResourceNotFoundException`, `InsufficientStockException`, `InvalidTokenException`, `BadCredentialsException`) and JSR-380 validation failures (`MethodArgumentNotValidException`).
  - Standardizes error responses into an RFC 7807-compliant `ApiErrorResponse` envelope containing timestamp, HTTP status, message, and field-level validation errors.
- **Stateless Authentication Filter (`JwtAuthFilter`):**
  - Inherits from `OncePerRequestFilter`. Intercepts incoming requests, extracts the `Authorization: Bearer <token>` header, validates the signature against the server's cryptographic key, extracts user claims, and registers an authenticated `UsernamePasswordAuthenticationToken` in the `SecurityContextHolder`.
- **Method Execution & Security Auditing (`AuditAspect`):**
  - Aspect-Oriented Programming (Spring AOP) intercepts service methods annotated with `@AuditAction`.
  - Captures caller principal, target entity identifier, action type (e.g., `DISCARD_EXPIRED_BLOOD`, `APPROVE_REQUEST`), timestamp, and IP address for compliance tracking.
- **CORS Configuration (`CorsConfig`):**
  - Declares explicit cross-origin resource sharing policies: permitted HTTP methods (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`), allowed headers (`Authorization`, `Content-Type`), exposed headers, and origin whitelisting (`http://localhost:5173`, production SPA domains) with credential support enabled.
- **Security Chain Definition (`SecurityConfig`):**
  - Configures the Spring Security filter chain (`SecurityFilterChain`), disabling CSRF (stateless JWT), enforcing `SessionCreationPolicy.STATELESS`, configuring authorization rules across URL patterns, and injecting the `JwtAuthFilter`.
- **API Documentation (`SwaggerConfig`):**
  - Configures `Springdoc-OpenAPI` to document all REST endpoints, defining security schemes (`bearerAuth` HTTP Bearer JWT) so engineers can test authenticated endpoints directly via Swagger UI.

---

## D.4 Backend Package Structure

```text
com.lifelink/
├── LifeLinkApplication.java
├── common/
│   ├── constants/
│   │   ├── SecurityConstants.java
│   │   └── AppConstants.java
│   ├── dto/
│   │   ├── ApiResponse.java
│   │   ├── ApiErrorResponse.java
│   │   ├── PageResponse.java
│   │   └── FieldValidationError.java
│   ├── entity/
│   │   └── BaseAuditableEntity.java
│   ├── exception/
│   │   ├── BaseApiException.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── BadRequestException.java
│   │   ├── UnauthorizedException.java
│   │   ├── AccessDeniedException.java
│   │   ├── DuplicateResourceException.java
│   │   └── InsufficientInventoryException.java
│   ├── handler/
│   │   └── GlobalExceptionHandler.java
│   └── util/
│       ├── DateTimeUtil.java
│       └── BloodGroupValidator.java
├── config/
│   ├── SecurityConfig.java
│   ├── WebMvcCorsConfig.java
│   ├── OpenApiConfig.java
│   ├── JpaAuditingConfig.java
│   ├── TaskSchedulingConfig.java
│   └── PasswordEncoderConfig.java
├── security/
│   ├── jwt/
│   │   ├── JwtTokenProvider.java
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── JwtAuthenticationEntryPoint.java
│   │   └── JwtAccessDeniedHandler.java
│   ├── service/
│   │   ├── CustomUserDetails.java
│   │   └── CustomUserDetailsService.java
│   └── rate/
│       ├── RateLimitingFilter.java
│       └── LoginRateLimiter.java
├── audit/
│   ├── annotation/
│   │   └── AuditAction.java
│   ├── aspect/
│   │   └── AuditLoggingAspect.java
│   ├── entity/
│   │   └── AuditLog.java
│   └── repository/
│       └── AuditLogRepository.java
└── modules/
    ├── auth/
    │   ├── controller/
    │   │   └── AuthController.java
    │   ├── dto/
    │   │   ├── LoginRequest.java
    │   │   ├── RegisterDonorRequest.java
    │   │   ├── RegisterHospitalRequest.java
    │   │   ├── AuthResponse.java
    │   │   └── TokenRefreshResponse.java
    │   ├── entity/
    │   │   ├── User.java
    │   │   ├── Role.java
    │   │   └── RefreshToken.java
    │   ├── repository/
    │   │   ├── UserRepository.java
    │   │   ├── RoleRepository.java
    │   │   └── RefreshTokenRepository.java
    │   └── service/
    │       ├── AuthService.java
    │       ├── AuthServiceImpl.java
    │       ├── RefreshTokenService.java
    │       └── RefreshTokenServiceImpl.java
    ├── donor/
    │   ├── controller/
    │   │   └── DonorController.java
    │   ├── dto/
    │   │   ├── DonorProfileResponse.java
    │   │   ├── UpdateDonorProfileRequest.java
    │   │   └── DonorEligibilityResponse.java
    │   ├── entity/
    │   │   ├── Donor.java
    │   │   └── BloodGroup.java
    │   ├── repository/
    │   │   └── DonorRepository.java
    │   └── service/
    │       ├── DonorService.java
    │       └── DonorServiceImpl.java
    ├── hospital/
    │   ├── controller/
    │   │   └── HospitalController.java
    │   ├── dto/
    │   │   ├── HospitalResponse.java
    │   │   ├── UpdateHospitalRequest.java
    │   │   └── HospitalVerificationRequest.java
    │   ├── entity/
    │   │   ├── Hospital.java
    │   │   └── HospitalStatus.java
    │   ├── repository/
    │   │   └── HospitalRepository.java
    │   └── service/
    │       ├── HospitalService.java
    │       └── HospitalServiceImpl.java
    ├── appointment/
    │   ├── controller/
    │   │   └── AppointmentController.java
    │   ├── dto/
    │   │   ├── CreateAppointmentRequest.java
    │   │   ├── AppointmentResponse.java
    │   │   └── RescheduleAppointmentRequest.java
    │   ├── entity/
    │   │   ├── Appointment.java
    │   │   └── AppointmentStatus.java
    │   ├── repository/
    │   │   └── AppointmentRepository.java
    │   └── service/
    │       ├── AppointmentService.java
    │       └── AppointmentServiceImpl.java
    ├── donation/
    │   ├── controller/
    │   │   └── DonationController.java
    │   ├── dto/
    │   │   ├── RecordDonationRequest.java
    │   │   ├── DonationResponse.java
    │   │   └── LabTestResultRequest.java
    │   ├── entity/
    │   │   ├── Donation.java
    │   │   ├── DonationStatus.java
    │   │   └── LabTestResult.java
    │   ├── repository/
    │   │   └── DonationRepository.java
    │   └── service/
    │       ├── DonationService.java
    │       └── DonationServiceImpl.java
    ├── inventory/
    │   ├── controller/
    │   │   └── InventoryController.java
    │   ├── dto/
    │   │   ├── BloodInventorySummaryResponse.java
    │   │   ├── BloodUnitResponse.java
    │   │   └── DiscardBloodUnitRequest.java
    │   ├── entity/
    │   │   ├── BloodUnit.java
    │   │   ├── BloodUnitStatus.java
    │   │   └── BloodInventorySummary.java
    │   ├── repository/
    │   │   └── BloodUnitRepository.java
    │   ├── scheduler/
    │   │   └── InventoryExpiryScheduler.java
    │   └── service/
    │       ├── InventoryService.java
    │       └── InventoryServiceImpl.java
    ├── request/
    │   ├── controller/
    │   │   └── BloodRequestController.java
    │   ├── dto/
    │   │   ├── CreateBloodRequest.java
    │   │   ├── BloodRequestResponse.java
    │   │   └── UpdateRequestStatusPayload.java
    │   ├── entity/
    │   │   ├── BloodRequest.java
    │   │   ├── BloodRequestStatus.java
    │   │   ├── RequestUrgency.java
    │   │   └── BloodReservation.java
    │   ├── repository/
    │   │   ├── BloodRequestRepository.java
    │   │   └── BloodReservationRepository.java
    │   └── service/
    │       ├── BloodRequestService.java
    │       └── BloodRequestServiceImpl.java
    └── notification/
        ├── controller/
        │   └── NotificationController.java
        ├── dto/
        │   └── NotificationResponse.java
        ├── entity/
        │   ├── Notification.java
        │   └── NotificationType.java
        ├── repository/
        │   └── NotificationRepository.java
        └── service/
            ├── NotificationService.java
            └── NotificationServiceImpl.java
```

---

## D.5 Authentication Architecture

### Authentication Workflows

```mermaid
sequenceDiagram
    autonumber
    actor User as User / Client Browser
    participant Client as React SPA (Axios)
    participant RateLimit as RateLimitingFilter
    participant SecurityFilter as JwtAuthFilter
    participant AuthCtrl as AuthController
    participant UserDetails as CustomUserDetailsService
    participant TokenProvider as JwtTokenProvider
    participant RefreshRepo as RefreshTokenRepository
    participant DB as PostgreSQL Database

    %% WORKFLOW 1: LOGIN
    rect rgb(240, 248, 255)
    Note over User, DB: 1. Authentication & Session Initialization
    User->>Client: Enters credentials (email, password)
    Client->>RateLimit: POST /api/v1/auth/login {email, password}
    RateLimit->>RateLimit: Verify IP under rate limit (5 req/min)
    RateLimit->>AuthCtrl: Forward sanitized request
    AuthCtrl->>UserDetails: loadUserByUsername(email)
    UserDetails->>DB: Query User credentials & roles
    DB-->>UserDetails: Return User entity
    UserDetails-->>AuthCtrl: UserDetails instance
    AuthCtrl->>AuthCtrl: BCrypt.checkpw(password, hash)
    AuthCtrl->>TokenProvider: generateAccessToken(user)
    TokenProvider-->>AuthCtrl: 15-Minute Signed JWT
    AuthCtrl->>TokenProvider: generateRefreshToken()
    TokenProvider-->>AuthCtrl: Opaque UUID Refresh Token
    AuthCtrl->>RefreshRepo: Save SHA-256 hash(refreshToken)
    RefreshRepo->>DB: INSERT INTO refresh_tokens
    AuthCtrl-->>Client: 200 OK + Body: {accessToken, user} + Set-Cookie: refreshToken (HttpOnly, Secure, SameSite=Strict)
    Client->>Client: Store accessToken in JS memory
    end

    %% WORKFLOW 2: AUTHENTICATED REQUEST
    rect rgb(245, 255, 250)
    Note over User, DB: 2. Authenticated Resource Access
    User->>Client: Navigate to Protected Dashboard
    Client->>SecurityFilter: GET /api/v1/donor/appointments (Header: Bearer accessToken)
    SecurityFilter->>TokenProvider: validateToken(accessToken)
    TokenProvider-->>SecurityFilter: Claims verified (userId, role)
    SecurityFilter->>SecurityFilter: Populate SecurityContextHolder
    SecurityFilter->>AuthCtrl: Dispatch to target controller & service
    AuthCtrl->>DB: Query requested business entities
    DB-->>AuthCtrl: Return records
    AuthCtrl-->>Client: 200 OK {data: [...]}
    end

    %% WORKFLOW 3: TOKEN REFRESH
    rect rgb(255, 250, 240)
    Note over User, DB: 3. Silent Token Refresh (Rotation)
    Client->>SecurityFilter: GET /api/v1/inventory (Expired accessToken)
    SecurityFilter-->>Client: 401 Unauthorized (Token Expired)
    Note over Client: Axios Interceptor catches 401
    Client->>AuthCtrl: POST /api/v1/auth/refresh (Cookie: refreshToken)
    AuthCtrl->>AuthCtrl: Compute SHA-256(cookieToken)
    AuthCtrl->>RefreshRepo: findByTokenHashAndValid(tokenHash)
    RefreshRepo->>DB: SELECT * FROM refresh_tokens WHERE ...
    DB-->>RefreshRepo: RefreshToken entity
    AuthCtrl->>AuthCtrl: Validate expiration (< 7 days)
    AuthCtrl->>RefreshRepo: Revoke current token (Revoked = TRUE)
    AuthCtrl->>TokenProvider: generateAccessToken(user)
    TokenProvider-->>AuthCtrl: New 15-Minute Signed JWT
    AuthCtrl->>TokenProvider: generateRefreshToken()
    TokenProvider-->>AuthCtrl: New Opaque UUID
    AuthCtrl->>RefreshRepo: Save SHA-256(newRefreshToken)
    RefreshRepo->>DB: UPDATE & INSERT INTO refresh_tokens
    AuthCtrl-->>Client: 200 OK + Body: {accessToken} + Set-Cookie: newRefreshToken (Rotated)
    Client->>Client: Update in-memory accessToken
    Client->>SecurityFilter: Retry original GET /api/v1/inventory (New Bearer Token)
    SecurityFilter-->>Client: 200 OK {inventoryData}
    end

    %% WORKFLOW 4: LOGOUT
    rect rgb(255, 240, 245)
    Note over User, DB: 4. Explicit Session Termination
    User->>Client: Clicks "Sign Out"
    Client->>AuthCtrl: POST /api/v1/auth/logout (Cookie: refreshToken)
    AuthCtrl->>RefreshRepo: Invalidate DB record (revoked = TRUE)
    RefreshRepo->>DB: UPDATE refresh_tokens SET revoked=TRUE
    AuthCtrl-->>Client: 200 OK + Clear-Cookie: refreshToken (Max-Age=0)
    Client->>Client: Wipe in-memory accessToken & reset AuthContext
    Client-->>User: Redirect to /login
    end
```

### Security Token Design Details
- **Access Token:**
  - **Standard:** JSON Web Signature (JWS) signed with HMAC-SHA256 (`HS256`) using a 256-bit secret key.
  - **Time-to-Live (TTL):** Exactly 15 minutes.
  - **Storage:** Stored exclusively in transient client JavaScript memory (React `AuthContext`). Never written to `localStorage` or `sessionStorage` to mitigate Cross-Site Scripting (XSS) token extraction.
  - **Claims Envelope:** Subject (`userId`), `role` (`ROLE_ADMIN`, `ROLE_DONOR`, `ROLE_HOSPITAL`), `email`, issued-at (`iat`), and expiration (`exp`).
- **Refresh Token:**
  - **Standard:** High-entropy cryptographically secure opaque UUIDv4.
  - **Time-to-Live (TTL):** Exactly 7 days.
  - **Storage (Client):** Delivered in an HTTP response header as a `Set-Cookie` with attributes: `HttpOnly` (inaccessible to JS document context), `Secure` (transmitted only over HTTPS), `SameSite=Strict` (defends against Cross-Site Request Forgery), and `Path=/api/v1/auth`.
  - **Storage (Server):** Stored in the `refresh_tokens` database table as a one-way cryptographic hash (`SHA-256`). Plaintext tokens are never stored at rest.
  - **Token Rotation Policy:** Single-use rotation. Every call to `/refresh` revokes the incoming token hash and issues a brand-new token pair. If a revoked token is presented, the system flags a replay attack and revokes all active family tokens for that user ID.
- **Password Hashing:**
  - Handled via `BCryptPasswordEncoder` configured with an explicit work factor (strength) of **12**. Incorporates an internal random salt per hash to protect against rainbow table attacks.
- **Brute-Force Rate Limiting:**
  - Handled by a dedicated filter intercepting `/api/v1/auth/login`.
  - Enforces a threshold of **5 failed login attempts per minute per IP address** using an in-memory token bucket algorithm (`Bucket4j`), returning `429 Too Many Requests` when exhausted.

---

## D.6 Deployment Architecture

```mermaid
flowchart TD
    subgraph VCS["Version Control System"]
        GitRepo["GitHub Repository (main branch)"]
    end

    subgraph CICD["Continuous Integration & Deployment (GitHub Actions)"]
        Trigger["Push / Merge Event"]
        CI_Test["CI Job: Gradle Test & React Lint"]
        Secrets["GitHub Secrets Vault"]
        
        Trigger --> CI_Test
        Secrets -.-> CI_Test
        
        subgraph CD_Frontend["CD: Frontend Pipeline"]
            BuildSPA["Vite Production Build (dist)"]
            DeployVercel["Deploy to Vercel CDN Edge Network"]
            CI_Test --> BuildSPA
            BuildSPA --> DeployVercel
        end

        subgraph CD_Backend["CD: Backend Pipeline"]
            BuildJar["Gradle bootJar (Java 21)"]
            DockerBuild["Docker Build Multi-Stage Image"]
            PushRegistry["Deploy Webhook / Trigger Render"]
            CI_Test --> BuildJar
            BuildJar --> DockerBuild
            DockerBuild --> PushRegistry
        end
    end

    subgraph ProductionRuntime["Production Infrastructure"]
        subgraph VercelEdge["Frontend Hosting (Vercel)"]
            SPA_Edge["Global Edge CDN (HTTPS)"]
            DeployVercel --> SPA_Edge
        end

        subgraph RenderCloud["Backend Hosting (Render)"]
            DockerContainer["Dockerized Spring Boot 3.4.x Service"]
            PushRegistry --> DockerContainer
        end

        subgraph CloudDB["Database Tier (Neon / Supabase)"]
            ManagedPostgres[("Managed PostgreSQL 16 (SSL Enforced)")]
            FlywayExec["Auto Flyway Migrations on Boot"]
            DockerContainer --> FlywayExec
            FlywayExec --> ManagedPostgres
        end
    end

    SPA_Edge -->|HTTPS REST API Requests| DockerContainer
```

### CI/CD Pipeline & Infrastructure Specifications
1. **Source Control & Automation Engine:**
   - Hosted on GitHub. Every commit merged into `main` triggers a GitHub Actions pipeline.
2. **Continuous Integration (CI):**
   - **Backend Verification:** Boots an Ubuntu runner with JDK 21 and executes `./gradlew clean check test --no-daemon`. Leverages Gradle dependency caching to minimize build durations.
   - **Frontend Verification:** Runs Node.js 20 LTS, installs dependencies via `npm ci`, runs ESLint checks, and performs an initial compilation check via `vite build`.
3. **Continuous Deployment (CD) — Frontend:**
   - Executes `npm run build` with production environment flags.
   - Deploys the generated static artifacts (`/dist`) directly to **Vercel** via the Vercel Action.
   - Traffic is served globally via Vercel’s multi-region Edge CDN with instant cache invalidation and automatic SSL termination.
4. **Continuous Deployment (CD) — Backend:**
   - Compiles an executable fat JAR via `./gradlew bootJar -x test`.
   - Executes a multi-stage Docker build producing an optimized runtime container based on `eclipse-temurin:21-jre-alpine` (running as a non-root system user).
   - Deploys container image directly to **Render** Web Service runtime via Render Deploy Hooks.
5. **Database Hosting & Execution:**
   - Hosted on **Neon** or **Supabase** (PostgreSQL 16 managed engine).
   - Enforces encrypted SSL connections (`sslmode=require`).
   - Schema evolutions execute automatically on backend container startup through Flyway migrations.
6. **Secret Management:**
   - Production secrets (`DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET_KEY`, `CORS_ALLOWED_ORIGINS`) are stored exclusively in **GitHub Secrets** and injected into hosting platforms via runtime environment variables.

---

## D.7 Technology Version Matrix

| Technology / Library | Pinned Version | Scope / Category | Architectural Justification & Role |
| :--- | :--- | :--- | :--- |
| **Java** | `21 LTS` | Core Runtime | Long-Term Support baseline; delivers Virtual Threads (Loom), Pattern Matching for switch/instanceof, Records for immutable DTOs, and Sealed Classes for domain modeling. |
| **Spring Boot** | `3.4.1` | Application Framework | Latest production-stable line supporting Spring Framework 6.2 and Jakarta EE 10; optimized autoconfiguration, enhanced observability, and native Java 21 support. |
| **Spring Security** | `6.4.x` | Security Framework | Enforces stateless, component-based security filter chains; native lambda DSL configuration; eliminates legacy adapter classes. |
| **Spring Data JPA** | `3.4.x` | Persistence Abstraction | Simplifies relational data access via repository abstractions; derived query generation; native integration with Hibernate 6.6. |
| **Hibernate ORM** | `6.6.x` | JPA Provider / ORM | Core persistence provider; improved SQL generation, semantic query models (SQM), and native JSON type mapping. |
| **PostgreSQL** | `16` | Database Engine | Enterprise relational database; provides ACID transactional guarantees, native JSONB support, row-level locking for inventory management, and query optimization. |
| **PostgreSQL JDBC Driver** | `42.7.x` | Database Driver | Production-grade JDBC driver; optimized connection pooling support, protocol v3 pipeline support, and compatibility with Java 21 SSL/TLS socket handling. |
| **Flyway Community** | `10.x` | Schema Migration | Deterministic, version-controlled database schema migrations executing on application boot; guarantees environment parity across dev, CI, and production. |
| **Springdoc-OpenAPI** | `2.7.x` | API Documentation | Automatically generates OpenAPI 3.0 specification documents and interactive Swagger UI from Spring controllers without manual YAML maintenance. |
| **JJWT (Java JWT)** | `0.12.6` | Security / Token Engine | Modern, secure JWT library (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`); handles HMAC-SHA256 signature verification, parsing, and claim generation with zero native dependencies. |
| **Gradle** | `8.11` | Build Automation | High-performance build tool leveraging Kotlin DSL (`build.gradle.kts`); supports parallel task execution, build caching, and strict dependency locking. |
| **Node.js** | `20 LTS (Iron)` | Frontend Tooling Runtime | Long-Term Support JavaScript runtime for deterministic builds and local developer tooling. |
| **React** | `18.3.x` | Presentation Library | Declarative UI library; utilizes Concurrent Mode features, automatic batching, and standard hooks (`useReducer`, `useState`, `useEffect`) without experimental APIs. |
| **React Router** | `6.28.x` | Client Routing | Declarative client-side routing; provides nested route configurations, dynamic parameters, and declarative navigation guards for role checking. |
| **Axios** | `1.7.x` | HTTP Client | Promise-based HTTP client; provides centralized request/response interceptors for automatic JWT injection and silent 401 token refresh retries. |
| **Vite** | `6.x` | Frontend Bundler | Next-generation frontend build tool; leverages native ES modules during development for instant HMR and Rollup for minified production static assets. |
| **Lucide React** | `0.460.x` | Iconography | Lightweight, tree-shakeable SVG icon collection matching clean UI conventions; zero external CSS or font dependencies. |
| **JUnit** | `5.11.x` | Testing Framework | Modern testing framework for the JVM; supports parameterized tests, nested test architectures, and integration with the Spring test context. |
| **Mockito** | `5.14.x` | Mocking Framework | Mocking framework for isolating unit test boundaries; supports mocking Java 21 sealed types and records without reflection warnings. |
| **Testcontainers** | `1.20.x` | Integration Testing | Spins up ephemeral, real PostgreSQL 16 Docker containers for repository integration testing; eliminates H2 dialect parity discrepancies. |
| **Docker** | `Latest (Engine 27.x)` | Containerization | Standardized container virtualization; enables reproducible multi-stage image builds based on slim Alpine JRE images for cloud deployment. |

---

# SECTION E: DATABASE DESIGN REVIEW

**System:** LifeLink Blood Bank & Donor Management System  
**Role:** Senior Database Architect  
**Design Target:** Enterprise PostgreSQL 15+ Relational Architecture  
**Document Classification:** Production Database Architectural Review & Specification  

---

## E.1 Entity Review

This section reviews all seventeen (17) relational entities composing the LifeLink Blood Bank & Donor Management System, incorporating sixteen (16) core business domain entities and one (1) additional security entity (`email_verification_token`).

All primary keys use 128-bit Universally Unique Identifiers (UUIDv4), generated either on the client side within the Java application service layer via standard cryptographic pseudorandom generators (`UUID.randomUUID()`) or within PostgreSQL via the native `gen_random_uuid()` function.

---

### 1. `app_user`

* **Purpose:** Serves as the centralized root identity and authentication entity for all system actors. Enforces single-role role-based access control (RBAC), multi-factor email verification, and account lifecycle tracking.
* **Primary Key:** `id` (UUID, non-null, generated via `gen_random_uuid()` or Java `UUID.randomUUID()`).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the user account. |
| `email` | VARCHAR(255) | No | Normalized, unique corporate or personal email address used for login. |
| `password_hash` | VARCHAR(255) | No | Cryptographic password hash (Argon2id or BCrypt work factor 12+). |
| `role` | VARCHAR(20) | No | RBAC discriminator: constrained to `ADMIN`, `DONOR`, or `HOSPITAL`. |
| `email_verified` | BOOLEAN | No | Verification flag indicating verified ownership of email (Default: `false`). |
| `account_status` | VARCHAR(20) | No | Lifecycle state: `ACTIVE`, `SUSPENDED`, or `DEACTIVATED` (Default: `ACTIVE`). |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp recording account creation. |
| `updated_at` | TIMESTAMPTZ | No | UTC timestamp recording last account modification. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `email`.
  * Check constraint `chk_app_user_role`: Value must be in `('ADMIN', 'DONOR', 'HOSPITAL')`.
  * Check constraint `chk_app_user_status`: Value must be in `('ACTIVE', 'SUSPENDED', 'DEACTIVATED')`.
  * Not-null constraints on all operational attributes.
* **Indexes:**
  * `uq_app_user_email`: Unique B-Tree index on `(email)` supporting `O(log N)` credential lookups during authentication.
  * `idx_app_user_role`: B-Tree index on `(role)` optimizing administrative role-based user directory filtering.
  * `idx_app_user_status`: B-Tree index on `(account_status)` accelerating active account verification sweeps and administrative audits.
* **Relationships:**
  * `1:1 (Optional)` with `donor_profile` (populated strictly when `role = 'DONOR'`).
  * `1:1 (Optional)` with `hospital_profile` (populated strictly when `role = 'HOSPITAL'`).
  * `1:N` with `auth_refresh_token` (user owns zero or more active/revoked session tokens).
  * `1:N` with `email_verification_token` (user receives zero or more email verification tokens).
  * `1:N` with `notification` (user receives system-generated notifications).
  * Referenced as foreign principal by `audit_log`, `donation_screening`, `donation`, `unit_release_review`, `blood_request`, `blood_reservation`, and `blood_issue`.

---

### 2. `donor_profile`

* **Purpose:** Stores demographic, geographic, and medical baseline information for registered blood donors, maintaining aggregate donation metrics and operational deferral status.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the donor profile. |
| `user_id` | UUID | No | Foreign key referencing parent `app_user(id)`. |
| `first_name` | VARCHAR(100) | No | Legal first name of the donor. |
| `last_name` | VARCHAR(100) | No | Legal last/family name of the donor. |
| `date_of_birth` | DATE | No | Date of birth for age eligibility calculation (minimum 17/18 years). |
| `gender` | VARCHAR(20) | No | Self-reported or biological gender: `MALE`, `FEMALE`, or `OTHER`. |
| `blood_group` | VARCHAR(5) | Yes | ABO blood group: `A`, `B`, `AB`, or `O` (Nullable until lab confirmation). |
| `rh_factor` | VARCHAR(10) | Yes | Rhesus status: `POSITIVE` or `NEGATIVE` (Nullable until lab confirmation). |
| `phone` | VARCHAR(20) | Yes | Primary contact phone number formatted in E.164. |
| `address_line1` | VARCHAR(255) | Yes | Primary street address line. |
| `address_line2` | VARCHAR(255) | Yes | Secondary address details (suite, apartment, unit). |
| `city` | VARCHAR(100) | Yes | Municipality or city of residence. |
| `state` | VARCHAR(100) | Yes | State, province, or region. |
| `zip_code` | VARCHAR(20) | Yes | Postal or ZIP code for regional routing. |
| `last_donation_date` | DATE | Yes | Calendar date of most recent successful donation (Nullable for new donors). |
| `total_donations` | INT | No | Cumulative lifetime successful donation counter (Default: `0`). |
| `eligibility_status` | VARCHAR(30) | No | Deferral status: `ELIGIBLE`, `TEMPORARILY_DEFERRED`, `PERMANENTLY_DEFERRED`. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when the donor profile was instantiated. |
| `updated_at` | TIMESTAMPTZ | No | UTC timestamp of last donor profile update. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `user_id` enforcing strict 1:1 parity with the parent user.
  * Check constraint `chk_donor_gender`: Value in `('MALE', 'FEMALE', 'OTHER')`.
  * Check constraint `chk_donor_blood_group`: Value is null or in `('A', 'B', 'AB', 'O')`.
  * Check constraint `chk_donor_rh_factor`: Value is null or in `('POSITIVE', 'NEGATIVE')`.
  * Check constraint `chk_donor_eligibility`: Value in `('ELIGIBLE', 'TEMPORARILY_DEFERRED', 'PERMANENTLY_DEFERRED')`.
  * Check constraint `chk_donor_total_donations`: Value `>= 0`.
* **Indexes:**
  * `uq_donor_profile_user_id`: Unique B-Tree index on `(user_id)` to enforce 1:1 mapping and fast profile lookups by session user ID.
  * `idx_donor_blood`: Composite B-Tree index on `(blood_group, rh_factor)` enabling rapid emergency donor matching and cohort broadcasts.
  * `idx_donor_eligibility`: B-Tree index on `(eligibility_status)` to quickly filter eligible donors during blood drives.
* **Relationships:**
  * Belongs to `app_user` (`1:1` via `user_id`, On Delete `RESTRICT`).
  * Has many `appointment` records (`1:N`).
  * Has many `donation_screening` records (`1:N`).
  * Has many `donation` events (`1:N`).

---

### 3. `hospital_profile`

* **Purpose:** Represents verified institutional healthcare organizations authorized to request blood supplies, capturing legal licensing, primary coordinates, and compliance audit states.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the hospital profile. |
| `user_id` | UUID | No | Foreign key referencing parent `app_user(id)`. |
| `hospital_name` | VARCHAR(255) | No | Registered legal name of the medical center or hospital. |
| `license_number` | VARCHAR(100) | No | Official state or national healthcare facility license number. |
| `address_line1` | VARCHAR(255) | Yes | Street address for delivery logistics. |
| `address_line2` | VARCHAR(255) | Yes | Hospital wing, building, or receiving dock information. |
| `city` | VARCHAR(100) | Yes | City where hospital is situated. |
| `state` | VARCHAR(100) | Yes | State or administrative district. |
| `zip_code` | VARCHAR(20) | Yes | Postal code for route optimization. |
| `phone` | VARCHAR(20) | No | 24/7 emergency dispatch or blood bank department phone number. |
| `contact_email` | VARCHAR(255) | Yes | Dedicated departmental communication email. |
| `website` | VARCHAR(255) | Yes | Official hospital institutional URL. |
| `verification_status` | VARCHAR(20) | No | Compliance state: `PENDING`, `VERIFIED`, `REJECTED` (Default: `PENDING`). |
| `verified_by` | UUID | Yes | Foreign key referencing administrative `app_user(id)` reviewer. |
| `verified_at` | TIMESTAMPTZ | Yes | UTC timestamp recording formal administrative approval/rejection. |
| `rejection_reason` | TEXT | Yes | Justification provided by administrator upon denial of verification. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp of profile registration. |
| `updated_at` | TIMESTAMPTZ | No | UTC timestamp of last profile record update. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `user_id`.
  * Unique constraint on `license_number`.
  * Check constraint `chk_hospital_verification`: Value in `('PENDING', 'VERIFIED', 'REJECTED')`.
* **Indexes:**
  * `uq_hospital_profile_user_id`: Unique B-Tree index on `(user_id)` for session-based institutional resolution.
  * `uq_hospital_profile_license`: Unique B-Tree index on `(license_number)` preventing duplicate organizational registrations.
  * `idx_hospital_verification`: B-Tree index on `(verification_status)` supporting administrative pending-review worklists.
  * `idx_hospital_verified_by`: B-Tree index on `(verified_by)` for administrative action traceability.
* **Relationships:**
  * Belongs to `app_user` (`1:1` via `user_id`, On Delete `RESTRICT`).
  * References reviewer in `app_user` (`N:1` via `verified_by`, On Delete `SET NULL`).
  * Has many `blood_request` orders (`1:N`).

---

### 4. `auth_refresh_token`

* **Purpose:** Implements cryptographically secure, rotating JSON Web Token (JWT) refresh sessions with built-in replay attack detection and instant administrative revocation.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the refresh token record. |
| `user_id` | UUID | No | Foreign key referencing parent `app_user(id)`. |
| `token_hash` | VARCHAR(64) | No | Cryptographic SHA-256 hash of the issued opaque refresh token secret. |
| `device_info` | VARCHAR(255) | Yes | User-agent string, client operating environment, or device fingerprint. |
| `expires_at` | TIMESTAMPTZ | No | UTC timestamp when token validity naturally terminates. |
| `revoked` | BOOLEAN | No | Explicit cancellation flag (Default: `false`). |
| `revoked_at` | TIMESTAMPTZ | Yes | UTC timestamp marking exact revocation event. |
| `issued_at` | TIMESTAMPTZ | No | UTC timestamp recording token generation. |
| `replaced_by_token_id` | UUID | Yes | Self-referencing foreign key linking to successor token during rotation. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `token_hash`.
  * Foreign key referencing `app_user(id)` with cascade deletion (`ON DELETE CASCADE`).
  * Foreign key referencing `auth_refresh_token(id)` with nullification on deletion (`ON DELETE SET NULL`).
* **Indexes:**
  * `uq_refresh_token_hash`: Unique B-Tree index on `(token_hash)` providing high-speed token exchange lookups.
  * `idx_refresh_user`: B-Tree index on `(user_id)` facilitating "log out everywhere" session invalidations.
  * `idx_refresh_expiry`: Partial B-Tree index on `(expires_at) WHERE revoked = false` accelerating background cleanup sweeps and valid session evaluations.
  * `idx_refresh_replaced_by`: B-Tree index on `(replaced_by_token_id)` enabling token rotation lineage traversal during security replay investigations.
* **Relationships:**
  * Belongs to `app_user` (`N:1` via `user_id`).
  * Self-referential relationship (`1:1` / `N:1` via `replaced_by_token_id`) forming a cryptographically auditable rotation chain.

---

### 5. `appointment`

* **Purpose:** Tracks scheduling, administrative confirmation, and execution lifecycle of donor appointments at collection facilities or mobile blood drives.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the appointment. |
| `donor_id` | UUID | No | Foreign key referencing `donor_profile(id)`. |
| `preferred_date` | DATE | No | Calendar date initially requested by the donor. |
| `preferred_time_slot` | VARCHAR(20) | Yes | Requested time window (e.g., `09:00-10:00`, `MORNING`, `AFTERNOON`). |
| `status` | VARCHAR(20) | No | Lifecycle status: `REQUESTED`, `CONFIRMED`, `COMPLETED`, `CANCELLED`, `NO_SHOW`. |
| `admin_notes` | TEXT | Yes | Operational comments recorded by intake coordinators. |
| `scheduled_date` | DATE | Yes | Final confirmed calendar date for donation intake. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when appointment was booked. |
| `updated_at` | TIMESTAMPTZ | No | UTC timestamp of last status transition. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Check constraint `chk_appt_status`: Value in `('REQUESTED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW')`.
* **Indexes:**
  * `idx_appt_donor`: B-Tree index on `(donor_id)` supporting retrieval of donor appointment history.
  * `idx_appt_status`: B-Tree index on `(status)` allowing clinical teams to query pending requests or daily rosters.
  * `idx_appt_date`: B-Tree index on `(scheduled_date)` optimizing daily operations schedules and intake center load planning.
* **Relationships:**
  * Belongs to `donor_profile` (`N:1` via `donor_id`, On Delete `RESTRICT`).
  * Associated with `donation_screening` (`1:1 Optional`).

---

### 6. `donation_screening`

* **Purpose:** Captures mandatory pre-donation clinical measurements and donor health questionnaire outcomes evaluated by authorized medical personnel to determine donor eligibility.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the screening record. |
| `appointment_id` | UUID | No | Foreign key referencing parent `appointment(id)`. |
| `donor_id` | UUID | No | Foreign key referencing `donor_profile(id)`. |
| `screened_by` | UUID | No | Foreign key referencing clinician in `app_user(id)`. |
| `screening_date` | TIMESTAMPTZ | No | UTC timestamp recording when vitals were acquired. |
| `hemoglobin_level` | DECIMAL(4,1) | Yes | Measured blood hemoglobin concentration in g/dL (e.g., 13.5). |
| `blood_pressure_systolic` | INT | Yes | Systolic pressure measurement in mmHg. |
| `blood_pressure_diastolic` | INT | Yes | Diastolic pressure measurement in mmHg. |
| `pulse_rate` | INT | Yes | Resting heart rate in beats per minute (BPM). |
| `weight_kg` | DECIMAL(5,1) | Yes | Donor body mass in kilograms (minimum threshold enforcement). |
| `temperature_celsius` | DECIMAL(4,1) | Yes | Body temperature in Celsius (infection detection). |
| `screening_outcome` | VARCHAR(20) | No | Clinical verdict: `PASS`, `FAIL`, or `DEFERRED`. |
| `deferral_reason` | TEXT | Yes | Clinical justification if outcome is `FAIL` or `DEFERRED`. |
| `notes` | TEXT | Yes | General observations noted by clinical examiner. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp of record creation. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `appointment_id` guaranteeing strictly one screening event per scheduled appointment.
  * Check constraint `chk_screening_outcome`: Value in `('PASS', 'FAIL', 'DEFERRED')`.
  * Check constraints validating physiologic bounds: `hemoglobin_level > 0`, `blood_pressure_systolic > 0`, `blood_pressure_diastolic > 0`, `pulse_rate > 0`, `weight_kg > 0`, and `temperature_celsius > 0`.
* **Indexes:**
  * `uq_screening_appointment`: Unique B-Tree index on `(appointment_id)` enforcing 1:1 clinical execution.
  * `idx_screening_donor`: B-Tree index on `(donor_id)` optimizing chronological donor health record audits.
  * `idx_screening_outcome`: B-Tree index on `(screening_outcome)` facilitating quality control and deferral rate reporting.
  * `idx_screening_screened_by`: B-Tree index on `(screened_by)` supporting staff accountability reviews.
* **Relationships:**
  * Belongs to `appointment` (`1:1` via `appointment_id`, On Delete `RESTRICT`).
  * Belongs to `donor_profile` (`N:1` via `donor_id`, On Delete `RESTRICT`).
  * Belongs to `app_user` (`N:1` via `screened_by`, On Delete `RESTRICT`).
  * Associated with `donation` (`1:1 Optional`).

---

### 7. `donation`

* **Purpose:** Represents the physical blood extraction event executed after a successful clinical screening, capturing phlebotomy parameters and collection metadata.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the donation event. |
| `screening_id` | UUID | No | Foreign key referencing successful `donation_screening(id)`. |
| `donor_id` | UUID | No | Foreign key referencing `donor_profile(id)`. |
| `donation_date` | TIMESTAMPTZ | No | UTC timestamp marking start/completion of phlebotomy. |
| `volume_ml` | INT | No | Total volume collected in milliliters (typically 450-500 ml). |
| `donation_type` | VARCHAR(30) | No | Method: `WHOLE_BLOOD`, `PLATELETS`, `PLASMA`, `DOUBLE_RED_CELLS` (Default: `WHOLE_BLOOD`). |
| `recorded_by` | UUID | No | Foreign key referencing phlebotomist/staff `app_user(id)`. |
| `notes` | TEXT | Yes | Adverse reactions, venipuncture site details, or phlebotomy notes. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when collection was entered into system. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `screening_id` preventing duplicate collections from a single screening pass.
  * Check constraint `chk_donation_volume`: `volume_ml > 0`.
  * Check constraint `chk_donation_type`: Value in `('WHOLE_BLOOD', 'PLATELETS', 'PLASMA', 'DOUBLE_RED_CELLS')`.
* **Indexes:**
  * `uq_donation_screening`: Unique B-Tree index on `(screening_id)` guaranteeing strict 1:1 relationship with screening.
  * `idx_donation_donor`: B-Tree index on `(donor_id)` enabling rapid retrieval of donor collection history.
  * `idx_donation_date`: B-Tree index on `(donation_date)` supporting operational collection volume and trend analytics.
  * `idx_donation_recorded_by`: B-Tree index on `(recorded_by)` tracking phlebotomist operational throughput.
* **Relationships:**
  * Belongs to `donation_screening` (`1:1` via `screening_id`, On Delete `RESTRICT`).
  * Belongs to `donor_profile` (`N:1` via `donor_id`, On Delete `RESTRICT`).
  * Belongs to `app_user` (`N:1` via `recorded_by`, On Delete `RESTRICT`).
  * Has many `blood_unit` items (`1:N` — whole blood splits into multiple derived component units).

---

### 8. `blood_unit`

* **Purpose:** Represents an individual, physically barcoded blood product container in laboratory inventory. Serves as the central asset tracked throughout testing, component separation, quarantine, and fulfillment.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the individual unit barcode. |
| `donation_id` | UUID | No | Foreign key referencing the originating raw collection `donation(id)`. |
| `component_type` | VARCHAR(30) | No | Biologic component: `WHOLE_BLOOD`, `RED_BLOOD_CELLS`, `PLASMA`, `PLATELETS`, `CRYOPRECIPITATE`. |
| `blood_group` | VARCHAR(5) | No | ABO blood group classification: `A`, `B`, `AB`, or `O`. |
| `rh_factor` | VARCHAR(10) | No | Rhesus factor classification: `POSITIVE` or `NEGATIVE`. |
| `volume_ml` | INT | No | Net volume of the prepared component in milliliters. |
| `collection_date` | DATE | No | Calendar date on which raw material was drawn. |
| `expiry_date` | DATE | No | Calendar date beyond which unit is biologically unviable. |
| `storage_location` | VARCHAR(100) | Yes | Physical cold chain identifier (e.g., `FRIDGE-4/SHELF-B`). |
| `status` | VARCHAR(20) | No | State: `QUARANTINED`, `AVAILABLE`, `RESERVED`, `ISSUED`, `EXPIRED`, `DISCARDED`. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when unit was logged into inventory. |
| `updated_at` | TIMESTAMPTZ | No | UTC timestamp of last inventory status modification. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Check constraint `chk_unit_component`: Value in `('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE')`.
  * Check constraint `chk_unit_blood_group`: Value in `('A', 'B', 'AB', 'O')`.
  * Check constraint `chk_unit_rh_factor`: Value in `('POSITIVE', 'NEGATIVE')`.
  * Check constraint `chk_unit_status`: Value in `('QUARANTINED', 'AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED')`.
  * Check constraint `chk_unit_volume`: `volume_ml > 0`.
  * Check constraint `chk_unit_dates`: `expiry_date >= collection_date`.
* **Indexes:**
  * `idx_unit_status_group`: Composite B-Tree index on `(status, blood_group, rh_factor, component_type)` serving as the primary index pattern for hospital order matching and inventory counts.
  * `idx_unit_expiry`: Partial B-Tree index on `(expiry_date) WHERE status IN ('QUARANTINED', 'AVAILABLE', 'RESERVED')` powering automated nightly expiration transition routines.
  * `idx_unit_donation`: B-Tree index on `(donation_id)` facilitating bi-directional trace-backs from unit to donor.
* **Relationships:**
  * Belongs to `donation` (`N:1` via `donation_id`, On Delete `RESTRICT`).
  * Has many `unit_release_review` audits (`1:N`).
  * Has many `blood_reservation` allocations (`1:N`).

---

### 9. `unit_release_review`

* **Purpose:** Records lab safety screening verifications (e.g., infectious disease markers, serology) and administrative sign-offs necessary to transition a blood unit from quarantine to active inventory.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the review event. |
| `blood_unit_id` | UUID | No | Foreign key referencing evaluated `blood_unit(id)`. |
| `reviewed_by` | UUID | No | Foreign key referencing authorizing lab officer in `app_user(id)`. |
| `review_date` | TIMESTAMPTZ | No | UTC timestamp when safety clearance was entered. |
| `decision` | VARCHAR(20) | No | Regulatory clearance verdict: `RELEASE`, `REJECT`, or `HOLD`. |
| `reason` | TEXT | Yes | Laboratory test rationale, viral assay results, or hold condition. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp recording creation of review log. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Check constraint `chk_review_decision`: Value in `('RELEASE', 'REJECT', 'HOLD')`.
* **Indexes:**
  * `idx_release_unit`: B-Tree index on `(blood_unit_id)` allowing retrieval of historical quality audits for any given unit.
  * `idx_release_decision`: B-Tree index on `(decision)` enabling laboratory compliance inspection reporting.
  * `idx_release_reviewed_by`: B-Tree index on `(reviewed_by)` tracking laboratory personnel approval decisions.
* **Relationships:**
  * Belongs to `blood_unit` (`N:1` via `blood_unit_id`, On Delete `RESTRICT`). Allows multiple reviews per unit across time (e.g., placed on temporary `HOLD`, pending confirmatory re-test, then later approved for `RELEASE`).
  * Belongs to `app_user` (`N:1` via `reviewed_by`, On Delete `RESTRICT`).

---

### 10. `stock_threshold`

* **Purpose:** Establishes critical minimum safety inventory levels per blood group and component permutation, driving automated deficit detection and administrative alerts.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for threshold specification. |
| `blood_group` | VARCHAR(5) | No | ABO blood group: `A`, `B`, `AB`, or `O`. |
| `rh_factor` | VARCHAR(10) | No | Rhesus factor: `POSITIVE` or `NEGATIVE`. |
| `component_type` | VARCHAR(30) | No | Biologic component: `WHOLE_BLOOD`, `RED_BLOOD_CELLS`, `PLASMA`, etc. |
| `minimum_units` | INT | No | Lower bound threshold count that triggers low-stock alerts. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when threshold was defined. |
| `updated_at` | TIMESTAMPTZ | No | UTC timestamp of last threshold modification. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `(blood_group, rh_factor, component_type)`.
  * Check constraint `chk_threshold_min_units`: `minimum_units > 0`.
  * Check constraint `chk_threshold_group`: Value in `('A', 'B', 'AB', 'O')`.
  * Check constraint `chk_threshold_rh`: Value in `('POSITIVE', 'NEGATIVE')`.
  * Check constraint `chk_threshold_component`: Value in `('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE')`.
* **Indexes:**
  * `uq_stock_threshold_combo`: Composite Unique B-Tree index on `(blood_group, rh_factor, component_type)` serving both uniqueness enforcement and direct lookup during inventory health scans.
* **Relationships:**
  * Standalone system configuration and reference parameter entity.

---

### 11. `blood_request`

* **Purpose:** Serves as the master order header for blood product requisitions submitted by accredited hospitals, capturing clinical urgency, target delivery deadlines, and overall fulfillment status.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the requisition order. |
| `hospital_id` | UUID | No | Foreign key referencing requesting `hospital_profile(id)`. |
| `request_date` | TIMESTAMPTZ | No | UTC timestamp recording order submission. |
| `urgency` | VARCHAR(20) | No | Priority level: `NORMAL`, `URGENT`, `EMERGENCY` (Default: `NORMAL`). |
| `required_by_date` | DATE | No | Hard clinical delivery deadline. |
| `status` | VARCHAR(30) | No | Order state: `PENDING`, `APPROVED`, `PARTIALLY_APPROVED`, `REJECTED`, `FULFILLED`, `CANCELLED`. |
| `admin_notes` | TEXT | Yes | Triage, allocation, or logistical instructions from staff. |
| `reviewed_by` | UUID | Yes | Foreign key referencing administrative `app_user(id)`. |
| `reviewed_at` | TIMESTAMPTZ | Yes | UTC timestamp recording triage adjudication. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when record was generated. |
| `updated_at` | TIMESTAMPTZ | No | UTC timestamp of last order header update. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Check constraint `chk_request_urgency`: Value in `('NORMAL', 'URGENT', 'EMERGENCY')`.
  * Check constraint `chk_request_status`: Value in `('PENDING', 'APPROVED', 'PARTIALLY_APPROVED', 'REJECTED', 'FULFILLED', 'CANCELLED')`.
* **Indexes:**
  * `idx_request_hospital`: B-Tree index on `(hospital_id)` enabling rapid retrieval of an institution's historical and active orders.
  * `idx_request_status`: B-Tree index on `(status)` supporting administrative dispatch queues.
  * `idx_request_urgency`: B-Tree index on `(urgency)` powering emergency triage sorting algorithms (`EMERGENCY` > `URGENT` > `NORMAL`).
  * `idx_request_reviewed_by`: B-Tree index on `(reviewed_by)` for administrative audit reporting.
* **Relationships:**
  * Belongs to `hospital_profile` (`N:1` via `hospital_id`, On Delete `RESTRICT`).
  * References reviewer in `app_user` (`N:1` via `reviewed_by`, On Delete `SET NULL`).
  * Has many `blood_request_item` child rows (`1:N`).

---

### 12. `blood_request_item`

* **Purpose:** Represents individual line items within a hospital requisition order, specifying discrete biological product requirements, approved quantities, and fulfillment tallies.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the request line item. |
| `request_id` | UUID | No | Foreign key referencing parent `blood_request(id)`. |
| `blood_group` | VARCHAR(5) | No | Required ABO blood group: `A`, `B`, `AB`, or `O`. |
| `rh_factor` | VARCHAR(10) | No | Required Rhesus factor: `POSITIVE` or `NEGATIVE`. |
| `component_type` | VARCHAR(30) | No | Requested biologic component. |
| `quantity_requested` | INT | No | Total physical units requested by the hospital. |
| `quantity_approved` | INT | Yes | Physical units sanctioned by blood bank administrators. |
| `quantity_fulfilled` | INT | No | Cumulative units physically issued (Default: `0`). |
| `notes` | TEXT | Yes | Specific clinical compatibility notes (e.g., CMV negative, irradiated). |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp of line item creation. |
| `updated_at` | TIMESTAMPTZ | No | UTC timestamp of last line item change. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Check constraint `chk_item_qty_requested`: `quantity_requested > 0`.
  * Check constraint `chk_item_qty_approved`: `quantity_approved IS NULL OR quantity_approved >= 0`.
  * Check constraint `chk_item_qty_fulfilled`: `quantity_fulfilled >= 0`.
  * Check constraint `chk_item_blood_group`: Value in `('A', 'B', 'AB', 'O')`.
  * Check constraint `chk_item_rh_factor`: Value in `('POSITIVE', 'NEGATIVE')`.
  * Check constraint `chk_item_component`: Value in `('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE')`.
* **Indexes:**
  * `idx_item_request`: B-Tree index on `(request_id)` for high-efficiency joins against the parent order header.
  * `idx_item_product`: Composite B-Tree index on `(blood_group, rh_factor, component_type)` for demand-side inventory planning.
* **Relationships:**
  * Belongs to `blood_request` (`N:1` via `request_id`, On Delete `RESTRICT`).
  * Has many `blood_reservation` allocations (`1:N`).

---

### 13. `blood_reservation`

* **Purpose:** Implements the core concurrency control and unit allocation mechanism. Binds a specific physical `blood_unit` to a `blood_request_item`, preventing double-reservation or concurrent order race conditions.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the reservation event. |
| `request_item_id` | UUID | No | Foreign key referencing target `blood_request_item(id)`. |
| `blood_unit_id` | UUID | No | Foreign key referencing allocated physical `blood_unit(id)`. |
| `reserved_by` | UUID | No | Foreign key referencing allocating administrator in `app_user(id)`. |
| `reserved_at` | TIMESTAMPTZ | No | UTC timestamp marking reservation creation. |
| `status` | VARCHAR(20) | No | Allocation state: `ACTIVE`, `CANCELLED`, `ISSUED` (Default: `ACTIVE`). |
| `cancelled_at` | TIMESTAMPTZ | Yes | UTC timestamp recording reservation cancellation. |
| `cancellation_reason` | TEXT | Yes | Clinical or logistical justification for cancellation. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp of record creation. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Check constraint `chk_reservation_status`: Value in `('ACTIVE', 'CANCELLED', 'ISSUED')`.
  * **CRITICAL ARCHITECTURAL SAFETY CONSTRAINT:** Partial unique index `uq_reservation_active_unit` on `(blood_unit_id) WHERE status = 'ACTIVE'`. Guarantees at the database kernel level that no physical blood unit can have more than one concurrent active reservation under any circumstance.
* **Indexes:**
  * `uq_reservation_active_unit`: Partial Unique B-Tree index on `(blood_unit_id) WHERE status = 'ACTIVE'`.
  * `idx_reservation_item`: B-Tree index on `(request_item_id)` for computing line-item allocation progress.
  * `idx_reservation_unit`: B-Tree index on `(blood_unit_id)` tracking unit allocation lifecycles.
  * `idx_reservation_status`: B-Tree index on `(status)` supporting sweeping jobs and allocation audits.
* **Relationships:**
  * Belongs to `blood_request_item` (`N:1` via `request_item_id`, On Delete `RESTRICT`).
  * Belongs to `blood_unit` (`N:1` via `blood_unit_id`, On Delete `RESTRICT`).
  * Belongs to `app_user` (`N:1` via `reserved_by`, On Delete `RESTRICT`).
  * Associated with `blood_issue` (`1:1 Optional`).

---

### 14. `blood_issue`

* **Purpose:** Represents the formal clinical dispensing and logistical handover of a reserved blood product to hospital transport personnel or courier dispatch, closing the chain of custody.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the dispensing record. |
| `reservation_id` | UUID | No | Foreign key referencing active `blood_reservation(id)`. |
| `issued_by` | UUID | No | Foreign key referencing dispensing technician in `app_user(id)`. |
| `issued_at` | TIMESTAMPTZ | No | UTC timestamp marking formal release from the blood bank. |
| `recipient_reference` | VARCHAR(255) | Yes | Hospital courier run identifier, transport cooler barcode, or patient MRN. |
| `clinical_notes` | TEXT | Yes | Delivery temperature confirmation, packaging notes, or clinical remarks. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when issue transaction was completed. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `reservation_id` ensuring a single reservation record is dispensed exactly once.
* **Indexes:**
  * `uq_issue_reservation`: Unique B-Tree index on `(reservation_id)` enforcing 1:1 fulfillment integrity.
  * `idx_issue_staff`: B-Tree index on `(issued_by)` tracking pharmacy/inventory staff dispensing throughput.
  * `idx_issue_date`: B-Tree index on `(issued_at)` driving outbound inventory logistics reporting.
* **Relationships:**
  * Belongs to `blood_reservation` (`1:1` via `reservation_id`, On Delete `RESTRICT`).
  * Belongs to `app_user` (`N:1` via `issued_by`, On Delete `RESTRICT`).

---

### 15. `notification`

* **Purpose:** Persists transactional and informational notifications for system users, tracking read states, delivery timestamps, and contextual deep-links.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the notification. |
| `user_id` | UUID | No | Foreign key referencing target recipient in `app_user(id)`. |
| `title` | VARCHAR(255) | No | Concise summary header for UI alerts. |
| `message` | TEXT | No | Full human-readable notification text. |
| `type` | VARCHAR(30) | No | Category: `APPOINTMENT`, `REQUEST`, `EXPIRY`, `LOW_STOCK`, `GENERAL`, `VERIFICATION`, `DONATION`. |
| `reference_type` | VARCHAR(50) | Yes | Domain entity name for navigation routing (e.g., `blood_request`). |
| `reference_id` | UUID | Yes | Primary key of referenced domain record for deep-linking. |
| `is_read` | BOOLEAN | No | Status indicator for recipient review (Default: `false`). |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when notification was dispatched. |
| `read_at` | TIMESTAMPTZ | Yes | UTC timestamp marking when recipient opened the notification. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Check constraint `chk_notif_type`: Value in `('APPOINTMENT', 'REQUEST', 'EXPIRY', 'LOW_STOCK', 'GENERAL', 'VERIFICATION', 'DONATION')`.
* **Indexes:**
  * `idx_notif_user_read`: Composite B-Tree index on `(user_id, is_read)` directly satisfying the primary application query: fetching unread notifications for a user session.
  * `idx_notif_created`: B-Tree index on `(created_at)` providing pagination and chronological ordering.
* **Relationships:**
  * Belongs to `app_user` (`N:1` via `user_id`, On Delete `CASCADE`).

---

### 16. `audit_log`

* **Purpose:** Implements a strict append-only forensic ledger capturing critical identity, security, inventory, and clinical status changes across the system.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the audit event. |
| `user_id` | UUID | Yes | Foreign key referencing actor in `app_user(id)` (Null for system/cron tasks). |
| `action` | VARCHAR(100) | No | High-level business verb (e.g., `USER_LOGIN`, `UNIT_RESERVED`, `STATUS_CHANGED`). |
| `entity_type` | VARCHAR(50) | No | Target domain entity name (e.g., `blood_unit`, `donor_profile`). |
| `entity_id` | UUID | Yes | Primary key of mutated record. |
| `old_value` | JSONB | Yes | Complete serialized snapshot of prior record state. |
| `new_value` | JSONB | Yes | Complete serialized snapshot of updated record state. |
| `ip_address` | VARCHAR(45) | Yes | Originating IPv4 or IPv6 client network address. |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp when event was permanently committed. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Non-nullable constraints on `action`, `entity_type`, and `created_at`.
  * **Append-Only Policy:** Mutation protection enforced at the database permission level by withholding `UPDATE` and `DELETE` grants on this table from the standard application role.
* **Indexes:**
  * `idx_audit_entity`: Composite B-Tree index on `(entity_type, entity_id)` allowing rapid reconstruction of an entity's complete lifecycle audit trail.
  * `idx_audit_user`: B-Tree index on `(user_id)` facilitating forensic tracking of actions initiated by a specific account.
  * `idx_audit_created`: B-Tree index on `(created_at)` supporting time-windowed security audits and compliance extracts.
  * `idx_audit_action`: B-Tree index on `(action)` enabling targeted security metric queries (e.g., failed logins, emergency unit allocations).
* **Relationships:**
  * References `app_user` (`N:1` via `user_id`, On Delete `SET NULL`).

---

### 17. `email_verification_token`

* **Purpose:** Stores single-use, time-delimited cryptographic tokens required to verify user email address authenticity during initial onboarding and account recovery flows.
* **Primary Key:** `id` (UUID, non-null).
* **Columns:**

| Column | Type | Nullable | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | No | Immutable unique surrogate identifier for the verification token. |
| `user_id` | UUID | No | Foreign key referencing target `app_user(id)`. |
| `token_hash` | VARCHAR(64) | No | Cryptographic SHA-256 hash of the verification token sent via email. |
| `expires_at` | TIMESTAMPTZ | No | UTC timestamp marking validity expiration (typically 24 hours). |
| `used` | BOOLEAN | No | State flag preventing multi-use replay attacks (Default: `false`). |
| `created_at` | TIMESTAMPTZ | No | UTC timestamp of token issuance. |

* **Constraints:**
  * Primary Key constraint on `id`.
  * Unique constraint on `token_hash`.
  * Foreign key referencing `app_user(id)` with cascading deletion (`ON DELETE CASCADE`).
* **Indexes:**
  * `uq_verify_token_hash`: Unique B-Tree index on `(token_hash)` optimizing lookup during registration link consumption.
  * `idx_verify_user`: B-Tree index on `(user_id)` supporting resend-token throttles and invalidation sweeps.
  * `idx_verify_expiry`: Partial B-Tree index on `(expires_at) WHERE used = false` accelerating background cleanup of abandoned registration tokens.
* **Relationships:**
  * Belongs to `app_user` (`N:1` via `user_id`, On Delete `CASCADE`).

---

## E.2 Summary of Changes from Proposed Schema

1. **Inclusion of 17th Entity (`email_verification_token`):**
   * Segregated verification token lifecycle management from core user authentication records, preventing token bloat on `app_user` and establishing clear expiration, auditing, and revocation tracking.
2. **Adoption of `VARCHAR` + `CHECK` Constraints over PostgreSQL Native `ENUM` Types:**
   * PostgreSQL native enums present significant operational rigidity when adding new enum values inside multi-statement transactions, or during schema evolution via Flyway (e.g., `ALTER TYPE ... ADD VALUE` cannot run inside transactional migration blocks in older PostgreSQL releases and requires exclusive table-level metadata locks).
   * Standardized on `VARCHAR(20)` / `VARCHAR(30)` coupled with explicit database-level `CHECK` constraints. This offers identical type safety while allowing standard, lock-free migration updates through declarative check constraint modifications.
3. **Universal UTC Timestamp Standardization (`TIMESTAMPTZ`):**
   * Replaced generic `TIMESTAMP` with `TIMESTAMPTZ` across all 17 entities. All database transactions write timestamps in UTC, eliminating time zone ambiguity across mobile donors, geographically distributed clinics, and hospitals operating in multiple time zones.
4. **Universal UUID Primary Keys:**
   * Mandated 128-bit UUID primary keys across every table. This eliminates sequential ID enumeration vulnerabilities, prevents ID collision risks during distributed data synchronization or offline mobile clinic operations, and decouples ID generation from database transaction commit cycles.
5. **Nullable Blood Profile Attributes on Initial Registration:**
   * In `donor_profile`, fields `blood_group` and `rh_factor` are explicitly configured as **nullable**. Self-reported donor blood types are medically unverified and must not be treated as clinical fact until verified by laboratory serology during the first screening/donation cycle.
6. **Multi-Review Capability for Unit Release Reviews:**
   * Modeled `unit_release_review` as an open `1:N` relation from `blood_unit` rather than a restrictive `1:1`. This matches clinical reality: a unit flagged for testing may initially be placed on `HOLD` due to ambiguous preliminary assays, re-tested under secondary protocols, and subsequently transitioned to `RELEASE` or `REJECT`.
7. **Strict Partial Unique Indexing for Concurrency Integrity:**
   * Elevated the active reservation constraint from an application-level convention to an uncompromised database-level guarantee via a partial unique index on `blood_reservation(blood_unit_id) WHERE status = 'ACTIVE'`.

---

## E.3 Entity-Relationship (ER) Diagram

The following diagram details all seventeen entities, primary/foreign key attributes, operational columns, and cardinality mappings.

```mermaid
erDiagram
    APP_USER ||--o| DONOR_PROFILE : "has profile"
    APP_USER ||--o| HOSPITAL_PROFILE : "has profile"
    APP_USER ||--o{ AUTH_REFRESH_TOKEN : "owns"
    APP_USER ||--o{ EMAIL_VERIFICATION_TOKEN : "receives"
    APP_USER ||--o{ NOTIFICATION : "receives"
    APP_USER ||--o{ AUDIT_LOG : "initiates"

    APP_USER ||--o{ HOSPITAL_PROFILE : "verifies"
    APP_USER ||--o{ DONATION_SCREENING : "conducts"
    APP_USER ||--o{ DONATION : "records"
    APP_USER ||--o{ UNIT_RELEASE_REVIEW : "adjudicates"
    APP_USER ||--o{ BLOOD_REQUEST : "triages"
    APP_USER ||--o{ BLOOD_RESERVATION : "authorizes"
    APP_USER ||--o{ BLOOD_ISSUE : "dispenses"

    DONOR_PROFILE ||--o{ APPOINTMENT : "schedules"
    DONOR_PROFILE ||--o{ DONATION_SCREENING : "attends"
    DONOR_PROFILE ||--o{ DONATION : "provides"

    APPOINTMENT ||--o| DONATION_SCREENING : "progresses to"
    DONATION_SCREENING ||--o| DONATION : "qualifies for"
    DONATION ||--o{ BLOOD_UNIT : "yields"

    BLOOD_UNIT ||--o{ UNIT_RELEASE_REVIEW : "undergoes"
    BLOOD_UNIT ||--o{ BLOOD_RESERVATION : "allocated in"

    HOSPITAL_PROFILE ||--o{ BLOOD_REQUEST : "submits"
    BLOOD_REQUEST ||--o{ BLOOD_REQUEST_ITEM : "specifies"
    BLOOD_REQUEST_ITEM ||--o{ BLOOD_RESERVATION : "fulfills via"

    BLOOD_RESERVATION ||--o| BLOOD_ISSUE : "culminates in"
    AUTH_REFRESH_TOKEN ||--o| AUTH_REFRESH_TOKEN : "replaces"

    APP_USER {
        uuid id PK
        varchar email UK
        varchar password_hash
        varchar role
        boolean email_verified
        varchar account_status
        timestamptz created_at
        timestamptz updated_at
    }

    DONOR_PROFILE {
        uuid id PK
        uuid user_id FK
        varchar first_name
        varchar last_name
        date date_of_birth
        varchar gender
        varchar blood_group
        varchar rh_factor
        varchar phone
        varchar city
        varchar state
        varchar zip_code
        date last_donation_date
        int total_donations
        varchar eligibility_status
        timestamptz created_at
        timestamptz updated_at
    }

    HOSPITAL_PROFILE {
        uuid id PK
        uuid user_id FK
        varchar hospital_name
        varchar license_number UK
        varchar phone
        varchar contact_email
        varchar verification_status
        uuid verified_by FK
        timestamptz verified_at
        timestamptz created_at
        timestamptz updated_at
    }

    AUTH_REFRESH_TOKEN {
        uuid id PK
        uuid user_id FK
        varchar token_hash UK
        varchar device_info
        timestamptz expires_at
        boolean revoked
        timestamptz revoked_at
        timestamptz issued_at
        uuid replaced_by_token_id FK
    }

    EMAIL_VERIFICATION_TOKEN {
        uuid id PK
        uuid user_id FK
        varchar token_hash UK
        timestamptz expires_at
        boolean used
        timestamptz created_at
    }

    APPOINTMENT {
        uuid id PK
        uuid donor_id FK
        date preferred_date
        varchar preferred_time_slot
        varchar status
        date scheduled_date
        timestamptz created_at
        timestamptz updated_at
    }

    DONATION_SCREENING {
        uuid id PK
        uuid appointment_id FK
        uuid donor_id FK
        uuid screened_by FK
        timestamptz screening_date
        decimal hemoglobin_level
        int blood_pressure_systolic
        int blood_pressure_diastolic
        int pulse_rate
        decimal weight_kg
        decimal temperature_celsius
        varchar screening_outcome
        timestamptz created_at
    }

    DONATION {
        uuid id PK
        uuid screening_id FK
        uuid donor_id FK
        timestamptz donation_date
        int volume_ml
        varchar donation_type
        uuid recorded_by FK
        timestamptz created_at
    }

    BLOOD_UNIT {
        uuid id PK
        uuid donation_id FK
        varchar component_type
        varchar blood_group
        varchar rh_factor
        int volume_ml
        date collection_date
        date expiry_date
        varchar storage_location
        varchar status
        timestamptz created_at
        timestamptz updated_at
    }

    UNIT_RELEASE_REVIEW {
        uuid id PK
        uuid blood_unit_id FK
        uuid reviewed_by FK
        timestamptz review_date
        varchar decision
        text reason
        timestamptz created_at
    }

    STOCK_THRESHOLD {
        uuid id PK
        varchar blood_group UK
        varchar rh_factor UK
        varchar component_type UK
        int minimum_units
        timestamptz created_at
        timestamptz updated_at
    }

    BLOOD_REQUEST {
        uuid id PK
        uuid hospital_id FK
        timestamptz request_date
        varchar urgency
        date required_by_date
        varchar status
        uuid reviewed_by FK
        timestamptz reviewed_at
        timestamptz created_at
        timestamptz updated_at
    }

    BLOOD_REQUEST_ITEM {
        uuid id PK
        uuid request_id FK
        varchar blood_group
        varchar rh_factor
        varchar component_type
        int quantity_requested
        int quantity_approved
        int quantity_fulfilled
        timestamptz created_at
        timestamptz updated_at
    }

    BLOOD_RESERVATION {
        uuid id PK
        uuid request_item_id FK
        uuid blood_unit_id FK
        uuid reserved_by FK
        timestamptz reserved_at
        varchar status
        timestamptz cancelled_at
        timestamptz created_at
    }

    BLOOD_ISSUE {
        uuid id PK
        uuid reservation_id FK
        uuid issued_by FK
        timestamptz issued_at
        varchar recipient_reference
        text clinical_notes
        timestamptz created_at
    }

    NOTIFICATION {
        uuid id PK
        uuid user_id FK
        varchar title
        text message
        varchar type
        varchar reference_type
        uuid reference_id
        boolean is_read
        timestamptz created_at
        timestamptz read_at
    }

    AUDIT_LOG {
        uuid id PK
        uuid user_id FK
        varchar action
        varchar entity_type
        uuid entity_id
        jsonb old_value
        jsonb new_value
        varchar ip_address
        timestamptz created_at
    }
```

---

## E.4 Relationship Summary Table

The table below catalogs every foreign key dependency, cardinality type, child foreign key attribute, and referential integrity cascade action.

| Parent Table | Child Table | Relationship Type | Foreign Key Column | On Delete Action | Architectural Rationale |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `app_user` | `donor_profile` | 1:1 | `user_id` | `RESTRICT` | Prevents accidental deletion of users tied to donor health history. |
| `app_user` | `hospital_profile` | 1:1 | `user_id` | `RESTRICT` | Prevents deletion of legal healthcare provider entities. |
| `app_user` | `hospital_profile` | N:1 | `verified_by` | `SET NULL` | Preserves hospital verification status if reviewing admin account is decommissioned. |
| `app_user` | `auth_refresh_token` | 1:N | `user_id` | `CASCADE` | Purging a user account revokes and deletes active refresh credentials. |
| `auth_refresh_token`| `auth_refresh_token` | 1:1 / N:1 | `replaced_by_token_id` | `SET NULL` | Preserves token lineage without triggering recursive deletion failures. |
| `app_user` | `email_verification_token` | 1:N | `user_id` | `CASCADE` | Deleting an unverified user account clears outstanding registration tokens. |
| `app_user` | `notification` | 1:N | `user_id` | `CASCADE` | User notification inbox rows are discarded if parent user is purged. |
| `app_user` | `audit_log` | N:1 | `user_id` | `SET NULL` | Audit history is immutable; actor nullification retains the audit record if a user is erased. |
| `donor_profile` | `appointment` | 1:N | `donor_id` | `RESTRICT` | Preserves donor attendance records and prevents orphaned booking slots. |
| `appointment` | `donation_screening` | 1:1 | `appointment_id` | `RESTRICT` | Guarantees medical screening records cannot be separated from booking provenance. |
| `donor_profile` | `donation_screening` | 1:N | `donor_id` | `RESTRICT` | Preserves donor clinical vitals history for lifetime deferral evaluations. |
| `app_user` | `donation_screening` | N:1 | `screened_by` | `RESTRICT` | Guarantees medical examiner legal traceability for all clinical decisions. |
| `donation_screening`| `donation` | 1:1 | `screening_id` | `RESTRICT` | A physical collection must trace back to a valid qualifying health screening. |
| `donor_profile` | `donation` | 1:N | `donor_id` | `RESTRICT` | Retains full chain of blood draw events for aggregate donor statistics. |
| `app_user` | `donation` | N:1 | `recorded_by` | `RESTRICT` | Retains phlebotomist identity for regulatory blood collection compliance. |
| `donation` | `blood_unit` | 1:N | `donation_id` | `RESTRICT` | Prevents deletion of blood collection events while child units exist in inventory. |
| `blood_unit` | `unit_release_review` | 1:N | `blood_unit_id` | `RESTRICT` | Ensures laboratory release documentation cannot be deleted from physical units. |
| `app_user` | `unit_release_review` | N:1 | `reviewed_by` | `RESTRICT` | Retains medical technologist identity for blood release authorizations. |
| `hospital_profile` | `blood_request` | 1:N | `hospital_id` | `RESTRICT` | Ensures institutional order history is retained for clinical liability tracking. |
| `app_user` | `blood_request` | N:1 | `reviewed_by` | `SET NULL` | Retains hospital order triage records if the reviewing staff account is retired. |
| `blood_request` | `blood_request_item` | 1:N | `request_id` | `RESTRICT` | Protects requisition order line items from accidental deletion. |
| `blood_request_item`| `blood_reservation` | 1:N | `request_item_id` | `RESTRICT` | Maintains link between hospital demand lines and allocated blood units. |
| `blood_unit` | `blood_reservation` | 1:N | `blood_unit_id` | `RESTRICT` | Physical inventory cannot be deleted while assigned to reservation records. |
| `app_user` | `blood_reservation` | N:1 | `reserved_by` | `RESTRICT` | Retains accountability of the administrator who executed the unit reservation. |
| `blood_reservation` | `blood_issue` | 1:1 | `reservation_id` | `RESTRICT` | Retains chain of custody linking reservations to formal dispensing events. |
| `app_user` | `blood_issue` | N:1 | `issued_by` | `RESTRICT` | Retains dispensing technician identity for compliance audits. |

---

## E.5 Key Constraints Summary

The table below consolidates all declarative constraints, business rules, and partial indexes across the architecture.

| Table | Constraint / Index Name | Constraint Type | Target Column(s) / Expression | Description / Business Rule Enforced |
| :--- | :--- | :--- | :--- | :--- |
| `app_user` | `pk_app_user` | Primary Key | `id` | Enforces entity uniqueness. |
| `app_user` | `uq_app_user_email` | Unique | `email` | Guarantees single account per email address. |
| `app_user` | `chk_app_user_role` | Check | `role IN ('ADMIN', 'DONOR', 'HOSPITAL')` | Restricts accounts to supported RBAC roles. |
| `app_user` | `chk_app_user_status` | Check | `account_status IN ('ACTIVE', 'SUSPENDED', 'DEACTIVATED')` | Restricts accounts to valid lifecycle states. |
| `donor_profile` | `pk_donor_profile` | Primary Key | `id` | Enforces entity uniqueness. |
| `donor_profile` | `uq_donor_profile_user_id` | Unique | `user_id` | Guarantees strictly one profile per user account. |
| `donor_profile` | `chk_donor_gender` | Check | `gender IN ('MALE', 'FEMALE', 'OTHER')` | Restricts gender options to permitted values. |
| `donor_profile` | `chk_donor_blood_group` | Check | `blood_group IS NULL OR blood_group IN ('A', 'B', 'AB', 'O')` | Restricts blood groups to valid ABO types. |
| `donor_profile` | `chk_donor_rh_factor` | Check | `rh_factor IS NULL OR rh_factor IN ('POSITIVE', 'NEGATIVE')` | Restricts Rh factors to POSITIVE/NEGATIVE. |
| `donor_profile` | `chk_donor_eligibility` | Check | `eligibility_status IN ('ELIGIBLE', 'TEMPORARILY_DEFERRED', 'PERMANENTLY_DEFERRED')` | Restricts eligibility to valid states. |
| `donor_profile` | `chk_donor_total_donations`| Check | `total_donations >= 0` | Prevents negative donation counters. |
| `hospital_profile` | `pk_hospital_profile` | Primary Key | `id` | Enforces entity uniqueness. |
| `hospital_profile` | `uq_hospital_profile_user_id` | Unique | `user_id` | Guarantees strictly one hospital profile per account. |
| `hospital_profile` | `uq_hospital_profile_license` | Unique | `license_number` | Prevents duplicate hospital license registrations. |
| `hospital_profile` | `chk_hospital_verification` | Check | `verification_status IN ('PENDING', 'VERIFIED', 'REJECTED')` | Restricts verification to valid states. |
| `auth_refresh_token`| `pk_auth_refresh_token` | Primary Key | `id` | Enforces entity uniqueness. |
| `auth_refresh_token`| `uq_refresh_token_hash` | Unique | `token_hash` | Prevents collision of SHA-256 token digests. |
| `auth_refresh_token`| `idx_refresh_expiry` | Partial Index | `(expires_at) WHERE revoked = false` | Indexes active unrevoked tokens for expiry sweeps. |
| `appointment` | `pk_appointment` | Primary Key | `id` | Enforces entity uniqueness. |
| `appointment` | `chk_appt_status` | Check | `status IN ('REQUESTED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW')` | Validates appointment lifecycle progression. |
| `donation_screening`| `pk_donation_screening` | Primary Key | `id` | Enforces entity uniqueness. |
| `donation_screening`| `uq_screening_appointment` | Unique | `appointment_id` | Limits appointment to a single screening record. |
| `donation_screening`| `chk_screening_outcome` | Check | `screening_outcome IN ('PASS', 'FAIL', 'DEFERRED')` | Restricts screening outcomes to valid clinical verdicts. |
| `donation_screening`| `chk_screening_vitals` | Check | All numeric vitals `> 0` | Rejects non-physical or negative clinical vital readings. |
| `donation` | `pk_donation` | Primary Key | `id` | Enforces entity uniqueness. |
| `donation` | `uq_donation_screening` | Unique | `screening_id` | Enforces 1:1 collection per approved screening. |
| `donation` | `chk_donation_volume` | Check | `volume_ml > 0` | Rejects non-positive collection volumes. |
| `donation` | `chk_donation_type` | Check | `donation_type IN ('WHOLE_BLOOD', 'PLATELETS', 'PLASMA', 'DOUBLE_RED_CELLS')` | Restricts collection methods to recognized types. |
| `blood_unit` | `pk_blood_unit` | Primary Key | `id` | Enforces entity uniqueness. |
| `blood_unit` | `chk_unit_component` | Check | `component_type IN ('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE')` | Restricts components to supported products. |
| `blood_unit` | `chk_unit_blood_group` | Check | `blood_group IN ('A', 'B', 'AB', 'O')` | Restricts inventory units to recognized ABO types. |
| `blood_unit` | `chk_unit_rh_factor` | Check | `rh_factor IN ('POSITIVE', 'NEGATIVE')` | Restricts inventory units to recognized Rh factors. |
| `blood_unit` | `chk_unit_status` | Check | `status IN ('QUARANTINED', 'AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED')` | Restricts units to recognized inventory states. |
| `blood_unit` | `chk_unit_dates` | Check | `expiry_date >= collection_date` | Rejects negative shelf-life chronologies. |
| `blood_unit` | `idx_unit_expiry` | Partial Index | `(expiry_date) WHERE status IN ('QUARANTINED', 'AVAILABLE', 'RESERVED')` | Fast indexing for unexpired active inventory. |
| `unit_release_review`| `pk_unit_release_review` | Primary Key | `id` | Enforces entity uniqueness. |
| `unit_release_review`| `chk_review_decision` | Check | `decision IN ('RELEASE', 'REJECT', 'HOLD')` | Restricts lab safety decisions to valid states. |
| `stock_threshold` | `pk_stock_threshold` | Primary Key | `id` | Enforces entity uniqueness. |
| `stock_threshold` | `uq_stock_threshold_spec` | Unique | `(blood_group, rh_factor, component_type)` | Prevents duplicate threshold configurations. |
| `stock_threshold` | `chk_threshold_min` | Check | `minimum_units > 0` | Enforces positive threshold minimums. |
| `blood_request` | `pk_blood_request` | Primary Key | `id` | Enforces entity uniqueness. |
| `blood_request` | `chk_request_urgency` | Check | `urgency IN ('NORMAL', 'URGENT', 'EMERGENCY')` | Enforces standard priority tiers. |
| `blood_request` | `chk_request_status` | Check | `status IN ('PENDING', 'APPROVED', 'PARTIALLY_APPROVED', 'REJECTED', 'FULFILLED', 'CANCELLED')` | Enforces valid order header states. |
| `blood_request_item`| `pk_blood_request_item` | Primary Key | `id` | Enforces entity uniqueness. |
| `blood_request_item`| `chk_item_qty_requested` | Check | `quantity_requested > 0` | Requires positive order quantities. |
| `blood_request_item`| `chk_item_qty_approved` | Check | `quantity_approved IS NULL OR quantity_approved >= 0` | Prevents negative approvals. |
| `blood_request_item`| `chk_item_qty_fulfilled` | Check | `quantity_fulfilled >= 0` | Prevents negative fulfillment tallies. |
| `blood_reservation` | `pk_blood_reservation` | Primary Key | `id` | Enforces entity uniqueness. |
| `blood_reservation` | `chk_reservation_status` | Check | `status IN ('ACTIVE', 'CANCELLED', 'ISSUED')` | Restricts reservation lifecycle states. |
| `blood_reservation` | `uq_reservation_active_unit` | Partial Unique | `(blood_unit_id) WHERE status = 'ACTIVE'` | **CRITICAL INTEGRITY:** Blocks duplicate active reservations on the same blood unit. |
| `blood_issue` | `pk_blood_issue` | Primary Key | `id` | Enforces entity uniqueness. |
| `blood_issue` | `uq_issue_reservation` | Unique | `reservation_id` | Enforces single physical issue event per reservation. |
| `notification` | `pk_notification` | Primary Key | `id` | Enforces entity uniqueness. |
| `notification` | `chk_notif_type` | Check | `type IN ('APPOINTMENT', 'REQUEST', 'EXPIRY', 'LOW_STOCK', 'GENERAL', 'VERIFICATION', 'DONATION')` | Validates category classification. |
| `audit_log` | `pk_audit_log` | Primary Key | `id` | Enforces entity uniqueness. |
| `email_verification_token` | `pk_email_verification_token` | Primary Key | `id` | Enforces entity uniqueness. |
| `email_verification_token` | `uq_verify_token_hash` | Unique | `token_hash` | Guarantees token hash uniqueness. |
| `email_verification_token` | `idx_verify_expiry` | Partial Index | `(expires_at) WHERE used = false` | Speeds up sweeps for unconsumed active tokens. |

---

## E.6 Indexing Strategy

The comprehensive indexing blueprint below specifies the index name, targeted columns, index type, and runtime query pattern justifications.

| Table | Index Name | Columns | Type | Query Pattern Justification |
| :--- | :--- | :--- | :--- | :--- |
| `app_user` | `pk_app_user` | `(id)` | B-Tree (PK) | Direct primary key surrogate lookups via ORM entity managers. |
| `app_user` | `uq_app_user_email` | `(email)` | B-Tree (Unique) | Accelerates user authentication and login lookups (`O(log N)`). |
| `app_user` | `idx_app_user_role` | `(role)` | B-Tree | Speeds up filtering user directories by role (e.g., all admins or hospitals). |
| `app_user` | `idx_app_user_status` | `(account_status)` | B-Tree | Optimizes checks for active vs suspended accounts during authorization. |
| `donor_profile` | `pk_donor_profile` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `donor_profile` | `uq_donor_profile_user_id`| `(user_id)` | B-Tree (Unique) | Enforces 1:1 user-to-profile mapping; enables profile lookups by authenticated user ID. |
| `donor_profile` | `idx_donor_blood` | `(blood_group, rh_factor)` | B-Tree | Accelerates emergency donor matching by blood type. |
| `donor_profile` | `idx_donor_eligibility` | `(eligibility_status)` | B-Tree | Enables fast filtering for active eligible donors during blood drives. |
| `hospital_profile` | `pk_hospital_profile` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `hospital_profile` | `uq_hospital_profile_user_id`| `(user_id)` | B-Tree (Unique) | Resolves hospital profile from the authenticated hospital session. |
| `hospital_profile` | `uq_hospital_profile_license`| `(license_number)` | B-Tree (Unique) | Prevents duplicate license registrations; enables fast verification lookups. |
| `hospital_profile` | `idx_hospital_verification`| `(verification_status)` | B-Tree | Powers administrative queues for pending hospital verifications. |
| `hospital_profile` | `idx_hospital_verified_by`| `(verified_by)` | B-Tree | Supports administrative audits of verified facilities. |
| `auth_refresh_token`| `pk_auth_refresh_token` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `auth_refresh_token`| `uq_refresh_token_hash`| `(token_hash)` | B-Tree (Unique) | Speeds up token validation and rotation during JWT refresh requests. |
| `auth_refresh_token`| `idx_refresh_user` | `(user_id)` | B-Tree | Facilitates revoking all active sessions for a specific user. |
| `auth_refresh_token`| `idx_refresh_expiry` | `(expires_at) WHERE revoked = false` | B-Tree (Partial) | Speeds up periodic background deletion of expired, unrevoked tokens. |
| `auth_refresh_token`| `idx_refresh_replaced_by`| `(replaced_by_token_id)` | B-Tree | Enables token lineage traversal during security replay investigations. |
| `appointment` | `pk_appointment` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `appointment` | `idx_appt_donor` | `(donor_id)` | B-Tree | Speeds up fetching historical and upcoming appointments for a donor. |
| `appointment` | `idx_appt_status` | `(status)` | B-Tree | Filters appointment pipelines (e.g., requested vs confirmed). |
| `appointment` | `idx_appt_date` | `(scheduled_date)` | B-Tree | Optimizes clinic daily schedule and roster generation. |
| `donation_screening`| `pk_donation_screening`| `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `donation_screening`| `uq_screening_appointment`| `(appointment_id)` | B-Tree (Unique) | Enforces 1:1 relationship with appointment; fast screening lookup by appointment. |
| `donation_screening`| `idx_screening_donor` | `(donor_id)` | B-Tree | Optimizes donor clinical history and deferral trend lookups. |
| `donation_screening`| `idx_screening_outcome`| `(screening_outcome)` | B-Tree | Supports quality assurance reporting on pass/fail rates. |
| `donation_screening`| `idx_screening_screened_by`| `(screened_by)` | B-Tree | Supports staff performance and compliance tracking. |
| `donation` | `pk_donation` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `donation` | `uq_donation_screening`| `(screening_id)` | B-Tree (Unique) | Enforces 1:1 relationship with screening; lookup collection by screening. |
| `donation` | `idx_donation_donor` | `(donor_id)` | B-Tree | Speeds up donor history queries and aggregate donation metrics calculations. |
| `donation` | `idx_donation_date` | `(donation_date)` | B-Tree | Speeds up time-series collection metrics and compliance reporting. |
| `donation` | `idx_donation_recorded_by`| `(recorded_by)` | B-Tree | Audits phlebotomist collection activities. |
| `blood_unit` | `pk_blood_unit` | `(id)` | B-Tree (PK) | Barcode scan resolution and direct unit retrieval. |
| `blood_unit` | `idx_unit_status_group` | `(status, blood_group, rh_factor, component_type)` | B-Tree (Composite) | **Primary query pattern index:** Powers hospital order matching and available stock aggregation. |
| `blood_unit` | `idx_unit_expiry` | `(expiry_date) WHERE status IN ('QUARANTINED', 'AVAILABLE', 'RESERVED')` | B-Tree (Partial) | Powers the nightly automated expiration job for active units. |
| `blood_unit` | `idx_unit_donation` | `(donation_id)` | B-Tree | Traces blood units back to the originating collection and donor. |
| `unit_release_review`| `pk_unit_release_review`| `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `unit_release_review`| `idx_release_unit` | `(blood_unit_id)` | B-Tree | Fetches complete quality review history for a given blood unit. |
| `unit_release_review`| `idx_release_decision` | `(decision)` | B-Tree | Supports lab quality audits (e.g., tracking hold or rejection frequencies). |
| `unit_release_review`| `idx_release_reviewed_by`| `(reviewed_by)` | B-Tree | Audits lab technician decision compliance. |
| `stock_threshold` | `pk_stock_threshold` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `stock_threshold` | `uq_stock_threshold_spec`| `(blood_group, rh_factor, component_type)` | B-Tree (Unique) | Fast retrieval of threshold rules during inventory balance evaluations. |
| `blood_request` | `pk_blood_request` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `blood_request` | `idx_request_hospital`| `(hospital_id)` | B-Tree | Speeds up order tracking for hospital portal dashboards. |
| `blood_request` | `idx_request_status` | `(status)` | B-Tree | Optimizes administrative order fulfillment queues. |
| `blood_request` | `idx_request_urgency` | `(urgency)` | B-Tree | Powers priority triage queries (`EMERGENCY` first). |
| `blood_request` | `idx_request_reviewed_by`| `(reviewed_by)` | B-Tree | Audits staff triage actions. |
| `blood_request_item`| `pk_blood_request_item`| `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `blood_request_item`| `idx_item_request` | `(request_id)` | B-Tree | Accelerates parent-child joins when loading complete requisition orders. |
| `blood_request_item`| `idx_item_product` | `(blood_group, rh_factor, component_type)` | B-Tree | Aggregates product demand across open hospital orders. |
| `blood_reservation` | `pk_blood_reservation`| `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `blood_reservation` | `uq_reservation_active_unit`| `(blood_unit_id) WHERE status = 'ACTIVE'` | B-Tree (Partial Unique) | **Critical concurrency safeguard:** Guarantees no blood unit is actively reserved more than once. |
| `blood_reservation` | `idx_reservation_item` | `(request_item_id)` | B-Tree | Calculates units reserved toward specific request items. |
| `blood_reservation` | `idx_reservation_unit` | `(blood_unit_id)` | B-Tree | Audits historical allocations for a specific blood unit. |
| `blood_reservation` | `idx_reservation_status` | `(status)` | B-Tree | Filters active allocations vs cancelled/issued states. |
| `blood_reservation` | `idx_reservation_user` | `(reserved_by)` | B-Tree | Audits administrative reservation activity. |
| `blood_issue` | `pk_blood_issue` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `blood_issue` | `uq_issue_reservation` | `(reservation_id)` | B-Tree (Unique) | Enforces 1:1 issuance mapping per reservation. |
| `blood_issue` | `idx_issue_staff` | `(issued_by)` | B-Tree | Tracks dispensing technician activity. |
| `blood_issue` | `idx_issue_date` | `(issued_at)` | B-Tree | Powers outbound shipping reports and audit trails. |
| `notification` | `pk_notification` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `notification` | `idx_notif_user_read` | `(user_id, is_read)` | B-Tree (Composite) | **High-frequency query index:** Loads unread notifications for a user session. |
| `notification` | `idx_notif_created` | `(created_at)` | B-Tree | Powers chronological pagination in user notification feeds. |
| `audit_log` | `pk_audit_log` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `audit_log` | `idx_audit_entity` | `(entity_type, entity_id)` | B-Tree (Composite) | Reconstructs the complete audit history for any domain entity. |
| `audit_log` | `idx_audit_user` | `(user_id)` | B-Tree | Forensically tracks all actions performed by a specific user. |
| `audit_log` | `idx_audit_created` | `(created_at)` | B-Tree | Speeds up compliance and security audit extraction by time window. |
| `audit_log` | `idx_audit_action` | `(action)` | B-Tree | Filters audit records by specific security or operational actions. |
| `email_verification_token` | `pk_email_verification_token` | `(id)` | B-Tree (PK) | Direct surrogate key retrieval. |
| `email_verification_token` | `uq_verify_token_hash`| `(token_hash)` | B-Tree (Unique) | Resolves token hash lookups during registration verification. |
| `email_verification_token` | `idx_verify_user` | `(user_id)` | B-Tree | Supports cleanup of stale tokens when issuing a new verification email. |
| `email_verification_token` | `idx_verify_expiry` | `(expires_at) WHERE used = false` | B-Tree (Partial) | Speeds up automated cleanup of abandoned, unverified tokens. |

---

## E.7 Concurrency Control Design

### 1. The Concurrency Problem
A core operational risk in blood banking is the double-allocation race condition:
Two administrative coordinators simultaneously attempt to reserve the same physical blood unit (e.g., Unit `BU-101`, O-Negative Red Blood Cells) for two competing hospital requests (Hospital `A` and Hospital `B`). 

Without rigorous isolation and concurrency controls, both administrative sessions could read Unit `BU-101` in status `AVAILABLE`, generate reservation records, and issue the same physical unit to both hospitals. This results in fulfillment failure, logistical delays, and potential clinical emergencies.

```
       Timeline of an Uncontrolled Race Condition:

Admin 1 (Hospital A)                 Admin 2 (Hospital B)
       |                                    |
  [Query Unit 101]                     [Query Unit 101]
  State: AVAILABLE                     State: AVAILABLE
       |                                    |
  [Create Reservation A]               [Create Reservation B]
       |                                    |
  [Update Unit 101 -> RESERVED]        [Update Unit 101 -> RESERVED]
       |                                    |
  * SUCCESS *                          * SILENT OVERWRITE *
       \                                    /
        Double Allocation of Same Physical Unit!
```

---

### 2. Multi-Layered Defense Architecture

LifeLink prevents this concurrency hazard through a seven-layer defensive architecture combining database-level row locks, state machine checks, and partial unique constraints:

```
+-----------------------------------------------------------------------------------+
| LAYER 1: Spring Service Transaction Boundary                                      |
| Isolation Level: READ_COMMITTED                                                  |
+-----------------------------------------------------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| LAYER 2: Explicit Pessimistic Row Lock (SELECT ... FOR UPDATE)                   |
| Obtains an exclusive write lock on blood_unit; concurrent transactions wait       |
+-----------------------------------------------------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| LAYER 3: Defensive Status Re-Check                                                |
| Confirms status is still AVAILABLE; throws ConflictException if not              |
+-----------------------------------------------------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| LAYER 4: State Machine Transition (UPDATE blood_unit SET status = 'RESERVED')     |
| Occurs atomically under the held row lock                                         |
+-----------------------------------------------------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| LAYER 5: Reservation Ledger Insertion (INSERT into blood_reservation)             |
| Records allocation to the target blood_request_item                               |
+-----------------------------------------------------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| LAYER 6: Database Kernel Safety Net (Partial Unique Index)                        |
| Unique on (blood_unit_id) WHERE status = 'ACTIVE' blocks duplicate reservations   |
+-----------------------------------------------------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
| LAYER 7: Transaction Commit & Lock Release                                        |
| Second transaction wakes up, re-checks row, sees RESERVED, and fails gracefully   |
+-----------------------------------------------------------------------------------+
```

1. **Application Transaction Layer:**
   * Business service operations are wrapped in declarative transactions using the default `READ_COMMITTED` isolation level. This prevents dirty reads without the serialization failure overhead of `SERIALIZABLE` mode.
2. **Pessimistic Row-Level Lock:**
   * When fetching a blood unit to reserve, the query uses a pessimistic write lock (equivalent to Spring Data JPA's `@Lock(LockModeType.PESSIMISTIC_WRITE)`).
   * This places an exclusive write lock on the target `blood_unit` row in PostgreSQL. Any concurrent transaction attempting to read the same row with a lock is blocked until the first transaction completes.
3. **Defensive Status Re-Check:**
   * After acquiring the row lock, the application re-verifies that the unit's `status` attribute is still strictly `AVAILABLE`. If another process modified the unit before the lock was granted, the application aborts and throws a `ConflictException`.
4. **State Machine Transition:**
   * Within the protected transaction, the unit's status is updated to `RESERVED` and `updated_at` is updated to the current timestamp.
5. **Reservation Record Creation:**
   * A new row is inserted into `blood_reservation`, linking the `blood_unit_id`, `request_item_id`, administrative actor ID, and setting `status = 'ACTIVE'`.
6. **Database Kernel Safety Net:**
   * As an ultimate fail-safe, the database enforces the partial unique index on `blood_reservation(blood_unit_id) WHERE status = 'ACTIVE'`. Even if an application bug bypassed the lock or status checks, PostgreSQL will reject any duplicate active reservation at the storage engine level with a unique constraint violation.
7. **Commit & Lock Release:**
   * The transaction commits, releasing the row lock on `blood_unit`. A waiting concurrent transaction now unblocks, reads the row, finds `status = 'RESERVED'`, fails the status check, and returns a clear conflict response.

---

### 3. Step-by-Step Reservation Flow

When an administrator allocates inventory to a hospital request, the system processes each unit sequentially through the following workflow:

```
[Start Reservation Flow]
         |
         v
[Begin Transaction] 
         |
         v
[Lock blood_unit via Pessimistic Write Lock]
         |
         +-----> (Unit missing or status != AVAILABLE?) ----> [Rollback & Throw ConflictException]
         |
         v (Status verified as AVAILABLE)
[Update blood_unit: SET status = 'RESERVED', updated_at = now()]
         |
         v
[Insert into blood_reservation: status = 'ACTIVE', reserved_at = now()]
         |
         +-----> (Constraint Violation on Partial Unique Index?) ----> [Rollback & Abort]
         |
         v
[Increment blood_request_item: quantity_fulfilled]
         |
         v
[Log to audit_log: action = 'UNIT_RESERVED']
         |
         v
[Commit Transaction]
         |
         v
[Release Row Locks]
         |
         v
[Return Success Response]
```

1. **Initiate Allocation:** The coordinator selects target units for an approved `blood_request_item`.
2. **Atomic Unit Reservation:** For each chosen unit, inside an isolated transaction:
   * Acquire a pessimistic write lock on the `blood_unit` record where `id = targetUnitId`.
   * Verify the unit exists and its status is `AVAILABLE`. If unavailable, abort the unit reservation and return an error.
   * Update the unit's `status` to `RESERVED` and set `updated_at` to the current UTC timestamp.
   * Insert a new record into `blood_reservation` with `status = 'ACTIVE'`.
   * Increment `quantity_fulfilled` on the parent `blood_request_item`.
   * Append an entry to `audit_log` capturing the reservation event, previous status, and user ID.
3. **Commit Transaction:** The transaction commits, finalizing the reservation and releasing all held locks.
4. **Update Request Status:** If all line items are fulfilled, the parent `blood_request` status transitions to `FULFILLED` (or `PARTIALLY_APPROVED` if allocations remain pending).

---

### 4. Idempotent Scheduled Background Jobs

#### A. Automated Nightly Unit Expiration Job
* **Execution Interval:** Nightly at 00:01 UTC.
* **Objective:** Transitions blood units that have reached or passed their expiration date to `EXPIRED`.
* **Idempotency Design:**
  * Targets only units with `expiry_date < CURRENT_DATE` and `status IN ('QUARANTINED', 'AVAILABLE')`.
  * Units already marked `EXPIRED`, `ISSUED`, or `DISCARDED` are ignored.
  * Supported by the partial index `idx_unit_expiry`, allowing PostgreSQL to identify qualifying units without scanning the entire table.
  * Can run multiple times without causing redundant updates, unintended state transitions, or deadlocks.
  * For each transitioned unit, the job logs the change in `audit_log` and generates an administrative `EXPIRY` notification.

#### B. Automated Inventory Low-Stock Monitoring Job
* **Execution Interval:** Hourly (or triggered post-fulfillment).
* **Objective:** Compares available blood product counts against defined `stock_threshold` minimums and issues administrative alerts for deficits.
* **Idempotency & Anti-Spam Design:**
  * Aggregates current available stock by `(blood_group, rh_factor, component_type)` where `status = 'AVAILABLE'`.
  * Compares each total against the `minimum_units` configured in `stock_threshold`.
  * **Duplicate Alert Suppression:** Before creating a new `LOW_STOCK` notification, the job checks whether an unread (`is_read = false`) notification of type `LOW_STOCK` already exists for that specific blood group and component.
  * If an unread alert exists, new notification creation is suppressed. This prevents flooding the inbox during prolonged supply deficits while still raising alerts as soon as a new threshold breach occurs.

---

## E.8 Data Type Conventions

The table below outlines the architectural data type standards applied across all 17 entities in the LifeLink database design.

| Logical Domain | Selected PostgreSQL Type | Storage Footprint | Standard Justification & Usage Rules |
| :--- | :--- | :--- | :--- |
| **Primary Keys (Surrogate)** | `UUID` | 16 bytes | 128-bit Universally Unique Identifiers (v4). Generated client-side via Java (`UUID.randomUUID()`) or server-side via `gen_random_uuid()`. Eliminates ID enumeration risks, prevents cross-node key collisions, and decouples ID generation from commit order. |
| **Foreign Keys** | `UUID` | 16 bytes | Must strictly mirror the target primary key type. |
| **Date & Time (Chronological)** | `TIMESTAMPTZ` | 8 bytes | `TIMESTAMP WITH TIME ZONE` stored in UTC. All server sessions and database connections enforce UTC. Guarantees temporal consistency across time zones. Plain `TIMESTAMP` without time zone is prohibited. |
| **Calendar Dates (Date Only)** | `DATE` | 4 bytes | Used strictly for calendar dates lacking a time component: `date_of_birth`, `collection_date`, `expiry_date`, and `scheduled_date`. |
| **Categorical & State Fields** | `VARCHAR(20)` / `VARCHAR(30)` + `CHECK` | Variable | Text constrained by explicit database `CHECK` expressions. Preferred over PostgreSQL native `ENUM` types because check constraints can be added or adjusted within transactional Flyway migrations without requiring global table-level locks. |
| **Identifiers & Tokens** | `VARCHAR(64)` | 64 bytes | Standard format for SHA-256 hex digests (used for `token_hash` across auth and verification tables). |
| **General Text & Names** | `VARCHAR(100)` / `VARCHAR(255)` | Variable | Bounded variable-length text for names, emails, addresses, and titles. |
| **Unbounded Free Text** | `TEXT` | Variable | Used for clinical observations, triage notes, deferral justifications, and audit messages. |
| **Clinical Vital Metrics** | `DECIMAL(4,1)` / `DECIMAL(5,1)` | Fixed-point numeric | Used for physiological measurements (e.g., hemoglobin `DECIMAL(4,1)`, weight `DECIMAL(5,1)`). Avoids IEEE floating-point rounding errors. |
| **Quantities & Volumes** | `INT` | 4 bytes | Standard 32-bit integer for unit counts, vital rates (pulse, blood pressure), and physical liquid volumes in milliliters (`volume_ml`). Accommodates all standard operational ranges. |
| **State Flags & Switches** | `BOOLEAN` | 1 byte | Expresses binary states (`email_verified`, `is_read`, `revoked`). Must include an explicit `DEFAULT` (`false`) and `NOT NULL` constraint to prevent ambiguous three-valued logic. |
| **Forensic Audit Snapshots** | `JSONB` | Variable binary | Deconstructed, binary-encoded JSON representation for `old_value` and `new_value` snapshots in `audit_log`. Enables indexable, schema-flexible storage of record state changes. |

---

### Architectural Review Sign-Off
* **Database Architect:** Senior Database Architect, LifeLink Systems
* **Status:** Complete Architecture Review & Schema Specification
* **Implementation Target:** PostgreSQL 15+ Enterprise Engine via Flyway Baseline Migrations
* **Design Verdict:** Approved for Production Migration Construction

---

# SECTION F: RISK ANALYSIS

## Comprehensive Risk Register

The following risk register identifies, assesses, and provides actionable mitigation strategies for 25 technical, security, scope, deployment, and data integrity risks associated with the engineering lifecycle of the **LifeLink Blood Bank & Donor Management System**.

| ID | Category | Risk Description | Impact | Probability | Mitigation Strategy |
|:---|:---|:---|:---:|:---:|:---|
| **TR-01** | Technical | **JWT Implementation Complexity**: Difficulty managing stateless access tokens, refresh token rotation, blacklisting/revocation upon logout, and clock skew synchronization. | H | M | Adopt established standard patterns (e.g., RFC 7519, RFC 6749). Implement database/in-memory refresh token tracking with explicit revocation flags. Maintain short-lived access tokens (15 minutes). Test rotation edge cases using comprehensive automated unit and integration suites. |
| **TR-02** | Technical | **Concurrency Bugs in Blood Unit Reservation**: Race conditions occurring when concurrent hospital requests or parallel threads attempt to reserve the exact same inventory unit. | H | M | Enforce pessimistic row-level locking (`SELECT ... FOR UPDATE`) in the reservation service. Add a partial unique database index on active reservation states, and validate thread safety via multi-threaded integration tests (`CountDownLatch`). |
| **TR-03** | Technical | **N+1 Query Problems Degrading Performance**: JPA lazy loading cascades in nested relationships (e.g., Donations with Screenings, Requests with Units) generating hundreds of queries per page. | M | H | Utilize `@EntityGraph` and explicit `JOIN FETCH` queries for complex aggregations. Leverage lightweight DTO projections for read-heavy endpoints. Continuously monitor query metrics during development using Hibernate statistics and query-count assertions. |
| **TR-04** | Technical | **PostgreSQL Connection Pool Exhaustion on Free-Tier Hosting**: Limited connection limits (e.g., 20 max connections on Render/Supabase) exhausted by unclosed or leaking connections under load. | H | M | Tune HikariCP pool sizing conservatively (maximum 3–5 active connections for free-tier deployments). Configure strict `connectionTimeout` (30s) and `leakDetectionThreshold` (2s). Avoid holding open connections across long-running external API calls. |
| **TR-05** | Technical | **Spring Security Configuration Complexity**: Misconfigured filter chains or ambiguous authorization rules leading to unintended endpoint exposure or premature rejection of legitimate requests. | M | H | Build security configurations incrementally per stage. Employ method-level security with `@PreAuthorize` annotations alongside path matchers. Write targeted security slice tests (`MockMvc` with `@WithMockUser`) for every endpoint rule. |
| **TR-06** | Technical | **Flyway Migration Ordering and Rollback Issues**: Out-of-order schema migrations or accidental edits to previously applied migration files breaking continuous integration and database consistency. | M | L | Enforce strict forward-only version numbering (`V001__`, `V002__`). Never alter an already committed or applied migration script; always author a compensating forward migration script. Validate migration chains against clean test databases during build pipelines. |
| **TR-07** | Technical | **CORS and Cookie Issues Between Decoupled Frontend/Backend Domains**: Cross-origin requests rejecting refresh token cookies or preflight `OPTIONS` requests failing across independent hostnames. | H | H | Establish and verify CORS configuration early in the architecture stage. Configure explicit allowed origins (no wildcard `*` with credentials). Ensure cookies enforce `SameSite=None`, `Secure`, and `HttpOnly` attributes for cross-origin production topologies, or use a reverse proxy during local development. |
| **TR-08** | Technical | **React State Management Complexity Across Roles**: Complex synchronization of authentication state, role-dependent views, and cached entity lists causing UI inconsistencies or unnecessary re-renders. | M | M | Keep component state local where possible. Limit React Context strictly to global session authentication and identity state. Decompose pages into modular, composable components to eliminate deep prop drilling. |
| **SR-01** | Security | **Access Token Theft via Cross-Site Scripting (XSS)**: Malicious scripts executing in the browser DOM to extract authentication credentials from storage. | H | L | Restrict access token lifespan to a maximum of 15 minutes. Never store sensitive tokens in `localStorage` or `sessionStorage`. Store refresh tokens exclusively in `HttpOnly`, `SameSite=Strict/None`, `Secure` cookies. Enforce strict Content Security Policy (CSP) headers and DOM sanitization. |
| **SR-02** | Security | **Privilege Escalation Through Role Tampering**: A compromised client altering payload claims or manipulating frontend state to invoke administrative endpoints (e.g., Blood Unit Release, Hospital Approval). | H | L | Re-verify user identity and authoritative roles directly from the database or cryptographically signed JWT claims on every single request. Never rely on frontend assertions. Protect service layers with granular `@PreAuthorize("hasRole('ADMIN')")` checks. |
| **SR-03** | Security | **SQL/JPQL Injection via Dynamic Queries**: Improperly concatenated native SQL or JPQL query strings allowing attackers to bypass authentication or extract sensitive tables. | H | L | Prohibit all string concatenation in query construction. Utilize Spring Data JPA repository methods, Criteria API, or strictly parameterized queries with bound variables exclusively. Conduct mandatory code reviews and static analysis security scans. |
| **SR-04** | Security | **Sensitive Medical Data Leaked in Logs or Error Responses**: Internal server exceptions or donor screening questions (e.g., infectious disease markers, medical flags) exposed in tracebacks or standard application logs. | H | M | Implement a global exception handler (`@ControllerAdvice`) returning sanitized, standardized error DTOs without stack traces. Configure structured logging filters (e.g., Logback masking) to strip PII and health-related fields from log outputs. Audit log entries regularly. |
| **SR-05** | Security | **Insecure Default Administrator Credentials in Production**: Hardcoded default administrative usernames and passwords left unchanged upon initial deployment. | H | M | Externalize system bootstrapping. Seed the root administrative account dynamically using high-entropy random secrets injected through environment variables. Enforce mandatory password rotation upon the administrator's initial login. |
| **SC-01** | Scope | **Feature Creep Beyond v1.0 Requirements**: Introducing speculative features (e.g., real-time GPS fleet tracking, payment processing, donor reward stores) that jeopardize core project deadlines. | M | H | Enforce strict adherence to the approved Stage Plan and SRS baseline. Immediately route all new feature suggestions into an explicit "v2.0 Backlog" document. Reject any unapproved additions that do not serve core blood bank management workflows. |
| **SC-02** | Scope | **Underestimating Frontend Development Effort**: UI layout, form validation, responsiveness, and state synchronization taking significantly longer than initially budgeted. | M | H | Maintain realistic buffer allocations for frontend polish. Build a modular, reusable UI design system (buttons, modals, form controls, tables) early. Commence frontend foundation work early (Stage 10) immediately following core auth and API stabilization. |
| **SC-03** | Scope | **Integration Testing Time Exceeding Estimates**: Postponing end-to-end integration tests until the end of the project, creating an overwhelming bottleneck of defects. | M | M | Adopt continuous testing at each stage boundary. Validate endpoints using automated Postman collections and MockMvc integration tests concurrently with feature development, rather than deferring all verification to Stage 15. |
| **SC-04** | Scope | **Documentation Overhead Consuming Development Time**: Drafting architectural diagrams, manuals, and API specifications at the end of the project causing deadline compression. | L | M | Document incrementally alongside code authoring. Leverage auto-generated OpenAPI/Swagger specifications for endpoints, maintain stage README summaries, and batch only executive presentations and synthesis into Stage 17. |
| **DR-01** | Deployment | **Free-Tier Cold Starts Causing Poor User Experience**: Backend instances on free PaaS tiers (e.g., Render) spinning down after inactivity, causing 30–60 second latency on first request. | M | H | Document cold-start behavior clearly in the user guide and project documentation. Configure scheduled synthetic health-check pings (e.g., via uptime monitors) to keep the instance warm during demo windows. Add frontend loading spinners with explanatory hints. |
| **DR-02** | Deployment | **Free-Tier Database Storage Limits**: Managed database tiers imposing strict 500 MB – 1 GB storage caps, which could fail under heavy logging or unconstrained uploads. | M | M | Use bounded synthetic seed datasets for demonstrations. Implement scheduled purge tasks to clean expired refresh tokens and aged non-critical audit records. Avoid storing binary files or images directly in database blobs. |
| **DR-03** | Deployment | **HTTPS Certificate and Domain Misconfiguration**: SSL/TLS certificate renewal errors or mixed-content warnings blocking browser communication to APIs. | M | M | Rely strictly on automated, platform-managed SSL/TLS certificates provided by modern hosting platforms (e.g., Vercel, Render). Audit all API endpoint URLs in frontend environment bundles to ensure consistent HTTPS schemas from day one. |
| **DR-04** | Deployment | **Environment Variable and Secrets Management Leaks**: Accidental commit of production database credentials, JWT secrets, or mail API keys to public source code repositories. | H | M | Enforce centralized platform secret managers (GitHub Secrets, Render Environment Variables). Provide `.env.example` templates containing dummy references only. Add strict `.gitignore` rules and run automated pre-commit secret scanners. |
| **DI-01** | Data Integrity | **Double Reservation of the Same Blood Unit**: Concurrent requests or overlapping reservation windows claiming the same inventory unit for multiple distinct hospitals. | H | M | Implement a robust "triple defense" strategy: (1) Row-level database locking via `PESSIMISTIC_WRITE` on candidate units; (2) Status validation checks prior to transition; and (3) A partial unique index on the database table enforcing that each unit ID can only have one active `RESERVED` record. |
| **DI-02** | Data Integrity | **Inventory Count Drift from Actual Unit Records**: Stored denormalized inventory counters becoming out of sync with actual physical unit records due to partial transaction failures. | H | L | Never store mutable, denormalized aggregate unit totals. Always compute live available inventory dynamically using relational queries (`COUNT(*) WHERE status = 'TESTED_SAFE'`) grouped by blood group and component type. |
| **DI-03** | Data Integrity | **Orphaned Blood Unit Reservations**: Reserved units remaining indefinitely locked because an emergency request was abandoned, canceled verbally, or never formally issued. | M | M | Design an administrative dashboard view highlighting aging reservations. Provide an explicit manual cancellation and unreserve workflow. Schedule automated expiry scans to release reserved units back to available inventory after a predefined timeout. |
| **DI-04** | Data Integrity | **Race Conditions in Status Transitions**: An automated daily background job marking an expired blood unit as `EXPIRED` while an administrator or hospital is simultaneously reserving it. | H | L | Enforce transaction boundaries with row-level locks on both the automated scheduled job and the reservation service. Re-validate unit status (`status == 'TESTED_SAFE'` and `expiry_date > CURRENT_DATE`) immediately after obtaining the row lock. |

---

# SECTION G: DEVELOPMENT STRATEGY

## G.1 Development Approach

The LifeLink system employs a disciplined, structured engineering methodology to ensure production readiness, zero data anomalies, and predictable execution.

*   **Stage-Gated Development**: The project is partitioned into 18 discrete stages (Stage 0 through Stage 17). Each stage acts as a complete, testable increment with explicit entry and exit criteria. Work on a subsequent stage commences only after formal validation of the preceding stage.
*   **Backend-First Architecture**: Core database schemas, domain entities, transaction boundaries, and REST APIs are designed, implemented, and stabilized first (Stages 3–9). The backend is thoroughly validated via Swagger UI, MockMvc integration suites, and Postman before developing client interfaces.
*   **API-First Design**: OpenAPI (Swagger 3) documentation is defined alongside backend controller endpoints. This establishes an unambiguous contract for API payloads, error structures, status codes, and authorization rules, enabling seamless frontend development.
*   **Migration-Driven Database Schema**: Direct manual DDL execution on target databases is strictly prohibited. Every schema modification, table definition, index, and constraint is authored as a versioned Flyway migration script (`V001__...sql`). The entire relational database can be reproduced deterministically from scratch across any environment.
*   **Incremental Complexity**: Implementation proceeds from fundamental, low-risk modules (base configuration, security filters, donor CRUD) to complex, high-concurrency transactional workflows (concurrent blood reservations, row-level locks, scheduled reconciliation jobs).

## G.2 Git Branch Strategy

A predictable branching workflow ensures code stability, traceability, and clean version control throughout development.

```
[main] ─────────────────────────────────────────────● (v1.0.0 Release)
          \                                        /
[develop]  ●──────────●──────────●──────────●─────● (Integration)
            \        / \        / \        /
[feature]    ●──────●   ●──────●   ●──────●         (Stage Feature Branches)
          [Stage-03] [Stage-04] [Stage-05]
```

*   **`main` Branch**: Holds stable, production-ready code. Commits here represent deployed application milestones and are tagged with formal version releases.
*   **`develop` Branch**: The central integration branch. All stage branches merge into `develop` once they pass stage acceptance criteria and automated test suites.
*   **`feature/stage-XX-description` Branches**: Dedicated working branches created off `develop` for each specific stage (e.g., `feature/stage-04-auth-jwt`, `feature/stage-08-reservations`). No direct commits to `main` or `develop`.
*   **Branching Workflow**:
    1.  Branch from `develop`: `git checkout -b feature/stage-XX-<name> develop`
    2.  Implement the assigned stage deliverables.
    3.  Conduct comprehensive local unit/integration tests and self-review.
    4.  Merge into `develop` upon completing all stage validation criteria.
    5.  Periodically promote stable `develop` milestones to `main` for release builds.
*   **Commit Message Convention**:
    *   Format: `[Stage-XX] <Imperative verb> <brief description>`
    *   Examples:
        *   `[Stage-04] Implement JWT authentication filter and token revocation mechanism`
        *   `[Stage-08] Add pessimistic row-level locking for blood unit reservations`
        *   `[Stage-11] Build admin inventory monitoring table with pagination`
*   **Milestone Tagging**:
    *   Semantic version tags are applied to `develop`/`main` at key delivery boundaries:
        *   `v0.4.0`: Authentication, JWT, and RBAC operational.
        *   `v0.9.0`: Complete backend API and scheduled processing operational.
        *   `v0.14.0`: Full-stack integration and responsive client operational.
        *   `v1.0.0`: Production-hardened release with complete documentation and Docker orchestration.

## G.3 Testing Strategy by Stage

Testing is embedded directly into each individual development increment to catch regressions early and guarantee domain rule enforcement.

| Stage Range | Primary Testing Focus | Testing Approach & Tooling |
|:---|:---|:---|
| **Stage 3**<br>*(Foundation)* | System baseline, error contracts, infrastructure | Manual verification via Swagger UI; validation that Global Exception Handler returns structured RFC 7807/custom JSON; CORS headers validation across preflight requests. |
| **Stage 4**<br>*(Auth & RBAC)* | Token lifecycles, role authorization, security boundaries | Unit testing for JWT generator and parser; MockMvc slice tests for `/api/auth/**` endpoints; automated Postman collection verifying login, token refresh, role authorization, and revocation. |
| **Stage 5–6**<br>*(CRUD & Records)* | Business entity operations, domain rules, state changes | Service-layer unit tests using Mockito; MockMvc controller validation for input validations (`@Valid`); Postman collections testing donor eligibility validation and appointment schedules. |
| **Stage 7–8**<br>*(Inventory & Requests)* | Complex state transitions, stock allocation, concurrency safety | Spring Boot integration tests (`@SpringBootTest`); multi-threaded concurrency testing using `CountDownLatch` or `ExecutorService` to verify that concurrent reservations never double-book a unit; verification of partial unique DB index constraints. |
| **Stage 9**<br>*(Automation & Reports)* | Scheduled jobs, idempotent processing, analytical metrics | Unit and integration testing of scheduled tasks; manual trigger endpoints to verify idempotent execution of blood expiration rules; validation of aggregated reporting queries against known test datasets. |
| **Stage 10–13**<br>*(Frontend Layers)* | Client-side routing, protected navigation, state integrity | Component testing using React Testing Library for critical units (`ProtectedRoute`, `LoginForm`, `RequestForm`); end-to-end manual testing of role-based view isolation across Donor, Hospital, and Admin personas. |
| **Stage 14**<br>*(Integration)* | End-to-end user workflows, client-server handshake | Complete manual walkthrough of end-to-end user journeys (donor registration → appointment → donation → testing → release → hospital request → reservation → issuance); multi-browser and responsive layout testing. |
| **Stage 15**<br>*(Hardening)* | Security posture, system limits, query efficiency | Comprehensive test coverage analysis (aiming for >80% on core domain services); OWASP Top 10 security audit checklist; Hibernate query inspection to ensure zero N+1 queries in common workflows. |

## G.4 Code Quality Standards

*   **Style Guide**: Adherence to the Google Java Style Guide for all backend code. ESLint and Prettier configurations for all React frontend code.
*   **Naming Conventions**:
    *   **Java**: `camelCase` for variables and methods; `PascalCase` for classes, interfaces, and enums; `UPPER_SNAKE_CASE` for constants.
    *   **Database**: `snake_case` for all table names, column names, foreign keys, and indexes (e.g., `blood_unit`, `donor_id`, `idx_blood_unit_status`).
    *   **REST Endpoints**: Lowercase, hyphen-separated `kebab-case` with pluralized resource nouns (e.g., `/api/blood-units`, `/api/hospital-requests/{id}/reserve`).
    *   **React**: `PascalCase` for components and custom hooks (`BloodInventoryTable.jsx`, `useAuth.js`); `camelCase` for helper utilities and state variables.
*   **Commit Quality**: Atomic commits containing logically grouped changes. Clear references to the current stage ID in every commit header.
*   **Documentation Hygiene**:
    *   Javadoc on all public service interfaces, custom exceptions, and complex transactional domain logic.
    *   Self-documenting variable and method names preferred over redundant inline comments.
    *   README updated incrementally at the conclusion of each stage detailing newly introduced endpoints, configuration requirements, or schema changes.
*   **Zero Compiler Warnings**: The codebase must build cleanly with zero compiler warnings, zero linting errors, and no deprecated API usage without explicit justification.

## G.5 Stage Validation Methods

A stage is only marked as complete when all corresponding validation checks pass without exception.

| Stage | Target Milestone | Explicit Validation Method |
|:---:|:---|:---|
| **Stage 2** | Environment & Scaffolding | Spring Boot application boots cleanly; Swagger UI loads at `/swagger-ui.html`; Flyway initializes schema baseline without errors; PostgreSQL connectivity verified. |
| **Stage 3** | Backend Foundation | Global exception handler catches intentional exceptions and returns structured JSON; CORS preflight headers verified for frontend origins; `/api/actuator/health` returns HTTP 200 `UP`. |
| **Stage 4** | Auth, JWT & RBAC | Complete Postman sequence: register user → authenticate → receive tokens → access role-protected endpoint → refresh access token → logout → verify blacklisted refresh token cannot be reused. |
| **Stage 5** | Donor & Hospital Management | Complete CRUD operations executed via Swagger UI; hospital account verification workflow validated; verify unauthorized roles receive HTTP 403 Forbidden on management endpoints. |
| **Stage 6** | Appointment & Donation | Full appointment lifecycle verified in Postman (scheduled → completed/canceled); screening recording blocks ineligible donors based on hemoglobin/weight rules; donation record creates corresponding audit log. |
| **Stage 7** | Inventory & Release | Successful donation automatically instantiates quarantined blood unit; lab testing results update unit status; release review transitions unit to `TESTED_SAFE`; inventory aggregation returns exact counts. |
| **Stage 8** | Requests, Reservations & Issuance | Complete lifecycle verified: hospital creates request → admin searches compatible units → reservation acquires locks → unit is issued; multi-threaded execution test confirms partial unique index prevents double reservation. |
| **Stage 9** | Notifications, Expiry & Reports | Manual trigger of daily midnight batch job verifies expired units are marked `EXPIRED` and removed from inventory; notification records generated for expiring units; aggregation reports return accurate metrics. |
| **Stage 10** | React Foundation & Auth UI | User registration and login flows function smoothly in browser; JWT stored securely in memory/cookie; `ProtectedRoute` automatically redirects unauthenticated users; navbar updates dynamically based on user role. |
| **Stage 11** | Admin Dashboard | Admin portal renders all analytics widgets and inventory status charts; blood unit status transitions executable via UI; hospital verification modal functions; pagination and search filters operate cleanly. |
| **Stage 12** | Donor Dashboard | Authenticated donor can update profile details, view personal eligibility status, book and cancel blood donation appointments, and review past donation history. |
| **Stage 13** | Hospital Dashboard | Authenticated hospital can view profile verification status, browse compatible blood unit availability in real time, submit urgent blood requests, and track request fulfillment status. |
| **Stage 14** | Integration & Polish | Complete multi-role workflow executed entirely through browser UI from donor booking to unit issuance; layout verified on desktop, tablet, and mobile breakpoints; error toast notifications display user-friendly messages. |
| **Stage 15** | Testing & Security | Automated test suite execution completes with zero failures; code coverage report generated; security checklist completed; Hibernate query logging confirms absence of N+1 query patterns on primary views. |
| **Stage 16** | Docker & Deployment | Multi-container Docker Compose file launches backend, PostgreSQL, and frontend containers successfully; GitHub Actions CI pipeline passes all test steps; deployed staging instance accessible via valid HTTPS certificate. |

---

# SECTION H: FINAL MILESTONE TIMELINE

## H.1 Milestone Summary Table

The following schedule reflects the complete engineering investment required to deliver the LifeLink platform, structured across development and testing allocations.

| Stage | Name | Dev Days | Test Days | Total Days | Cumulative Days |
|:---:|:---|:---:|:---:|:---:|:---:|
| **0** | Requirement Analysis & Planning | 2.0 | 0.0 | 2.0 | 2.0 |
| **1** | SRS, Architecture & DB Design | 3.0 | 1.0 | 4.0 | 6.0 |
| **2** | Dev Environment & Scaffolding | 2.0 | 0.5 | 2.5 | 8.5 |
| **3** | Backend Foundation | 3.0 | 1.0 | 4.0 | 12.5 |
| **4** | Auth, JWT & RBAC | 5.0 | 2.0 | 7.0 | 19.5 |
| **5** | Donor & Hospital Management | 4.0 | 1.5 | 5.5 | 25.0 |
| **6** | Appointment & Donation | 4.5 | 1.5 | 6.0 | 31.0 |
| **7** | Inventory & Release | 4.5 | 1.5 | 6.0 | 37.0 |
| **8** | Requests, Reservations & Issuance | 6.0 | 2.0 | 8.0 | 45.0 |
| **9** | Notifications, Expiry & Reports | 3.5 | 1.5 | 5.0 | 50.0 |
| **10** | React Foundation & Auth UI | 5.0 | 1.0 | 6.0 | 56.0 |
| **11** | Admin Dashboard | 6.5 | 1.5 | 8.0 | 64.0 |
| **12** | Donor Dashboard | 3.0 | 1.0 | 4.0 | 68.0 |
| **13** | Hospital Dashboard | 3.0 | 1.0 | 4.0 | 72.0 |
| **14** | Integration & Polish | 3.5 | 2.0 | 5.5 | 77.5 |
| **15** | Testing & Security | 4.0 | 2.5 | 6.5 | 84.0 |
| **16** | Docker & Deployment | 3.5 | 1.5 | 5.0 | 89.0 |
| **17** | Documentation & Presentation | 4.0 | 0.0 | 4.0 | 93.0 |
| **—** | **TOTAL PROJECT ESTIMATE** | **70.0** | **23.0** | **93.0** | **—** |

## H.2 Critical Path Analysis

The theoretical dependency chain of the project is defined as follows:

```
S0 ➔ S1 ➔ S2 ➔ S3 ➔ S4 ➔ S5 ➔ S6 ➔ S7 ➔ S8 ➔ S9 ➔ S14 ➔ S15 ➔ S16 ➔ S17
                     │
                     └── (Theoretical Parallel Fork) ➔ S10 ➔ S11 ➔ S12 ➔ S13 ──┘
```

*   **Longest Sequential Dependency**: The backend engineering path (Stages 3 through 9) forms the unbroken backbone of the system. Inventory workflows (Stage 7) depend directly on donation records (Stage 6), which require donor records (Stage 5), all resting upon security and authentication (Stage 4). Full integration cannot proceed until this backbone is completely operational.
*   **Frontend Decoupling vs. Single-Developer Reality**: While frontend stages (Stages 10–13) could theoretically begin in parallel once Authentication (Stage 4) completes, client views require live backend API responses, DTO schemas, and realistic test data to build effectively. 
*   **Single-Developer Execution**: For an individual engineer or student developer, concurrent execution introduces context-switching penalties. Therefore, the realistic critical path is **strictly sequential**:
    $$\text{S0} \rightarrow \text{S1} \rightarrow \text{S2} \rightarrow \dots \rightarrow \text{S17} \approx 93 \text{ dedicated developer days}.$$

## H.3 Recommended Development Cadence

To translate 93 dedicated developer-days into a sustainable academic or solo-project calendar, the schedule assumes a consistent investment of **4–6 productive hours per day, 5–6 days per week** (averaging ~25–30 productive hours per week).

| Project Week | Stages Covered | Milestone & Engineering Focus |
|:---|:---|:---|
| **Weeks 1–2** | **S0 + S1** | **System Architecture & Planning**: Requirement specifications, relational schema normalization, entity modeling, and architecture design documents. |
| **Week 3** | **S2 + S3** | **Core Infrastructure**: Project scaffolding, Dockerized local PostgreSQL, Flyway migration setup, global exception handling, and CORS filters. |
| **Weeks 4–5** | **S4** | **Security & Identity**: Spring Security configuration, JWT issuance/validation filter chain, refresh token rotation, and role-based access control. |
| **Week 6** | **S5** | **User Management**: Donor profile lifecycle, hospital account registration, administrator verification workflows, and authorization rules. |
| **Weeks 7–8** | **S6** | **Donation Lifecycle**: Appointment scheduling, cancellation rules, donor pre-screening validation, and blood collection recording. |
| **Weeks 8–9** | **S7** | **Inventory Management**: Blood unit instantiation, laboratory testing updates, quarantined-to-safe release workflows, and dynamic inventory queries. |
| **Weeks 9–11** | **S8** | **Reservations & Issuance**: Hospital request handling, blood compatibility matching, row-level locking during reservation, and physical unit issuance. |
| **Weeks 11–12** | **S9** | **Automation & Analytics**: Automated midnight expiration batch jobs, inventory threshold notifications, and analytical report aggregation. |
| **Weeks 12–13** | **S10** | **Frontend Baseline**: React application scaffolding, Axios interceptor configuration, JWT token management, and role-based route guards. |
| **Weeks 14–15** | **S11** | **Admin Portal**: Administrative control center, inventory data grids, hospital approval interfaces, analytics visualizations, and user management tables. |
| **Week 16** | **S12 + S13** | **Donor & Hospital Portals**: Donor appointment scheduling and history; hospital blood request submission and order tracking interfaces. |
| **Week 17** | **S14** | **System Integration**: End-to-end browser walkthroughs, client-server data synchronization, responsive UI testing, and toast notification polish. |
| **Week 18** | **S15** | **Hardening & Quality Assurance**: Comprehensive automated test suite expansion, static code analysis, security auditing, and N+1 query elimination. |
| **Week 19** | **S16** | **Containerization & Deployment**: Multi-stage Docker packaging, docker-compose orchestration, CI/CD pipeline execution, and cloud deployment with HTTPS. |
| **Week 20** | **S17** | **Documentation & Final Delivery**: Final architecture documentation, Swagger export, user manuals, presentation slides, and demonstration video. |

*Total Timeline: **20 Weeks (~5 Months)** at a sustainable, professional development cadence.*

### Formal Review Checkpoints

1.  **Checkpoint 1 (End of Week 2 / Stage 1)**: *Architecture & Schema Review* — Ensure database normalization, foreign keys, unique constraints, and API contracts are fully validated before writing application code.
2.  **Checkpoint 2 (End of Week 5 / Stage 4)**: *Security Foundation Review* — Audit JWT lifecycle, token storage strategy, role authorization boundaries, and password hashing implementations.
3.  **Checkpoint 3 (End of Week 12 / Stage 9)**: *Backend Completion Review* — Execute end-to-end API verification via Swagger and Postman; confirm zero data integrity anomalies before starting frontend construction.
4.  **Checkpoint 4 (End of Week 16 / Stage 13)**: *Frontend Surface Review* — Walk through all three role dashboards (Admin, Donor, Hospital) to verify UX consistency, form validation, and state synchronization.
5.  **Checkpoint 5 (End of Week 19 / Stage 16)**: *Production Readiness Review* — Validate cloud deployment over HTTPS, verify container health checks, and confirm automated migration execution on live databases.

## H.4 Global Definition of Done (DoD)

To ensure consistent quality across every stage of the project, a stage is considered **Done** if and only if it satisfies all 10 criteria below:

1.  **Task Completeness**: Every feature, schema migration, and service method defined in the stage specification is fully implemented.
2.  **Test Suite Passing**: All unit, slice, and integration tests applicable to the stage pass with zero failures and zero skipped assertions.
3.  **Clean Compilation**: Backend and frontend code compiles with zero errors, zero warnings, and zero linting violations.
4.  **Code Style Compliance**: Code strictly adheres to established style standards (Google Java Style Guide and frontend ESLint/Prettier rules).
5.  **Stage Acceptance Criteria**: All explicit domain verification requirements outlined in the Stage Validation Methods table are demonstrated and verified.
6.  **Contract Documentation**: All newly introduced or modified REST endpoints are fully documented in OpenAPI/Swagger with explicit request/response schemas and HTTP error codes.
7.  **Atomic Git Commits**: Work is committed to the designated stage feature branch using the standard `[Stage-XX]` commit message format.
8.  **Clean Integration Merge**: The stage feature branch is successfully peer-reviewed/self-reviewed and merged into the `develop` integration branch without merge conflicts.
9.  **Documentation Synchronization**: The project `README.md` and associated environment configurations are updated with newly introduced features, setup steps, or environment keys.
10. **Zero Critical Defects**: No open critical, high-severity, or security-blocking defects remain in the working branch; any minor non-blocking edge cases are cataloged in an explicit known issues tracker.


---

# STAGE 0 APPROVAL & SIGN-OFF

> [!IMPORTANT]
> **Stage 0 Review Checkpoint**  
> In accordance with the project execution guidelines, implementation code will not begin until you review and explicitly approve this implementation plan.

### Review Checklist for Approval:
1. **Requirements Scope:** Are all required functional modules (17 modules) and workflows (5 core workflows) appropriately captured?
2. **Stage Granularity:** Is the 18-stage sequence (Stage 0 to Stage 17) clear, logical, and appropriately dependency-mapped?
3. **Database Architecture:** Does the 17-entity schema design (including the added email_verification_token) and the concurrency strategy (row-level locking with SELECT FOR UPDATE + partial unique index) meet all data integrity requirements?
4. **Technology Stack:** Are Java 21 LTS, Spring Boot 3.4.x, Spring Security 6.4.x, PostgreSQL 16, Vite + React 18, and the rest of the pinned dependency matrix approved?
5. **Timeline & Cadence:** Is the ~93 developer-day roadmap (~20 calendar weeks) realistic and aligned with your internship schedule?

**Please provide your feedback, adjustments, or explicit approval to proceed to Stage 1: SRS, Architecture & Database Design Finalization.**
