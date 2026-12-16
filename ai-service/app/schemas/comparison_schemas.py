from pydantic import BaseModel
from typing import Optional, List, Dict, Any
from datetime import date

class TestComparisonItem(BaseModel):
    canonical_test_code: str
    display_name: str
    baseline_value: float
    baseline_unit: str
    baseline_ref_range: Optional[str] = None
    baseline_date: Optional[date] = None
    
    comparative_value: float
    comparative_unit: str
    comparative_ref_range: Optional[str] = None
    comparative_date: Optional[date] = None
    
    absolute_change: float
    percentage_change: Optional[float] = None
    is_statistically_significant: bool = False
    methodological_discrepancy_warning: Optional[str] = None

class ComparisonRequest(BaseModel):
    baseline_report_id: str
    comparative_report_id: str
    baseline_items: List[Dict[str, Any]]
    comparative_items: List[Dict[str, Any]]

class ComparisonResponse(BaseModel):
    matching_tests_count: int
    matching_tests_delta: List[TestComparisonItem]
    significant_discrepancies: List[str]
    clinical_divergence_summary: str
