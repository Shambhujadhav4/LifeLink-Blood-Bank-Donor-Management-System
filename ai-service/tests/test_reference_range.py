import pytest
from app.services.reference_range_engine import ReferenceRangeEngine
from app.schemas.extraction_schemas import ComputedFlagEnum

def test_reference_range_evaluation():
    engine = ReferenceRangeEngine()

    # Normal bounds: 12.0 - 15.5
    assert engine.evaluate(13.5, 12.0, 15.5) == ComputedFlagEnum.NORMAL
    assert engine.evaluate(11.0, 12.0, 15.5) == ComputedFlagEnum.LOW
    assert engine.evaluate(16.5, 12.0, 15.5) == ComputedFlagEnum.HIGH

def test_critical_threshold_safety():
    engine = ReferenceRangeEngine()
    # Critical low trigger for hemoglobin (< 7.0 g/dL)
    assert engine.evaluate(5.8, 12.0, 15.5, "HEMOGLOBIN") == ComputedFlagEnum.CRITICAL_REVIEW_REQUIRED
    # Critical high trigger for platelets (> 1000)
    assert engine.evaluate(1200.0, 150.0, 450.0, "PLATELET_COUNT") == ComputedFlagEnum.CRITICAL_REVIEW_REQUIRED
