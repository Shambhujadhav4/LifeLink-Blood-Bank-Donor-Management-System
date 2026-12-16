from pydantic import BaseModel
from typing import Optional, List, Dict, Any
from enum import Enum
from app.schemas.extraction_schemas import ExtractedItem

class RiskLevelEnum(str, Enum):
    NORMAL = "NORMAL"
    ATTENTION_REQUIRED = "ATTENTION_REQUIRED"
    CRITICAL_ATTENTION = "CRITICAL_ATTENTION"

class FindingSeverityEnum(str, Enum):
    INFORMATIONAL = "INFORMATIONAL"
    MILD = "MILD"
    MODERATE = "MODERATE"
    SEVERE = "SEVERE"
    CRITICAL = "CRITICAL"

class EvidenceSource(BaseModel):
    source_id: str
    title: str
    publisher: str
    url_or_doi: Optional[str] = None
    version_or_year: str

class AnalysisFindingSchema(BaseModel):
    test_result_name: str
    canonical_test_code: Optional[str] = None
    finding_type: str
    severity: FindingSeverityEnum
    interpretation_patient: str
    interpretation_clinician: str
    possible_clinical_associations: List[str] = []
    evidence_sources: List[EvidenceSource] = []
    uncertainty_notes: Optional[str] = None

class AnalysisRequest(BaseModel):
    report_id: str
    patient_id: str
    items: List[ExtractedItem]

class AnalysisResponse(BaseModel):
    model_version: str
    ruleset_version: str
    overall_risk_level: RiskLevelEnum
    abnormal_count: int
    critical_count: int
    executive_summary_patient: str
    executive_summary_clinician: str
    findings: List[AnalysisFindingSchema]
