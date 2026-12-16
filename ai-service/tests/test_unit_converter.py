import pytest
from app.services.unit_converter import UnitConverter
from app.core.exceptions import UnitConversionError

def test_unit_converter_valid():
    conv = UnitConverter()

    # Hemoglobin g/dL <-> g/L
    val, unit = conv.convert(12.5, "g/dL", "g/L", "HEMOGLOBIN")
    assert val == 125.0
    assert unit == "g/L"

    val, unit = conv.convert(135.0, "g/L", "g/dL", "HEMOGLOBIN")
    assert val == 13.5
    assert unit == "g/dL"

    # Fasting glucose mmol/L -> mg/dL
    val, unit = conv.convert(5.5, "mmol/L", "mg/dL", "GLUCOSE_FASTING")
    assert round(val, 1) == 99.1

def test_unit_converter_incompatible():
    conv = UnitConverter()
    with pytest.raises(UnitConversionError):
        # Incompatible units must be rejected
        conv.convert(100.0, "IU/L", "mg/dL", "TOTAL_CHOLESTEROL")
