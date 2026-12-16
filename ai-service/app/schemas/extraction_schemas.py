from pydantic import BaseModel, Field
from typing import Optional, List
from enum import Enum
from datetime import date

class ComputedFlagEnum(str, Enum):
    LOW = "LOW"
    NORMAL = "NORMAL"
    HIGH = "HIGH"
    CRITICAL_REVIEW_REQUIRED = "CRITICAL_REVIEW_REQUIRED"
    UNKNOWN_REFERENCE_RANGE = "UNKNOWN_REFERENCE_RANGE"
    MANUAL_REVIEW_REQUIRED = "MANUAL_REVIEW_REQUIRED"

class ExtractedItem(BaseModel):
    raw_test_name: str
    canonical_test_code: Optional[str] = None
    loinc_code: Optional[str] = None
    raw_value: str
    numeric_value: Optional[float] = None
    raw_unit: Optional[str] = None
    normalized_value: Optional[float] = None
    normalized_unit: Optional[str] = None
    ref_range_low: Optional[float] = None
    ref_range_high: Optional[float] = None
    ref_range_text: Optional[str] = None
    original_lab_flag: Optional[str] = None
    computed_flag: ComputedFlagEnum = ComputedFlagEnum.UNKNOWN_REFERENCE_RANGE
    testing_method: Optional[str] = None
    confidence_score: float = Field(default=1.0, ge=0.0, le=1.0)

class ExtractionResponse(BaseModel):
    laboratory_name: Optional[str] = None
    report_identifier: Optional[str] = None
    patient_name: Optional[str] = None
    collection_date: Optional[date] = None
    report_date: Optional[date] = None
    specimen_type: Optional[str] = "Blood"
    overall_confidence: float = Field(default=1.0, ge=0.0, le=1.0)
    requires_manual_review: bool = False
    items: List[ExtractedItem] = []
