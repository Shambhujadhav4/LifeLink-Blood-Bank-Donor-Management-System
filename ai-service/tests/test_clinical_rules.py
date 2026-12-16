import pytest
from app.services.clinical_rules_engine import ClinicalRulesEngine
from app.schemas.extraction_schemas import ExtractedItem, ComputedFlagEnum

def test_clinical_rules_evaluation():
    engine = ClinicalRulesEngine()

    items = [
        ExtractedItem(
            raw_test_name="Hemoglobin",
            canonical_test_code="HEMOGLOBIN",
            raw_value="9.5",
            numeric_value=9.5,
            raw_unit="g/dL",
            computed_flag=ComputedFlagEnum.LOW,
            confidence_score=0.95
        )
    ]

    findings = engine.evaluate_findings(items)
    assert len(findings) == 1
    f = findings[0]
    assert f.finding_type == "OXYGEN_CARRYING_CAPACITY_DEFICIT"
    assert "anemic" in f.interpretation_clinician.lower()
    assert len(f.evidence_sources) > 0
    assert len(f.possible_clinical_associations) > 0
