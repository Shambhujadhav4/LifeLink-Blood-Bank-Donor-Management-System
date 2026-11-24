# LifeLink — Database Design & Schema Specification

**Version:** 1.0.0  
**Target RDBMS:** PostgreSQL 16+  
**Migration Tool:** Flyway 10.x  
**Primary Key Convention:** UUID (generated using `gen_random_uuid()`)  
**Timestamp Standard:** UTC stored in `TIMESTAMPTZ`  
**Schema Architecture:** Normalized 3NF Relational Model  

---

## 1. Entity-Relationship Overview (17 Tables)

```mermaid
erDiagram
    app_user ||--o| donor_profile : "has profile (if DONOR)"
    app_user ||--o| hospital_profile : "has profile (if HOSPITAL)"
    app_user ||--o{ auth_refresh_token : "owns"
    app_user ||--o{ email_verification_token : "receives"
    app_user ||--o{ notification : "receives"
    app_user ||--o{ audit_log : "performs (optional)"

    donor_profile ||--o{ appointment : "books"
    donor_profile ||--o{ donation_screening : "undergoes"
    donor_profile ||--o{ donation : "gives"

    appointment ||--o| donation_screening : "leads to"
    donation_screening ||--o| donation : "qualifies for"
    
    app_user ||--o{ donation_screening : "screened by (ADMIN)"
    app_user ||--o{ donation : "recorded by (ADMIN)"

    donation ||--o{ blood_unit : "processed into"
    blood_unit ||--o{ unit_release_review : "evaluated in"
    app_user ||--o{ unit_release_review : "reviewed by (ADMIN)"

    hospital_profile ||--o{ blood_request : "submits"
    app_user ||--o{ blood_request : "reviewed by (ADMIN)"
    
    blood_request ||--o{ blood_request_item : "contains"
    blood_request_item ||--o{ blood_reservation : "reserves units via"
    blood_unit ||--o{ blood_reservation : "allocated to"
    app_user ||--o{ blood_reservation : "reserved by (ADMIN)"

    blood_reservation ||--o| blood_issue : "dispensed via"
    app_user ||--o{ blood_issue : "issued by (ADMIN)"

    stock_threshold {
        uuid id PK
        varchar blood_group
        varchar rh_factor
        varchar component_type
        int minimum_units
    }
```

---

## 2. Exhaustive Data Dictionary (17 Entities)

### 2.1 `app_user` (Authentication & Security Principal)
The root identity table for all platform users. Supports exactly three mutually exclusive roles.
* **Table Name:** `app_user`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Global unique identifier |
| `email` | `VARCHAR(255)` | No | None | `UNIQUE`, Lowercase | User email for authentication |
| `password_hash` | `VARCHAR(255)` | No | None | BCrypt (cost 12) | Secure salted password hash |
| `role` | `VARCHAR(20)` | No | None | `CHECK (role IN ('ADMIN', 'DONOR', 'HOSPITAL'))` | Authorization role |
| `email_verified` | `BOOLEAN` | No | `FALSE` | | Email verification flag |
| `account_status` | `VARCHAR(20)` | No | `'ACTIVE'` | `CHECK (account_status IN ('ACTIVE', 'SUSPENDED', 'DEACTIVATED'))` | Account lifecycle state |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | Stored in UTC | Record creation audit timestamp |
| `updated_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | Stored in UTC | Last modification timestamp |

---

### 2.2 `donor_profile` (Blood Donor Demographics & Clinical Status)
Maintains personal, contact, biological, and donation eligibility details for donors.
* **Table Name:** `donor_profile`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Profile ID |
| `user_id` | `UUID` | No | None | `UNIQUE`, `FK -> app_user(id) ON DELETE CASCADE` | 1-to-1 linkage to `app_user` |
| `first_name` | `VARCHAR(100)` | No | None | Non-blank | Donor given name |
| `last_name` | `VARCHAR(100)` | No | None | Non-blank | Donor family name |
| `date_of_birth` | `DATE` | No | None | Age >= 18 check at service level | Date of birth |
| `gender` | `VARCHAR(20)` | No | None | `CHECK (gender IN ('MALE', 'FEMALE', 'OTHER'))` | Biological/legal gender |
| `blood_group` | `VARCHAR(5)` | Yes | None | `CHECK (blood_group IN ('A', 'B', 'AB', 'O'))` | Self-reported or verified ABO |
| `rh_factor` | `VARCHAR(10)` | Yes | None | `CHECK (rh_factor IN ('POSITIVE', 'NEGATIVE'))` | Rh factor (+ / -) |
| `phone` | `VARCHAR(20)` | No | None | E.164 or local phone format | Contact telephone number |
| `address_line1` | `VARCHAR(255)` | Yes | None | | Street address |
| `address_line2` | `VARCHAR(255)` | Yes | None | | Apartment/suite |
| `city` | `VARCHAR(100)` | Yes | None | | City |
| `state` | `VARCHAR(100)` | Yes | None | | State/Province |
| `zip_code` | `VARCHAR(20)` | Yes | None | | Postal code |
| `last_donation_date` | `DATE` | Yes | None | | Date of most recent donation |
| `total_donations` | `INT` | No | `0` | `CHECK (total_donations >= 0)` | Total successful donation count |
| `eligibility_status` | `VARCHAR(30)` | No | `'ELIGIBLE'` | `CHECK (eligibility_status IN ('ELIGIBLE', 'TEMPORARILY_DEFERRED', 'PERMANENTLY_DEFERRED'))` | Operational eligibility |
| `deferral_end_date` | `DATE` | Yes | None | Required if `TEMPORARILY_DEFERRED` | Expiry of temporary deferral |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit creation time |
| `updated_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit modification time |

