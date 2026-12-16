import re
from typing import List, Optional, Tuple
from app.schemas.extraction_schemas import ExtractedItem, ExtractionResponse, ComputedFlagEnum
from app.services.test_standardizer import TestStandardizer
from app.services.unit_converter import UnitConverter
from app.services.reference_range_engine import ReferenceRangeEngine
from app.core.exceptions import UnitConversionError

class ReportExtractor:
    def __init__(self):
        self.standardizer = TestStandardizer()
        self.unit_converter = UnitConverter()
        self.ref_engine = ReferenceRangeEngine()

    def parse_number(self, val_str: str) -> Optional[float]:
        try:
            clean = re.sub(r'[^0-9.]', '', val_str)
            return float(clean) if clean else None
        except ValueError:
            return None

    def parse_range(self, range_str: str) -> Tuple[Optional[float], Optional[float]]:
        # Matches patterns like "12.0 - 15.5", "12.0-15.5", "12 to 15"
        m = re.search(r'([0-9.]+)\s*(?:-|to)\s*([0-9.]+)', range_str)
        if m:
            return self.parse_number(m.group(1)), self.parse_number(m.group(2))
        return None, None

    def extract_structured_data(self, lines: List[str]) -> ExtractionResponse:
        """
        Parses raw text lines into structured laboratory test items.
        """
        items: List[ExtractedItem] = []
        lab_name = "Diagnostic Laboratory"

        # Look for laboratory name in first few lines
        for line in lines[:5]:
            if any(k in line.lower() for k in ["lab", "hospital", "clinic", "pathology", "diagnostics", "quest"]):
                lab_name = line
                break

        # Common line patterns for lab results:
        # e.g.: "Hemoglobin 11.2 g/dL 12.0 - 15.5 Low"
        # e.g.: "Platelet Count 240 10^3/uL 150 - 450 Normal"
        pattern = re.compile(
            r'^([A-Za-z\s,/()-]+?)\s+([0-9.]+)\s+([A-Za-z0-9/%^]+)?\s*(?:([0-9.]+\s*-\s*[0-9.]+))?\s*(Low|High|Normal|Normal\s*Range)?$',
            re.IGNORECASE
        )

        for line in lines:
            line_str = line.strip()
            # Try regex match
            match = pattern.match(line_str)
            if match:
                raw_name = match.group(1).strip()
                val_str = match.group(2).strip()
                unit_str = match.group(3).strip() if match.group(3) else None
                range_str = match.group(4).strip() if match.group(4) else None
                flag_str = match.group(5).strip() if match.group(5) else None

                num_val = self.parse_number(val_str)
                r_low, r_high = self.parse_range(range_str) if range_str else (None, None)

                # Standardize Test
                code, disp_name, loinc, conf = self.standardizer.standardize(raw_name)

                # Unit Normalization
                norm_val = num_val
                norm_unit = unit_str
                if code and unit_str:
                    canonical_test = next((t for t in self.standardizer.tests_db if t["code"] == code), None)
                    if canonical_test and canonical_test.get("canonical_unit"):
                        target_unit = canonical_test["canonical_unit"]
                        try:
                            norm_val, norm_unit = self.unit_converter.convert(num_val, unit_str, target_unit, code)
                        except UnitConversionError:
                            norm_val, norm_unit = num_val, unit_str

                # Evaluate Reference Range
                computed_flag = self.ref_engine.evaluate(norm_val, r_low, r_high, code)

                items.append(ExtractedItem(
                    raw_test_name=disp_name or raw_name,
                    canonical_test_code=code,
                    loinc_code=loinc,
                    raw_value=val_str,
                    numeric_value=num_val,
                    raw_unit=unit_str,
                    normalized_value=norm_val,
                    normalized_unit=norm_unit,
                    ref_range_low=r_low,
                    ref_range_high=r_high,
                    ref_range_text=range_str,
                    original_lab_flag=flag_str,
                    computed_flag=computed_flag,
                    confidence_score=conf
                ))

        # If regex missed tabular rows, fallback to keyword search
        if not items:
            for line in lines:
                for test in self.standardizer.tests_db:
                    for alias in test["aliases"]:
                        if alias in line.lower():
                            nums = re.findall(r'[0-9.]+', line)
                            if nums:
                                val = float(nums[0])
                                r_low = float(nums[1]) if len(nums) > 1 else None
                                r_high = float(nums[2]) if len(nums) > 2 else None
                                computed = self.ref_engine.evaluate(val, r_low, r_high, test["code"])
                                items.append(ExtractedItem(
                                    raw_test_name=test["display_name"],
                                    canonical_test_code=test["code"],
                                    loinc_code=test.get("loinc"),
                                    raw_value=str(val),
                                    numeric_value=val,
                                    raw_unit=test.get("canonical_unit"),
                                    normalized_value=val,
                                    normalized_unit=test.get("canonical_unit"),
                                    ref_range_low=r_low,
                                    ref_range_high=r_high,
                                    ref_range_text=f"{r_low}-{r_high}" if r_low and r_high else None,
                                    computed_flag=computed,
                                    confidence_score=0.85
                                ))
                            break

        overall_conf = round(sum(i.confidence_score for i in items) / max(len(items), 1), 3) if items else 0.50

        return ExtractionResponse(
            laboratory_name=lab_name,
            overall_confidence=overall_conf,
            requires_manual_review=overall_conf < 0.70 or len(items) == 0,
            items=items
        )
