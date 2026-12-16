-- LifeLink Flyway Migration: V2__labinsight_ai_schema.sql
-- Module: LifeLink LabInsight AI (Laboratory Report Intelligence System)

-- 1. Safely update app_user role check constraint to include PATIENT and DOCTOR
ALTER TABLE app_user DROP CONSTRAINT IF EXISTS chk_app_user_role;
ALTER TABLE app_user ADD CONSTRAINT chk_app_user_role 
CHECK (role IN ('ADMIN', 'DONOR', 'HOSPITAL', 'PATIENT', 'DOCTOR'));

-- 2. Patient Profile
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

-- 3. Doctor Profile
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

CREATE INDEX idx_doctor_user ON doctor_profile(user_id);
CREATE INDEX idx_doctor_hospital ON doctor_profile(hospital_id);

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

-- 5. Lab Test Result (Line Items)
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

-- 6. Lab Analysis (AI & Ruleset Aggregation)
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

-- 7. Analysis Finding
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

-- 8. Clinician Review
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

-- 9. Lab Comparison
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

-- 10. Data Consent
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