---

### 2.3 `hospital_profile` (Medical Organization Records & Verification)
Stores hospital credentials, state licensing details, and administrative verification status.
* **Table Name:** `hospital_profile`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Profile ID |
| `user_id` | `UUID` | No | None | `UNIQUE`, `FK -> app_user(id) ON DELETE CASCADE` | 1-to-1 linkage to `app_user` |
| `hospital_name` | `VARCHAR(255)` | No | None | | Official legal organization name |
| `license_number` | `VARCHAR(100)` | No | None | `UNIQUE` | State medical authority license |
| `phone` | `VARCHAR(20)` | No | None | | Official contact phone |
| `contact_email` | `VARCHAR(255)` | Yes | None | | Public communication email |
| `address_line1` | `VARCHAR(255)` | No | None | | Facility address |
| `address_line2` | `VARCHAR(255)` | Yes | None | | Building/Wing |
| `city` | `VARCHAR(100)` | No | None | | City |
| `state` | `VARCHAR(100)` | No | None | | State |
| `zip_code` | `VARCHAR(20)` | No | None | | Postal code |
| `verification_status`| `VARCHAR(20)` | No | `'PENDING'` | `CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED'))` | Verification state |
| `verified_by` | `UUID` | Yes | None | `FK -> app_user(id) ON DELETE SET NULL` | Administrator reviewer ID |
| `verified_at` | `TIMESTAMPTZ` | Yes | None | | Verification decision timestamp |
| `rejection_reason` | `TEXT` | Yes | None | Required if REJECTED | Reason given for rejection |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit creation time |
| `updated_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit modification time |

---

### 2.4 `auth_refresh_token` (JWT Refresh Token Management & Rotation)
Stores secure hashes of issued refresh tokens to support token rotation and revocation.
* **Table Name:** `auth_refresh_token`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Token ID |
| `user_id` | `UUID` | No | None | `FK -> app_user(id) ON DELETE CASCADE` | Linked user principal |
| `token_hash` | `VARCHAR(64)` | No | None | `UNIQUE` | SHA-256 hash of opaque token |
| `device_info` | `VARCHAR(255)` | Yes | None | | User-Agent or client identifier |
| `expires_at` | `TIMESTAMPTZ` | No | None | | Absolute expiration timestamp |
| `revoked` | `BOOLEAN` | No | `FALSE` | | Revocation flag |
| `revoked_at` | `TIMESTAMPTZ` | Yes | None | | Timestamp of token revocation |
| `issued_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Issuance timestamp |
| `replaced_by_token_id` | `UUID` | Yes | None | `FK -> auth_refresh_token(id)` | Chain tracking for token rotation |

---

### 2.5 `email_verification_token` (Account Verification Protocol)
Stores one-time verification tokens issued upon registration.
* **Table Name:** `email_verification_token`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Token record ID |
| `user_id` | `UUID` | No | None | `FK -> app_user(id) ON DELETE CASCADE` | Registered user |
| `token_hash` | `VARCHAR(64)` | No | None | `UNIQUE` | SHA-256 hash of token |
| `expires_at` | `TIMESTAMPTZ` | No | None | Typically 24 hours | Token expiration timestamp |
| `used` | `BOOLEAN` | No | `FALSE` | | Mark if consumed |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Token creation timestamp |

---

### 2.6 `appointment` (Donation Appointment Scheduling)
Manages the appointment request and scheduling lifecycle between donors and the blood bank.
* **Table Name:** `appointment`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Appointment ID |
| `donor_id` | `UUID` | No | None | `FK -> donor_profile(id) ON DELETE RESTRICT` | Requesting donor |
| `preferred_date` | `DATE` | No | None | `CHECK (preferred_date >= CURRENT_DATE)` | Desired appointment date |
| `preferred_time_slot` | `VARCHAR(20)`| No | None | e.g. `'09:00-10:00'` | Selected time slot |
| `status` | `VARCHAR(20)` | No | `'REQUESTED'` | `CHECK (status IN ('REQUESTED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW'))` | Lifecycle status |
| `admin_notes` | `TEXT` | Yes | None | | Staff or rejection notes |
| `scheduled_date` | `DATE` | Yes | None | Set upon confirmation | Confirmed date |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Modification timestamp |

---

