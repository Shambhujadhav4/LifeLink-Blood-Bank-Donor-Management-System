import pytest
from app.services.cross_lab_comparator import CrossLabComparator

def test_cross_lab_comparator():
    comparator = CrossLabComparator()

    baseline_items = [
        {
            "canonical_test_code": "HEMOGLOBIN",
            "raw_test_name": "Hemoglobin",
            "numeric_value": 11.0,
            "raw_unit": "g/dL",
            "ref_range_text": "12.0-15.5"
        }
    ]

    # Comparative report with different unit (g/L instead of g/dL)
    comparative_items = [
        {
            "canonical_test_code": "HEMOGLOBIN",
            "raw_test_name": "Hb Whole Blood",
            "numeric_value": 135.0, # 135 g/L = 13.5 g/dL
            "raw_unit": "g/L",
            "ref_range_text": "120-155"
        }
    ]

    res = comparator.compare_reports("base_id", "comp_id", baseline_items, comparative_items)
    assert res.matching_tests_count == 1
    delta = res.matching_tests_delta[0]
    assert delta.baseline_value == 11.0
    assert delta.absolute_change == 2.5 # 13.5 - 11.0 = +2.5 g/dL
    assert delta.percentage_change == 22.73 # +22.73%
    assert delta.is_statistically_significant is True
