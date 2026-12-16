from typing import List, Dict, Any, Optional
from app.schemas.comparison_schemas import TestComparisonItem, ComparisonResponse
from app.services.unit_converter import UnitConverter
from app.core.exceptions import UnitConversionError

class CrossLabComparator:
    def __init__(self):
        self.unit_converter = UnitConverter()

    def compare_reports(
        self,
        baseline_report_id: str,
        comparative_report_id: str,
        baseline_items: List[Dict[str, Any]],
        comparative_items: List[Dict[str, Any]]
    ) -> ComparisonResponse:
        """
        Compares matching tests across reports, normalizing units and calculating deltas.
        """
        # Map baseline by canonical code (fallback to lowercase raw name)
        base_map = {}
        for item in baseline_items:
            key = item.get("canonical_test_code") or item.get("raw_test_name", "").strip().lower()
            if key and item.get("numeric_value") is not None:
                base_map[key] = item

        matching_deltas: List[TestComparisonItem] = []
        significant_discrepancies: List[str] = []

        for comp_item in comparative_items:
            key = comp_item.get("canonical_test_code") or comp_item.get("raw_test_name", "").strip().lower()
            if not key or key not in base_map:
                continue

            base_item = base_map[key]
            base_val = float(base_item["numeric_value"])
            comp_val = float(comp_item["numeric_value"])

            base_unit = base_item.get("raw_unit", "")
            comp_unit = comp_item.get("raw_unit", "")

            # Unit Normalization
            normalized_comp_val = comp_val
            unit_warning = None

            if base_unit and comp_unit and base_unit.lower() != comp_unit.lower():
                try:
                    normalized_comp_val, _ = self.unit_converter.convert(
                        comp_val, comp_unit, base_unit, base_item.get("canonical_test_code")
                    )
                except UnitConversionError as e:
                    unit_warning = f"Differing units ({comp_unit} vs {base_unit}); direct numerical arithmetic suspended."
                    normalized_comp_val = None

            if normalized_comp_val is not None:
                abs_change = round(normalized_comp_val - base_val, 4)
                pct_change = round(((normalized_comp_val - base_val) / base_val) * 100.0, 2) if base_val != 0 else 0.0
                is_sig = abs(pct_change) >= 20.0
            else:
                abs_change = 0.0
                pct_change = None
                is_sig = False

            # Check reference range divergence
            base_ref = base_item.get("ref_range_text") or f"{base_item.get('ref_range_low', '')}-{base_item.get('ref_range_high', '')}"
            comp_ref = comp_item.get("ref_range_text") or f"{comp_item.get('ref_range_low', '')}-{comp_item.get('ref_range_high', '')}"
            
            method_warning = None
            if base_ref and comp_ref and base_ref != comp_ref:
                method_warning = f"Originating laboratories specify differing reference ranges ({base_ref} vs {comp_ref})."

            display_name = base_item.get("raw_test_name")

            if is_sig:
                significant_discrepancies.append(
                    f"{display_name}: Shift of {pct_change}% from baseline ({base_val} {base_unit} -> {normalized_comp_val} {base_unit})."
                )

            delta_item = TestComparisonItem(
                canonical_test_code=key,
                display_name=display_name,
                baseline_value=base_val,
                baseline_unit=base_unit,
                baseline_ref_range=base_ref,
                baseline_date=base_item.get("collection_date"),
                comparative_value=comp_val,
                comparative_unit=comp_unit,
                comparative_ref_range=comp_ref,
                comparative_date=comp_item.get("collection_date"),
                absolute_change=abs_change,
                percentage_change=pct_change,
                is_statistically_significant=is_sig,
                methodological_discrepancy_warning=method_warning or unit_warning
            )
            matching_deltas.append(delta_item)

        summary = (
            f"Successfully aligned and compared {len(matching_deltas)} matching laboratory tests. "
            f"Identified {len(significant_discrepancies)} analytes with notable longitudinal variation (>20% delta). "
            "All differences must be interpreted in clinical context alongside physical examination and laboratory testing methodology."
        )

        return ComparisonResponse(
            matching_tests_count=len(matching_deltas),
            matching_tests_delta=matching_deltas,
            significant_discrepancies=significant_discrepancies,
            clinical_divergence_summary=summary
        )