### 2.7 `donation_screening` (Authorized Clinical Vitals & Eligibility Check)
Records mandatory pre-donation health vitals and medical screening outcomes.
* **Table Name:** `donation_screening`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Screening record ID |
| `appointment_id` | `UUID` | No | None | `UNIQUE`, `FK -> appointment(id) ON DELETE RESTRICT` | 1-to-1 linkage to appointment |
| `donor_id` | `UUID` | No | None | `FK -> donor_profile(id) ON DELETE RESTRICT` | Donor examined |
| `screened_by` | `UUID` | No | None | `FK -> app_user(id) ON DELETE RESTRICT` | Staff member who conducted check |
| `screening_date` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Screening timestamp |
| `hemoglobin_level` | `DECIMAL(4,1)`| No | None | `CHECK (hemoglobin_level > 0.0)` | Hemoglobin in g/dL (e.g. 13.5) |
| `blood_pressure_systolic` | `INT` | No | None | `CHECK (blood_pressure_systolic BETWEEN 70 AND 220)` | Systolic mmHg |
| `blood_pressure_diastolic`| `INT` | No | None | `CHECK (blood_pressure_diastolic BETWEEN 40 AND 140)` | Diastolic mmHg |
| `pulse_rate` | `INT` | No | None | `CHECK (pulse_rate BETWEEN 40 AND 180)` | Heart rate (bpm) |
| `weight_kg` | `DECIMAL(5,1)`| No | None | `CHECK (weight_kg > 0.0)` | Donor body weight in kg |
| `temperature_celsius` | `DECIMAL(4,1)`| No | None | `CHECK (temperature_celsius BETWEEN 34.0 AND 42.0)` | Body temperature in Celsius |
| `screening_outcome` | `VARCHAR(20)` | No | None | `CHECK (screening_outcome IN ('PASS', 'FAIL', 'DEFERRED'))` | Clinical decision |
| `deferral_reason` | `TEXT` | Yes | None | Required if FAIL or DEFERRED | Clinical deferral justification |
| `notes` | `TEXT` | Yes | None | | Additional staff remarks |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit timestamp |

---

### 2.8 `donation` (Phlebotomy Collection Event)
Logs successful blood collection events following a passing screening.
* **Table Name:** `donation`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Donation ID |
| `screening_id` | `UUID` | No | None | `UNIQUE`, `FK -> donation_screening(id) ON DELETE RESTRICT` | Passed screening record |
| `donor_id` | `UUID` | No | None | `FK -> donor_profile(id) ON DELETE RESTRICT` | Donor who gave blood |
| `donation_date` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Phlebotomy timestamp |
| `volume_ml` | `INT` | No | `450` | `CHECK (volume_ml BETWEEN 200 AND 600)` | Volume collected in mL |
| `donation_type` | `VARCHAR(30)` | No | `'WHOLE_BLOOD'`| `CHECK (donation_type IN ('WHOLE_BLOOD', 'PLATELETS', 'PLASMA', 'DOUBLE_RED_CELLS'))` | Collection protocol |
| `recorded_by` | `UUID` | No | None | `FK -> app_user(id) ON DELETE RESTRICT` | Staff member recording collection |
| `notes` | `TEXT` | Yes | None | | Phlebotomy/collection notes |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Record creation timestamp |

---

### 2.9 `blood_unit` (Individual Blood Inventory Units)
The central inventory entity. Tracks every physical blood bag/product individually.
* **Table Name:** `blood_unit`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Unique Blood Unit Identifier |
| `donation_id` | `UUID` | No | None | `FK -> donation(id) ON DELETE RESTRICT` | Originating donation event |
| `component_type` | `VARCHAR(30)` | No | None | `CHECK (component_type IN ('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE'))` | Component category |
| `blood_group` | `VARCHAR(5)` | No | None | `CHECK (blood_group IN ('A', 'B', 'AB', 'O'))` | ABO classification |
| `rh_factor` | `VARCHAR(10)` | No | None | `CHECK (rh_factor IN ('POSITIVE', 'NEGATIVE'))` | Rh classification (+/-) |
| `volume_ml` | `INT` | No | None | `CHECK (volume_ml > 0)` | Unit volume in mL |
| `collection_date`| `DATE` | No | None | | Date unit was collected |
| `expiry_date` | `DATE` | No | None | `CHECK (expiry_date >= collection_date)` | Calculated product expiry date |
| `storage_location`| `VARCHAR(100)`| No | None | e.g. `'Freezer-02, Shelf-B'` | Physical storage compartment |
| `status` | `VARCHAR(20)` | No | `'QUARANTINED'`| `CHECK (status IN ('QUARANTINED', 'AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED'))` | Real-time inventory status |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit creation time |
| `updated_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit modification time |

---

### 2.10 `unit_release_review` (Authorized Biological Product Release Review)
Audit trail of formal release/hold/reject decisions made by authorized personnel for quarantined units.
* **Table Name:** `unit_release_review`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Review record ID |
| `blood_unit_id` | `UUID` | No | None | `FK -> blood_unit(id) ON DELETE RESTRICT` | Blood unit evaluated |
| `reviewed_by` | `UUID` | No | None | `FK -> app_user(id) ON DELETE RESTRICT` | Authorized staff reviewer |
| `review_date` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Review decision timestamp |
| `decision` | `VARCHAR(20)` | No | None | `CHECK (decision IN ('RELEASE', 'REJECT', 'HOLD'))` | Review determination |
| `reason` | `TEXT` | Yes | None | Mandatory if REJECT or HOLD | Detailed clinical rationale |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Record creation timestamp |

---

### 2.11 `stock_threshold` (Configurable Inventory Safety Minimums)
Configures minimum required units per blood group/component combination to trigger low-stock alerts.
* **Table Name:** `stock_threshold`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Threshold configuration ID |
| `blood_group` | `VARCHAR(5)` | No | None | `CHECK (blood_group IN ('A', 'B', 'AB', 'O'))` | ABO classification |
| `rh_factor` | `VARCHAR(10)` | No | None | `CHECK (rh_factor IN ('POSITIVE', 'NEGATIVE'))` | Rh classification |
| `component_type` | `VARCHAR(30)` | No | None | `CHECK (component_type IN ('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE'))` | Component type |
| `minimum_units` | `INT` | No | `5` | `CHECK (minimum_units > 0)` | Threshold triggering warning |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Modification timestamp |

*Composite Unique Constraint:* `UNIQUE (blood_group, rh_factor, component_type)`

---

### 2.12 `blood_request` (Hospital Blood Request Master Record)
Header record for blood product requisitions submitted by verified medical facilities.
* **Table Name:** `blood_request`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Requisition ID |
| `hospital_id` | `UUID` | No | None | `FK -> hospital_profile(id) ON DELETE RESTRICT` | Requesting hospital |
| `request_date` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Request submission timestamp |
| `urgency` | `VARCHAR(20)` | No | `'NORMAL'` | `CHECK (urgency IN ('NORMAL', 'URGENT', 'EMERGENCY'))` | Priority classification |
| `required_by_date`| `DATE` | No | None | `CHECK (required_by_date >= CURRENT_DATE)` | Clinical deadline date |
| `status` | `VARCHAR(30)` | No | `'PENDING'` | `CHECK (status IN ('PENDING', 'APPROVED', 'PARTIALLY_APPROVED', 'REJECTED', 'FULFILLED', 'CANCELLED'))` | Requisition state |
| `admin_notes` | `TEXT` | Yes | None | | Review notes or reason for rejection |
| `reviewed_by` | `UUID` | Yes | None | `FK -> app_user(id) ON DELETE SET NULL` | Reviewing administrator |
| `reviewed_at` | `TIMESTAMPTZ` | Yes | None | | Review decision timestamp |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Modification timestamp |

---

### 2.13 `blood_request_item` (Detailed Request Line Items)
Individual line items specifying required blood group, component, and quantity requested.
* **Table Name:** `blood_request_item`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Line item ID |
| `request_id` | `UUID` | No | None | `FK -> blood_request(id) ON DELETE CASCADE` | Parent requisition |
| `blood_group` | `VARCHAR(5)` | No | None | `CHECK (blood_group IN ('A', 'B', 'AB', 'O'))` | Requested ABO |
| `rh_factor` | `VARCHAR(10)` | No | None | `CHECK (rh_factor IN ('POSITIVE', 'NEGATIVE'))` | Requested Rh |
| `component_type` | `VARCHAR(30)` | No | None | `CHECK (component_type IN ('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE'))` | Requested component |
| `quantity_requested` | `INT` | No | None | `CHECK (quantity_requested > 0)` | Quantity asked by hospital |
| `quantity_approved` | `INT` | Yes | None | `CHECK (quantity_approved >= 0 AND quantity_approved <= quantity_requested)` | Quantity sanctioned by admin |
| `quantity_fulfilled`| `INT` | No | `0` | `CHECK (quantity_fulfilled >= 0 AND quantity_fulfilled <= COALESCE(quantity_approved, quantity_requested))` | Quantity issued |
| `notes` | `TEXT` | Yes | None | | Clinical indication / remarks |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Creation timestamp |
| `updated_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Modification timestamp |

