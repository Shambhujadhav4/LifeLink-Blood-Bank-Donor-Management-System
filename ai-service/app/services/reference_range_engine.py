import json
import os
from typing import Optional, Dict, Any, Tuple
from app.schemas.extraction_schemas import ComputedFlagEnum

CANONICAL_PATH = os.path.join(os.path.dirname(os.path.dirname(__file__)), "knowledge", "canonical_tests.json")

class ReferenceRangeEngine:
    def __init__(self):
        self.critical_thresholds: Dict[str, Dict[str, float]] = {}
        self._load_knowledge()

    def _load_knowledge(self):
        if os.path.exists(CANONICAL_PATH):
            with open(CANONICAL_PATH, "r", encoding="utf-8") as f:
                data = json.load(f)
                for test in data.get("tests", []):
                    code = test["code"]
                    self.critical_thresholds[code] = {
                        "critical_low": test.get("critical_low"),
                        "critical_high": test.get("critical_high")
                    }

    def evaluate(
        self,
        value: Optional[float],
        ref_low: Optional[float],
        ref_high: Optional[float],
        canonical_code: Optional[str] = None
    ) -> ComputedFlagEnum:
        """
        Deterministically evaluates test value against reference intervals and critical safety limits.
        """
        if value is None:
            return ComputedFlagEnum.UNKNOWN_REFERENCE_RANGE

        # Check critical emergency thresholds first if canonical code is known
        if canonical_code and canonical_code in self.critical_thresholds:
            bounds = self.critical_thresholds[canonical_code]
            c_low = bounds.get("critical_low")
            c_high = bounds.get("critical_high")

            if c_low is not None and value < c_low:
                return ComputedFlagEnum.CRITICAL_REVIEW_REQUIRED
            if c_high is not None and value > c_high:
                return ComputedFlagEnum.CRITICAL_REVIEW_REQUIRED

        # Evaluate against lab-provided reference bounds
        if ref_low is not None and ref_high is not None:
            if value < ref_low:
                return ComputedFlagEnum.LOW
            elif value > ref_high:
                return ComputedFlagEnum.HIGH
            else:
                return ComputedFlagEnum.NORMAL
        elif ref_low is not None:
            return ComputedFlagEnum.LOW if value < ref_low else ComputedFlagEnum.NORMAL
        elif ref_high is not None:
            return ComputedFlagEnum.HIGH if value > ref_high else ComputedFlagEnum.NORMAL

        return ComputedFlagEnum.UNKNOWN_REFERENCE_RANGE
