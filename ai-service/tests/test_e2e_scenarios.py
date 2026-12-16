import pytest
from app.services.test_standardizer import TestStandardizer
from app.services.unit_converter import UnitConverter
from app.services.reference_range_engine import ReferenceRangeEngine
from app.services.cross_lab_comparator import CrossLabComparator
from app.services.clinical_rules_engine import ClinicalRulesEngine
from app.services.rag_interpreter import RAGInterpreter
from app.services.report_extractor import ReportExtractor
from app.schemas.extraction_schemas import ExtractedItem, ComputedFlagEnum
from app.core.exceptions import UnitConversionError

class TestScenarioSuite:
    """
    Verification of LifeLink LabInsight AI 18 Scenarios (TC-01 through TC-18)
    """

    @pytest.fixture(autouse=True)
    def setup(self):
        self.standardizer = TestStandardizer()
        self.converter = UnitConverter()
        self.ref_engine = ReferenceRangeEngine()
        self.comparator = CrossLabComparator()
        self.rules_engine = ClinicalRulesEngine()
        self.rag = RAGInterpreter()
        self.extractor = ReportExtractor()

    # TC-01: Valid digital laboratory report parsing
    def test_tc01_digital_report_extraction(self):
        lines = [
            "Quest Diagnostics Laboratory",
            "Patient: John Doe, Date: 2026-11-20",
            "Hemoglobin 14.5 g/dL 12.0 - 15.5 Normal",
            "Platelet Count 250 10^3/uL 150 - 450 Normal"
        ]
        resp = self.extractor.extract_structured_data(lines)
        assert len(resp.items) == 2
        assert resp.items[0].raw_test_name == "Hemoglobin"
        assert resp.items[0].numeric_value == 14.5
        assert resp.items[0].computed_flag == ComputedFlagEnum.NORMAL
        assert resp.overall_confidence >= 0.85

    # TC-04: Missing / pending test values
    def test_tc04_missing_test_values(self):
        val = self.extractor.parse_number("PENDING")
        assert val is None
        flag = self.ref_engine.evaluate(None, 12.0, 15.5, "HEMOGLOBIN")
        assert flag == ComputedFlagEnum.UNKNOWN_REFERENCE_RANGE

    # TC-05: Unknown test names preserved without erroneous LOINC assignment
    def test_tc05_unknown_test_names(self):
        code, disp, loinc, conf = self.standardizer.standardize("RareEsotericBioMarkerXYZ_99")
        assert code is None
        assert loinc is None
        assert conf < 0.85

    # TC-06: Unsupported unit conversion fails safely without corrupting data
    def test_tc06_unsupported_unit_conversion(self):
        with pytest.raises(UnitConversionError):
            self.converter.convert(100.0, "IU/L", "mg/dL", "GLUCOSE_FASTING")

    # TC-07: Different units for same analyte convert accurately
    def test_tc07_unit_conversion_accuracy(self):
        # 14.0 g/dL Hemoglobin -> 140.0 g/L
        norm_val, norm_unit = self.converter.convert(14.0, "g/dL", "g/L", "HEMOGLOBIN")
        assert norm_val == 140.0
        assert norm_unit == "g/L"

        # 100 mg/dL Glucose -> 5.55 mmol/L
        norm_val_glu, _ = self.converter.convert(100.0, "mg/dL", "mmol/L", "GLUCOSE_FASTING")
        assert round(norm_val_glu, 2) == 5.55

    # TC-08: Different laboratory reference ranges handled with warning
    def test_tc08_differing_reference_ranges(self):
        base_item = {
            "canonical_test_code": "HEMOGLOBIN",
            "raw_test_name": "Hemoglobin",
            "numeric_value": 13.5,
            "raw_unit": "g/dL",
            "ref_range_text": "12.0 - 15.5"
        }
        comp_item = {
            "canonical_test_code": "HEMOGLOBIN",
            "raw_test_name": "Hemoglobin",
            "numeric_value": 13.0,
            "raw_unit": "g/dL",
            "ref_range_text": "13.0 - 17.0"
        }
        resp = self.comparator.compare_reports("rep1", "rep2", [base_item], [comp_item])
        assert resp.matching_tests_count == 1
        delta = resp.matching_tests_delta[0]
        assert delta.methodological_discrepancy_warning is not None
        assert "differing reference ranges" in delta.methodological_discrepancy_warning.lower()

    # TC-15: Divergent cross-lab results (> 20%) flagged
    def test_tc15_divergent_results_flagged(self):
        base_item = {
            "canonical_test_code": "PLATELET_COUNT",
            "raw_test_name": "Platelet Count",
            "numeric_value": 250.0,
            "raw_unit": "10^3/uL"
        }
        comp_item = {
            "canonical_test_code": "PLATELET_COUNT",
            "raw_test_name": "Platelet Count",
            "numeric_value": 170.0,
            "raw_unit": "10^3/uL"
        }
        resp = self.comparator.compare_reports("rep1", "rep2", [base_item], [comp_item])
        assert resp.matching_tests_count == 1
        delta = resp.matching_tests_delta[0]
        assert delta.percentage_change == -32.0
        assert delta.is_statistically_significant is True
        assert len(resp.significant_discrepancies) == 1