---

### 2.14 `blood_reservation` (Pessimistic Allocation of Specific Blood Units)
Allocates a specific physical blood unit to an approved request item. **Critical concurrency control entity.**
* **Table Name:** `blood_reservation`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Reservation ID |
| `request_item_id` | `UUID` | No | None | `FK -> blood_request_item(id) ON DELETE RESTRICT` | Target request line item |
| `blood_unit_id` | `UUID` | No | None | `FK -> blood_unit(id) ON DELETE RESTRICT` | Physical unit reserved |
| `reserved_by` | `UUID` | No | None | `FK -> app_user(id) ON DELETE RESTRICT` | Staff member who reserved unit |
| `reserved_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Allocation timestamp |
| `status` | `VARCHAR(20)` | No | `'ACTIVE'` | `CHECK (status IN ('ACTIVE', 'CANCELLED', 'ISSUED'))` | Reservation state |
| `cancelled_at` | `TIMESTAMPTZ` | Yes | None | | Cancellation timestamp |
| `cancellation_reason` | `TEXT` | Yes | None | Required if CANCELLED | Justification for release |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit timestamp |

*CRITICAL PARTIAL UNIQUE INDEX:*  
`CREATE UNIQUE INDEX idx_active_unit_reservation ON blood_reservation (blood_unit_id) WHERE status = 'ACTIVE';`  
*Guarantees at database engine level that no blood unit can ever have more than one active reservation simultaneously.*

---

### 2.15 `blood_issue` (Official Physical Issuance & Dispensing Record)
Records the formal dispensing of reserved units to the hospital representative.
* **Table Name:** `blood_issue`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Issuance record ID |
| `reservation_id` | `UUID` | No | None | `UNIQUE`, `FK -> blood_reservation(id) ON DELETE RESTRICT` | 1-to-1 linkage to reservation |
| `issued_by` | `UUID` | No | None | `FK -> app_user(id) ON DELETE RESTRICT` | Dispensing staff member |
| `issued_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Physical handover timestamp |
| `recipient_reference` | `VARCHAR(255)`| No | None | e.g. Courier name, badge ID, transport slip | Identification of receiver |
| `clinical_notes` | `TEXT` | Yes | None | | Handover notes & cold-chain verification |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Audit creation time |

---

