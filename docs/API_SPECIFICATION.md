# LifeLink — REST API Specification & Endpoint Contracts

**API Base URL:** `/api/v1`  
**Protocol:** HTTPS  
**Data Interchange Format:** JSON (`application/json; charset=UTF-8`)  
**Standard Character Encoding:** UTF-8  
**Authentication Scheme:** Bearer Token (JWT in `Authorization` header) + HttpOnly Cookie for Refresh  

---

## 1. Global Standard Response Envelopes

Every API endpoint returns a standardized envelope to ensure consistency for client consumption and error handling.

### 1.1 Success Response (`ApiResponse<T>`)
```json
{
  "success": true,
  "message": "Operation completed successfully.",
  "data": { ... },
  "timestamp": "2026-11-23T23:50:00Z"
}
```

### 1.2 Paginated Response (`PageResponse<T>`)
```json
{
  "success": true,
  "message": "Records retrieved successfully.",
  "data": {
    "content": [ ... ],
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 150,
    "totalPages": 8,
    "isLast": false
  },
  "timestamp": "2026-11-23T23:50:00Z"
}
```

### 1.3 Error Response (`ApiErrorResponse`)
```json
{
  "success": false,
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "Validation failed for one or more fields.",
  "errors": [
    {
      "field": "email",
      "rejectedValue": "invalid-email",
      "message": "Must be a valid email address."
    }
  ],
  "path": "/api/v1/auth/register/donor",
  "timestamp": "2026-11-23T23:50:00Z"
}
```

---

## 2. HTTP Status Code Conventions

| HTTP Status | Meaning & Standard Usage in LifeLink |
|---|---|
| `200 OK` | Successful GET, PUT, PATCH, or non-creation POST. |
| `201 Created` | Successful resource creation (POST). |
| `204 No Content` | Successful DELETE or operation producing no response body. |
| `400 Bad Request` | Bean validation failure, malformed JSON, or domain rule violation. |
| `401 Unauthorized` | Missing, expired, or invalid JWT access token. |
| `403 Forbidden` | Authenticated user lacks required role (e.g. non-ADMIN accessing `/admin/**`). |
| `404 Not Found` | Requested resource ID does not exist. |
| `409 Conflict` | Unique constraint violation, state transition conflict, or concurrent reservation collision. |
| `429 Too Many Requests` | IP rate limit exceeded (e.g. > 5 failed logins/min). |
| `500 Internal Server Error` | Unexpected unhandled server exception. |

---

## 3. Exhaustive REST API Catalog

### 3.1 Authentication & Identity (`/api/v1/auth`)

#### `POST /api/v1/auth/register/donor`
* **Access:** Public
* **Purpose:** Public self-registration for blood donors.
* **Request Body (`DonorRegistrationRequest`):**
  ```json
  {
    "email": "donor@example.com",
    "password": "SecurePassword123!",
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1995-05-15",
    "gender": "MALE",
    "bloodGroup": "O",
    "rhFactor": "POSITIVE",
    "phone": "+1234567890",
    "addressLine1": "123 Main St",
    "city": "Metropolis",
    "state": "NY",
    "zipCode": "10001"
  }
  ```
* **Success Response:** `201 Created` with `ApiResponse<UserSummaryResponse>`

---

#### `POST /api/v1/auth/register/hospital`
* **Access:** Public
* **Purpose:** Registration for medical facilities (starts in `PENDING` verification).
* **Request Body (`HospitalRegistrationRequest`):**
  ```json
  {
    "email": "admin@generalhospital.org",
    "password": "HospitalSecure2026!",
    "hospitalName": "Metropolis General Hospital",
    "licenseNumber": "MED-NY-89472",
    "phone": "+1987654321",
    "contactEmail": "bloodbank@generalhospital.org",
    "addressLine1": "500 Healthcare Blvd",
    "city": "Metropolis",
    "state": "NY",
    "zipCode": "10002"
  }
  ```
* **Success Response:** `201 Created` with message indicating account pending admin approval.

---

#### `POST /api/v1/auth/login`
* **Access:** Public (Rate-limited: 5 attempts/min)
* **Purpose:** User authentication returning short-lived JWT + setting HttpOnly refresh cookie.
* **Request Body (`LoginRequest`):**
  ```json
  {
    "email": "donor@example.com",
    "password": "SecurePassword123!"
  }
  ```
