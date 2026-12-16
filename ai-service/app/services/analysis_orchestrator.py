from typing import List, Dict, Any
from app.services.document_processor import DocumentProcessor
from app.services.ocr_service import OCRService
from app.services.report_extractor import ReportExtractor
from app.services.clinical_rules_engine import ClinicalRulesEngine
from app.services.rag_interpreter import RAGInterpreter
from app.schemas.extraction_schemas import ExtractionResponse, ExtractedItem
from app.schemas.analysis_schemas import AnalysisResponse

class AnalysisOrchestrator:
    def __init__(self):
        self.doc_processor = DocumentProcessor()
        self.ocr_service = OCRService()
        self.report_extractor = ReportExtractor()
        self.clinical_rules = ClinicalRulesEngine()
        self.rag_interpreter = RAGInterpreter()

    def process_document(self, file_path: str) -> ExtractionResponse:
        """
        Coordinates document inspection, text extraction/OCR, and structured tabular extraction.
        """
        is_digital, page_count, file_type = self.doc_processor.inspect_file(file_path)

        if is_digital and file_type == "pdf":
            lines = self.doc_processor.extract_text_blocks(file_path)
        else:
            lines = self.ocr_service.extract_text(file_path)

        return self.report_extractor.extract_structured_data(lines)

    def analyze_results(self, report_id: str, patient_id: str, items: List[ExtractedItem]) -> AnalysisResponse:
        """
        Coordinates clinical rules evaluation, evidence retrieval, and executive synthesis.
        """
        findings = self.clinical_rules.evaluate_findings(items)
        return self.rag_interpreter.synthesize_analysis(report_id, patient_id, items, findings)