### 2.16 `notification` (Multi-Role In-App Alert System)
Delivers in-app alerts, status change notifications, and urgent inventory warnings.
* **Table Name:** `notification`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Notification ID |
| `user_id` | `UUID` | No | None | `FK -> app_user(id) ON DELETE CASCADE` | Recipient user |
| `title` | `VARCHAR(255)` | No | None | | Notification header |
| `message` | `TEXT` | No | None | | Notification body text |
| `type` | `VARCHAR(30)` | No | None | `CHECK (type IN ('APPOINTMENT', 'REQUEST', 'EXPIRY', 'LOW_STOCK', 'GENERAL', 'VERIFICATION', 'DONATION'))` | Categorization |
| `reference_type` | `VARCHAR(50)` | Yes | None | e.g. `'BLOOD_REQUEST'`, `'APPOINTMENT'` | Target entity type for navigation |
| `reference_id` | `UUID` | Yes | None | | Target entity UUID |
| `is_read` | `BOOLEAN` | No | `FALSE` | | Read state indicator |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Delivery timestamp |
| `read_at` | `TIMESTAMPTZ` | Yes | None | | Timestamp when read |

---

### 2.17 `audit_log` (Immutable System Audit Trail)
Append-only log of significant domain events, state changes, and administrative decisions.
* **Table Name:** `audit_log`
* **Primary Key:** `id` (UUID)

| Column Name | PostgreSQL Type | Nullable | Default | Constraints & Rules | Description |
|---|---|---|---|---|---|
| `id` | `UUID` | No | `gen_random_uuid()` | `PRIMARY KEY` | Audit entry ID |
| `user_id` | `UUID` | Yes | None | `FK -> app_user(id) ON DELETE SET NULL` | User who initiated action (null for system jobs) |
| `action` | `VARCHAR(100)` | No | None | e.g. `'RESERVE_BLOOD_UNIT'`, `'APPROVE_HOSPITAL'` | Action descriptor |
| `entity_type` | `VARCHAR(50)` | No | None | e.g. `'BloodUnit'`, `'BloodRequest'` | Target entity class |
| `entity_id` | `UUID` | Yes | None | | Entity primary key |
| `old_value` | `JSONB` | Yes | None | | Serialized previous state |
| `new_value` | `JSONB` | Yes | None | | Serialized updated state |
| `ip_address` | `VARCHAR(45)` | Yes | None | | Client IPv4/IPv6 address |
| `created_at` | `TIMESTAMPTZ` | No | `CURRENT_TIMESTAMP` | | Invariant audit timestamp |

---

## 3. Concurrency Architecture & Double-Reservation Prevention

### 3.1 The Race Condition Threat
Consider the following real-world scenario:
- **Hospital A** urgently requests 1 unit of `O+` Red Blood Cells.
- **Hospital B** simultaneously requests 1 unit of `O+` Red Blood Cells.
- The inventory has only **1 unit** of `O+` RBC available (Unit ID: `U-100`).
- Without strict concurrency controls, two administrative transactions could simultaneously query `status = 'AVAILABLE'`, see `U-100`, and both assign it to different hospital requests, causing catastrophic clinical discrepancies.

### 3.2 The Triple-Layer Defense Model

```mermaid
sequenceDiagram
    autonumber
    actor Admin1 as Admin (Hospital A)
    actor Admin2 as Admin (Hospital B)
    participant Svc as ReservationService
    participant DB as PostgreSQL Database

    Note over Admin1, Admin2: Both attempt to reserve Unit U-100 concurrently

    Admin1->>Svc: reserveUnit(itemA, unitId=U-100)
    Admin2->>Svc: reserveUnit(itemB, unitId=U-100)

    rect rgb(230, 245, 230)
        Note over Svc, DB: Transaction 1 begins (@Transactional, READ_COMMITTED)
        Svc->>DB: SELECT * FROM blood_unit WHERE id = 'U-100' FOR UPDATE
        DB-->>Svc: Row acquired & locked! (status = 'AVAILABLE')
    end

    rect rgb(255, 230, 230)
        Note over Svc, DB: Transaction 2 begins (@Transactional, READ_COMMITTED)
        Svc->>DB: SELECT * FROM blood_unit WHERE id = 'U-100' FOR UPDATE
        Note over DB: Tx 2 BLOCKS and WAITS for Tx 1 lock release!
    end

    rect rgb(230, 245, 230)
        Svc->>DB: UPDATE blood_unit SET status = 'RESERVED' WHERE id = 'U-100'
        Svc->>DB: INSERT INTO blood_reservation (unit_id, status='ACTIVE')
        Note over DB: Partial unique index verifies uniqueness
        Svc->>DB: COMMIT Transaction 1
        Note over DB: Tx 1 finishes. Row lock released!
    end

    rect rgb(255, 230, 230)
        Note over DB: Tx 2 unblocks and reads updated row
        DB-->>Svc: Row returned with status = 'RESERVED'
        Note over Svc: Precondition check fails: status != 'AVAILABLE'
        Svc->>DB: ROLLBACK Transaction 2
        Svc-->>Admin2: 409 Conflict: Unit U-100 is no longer available!
    end
```

### 3.3 Verification Strategy
1. **Layer 1 (Application Locking):** Spring Data JPA repository query using `@Lock(LockModeType.PESSIMISTIC_WRITE)`:
   ```java
   @Query("SELECT b FROM BloodUnit b WHERE b.id = :id")
   @Lock(LockModeType.PESSIMISTIC_WRITE)
   Optional<BloodUnit> findByIdForUpdate(@Param("id") UUID id);
   ```
2. **Layer 2 (State Validation):**
   ```java
   if (unit.getStatus() != BloodUnitStatus.AVAILABLE) {
       throw new UnitUnavailableException("Blood unit " + unit.getId() + " is not available for reservation.");
   }
   ```
