-- LifeLink Flyway Migration: V3__fix_data_consent_timestamps.sql
-- Module: LifeLink LabInsight AI
-- Add created_at and updated_at to data_consent table to align with BaseEntity

ALTER TABLE data_consent 
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP;