* **Response Headers:** `Set-Cookie: refreshToken=<opaque_uuid>; HttpOnly; Secure; SameSite=Strict; Path=/api/v1/auth; Max-Age=604800`
* **Response Body (`AuthResponse`):** `200 OK`
  ```json
  {
    "success": true,
    "data": {
      "accessToken": "eyJhbGciOiJIUzI1NiIs...",
      "tokenType": "Bearer",
      "expiresInSeconds": 900,
      "user": {
        "id": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
        "email": "donor@example.com",
        "role": "DONOR",
        "displayName": "John Doe",
        "status": "ACTIVE"
      }
    }
  }
  ```

---

#### `POST /api/v1/auth/refresh`
* **Access:** Public (Authenticated via `refreshToken` cookie)
* **Purpose:** Rotates refresh token and issues a new 15-minute access token.
* **Success Response:** `200 OK` with fresh `accessToken` and rotated `refreshToken` cookie.

---

#### `POST /api/v1/auth/logout`
* **Access:** Authenticated (`ADMIN`, `DONOR`, `HOSPITAL`)
* **Purpose:** Revokes active refresh token in database and clears the browser cookie.
* **Success Response:** `200 OK` with cookie cleared (`Max-Age=0`).

---

#### `GET /api/v1/auth/me`
* **Access:** Authenticated (`ADMIN`, `DONOR`, `HOSPITAL`)
* **Purpose:** Returns profile and permissions of the currently authenticated principal.
* **Success Response:** `200 OK` with `UserProfileResponse`.

---

#### `GET /api/v1/auth/verify-email?token={token}`
* **Access:** Public
* **Purpose:** Validates one-time email verification token and activates user verification status.
* **Success Response:** `200 OK`.

---

### 3.2 Donor Domain Endpoints (`/api/v1/donors`)

| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/donors/me` | `DONOR` | Retrieve authenticated donor's full profile |
| `PUT` | `/api/v1/donors/me` | `DONOR` | Update personal profile details (phone, address) |
| `GET` | `/api/v1/donors/me/eligibility` | `DONOR` | Check eligibility status and next eligible donation date |
| `GET` | `/api/v1/donors/me/appointments` | `DONOR` | List donor's appointments with status filters |
| `POST` | `/api/v1/donors/me/appointments` | `DONOR` | Book a new donation appointment request |
| `DELETE` | `/api/v1/donors/me/appointments/{id}` | `DONOR` | Cancel appointment (allowed > 24 hours prior) |
| `GET` | `/api/v1/donors/me/donations` | `DONOR` | View personal donation history and blood units generated |

---

### 3.3 Hospital Domain Endpoints (`/api/v1/hospitals`)

| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/hospitals/me` | `HOSPITAL` | View hospital organization profile and verification state |
| `PUT` | `/api/v1/hospitals/me` | `HOSPITAL` | Update contact information and facility address |
| `GET` | `/api/v1/hospitals/inventory/summary` | `HOSPITAL` | Read-only aggregated summary of `AVAILABLE` blood stock |
| `GET` | `/api/v1/hospitals/me/requests` | `HOSPITAL` | List hospital's blood requests with pagination |
| `POST` | `/api/v1/hospitals/me/requests` | `HOSPITAL` | Submit new blood request (Requires `VERIFIED` status) |
| `GET` | `/api/v1/hospitals/me/requests/{id}` | `HOSPITAL` | View detailed requisition status and allocated line items |
| `POST` | `/api/v1/hospitals/me/requests/{id}/cancel` | `HOSPITAL` | Cancel pending request before admin approval |

---

### 3.4 Admin Blood Bank Operations (`/api/v1/admin`)

