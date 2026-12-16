import pytest
from app.services.test_standardizer import TestStandardizer

def test_standardizer_exact_and_alias():
    std = TestStandardizer()

    # Exact canonical code
    code, name, loinc, conf = std.standardize("HEMOGLOBIN")
    assert code == "HEMOGLOBIN"
    assert loinc == "718-7"
    assert conf == 1.0

    # Common laboratory aliases
    code, name, loinc, conf = std.standardize("Hb")
    assert code == "HEMOGLOBIN"

    code, name, loinc, conf = std.standardize("Total Leukocyte Count")
    assert code == "WBC_COUNT"
    assert loinc == "6690-2"

    code, name, loinc, conf = std.standardize("Platelet Count")
    assert code == "PLATELET_COUNT"
    assert loinc == "777-3"

def test_standardizer_unknown_fallback():
    std = TestStandardizer()
    code, name, loinc, conf = std.standardize("Unknown Esoteric Research Marker 99")
    assert code is None
    assert conf == 0.50
