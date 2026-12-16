import json
import os
from typing import List, Dict, Any, Optional
from app.schemas.extraction_schemas import ExtractedItem, ComputedFlagEnum
from app.schemas.analysis_schemas import AnalysisFindingSchema, FindingSeverityEnum, EvidenceSource

RULES_PATH = os.path.join(os.path.dirname(os.path.dirname(__file__)), "knowledge", "clinical_rules.json")
CORPUS_PATH = os.path.join(os.path.dirname(os.path.dirname(__file__)), "knowledge", "medical_corpus.json")

class ClinicalRulesEngine:
    def __init__(self):
        self.rules: List[Dict[str, Any]] = []
        self.sources_db: Dict[str, Dict[str, Any]] = {}
        self._load_knowledge()

    def _load_knowledge(self):
        if os.path.exists(RULES_PATH):
            with open(RULES_PATH, "r", encoding="utf-8") as f:
                self.rules = json.load(f).get("rules", [])
        if os.path.exists(CORPUS_PATH):
            with open(CORPUS_PATH, "r", encoding="utf-8") as f:
                for src in json.load(f).get("sources", []):
                    self.sources_db[src["source_id"]] = src

    def evaluate_findings(self, items: List[ExtractedItem]) -> List[AnalysisFindingSchema]:
        """
        Evaluates extracted laboratory results against clinical rules and approved medical sources.
        """
        findings: List[AnalysisFindingSchema] = []

        for item in items:
            if item.computed_flag in (ComputedFlagEnum.LOW, ComputedFlagEnum.HIGH, ComputedFlagEnum.CRITICAL_REVIEW_REQUIRED):
                matched_rule = None
                flag_str = "LOW" if item.computed_flag == ComputedFlagEnum.LOW else "HIGH"

                for rule in self.rules:
                    if rule["canonical_test"] == item.canonical_test_code and rule["trigger"] == flag_str:
                        matched_rule = rule
                        break

                evidence_sources: List[EvidenceSource] = []
                if matched_rule:
                    for s_id in matched_rule.get("sources", []):
                        if s_id in self.sources_db:
                            s_data = self.sources_db[s_id]
                            evidence_sources.append(EvidenceSource(**s_data))

                    findings.append(AnalysisFindingSchema(
                        test_result_name=item.raw_test_name,
                        canonical_test_code=item.canonical_test_code,
                        finding_type=matched_rule["finding_type"],
                        severity=FindingSeverityEnum(matched_rule["severity"]),
                        interpretation_patient=matched_rule["patient_summary"],
                        interpretation_clinician=matched_rule["clinician_summary"],
                        possible_clinical_associations=matched_rule.get("possible_associations", []),
                        evidence_sources=evidence_sources,
                        uncertainty_notes=None if item.confidence_score >= 0.80 else "Extraction confidence is moderate; clinician visual verification recommended."
                    ))
                else:
                    # Fallback general observation without ungrounded diagnosis
                    findings.append(AnalysisFindingSchema(
                        test_result_name=item.raw_test_name,
                        canonical_test_code=item.canonical_test_code,
                        finding_type=f"{item.computed_flag.value}_OBSERVATION",
                        severity=FindingSeverityEnum.MODERATE,
                        interpretation_patient=f"Your {item.raw_test_name} result ({item.raw_value} {item.raw_unit or ''}) is outside the laboratory's reference interval ({item.ref_range_text or 'bounds provided'}).",
                        interpretation_clinician=f"Result outside reported laboratory reference bounds ({item.ref_range_text or 'N/A'}). Correlate with clinical presentation and repeat testing if indicated.",
                        possible_clinical_associations=["Laboratory interval variance", "Clinician correlation required"],
                        evidence_sources=[],
                        uncertainty_notes="Standard reference finding; specific physiological sub-rule not triggered."
                    ))

        return findings