#### Donor & Hospital Oversight
| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/admin/donors` | `ADMIN` | Search & paginate donor records (filter by group, eligibility) |
| `GET` | `/api/v1/admin/donors/{id}` | `ADMIN` | View detailed donor medical and donation dossier |
| `PATCH`| `/api/v1/admin/donors/{id}/eligibility` | `ADMIN` | Manually defer or reinstate donor eligibility |
| `GET` | `/api/v1/admin/hospitals` | `ADMIN` | List hospitals (filter by `PENDING`, `VERIFIED`, `REJECTED`) |
| `POST`| `/api/v1/admin/hospitals/{id}/verify` | `ADMIN` | Approve and verify hospital organization license |
| `POST`| `/api/v1/admin/hospitals/{id}/reject` | `ADMIN` | Reject hospital account with mandatory justification |

#### Appointment & Screening Management
| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/admin/appointments` | `ADMIN` | Master appointment calendar view & filter by date |
| `PATCH`| `/api/v1/admin/appointments/{id}/confirm` | `ADMIN` | Confirm requested appointment & assign exact schedule |
| `POST`| `/api/v1/admin/screenings` | `ADMIN` | Record mandatory health vitals & pass/fail/defer decision |
| `POST`| `/api/v1/admin/donations` | `ADMIN` | Record phlebotomy collection (auto-creates `QUARANTINED` units) |

#### Inventory Management & Release Review
| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/admin/inventory/units` | `ADMIN` | Granular unit inventory search (filter by ABO, status, expiry) |
| `GET` | `/api/v1/admin/inventory/units/{id}` | `ADMIN` | Detailed unit history (donation source, reviews, storage) |
| `GET` | `/api/v1/admin/inventory/summary` | `ADMIN` | Comprehensive stock matrix by group and component |
| `POST`| `/api/v1/admin/inventory/release-reviews` | `ADMIN` | Record release review (`RELEASE` -> `AVAILABLE`, `REJECT` -> `DISCARDED`) |
| `PATCH`| `/api/v1/admin/inventory/units/{id}/discard` | `ADMIN` | Discard damaged or contaminated blood unit with reason |
| `GET` | `/api/v1/admin/inventory/thresholds` | `ADMIN` | View all low-stock thresholds |
| `PUT` | `/api/v1/admin/inventory/thresholds` | `ADMIN` | Update minimum safety stock levels |

#### Requisitions, Concurrency Reservations & Issuance
| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/admin/requests` | `ADMIN` | Master requisition board (filter by urgency, status) |
| `GET` | `/api/v1/admin/requests/{id}` | `ADMIN` | View requisition line items and available matching inventory |
| `POST`| `/api/v1/admin/requests/{id}/review` | `ADMIN` | Approve, partially approve, or reject requisition |
| `POST`| `/api/v1/admin/requests/items/{itemId}/reserve` | `ADMIN` | **Pessimistic allocation** of specific blood units to item |
| `DELETE`| `/api/v1/admin/reservations/{reservationId}` | `ADMIN` | Cancel active reservation (restores unit to `AVAILABLE`) |
| `POST`| `/api/v1/admin/reservations/{reservationId}/issue` | `ADMIN` | Dispense reserved unit (transitions to `ISSUED`) |

---

### 3.5 Notifications (`/api/v1/notifications`)

| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/notifications` | Authenticated | List in-app notifications for authenticated user |
| `PATCH`| `/api/v1/notifications/{id}/read` | Authenticated | Mark specific notification as read |
| `PATCH`| `/api/v1/notifications/read-all` | Authenticated | Mark all notifications for user as read |
| `GET` | `/api/v1/notifications/unread-count` | Authenticated | Get total count of unread notifications |

---

### 3.6 Reports & Analytics (`/api/v1/admin/reports`)

| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/admin/reports/donations` | `ADMIN` | Aggregated donation trends by time range |
| `GET` | `/api/v1/admin/reports/fulfilment` | `ADMIN` | Hospital request fulfilment rate & turnaround analytics |
| `GET` | `/api/v1/admin/reports/wastage` | `ADMIN` | Discarded and expired unit metrics with reasons |
| `GET` | `/api/v1/admin/reports/export/csv` | `ADMIN` | Export filtered inventory or donation data as CSV file |

---

### 3.7 System Health & Audit

| Method | Endpoint | Role | Description |
|---|---|---|---|
| `GET` | `/api/v1/health` | Public | System status and database connectivity check |
| `GET` | `/api/v1/admin/audit-logs` | `ADMIN` | Query immutable audit log records with date and entity filters |
