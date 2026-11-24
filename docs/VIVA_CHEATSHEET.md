# LifeLink — Technical Interview & Viva Voce Q&A Cheatsheet

This cheatsheet equips you with high-scoring, technically precise answers for project evaluations, academic viva voce examinations, and senior full-stack software engineering interviews.

---

### Section 1: Architecture & System Design

#### Q1. Why did you choose a Modular Monolithic architecture instead of Microservices?
> **Answer:** For a regional blood transfusion system, data consistency and transactional integrity are paramount. A modular monolith provides:
> 1. **Atomic ACID guarantees** across multi-table updates (e.g., phlebotomy collection updating donor statistics and creating quarantined inventory in a single atomic transaction).
> 2. **Zero distributed transaction complexity** (avoiding Two-Phase Commit or Sagas across network boundaries).
> 3. **Sub-millisecond internal service communication** without network latency or serialization overhead.
> 4. Clean package boundaries (`auth`, `donor`, `hospital`, `inventory`, `request`, `notification`) ensure that if scaling demands require it in the future, modules can be extracted into microservices without architectural friction.

#### Q2. Explain the layered design pattern used in the Spring Boot backend.
> **Answer:** We adhere to the standard enterprise four-tier pattern:
> - **Presentation Layer (`@RestController`):** Handles HTTP deserialization, payload validation (`@Valid`), role-based authorization (`@PreAuthorize`), and returns standard `ApiResponse<T>` envelopes.
> - **Business Logic Layer (`@Service`):** Orchestrates business invariants (56-day rest window, medical screening vitals, FEFO unit selection, and state transitions) inside `@Transactional` boundaries.
> - **Data Access Layer (`@Repository`):** Spring Data JPA interfaces encapsulating JPQL, locking queries (`@Lock`), and database interactions.
> - **Domain / Persistence Layer (`@Entity`):** Relational entities mapped to PostgreSQL tables inheriting auditing timestamps from `BaseEntity`.

---

### Section 2: Concurrency, Locking & Database Engineering

#### Q3. Why did you use Pessimistic Locking over Optimistic Locking for unit reservation?
> **Answer:** In blood banking, emergency requisitions for rare blood types (e.g., O-Negative RBCs) involve extreme write contention during major disasters or trauma events.
> - **Optimistic Locking (`@Version`)** detects conflicts after the fact, causing transactions to roll back and throw `OptimisticLockException`. Under high contention, this forces client retries, degrades user experience, and risks delayed emergency dispatches.
> - **Pessimistic Locking (`@Lock(LockModeType.PESSIMISTIC_WRITE)`)** issues a SQL `SELECT ... FOR UPDATE` directly against the database rows, serializing access at the row level. The first arriving request locks the unit, inspects status, marks it `RESERVED`, and commits. Competing threads wait their turn, immediately seeing that the unit is no longer `AVAILABLE`, and proceed to the next unit or report stock depletion cleanly without rollbacks.

#### Q4. What is the purpose of the partial unique index `idx_active_unit_reservation`?
> **Answer:** Even with pessimistic locking in application code, a software bug or direct database write could theoretically create concurrent reservations for the same unit.
> We implemented a PostgreSQL partial unique index:
> ```sql
> CREATE UNIQUE INDEX idx_active_unit_reservation 
> ON blood_reservation (blood_unit_id) 
> WHERE status = 'ACTIVE';
> ```
> This enforces that a single physical blood unit can have at most **one** reservation in `ACTIVE` status across the entire database. If a reservation is `CANCELLED` or `ISSUED`, the index condition no longer applies, allowing historical tracking while guaranteeing zero simultaneous double-reservations.

#### Q5. How does the First-Expired, First-Out (FEFO) algorithm work in LifeLink?
> **Answer:** Blood products are perishable biological assets with finite shelf lives (e.g., Platelets expire in 5 days, RBCs in 42 days).
> Rather than arbitrary FIFO (First-In, First-Out), LifeLink sorts available units by `expiryDate ASC`:
> ```java
> @Query("SELECT u FROM BloodUnit u WHERE u.status = 'AVAILABLE' ... ORDER BY u.expiryDate ASC")
> ```
> When reserving units for hospital requisitions, the system automatically matches units closest to expiration first, minimizing wastage and clinical discarding.

#### Q6. What is the role of Flyway in LifeLink?
> **Answer:** Flyway manages database schema evolution as code. Rather than relying on Hibernate `ddl-auto: update` (which is dangerous in production and cannot handle complex constraints or index alterations), Flyway applies version-controlled SQL scripts (`V1__initial_schema.sql`) on startup. It maintains a `flyway_schema_history` table, guaranteeing reproducible, immutable schema states across dev, staging, and production environments.

---

### Section 3: Authentication, Security & Cryptography

#### Q7. Describe your JWT authentication and refresh token rotation architecture.
> **Answer:** We implemented a dual-token stateless architecture:
> 1. **Access Token:** Short-lived (15 minutes), signed using HMAC-SHA256 with a 256-bit secret key. It carries user ID, email, and role claims.
> 2. **Refresh Token:** Long-lived (7 days), stored in the database.
> 3. **Security Measures:**
>    - Refresh tokens are hashed using SHA-256 before storage in the database to prevent token theft in the event of a database dump.
>    - Refresh token rotation issues a new refresh token upon every refresh request and invalidates the previous one.
>    - Logout immediately deletes the refresh token record from the database, preventing replay attacks.

