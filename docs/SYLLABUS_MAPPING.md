# LifeLink — Academic Syllabus to Codebase Mapping Guide

This document maps core Computer Science & Engineering (CSE / IT) curriculum subjects directly to the implementation artifacts, architecture choices, and source code of the **LifeLink Blood Bank & Donor Management System**.

---

## 1. Database Management Systems (DBMS)

| Academic Concept | Theoretical Definition | LifeLink Implementation | Source Code / File Reference |
|---|---|---|---|
| **Relational Normalization (3NF / BCNF)** | Elimination of insertion, update, and deletion anomalies via functional dependencies. | 17 normalized relational tables; separate tables for user auth, profiles, screenings, donations, units, and requisitions. | [`V1__initial_schema.sql`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/resources/db/migration/V1__initial_schema.sql) |
| **Concurrency Control (Pessimistic Locking)** | Serializing transaction access to contested resources to prevent Lost Updates and Double Allocation. | `@Lock(LockModeType.PESSIMISTIC_WRITE)` executes SQL `SELECT ... FOR UPDATE` on `blood_unit` during reservation. | [`BloodUnitRepository.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/inventory/repository/BloodUnitRepository.java#L52-L65) |
| **Partial Unique Indexing** | Indexing a subset of table rows using a conditional `WHERE` clause. | `CREATE UNIQUE INDEX idx_active_unit_reservation ON blood_reservation(blood_unit_id) WHERE status = 'ACTIVE';` guarantees zero double-reservation at the storage layer. | [`V1__initial_schema.sql`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/resources/db/migration/V1__initial_schema.sql#L320-L327) |
| **ACID Transactions** | Atomicity, Consistency, Isolation, and Durability guarantees across multi-table state transitions. | `@Transactional` on service methods (e.g., phlebotomy recording updates donor stats and creates quarantined units atomically). | [`DonationService.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/donation/service/DonationService.java#L40-L72) |
| **Database Migration & Versioning** | Controlled, repeatable evolution of relational database schemas across environments. | Flyway versioned migrations (`V1__initial_schema.sql`) baseline DDL, indexes, and check constraints automatically. | [`V1__initial_schema.sql`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/resources/db/migration/V1__initial_schema.sql) |

---

## 2. Software Engineering (SE) & Object-Oriented Design (OOD)

| Academic Concept | Theoretical Definition | LifeLink Implementation | Source Code / File Reference |
|---|---|---|---|
| **Layered Architectural Pattern** | Separation of concerns into Presentation, Business Logic, Data Access, and Persistence layers. | Controller (`@RestController`) &rarr; Service (`@Service`) &rarr; Repository (`@Repository`) &rarr; Entity (`@Entity`). | [`BloodRequestService.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/request/service/BloodRequestService.java) |
| **Data Transfer Object (DTO) Pattern** | Encapsulating data to decouple internal database entities from external API contracts. | Dedicated Request and Response DTOs for each module (e.g., `CreateBloodRequest`, `BloodUnitResponse`). | [`BloodRequestResponse.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/request/dto/BloodRequestResponse.java) |
| **Requirements Engineering (IEEE 830)** | Formal specification of functional, non-functional, and interface requirements for software systems. | Complete IEEE 830 Software Requirements Specification covering 17 modules and 3 role personas. | [`SRS_DOCUMENT.md`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/docs/SRS_DOCUMENT.md) |
| **Uniform Response Envelope** | Standardizing client-server payloads for predictable API consumption. | Generic `ApiResponse<T>` and `PageResponse<T>` envelopes containing status, message, timestamp, and payload. | [`ApiResponse.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/common/response/ApiResponse.java) |
| **Global Exception Handling** | Centralized interception and translation of domain exceptions into standard HTTP error responses. | `@RestControllerAdvice` mapping custom exceptions (`ResourceNotFoundException`, `ConflictException`) to JSON RFC-7807 envelopes. | [`GlobalExceptionHandler.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/common/exception/GlobalExceptionHandler.java) |

---

## 3. Information Security & Cryptography

| Academic Concept | Theoretical Definition | LifeLink Implementation | Source Code / File Reference |
|---|---|---|---|
| **Stateless Authentication (JWT)** | Token-based identity verification without server-side session memory. | JJWT 0.12.6 generating cryptographically signed HMAC-SHA256 Bearer tokens with 15-minute expiration. | [`JwtService.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/auth/security/JwtService.java) |
| **Refresh Token Rotation & Hashing** | Secure re-authentication mitigating XSS token theft via single-use hashed refresh credentials. | Refresh tokens are stored in the database hashed using SHA-256; revoked upon logout or refresh. | [`AuthService.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/auth/service/AuthService.java) |
| **Cryptographic Password Hashing** | Salted, adaptive one-way hashing resistant to rainbow table and brute-force attacks. | BCrypt password hashing with cost factor 12 configured in Spring Security. | [`SecurityConfig.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/common/config/SecurityConfig.java#L46-L49) |
| **Role-Based Access Control (RBAC)** | Restricting system access based on user credentials and roles. | Spring Security filter chain enforcing URL-based and method-level (`@PreAuthorize`) guards across `ADMIN`, `DONOR`, `HOSPITAL`. | [`SecurityConfig.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/common/config/SecurityConfig.java#L80-L98) |

---

## 4. Operating Systems & Concurrent Programming

| Academic Concept | Theoretical Definition | LifeLink Implementation | Source Code / File Reference |
|---|---|---|---|
| **Race Condition Mitigation** | Preventing nondeterministic data corruption when multiple execution threads access shared state. | Multi-threaded simulation using `ExecutorService` and `CountDownLatch` proving zero double-allocation. | [`PessimisticLockingConcurrencyTest.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/test/java/com/lifelink/concurrency/PessimisticLockingConcurrencyTest.java) |
| **Automated Background Scheduling** | Periodic time-driven task execution independent of user request triggers. | Spring `@EnableScheduling` executing cron jobs for daily unit expiry sweep (01:00 AM) and stock threshold audit (06:00 AM). | [`InventoryScheduler.java`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/backend/src/main/java/com/lifelink/automation/scheduler/InventoryScheduler.java) |

---

## 5. Web Technologies & Distributed Systems

| Academic Concept | Theoretical Definition | LifeLink Implementation | Source Code / File Reference |
|---|---|---|---|
| **Single Page Application (SPA)** | Dynamic client-side document rendering without full-page server reloads. | React 18 with Vite 6 client-side routing via React Router v6. | [`App.jsx`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/frontend/src/App.jsx) |
| **Reverse Proxy & Gateway** | Intermediary server dispatching client requests to backend services while handling static assets. | Nginx 1.27 Alpine serving React production bundles while reverse-proxying `/api/` to Spring Boot. | [`nginx.conf`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/frontend/nginx.conf) |
| **Transparent Token Refresh Queue** | Intercepting HTTP 401 responses and replaying failed requests without user disruption. | Axios response interceptor managing refresh concurrency via Promise queue. | [`client.js`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/frontend/src/api/client.js#L35-L88) |
| **Containerization & Orchestration** | Packaging software with all dependencies into immutable, isolated runtime units. | Multi-stage Dockerfiles and Docker Compose orchestrating PostgreSQL, Spring Boot, and Nginx. | [`docker-compose.yml`](file:///c:/Users/abhij/OneDrive/Documents/LifeLink/docker-compose.yml) |
