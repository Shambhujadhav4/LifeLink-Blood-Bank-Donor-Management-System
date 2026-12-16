from typing import List
from app.schemas.extraction_schemas import ExtractedItem
from app.schemas.analysis_schemas import AnalysisFindingSchema, RiskLevelEnum, AnalysisResponse

class RAGInterpreter:
    def __init__(self):
        pass

    def synthesize_analysis(
        self,
        report_id: str,
        patient_id: str,
        items: List[ExtractedItem],
        findings: List[AnalysisFindingSchema]
    ) -> AnalysisResponse:
        """
        Synthesizes individual findings into executive patient and clinician summaries.
        """
        abnormal_count = len(findings)
        critical_count = sum(1 for item in items if "CRITICAL" in str(item.computed_flag))

        if critical_count > 0:
            overall_risk = RiskLevelEnum.CRITICAL_ATTENTION
        elif abnormal_count > 0:
            overall_risk = RiskLevelEnum.ATTENTION_REQUIRED
        else:
            overall_risk = RiskLevelEnum.NORMAL

        # Patient Executive Summary
        if abnormal_count == 0:
            pat_summary = (
                "All extracted laboratory results fall within your diagnostic laboratory's reported reference intervals. "
                "No notable abnormalities were detected in this report."
            )
        else:
            pat_summary = (
                f"Your laboratory report contains {abnormal_count} result(s) outside standard reference intervals. "
                "These findings represent laboratory observations and are NOT a definitive medical diagnosis. "
                "Please schedule a consultation with your attending healthcare provider to review these findings."
            )

        # Clinician Executive Summary
        clin_summary = (
            f"Laboratory Report ID [{report_id}] Analysis: {len(items)} analytes extracted and evaluated against reported bounds. "
            f"Abnormal analytes: {abnormal_count}, Critical safety triggers: {critical_count}. "
            "Evidence-grounded decision support details attached per analyte. Formal clinical assessment required."
        )

        return AnalysisResponse(
            model_version="LifeLink-LabInsight-v1.0.0",
            ruleset_version="ClinicalRules-2026.1",
            overall_risk_level=overall_risk,
            abnormal_count=abnormal_count,
            critical_count=critical_count,
            executive_summary_patient=pat_summary,
            executive_summary_clinician=clin_summary,
            findings=findings
        )
