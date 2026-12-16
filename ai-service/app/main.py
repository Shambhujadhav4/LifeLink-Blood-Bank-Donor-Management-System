from fastapi import FastAPI, Depends, UploadFile, File, Form, status
from fastapi.middleware.cors import CORSMiddleware
from typing import List, Optional
import os
import shutil
import tempfile

from app.config import settings
from app.core.security import verify_internal_api_key
from app.schemas.extraction_schemas import ExtractionResponse, ExtractedItem
from app.schemas.analysis_schemas import AnalysisRequest, AnalysisResponse
from app.schemas.comparison_schemas import ComparisonRequest, ComparisonResponse
from app.services.analysis_orchestrator import AnalysisOrchestrator
from app.services.cross_lab_comparator import CrossLabComparator

app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description="LifeLink LabInsight AI — Laboratory Report Intelligence & Decision-Support Service"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)

orchestrator = AnalysisOrchestrator()
comparator = CrossLabComparator()

@app.get("/health", status_code=status.HTTP_200_OK)
def health_check():
    return {
        "status": "UP",
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "environment": settings.ENVIRONMENT
    }

@app.post(
    "/internal/v1/extract",
    response_model=ExtractionResponse,
    dependencies=[Depends(verify_internal_api_key)]
)
async def extract_report(
    file: UploadFile = File(...),
    patient_id: Optional[str] = Form(None)
):
    """
    Extracts tabular laboratory results, reference ranges, and analyte names from uploaded report.
    """
    temp_dir = tempfile.mkdtemp()
    safe_filename = os.path.basename(file.filename or "upload.bin")
    temp_file_path = os.path.join(temp_dir, safe_filename)
    try:
        with open(temp_file_path, "wb") as buffer:
            shutil.copyfileobj(file.file, buffer)

        response = orchestrator.process_document(temp_file_path)
        return response
    finally:
        if os.path.exists(temp_file_path):
            os.remove(temp_file_path)
        if os.path.exists(temp_dir):
            os.rmdir(temp_dir)

@app.post(
    "/internal/v1/analyze",
    response_model=AnalysisResponse,
    dependencies=[Depends(verify_internal_api_key)]
)
def analyze_report(
    payload: AnalysisRequest
):
    """
    Evaluates confirmed laboratory results against deterministic rules and generates evidence-grounded findings.
    """
    return orchestrator.analyze_results(payload.report_id, payload.patient_id, payload.items)

@app.post(
    "/internal/v1/compare",
    response_model=ComparisonResponse,
    dependencies=[Depends(verify_internal_api_key)]
)
def compare_reports(
    payload: ComparisonRequest
):
    """
    Performs longitudinal cross-laboratory comparison and trend analysis.
    """
    return comparator.compare_reports(
        payload.baseline_report_id,
        payload.comparative_report_id,
        payload.baseline_items,
        payload.comparative_items
    )