3. **Layer 3 (Database Engine Defense):** Partial unique index ensures that even if application logic were completely bypassed or executed via raw SQL, PostgreSQL will abort the transaction with an invariant constraint violation:
   ```sql
   CREATE UNIQUE INDEX idx_active_unit_reservation 
   ON blood_reservation (blood_unit_id) 
   WHERE status = 'ACTIVE';
   ```

---

## 4. Complete Flyway Migration Script (`V1__initial_schema.sql`)

Below is the complete, valid PostgreSQL DDL script ready for automated execution via Flyway migrations:

```sql
-- LifeLink Blood Bank & Donor Management System
-- Flyway Database Migration: V1__initial_schema.sql

-- Enable UUID extension if not already available
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. app_user
CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_app_user_email UNIQUE (email),
    CONSTRAINT chk_app_user_role CHECK (role IN ('ADMIN', 'DONOR', 'HOSPITAL')),
    CONSTRAINT chk_app_user_status CHECK (account_status IN ('ACTIVE', 'SUSPENDED', 'DEACTIVATED'))
);

CREATE INDEX idx_app_user_role ON app_user(role);
CREATE INDEX idx_app_user_status ON app_user(account_status);

-- 2. donor_profile
CREATE TABLE donor_profile (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(20) NOT NULL,
    blood_group VARCHAR(5),
    rh_factor VARCHAR(10),
    phone VARCHAR(20) NOT NULL,
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    zip_code VARCHAR(20),
    last_donation_date DATE,
    total_donations INT NOT NULL DEFAULT 0,
    eligibility_status VARCHAR(30) NOT NULL DEFAULT 'ELIGIBLE',
    deferral_end_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_donor_profile_user UNIQUE (user_id),
    CONSTRAINT fk_donor_profile_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE,
    CONSTRAINT chk_donor_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    CONSTRAINT chk_donor_blood_group CHECK (blood_group IS NULL OR blood_group IN ('A', 'B', 'AB', 'O')),
    CONSTRAINT chk_donor_rh_factor CHECK (rh_factor IS NULL OR rh_factor IN ('POSITIVE', 'NEGATIVE')),
    CONSTRAINT chk_donor_total_donations CHECK (total_donations >= 0),
    CONSTRAINT chk_donor_eligibility CHECK (eligibility_status IN ('ELIGIBLE', 'TEMPORARILY_DEFERRED', 'PERMANENTLY_DEFERRED'))
);

CREATE INDEX idx_donor_profile_blood ON donor_profile(blood_group, rh_factor);
CREATE INDEX idx_donor_profile_eligibility ON donor_profile(eligibility_status);

-- 3. hospital_profile
CREATE TABLE hospital_profile (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    hospital_name VARCHAR(255) NOT NULL,
    license_number VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    contact_email VARCHAR(255),
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20) NOT NULL,
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    verified_by UUID,
    verified_at TIMESTAMPTZ,
    rejection_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_hospital_profile_user UNIQUE (user_id),
    CONSTRAINT uq_hospital_license UNIQUE (license_number),
    CONSTRAINT fk_hospital_profile_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_hospital_verified_by FOREIGN KEY (verified_by) REFERENCES app_user(id) ON DELETE SET NULL,
    CONSTRAINT chk_hospital_verification CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED'))
);

CREATE INDEX idx_hospital_verification ON hospital_profile(verification_status);

-- 4. auth_refresh_token
CREATE TABLE auth_refresh_token (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    device_info VARCHAR(255),
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    revoked_at TIMESTAMPTZ,
    issued_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    replaced_by_token_id UUID,
    CONSTRAINT uq_auth_refresh_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_auth_refresh_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE,
    CONSTRAINT fk_auth_refresh_replaced FOREIGN KEY (replaced_by_token_id) REFERENCES auth_refresh_token(id) ON DELETE SET NULL
);

CREATE INDEX idx_refresh_token_user ON auth_refresh_token(user_id);
CREATE INDEX idx_refresh_token_active ON auth_refresh_token(expires_at) WHERE revoked = FALSE;

-- 5. email_verification_token
CREATE TABLE email_verification_token (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_email_verification_token UNIQUE (token_hash),
    CONSTRAINT fk_email_verification_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE
);

CREATE INDEX idx_email_verify_user ON email_verification_token(user_id);

-- 6. appointment
CREATE TABLE appointment (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    donor_id UUID NOT NULL,
    preferred_date DATE NOT NULL,
    preferred_time_slot VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED',
    admin_notes TEXT,
    scheduled_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_donor FOREIGN KEY (donor_id) REFERENCES donor_profile(id) ON DELETE RESTRICT,
    CONSTRAINT chk_appointment_status CHECK (status IN ('REQUESTED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW'))
);

CREATE INDEX idx_appointment_donor ON appointment(donor_id);
CREATE INDEX idx_appointment_status ON appointment(status);
CREATE INDEX idx_appointment_scheduled ON appointment(scheduled_date);

-- 7. donation_screening
CREATE TABLE donation_screening (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    appointment_id UUID NOT NULL,
    donor_id UUID NOT NULL,
    screened_by UUID NOT NULL,
    screening_date TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    hemoglobin_level DECIMAL(4,1) NOT NULL,
    blood_pressure_systolic INT NOT NULL,
    blood_pressure_diastolic INT NOT NULL,
    pulse_rate INT NOT NULL,
    weight_kg DECIMAL(5,1) NOT NULL,
    temperature_celsius DECIMAL(4,1) NOT NULL,
    screening_outcome VARCHAR(20) NOT NULL,
    deferral_reason TEXT,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_screening_appointment UNIQUE (appointment_id),
    CONSTRAINT fk_screening_appointment FOREIGN KEY (appointment_id) REFERENCES appointment(id) ON DELETE RESTRICT,
    CONSTRAINT fk_screening_donor FOREIGN KEY (donor_id) REFERENCES donor_profile(id) ON DELETE RESTRICT,
    CONSTRAINT fk_screening_staff FOREIGN KEY (screened_by) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT chk_screening_outcome CHECK (screening_outcome IN ('PASS', 'FAIL', 'DEFERRED')),
    CONSTRAINT chk_screening_hemoglobin CHECK (hemoglobin_level > 0.0),
    CONSTRAINT chk_screening_bp_sys CHECK (blood_pressure_systolic BETWEEN 70 AND 220),
    CONSTRAINT chk_screening_bp_dia CHECK (blood_pressure_diastolic BETWEEN 40 AND 140),
    CONSTRAINT chk_screening_pulse CHECK (pulse_rate BETWEEN 40 AND 180),
    CONSTRAINT chk_screening_weight CHECK (weight_kg > 0.0),
    CONSTRAINT chk_screening_temp CHECK (temperature_celsius BETWEEN 34.0 AND 42.0)
);

CREATE INDEX idx_screening_donor ON donation_screening(donor_id);
CREATE INDEX idx_screening_outcome ON donation_screening(screening_outcome);

-- 8. donation
CREATE TABLE donation (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    screening_id UUID NOT NULL,
    donor_id UUID NOT NULL,
    donation_date TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    volume_ml INT NOT NULL DEFAULT 450,
    donation_type VARCHAR(30) NOT NULL DEFAULT 'WHOLE_BLOOD',
    recorded_by UUID NOT NULL,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_donation_screening UNIQUE (screening_id),
    CONSTRAINT fk_donation_screening FOREIGN KEY (screening_id) REFERENCES donation_screening(id) ON DELETE RESTRICT,
    CONSTRAINT fk_donation_donor FOREIGN KEY (donor_id) REFERENCES donor_profile(id) ON DELETE RESTRICT,
    CONSTRAINT fk_donation_staff FOREIGN KEY (recorded_by) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT chk_donation_volume CHECK (volume_ml BETWEEN 200 AND 600),
    CONSTRAINT chk_donation_type CHECK (donation_type IN ('WHOLE_BLOOD', 'PLATELETS', 'PLASMA', 'DOUBLE_RED_CELLS'))
);

CREATE INDEX idx_donation_donor ON donation(donor_id);
CREATE INDEX idx_donation_date ON donation(donation_date);

-- 9. blood_unit
CREATE TABLE blood_unit (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    donation_id UUID NOT NULL,
    component_type VARCHAR(30) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    rh_factor VARCHAR(10) NOT NULL,
    volume_ml INT NOT NULL,
    collection_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    storage_location VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'QUARANTINED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_blood_unit_donation FOREIGN KEY (donation_id) REFERENCES donation(id) ON DELETE RESTRICT,
    CONSTRAINT chk_unit_component CHECK (component_type IN ('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE')),
    CONSTRAINT chk_unit_blood_group CHECK (blood_group IN ('A', 'B', 'AB', 'O')),
    CONSTRAINT chk_unit_rh_factor CHECK (rh_factor IN ('POSITIVE', 'NEGATIVE')),
    CONSTRAINT chk_unit_volume CHECK (volume_ml > 0),
    CONSTRAINT chk_unit_dates CHECK (expiry_date >= collection_date),
    CONSTRAINT chk_unit_status CHECK (status IN ('QUARANTINED', 'AVAILABLE', 'RESERVED', 'ISSUED', 'EXPIRED', 'DISCARDED'))
);

CREATE INDEX idx_blood_unit_inventory ON blood_unit(status, blood_group, rh_factor, component_type);
CREATE INDEX idx_blood_unit_expiry ON blood_unit(expiry_date) WHERE status IN ('QUARANTINED', 'AVAILABLE', 'RESERVED');
CREATE INDEX idx_blood_unit_donation ON blood_unit(donation_id);

-- 10. unit_release_review
CREATE TABLE unit_release_review (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    blood_unit_id UUID NOT NULL,
    reviewed_by UUID NOT NULL,
    review_date TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    decision VARCHAR(20) NOT NULL,
    reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_release_blood_unit FOREIGN KEY (blood_unit_id) REFERENCES blood_unit(id) ON DELETE RESTRICT,
    CONSTRAINT fk_release_staff FOREIGN KEY (reviewed_by) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT chk_release_decision CHECK (decision IN ('RELEASE', 'REJECT', 'HOLD'))
);

CREATE INDEX idx_release_unit ON unit_release_review(blood_unit_id);

-- 11. stock_threshold
CREATE TABLE stock_threshold (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    blood_group VARCHAR(5) NOT NULL,
    rh_factor VARCHAR(10) NOT NULL,
    component_type VARCHAR(30) NOT NULL,
    minimum_units INT NOT NULL DEFAULT 5,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_stock_threshold_combo UNIQUE (blood_group, rh_factor, component_type),
    CONSTRAINT chk_threshold_group CHECK (blood_group IN ('A', 'B', 'AB', 'O')),
    CONSTRAINT chk_threshold_rh CHECK (rh_factor IN ('POSITIVE', 'NEGATIVE')),
    CONSTRAINT chk_threshold_component CHECK (component_type IN ('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE')),
    CONSTRAINT chk_threshold_min CHECK (minimum_units > 0)
);

-- 12. blood_request
CREATE TABLE blood_request (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hospital_id UUID NOT NULL,
    request_date TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    urgency VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    required_by_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    admin_notes TEXT,
    reviewed_by UUID,
    reviewed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_request_hospital FOREIGN KEY (hospital_id) REFERENCES hospital_profile(id) ON DELETE RESTRICT,
    CONSTRAINT fk_request_reviewer FOREIGN KEY (reviewed_by) REFERENCES app_user(id) ON DELETE SET NULL,
    CONSTRAINT chk_request_urgency CHECK (urgency IN ('NORMAL', 'URGENT', 'EMERGENCY')),
    CONSTRAINT chk_request_status CHECK (status IN ('PENDING', 'APPROVED', 'PARTIALLY_APPROVED', 'REJECTED', 'FULFILLED', 'CANCELLED'))
);

CREATE INDEX idx_blood_request_hospital ON blood_request(hospital_id);
CREATE INDEX idx_blood_request_status ON blood_request(status);
CREATE INDEX idx_blood_request_urgency ON blood_request(urgency);

-- 13. blood_request_item
CREATE TABLE blood_request_item (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    rh_factor VARCHAR(10) NOT NULL,
    component_type VARCHAR(30) NOT NULL,
    quantity_requested INT NOT NULL,
    quantity_approved INT,
    quantity_fulfilled INT NOT NULL DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_request_item_parent FOREIGN KEY (request_id) REFERENCES blood_request(id) ON DELETE CASCADE,
    CONSTRAINT chk_item_group CHECK (blood_group IN ('A', 'B', 'AB', 'O')),
    CONSTRAINT chk_item_rh CHECK (rh_factor IN ('POSITIVE', 'NEGATIVE')),
    CONSTRAINT chk_item_component CHECK (component_type IN ('WHOLE_BLOOD', 'RED_BLOOD_CELLS', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE')),
    CONSTRAINT chk_item_qty_req CHECK (quantity_requested > 0),
    CONSTRAINT chk_item_qty_app CHECK (quantity_approved IS NULL OR (quantity_approved >= 0 AND quantity_approved <= quantity_requested)),
    CONSTRAINT chk_item_qty_ful CHECK (quantity_fulfilled >= 0)
);

CREATE INDEX idx_request_item_parent ON blood_request_item(request_id);

-- 14. blood_reservation
CREATE TABLE blood_reservation (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_item_id UUID NOT NULL,
    blood_unit_id UUID NOT NULL,
    reserved_by UUID NOT NULL,
    reserved_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    cancelled_at TIMESTAMPTZ,
    cancellation_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservation_item FOREIGN KEY (request_item_id) REFERENCES blood_request_item(id) ON DELETE RESTRICT,
    CONSTRAINT fk_reservation_unit FOREIGN KEY (blood_unit_id) REFERENCES blood_unit(id) ON DELETE RESTRICT,
    CONSTRAINT fk_reservation_staff FOREIGN KEY (reserved_by) REFERENCES app_user(id) ON DELETE RESTRICT,
    CONSTRAINT chk_reservation_status CHECK (status IN ('ACTIVE', 'CANCELLED', 'ISSUED'))
);

CREATE INDEX idx_reservation_item ON blood_reservation(request_item_id);
CREATE INDEX idx_reservation_unit ON blood_reservation(blood_unit_id);
CREATE INDEX idx_reservation_status ON blood_reservation(status);

-- CRITICAL CONCURRENCY UNIQUE INDEX
CREATE UNIQUE INDEX idx_active_unit_reservation 
ON blood_reservation (blood_unit_id) 
WHERE status = 'ACTIVE';

-- 15. blood_issue
CREATE TABLE blood_issue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reservation_id UUID NOT NULL,
    issued_by UUID NOT NULL,
    issued_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    recipient_reference VARCHAR(255) NOT NULL,
    clinical_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_blood_issue_reservation UNIQUE (reservation_id),
    CONSTRAINT fk_blood_issue_reservation FOREIGN KEY (reservation_id) REFERENCES blood_reservation(id) ON DELETE RESTRICT,
    CONSTRAINT fk_blood_issue_staff FOREIGN KEY (issued_by) REFERENCES app_user(id) ON DELETE RESTRICT
);

-- 16. notification
CREATE TABLE notification (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(30) NOT NULL,
    reference_type VARCHAR(50),
    reference_id UUID,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMPTZ,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE,
    CONSTRAINT chk_notification_type CHECK (type IN ('APPOINTMENT', 'REQUEST', 'EXPIRY', 'LOW_STOCK', 'GENERAL', 'VERIFICATION', 'DONATION'))
);

CREATE INDEX idx_notification_user_unread ON notification(user_id, is_read);
CREATE INDEX idx_notification_created ON notification(created_at);

-- 17. audit_log
CREATE TABLE audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id UUID,
    old_value JSONB,
    new_value JSONB,
    ip_address VARCHAR(45),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE SET NULL
);

CREATE INDEX idx_audit_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_created ON audit_log(created_at);
CREATE INDEX idx_audit_user ON audit_log(user_id);
```
