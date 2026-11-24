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
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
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
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE SET NULL
);

CREATE INDEX idx_audit_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_created ON audit_log(created_at);
CREATE INDEX idx_audit_user ON audit_log(user_id);
