import json
import os
from typing import Optional, Tuple
from app.core.exceptions import UnitConversionError

KNOWLEDGE_PATH = os.path.join(os.path.dirname(os.path.dirname(__file__)), "knowledge", "unit_conversions.json")

class UnitConverter:
    def __init__(self):
        self.conversions = []
        self._load_knowledge()

    def _load_knowledge(self):
        if os.path.exists(KNOWLEDGE_PATH):
            with open(KNOWLEDGE_PATH, "r", encoding="utf-8") as f:
                data = json.load(f)
                self.conversions = data.get("conversions", [])

    def clean_unit(self, unit: str) -> str:
        if not unit:
            return ""
        return unit.strip().replace(" ", "").lower()

    def convert(self, value: float, from_unit: str, to_unit: str, canonical_test_code: Optional[str] = None) -> Tuple[float, str]:
        """
        Converts numeric value from from_unit to to_unit.
        Returns (converted_value, to_unit).
        Raises UnitConversionError if conversion is invalid or mathematically incompatible.
        """
        if value is None:
            return None, to_unit

        u_from = self.clean_unit(from_unit)
        u_to = self.clean_unit(to_unit)

        if u_from == u_to:
            return value, to_unit

        # Find conversion rule
        for rule in self.conversions:
            rule_from = self.clean_unit(rule["from_unit"])
            rule_to = self.clean_unit(rule["to_unit"])
            rule_analyte = rule.get("analyte")

            # Check analyte match if rule is analyte-specific
            if rule_analyte and canonical_test_code and rule_analyte != canonical_test_code:
                continue

            if rule_from == u_from and rule_to == u_to:
                converted = value * rule["factor"]
                return round(converted, 4), to_unit

        # If no rule found, conversion is incompatible
        raise UnitConversionError(
            f"Cannot safely convert unit '{from_unit}' to '{to_unit}' for analyte '{canonical_test_code}'. Conversion is undefined or incompatible."
        )