#### Q8. How does the frontend handle token expiration without logging the user out?
> **Answer:** An Axios response interceptor intercepts any HTTP `401 Unauthorized` response.
> If a refresh is not already in progress, it queues pending requests, reads the `refreshToken` from storage, and calls `/api/v1/auth/refresh`.
> Upon receiving a new access token, it updates `localStorage`, reconfigures Axios default headers, and replays all queued requests seamlessly. If the refresh token itself is expired or revoked, it clears storage and redirects to `/login`.

#### Q9. Why is BCrypt used for password storage, and what is the cost factor?
> **Answer:** BCrypt is an adaptive cryptographic hash function based on the Blowfish cipher. It incorporates a random salt to prevent rainbow table attacks and features a configurable cost/work factor. LifeLink uses a cost factor of `12` ($2^{12} = 4,096$ iterations), making brute-force and dictionary attacks computationally infeasible while taking only ~150ms per login on modern server hardware.

---

### Section 4: Clinical Business Logic & Medical Rules

#### Q10. How is donor eligibility enforced (the 56-day rest window)?
> **Answer:** Red blood cell replenishment takes approximately 6 to 8 weeks. LifeLink enforces a mandatory 56-day rest interval:
> ```java
> long daysSinceLast = ChronoUnit.DAYS.between(donor.getLastDonationDate(), LocalDate.now());
> if (daysSinceLast < 56) {
>     return new DonorEligibilityResponse(false, 56 - daysSinceLast, nextDate, "Rest period active");
> }
> ```
> Donors within the rest window cannot submit appointment requests, and medical officers cannot log phlebotomy collections for them.

#### Q11. What physiological criteria are validated during pre-donation screening?
> **Answer:** In `DonationScreening`, a medical officer records:
> - **Hemoglobin Level:** Must be $\ge 12.5\text{ g/dL}$ (checked via `chk_screening_hemoglobin`).
> - **Blood Pressure:** Systolic must be between 70–220 mmHg, Diastolic between 40–140 mmHg.
> - **Pulse Rate:** Between 40–180 bpm.
> - **Weight:** Must be $> 50.0\text{ kg}$ to prevent hypovolemic reactions.
> - **Body Temperature:** Between $34.0^\circ\text{C}$ and $42.0^\circ\text{C}$ (ensuring absence of fever/infection).
> If any test fails, the screening outcome is marked `FAIL` or `DEFERRED`, which strictly blocks phlebotomy collection.

#### Q12. Explain the lifecycle states of a physical blood unit.
> **Answer:** A unit transitions through the following finite state machine:
> 1. `QUARANTINED`: Created immediately upon donation. Stored in quarantine refrigeration awaiting serology clearance.
> 2. `AVAILABLE`: Released by an authorized lab reviewer after passing testing for HIV, Hepatitis B/C, Syphilis, and Malaria.
> 3. `RESERVED`: Claimed atomically via pessimistic lock for an approved hospital requisition item.
> 4. `ISSUED`: Dispatched to a healthcare facility for a specific patient reference / MRN.
> 5. `EXPIRED`: Auto-transitioned by the nightly background scheduler if current date exceeds product shelf-life.
> 6. `DISCARDED`: Manually discarded due to contamination or failed screening with mandatory audit notes.

---

### Section 5: Testing & Reliability

#### Q13. How did you test concurrency and race conditions?
> **Answer:** We built a dedicated multi-threaded test in `PessimisticLockingConcurrencyTest.java`:
> - Used `Executors.newFixedThreadPool(10)` and a `CountDownLatch(1)` to hold 10 worker threads simultaneously at the starting line.
> - When released, all 10 threads attempted to reserve the **single remaining unit** of rare AB- Cryoprecipitate.
> - The test asserted that exactly **1 thread succeeded** (`successCounter == 1`), **9 threads caught `BadRequestException`** ("Insufficient inventory"), and the database state showed exactly 1 active reservation with status `RESERVED`.

#### Q14. What automated background jobs are active in LifeLink?
> **Answer:** Spring `@EnableScheduling` runs two periodic cron jobs:
> 1. **Nightly Expiry Sweep (`0 0 1 * * ?` at 01:00 AM):** Queries for units with `expiryDate <= today` in `AVAILABLE` or `QUARANTINED` status, transitions them to `EXPIRED`, and broadcasts an in-app alert to all administrators.
> 2. **Morning Stock Threshold Audit (`0 0 6 * * ?` at 06:00 AM):** Compares live available inventory against configured `StockThreshold` records for all 40 blood product combinations and dispatches `LOW_STOCK` notifications for categories nearing depletion.

---

### Section 6: Deployment & Containerization

#### Q15. How does the multi-stage Dockerfile optimize container size and security?
> **Answer:**
> - **Backend Dockerfile:** Stage 1 uses `eclipse-temurin:21-jdk-alpine` to compile the JAR. Stage 2 uses `eclipse-temurin:21-jre-alpine` (which has no compiler or build tools), cutting image size from ~800MB to ~250MB. A non-root user `appuser` is created to execute the process, following the Principle of Least Privilege.
> - **Frontend Dockerfile:** Stage 1 uses `node:22-alpine` to build production assets. Stage 2 copies only the static `dist/` directory into a lightweight `nginx:1.27-alpine` web server (~40MB), proxying API traffic to the backend container.
