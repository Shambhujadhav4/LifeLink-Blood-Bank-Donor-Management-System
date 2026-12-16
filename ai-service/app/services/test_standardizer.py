import json
import os
import re
from typing import Optional, Dict, Any, Tuple

KNOWLEDGE_PATH = os.path.join(os.path.dirname(os.path.dirname(__file__)), "knowledge", "canonical_tests.json")

class TestStandardizer:
    __test__ = False
    def __init__(self):
        self.tests_db = []
        self.alias_map: Dict[str, Dict[str, Any]] = {}
        self._load_knowledge()

    def _load_knowledge(self):
        if os.path.exists(KNOWLEDGE_PATH):
            with open(KNOWLEDGE_PATH, "r", encoding="utf-8") as f:
                data = json.load(f)
                self.tests_db = data.get("tests", [])
                for test in self.tests_db:
                    # Map canonical code
                    self.alias_map[test["code"].lower()] = test
                    # Map display name
                    self.alias_map[test["display_name"].lower()] = test
                    # Map aliases
                    for alias in test.get("aliases", []):
                        self.alias_map[alias.lower().strip()] = test

    def normalize_string(self, text: str) -> str:
        cleaned = re.sub(r'[^a-zA-Z0-9\s]', '', text.lower())
        return " ".join(cleaned.split())

    def standardize(self, raw_name: str) -> Tuple[Optional[str], Optional[str], Optional[str], float]:
        """
        Returns (canonical_code, display_name, loinc_code, confidence_score)
        """
        if not raw_name:
            return None, None, None, 0.0

        normalized = self.normalize_string(raw_name)

        # 1. Exact match
        if normalized in self.alias_map:
            match = self.alias_map[normalized]
            return match["code"], match["display_name"], match.get("loinc"), 1.0

        # 2. Token containment match
        best_match = None
        best_score = 0.0
        
        for alias, test in self.alias_map.items():
            if alias in normalized or normalized in alias:
                score = len(alias) / max(len(normalized), 1)
                if score > best_score and score >= 0.70:
                    best_score = score
                    best_match = test

        if best_match and best_score >= 0.70:
            return best_match["code"], best_match["display_name"], best_match.get("loinc"), round(min(best_score, 0.95), 3)

        return None, raw_name, None, 0.50
