import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/client';
import { 
  FileText, 
  ArrowLeft, 
  Calendar, 
  Building, 
  CheckCircle2, 
  AlertTriangle, 
  ShieldAlert, 
  Info, 
  Activity, 
  BookOpen, 
  Stethoscope, 
  UserCheck, 
  Printer, 
  ExternalLink,
  ChevronRight,
  Sparkles,
  HelpCircle,
  Clock
} from 'lucide-react';

export const LabAnalysisDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, role } = useAuth();

  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState('');
  const [activeTab, setActiveTab] = useState('patient'); // 'patient' or 'clinician'

  // Review modal state for doctors
  const [showReviewModal, setShowReviewModal] = useState(false);
  const [reviewStatus, setReviewStatus] = useState('APPROVED');
  const [clinicalAssessment, setClinicalAssessment] = useState('');
  const [recommendationsForPatient, setRecommendationsForPatient] = useState('');
  const [internalNotes, setInternalNotes] = useState('');
  const [submittingReview, setSubmittingReview] = useState(false);
  const [reviewSuccess, setReviewSuccess] = useState('');

  const isClinician = role === 'DOCTOR' || role === 'ADMIN';

  useEffect(() => {
    fetchAnalysis();
  }, [id]);

  const fetchAnalysis = async () => {
    setLoading(true);
    setErrorMessage('');
    try {
      // First try fetching by analysis ID, fallback to report ID
      let response;
      try {
        response = await api.get(`/lab-analyses/${id}`);
      } catch (e) {
        response = await api.get(`/lab-reports/${id}/analysis`);
      }

      if (response.data?.success && response.data?.data) {
        setAnalysis(response.data.data);
      }
    } catch (err) {
      setErrorMessage(err.response?.data?.message || 'Failed to retrieve laboratory analysis. Please verify that analysis has been generated.');
    } finally {
      setLoading(false);
    }
  };

  const handlePrint = () => {
    window.print();
  };

  const handleSubmitReview = async (e) => {
    e.preventDefault();
    if (!clinicalAssessment.trim()) {
      alert('Please provide a clinical assessment.');
      return;
    }

    setSubmittingReview(true);
    try {
      const payload = {
        reviewStatus,
        clinicalAssessment,
        recommendationsForPatient,
        internalNotes
      };
      const response = await api.post(`/lab-analyses/${analysis.id}/review`, payload);
      if (response.data?.success) {
        setReviewSuccess('Formal clinical assessment recorded successfully.');
        setShowReviewModal(false);
        // Refresh analysis to show the new review
        await fetchAnalysis();
      }
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to submit clinical review.');
    } finally {
      setSubmittingReview(false);
    }
  };

  if (loading) {
    return (
      <div className="container" style={{ padding: '4rem 1rem', textAlign: 'center' }}>
        <div className="spinner" style={{ margin: '0 auto 1rem auto' }}></div>
        <p style={{ color: 'var(--text-muted)' }}>Generating clinical intelligence & evidence-based interpretations...</p>
      </div>
    );
  }

  if (errorMessage || !analysis) {
    return (
      <div className="container" style={{ maxWidth: '850px', padding: '3rem 1rem' }}>
        <div className="card" style={{ padding: '2rem', textAlign: 'center' }}>
          <AlertTriangle size={48} color="#dc2626" style={{ margin: '0 auto 1rem auto' }} />
          <h2 style={{ fontSize: '1.25rem', fontWeight: 700, color: 'var(--text-main)', marginBottom: '0.5rem' }}>
            Analysis Not Found
          </h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '1.5rem' }}>
            {errorMessage || 'Clinical analysis has not been generated for this report yet.'}
          </p>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '0.75rem' }}>
            <Link to="/labinsight/dashboard" className="btn btn-outline btn-sm">
              <ArrowLeft size={14} /> Back to Dashboard
            </Link>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="container" style={{ maxWidth: '1200px', paddingBottom: '3rem' }}>
      
      {/* Top Bar Navigation */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem', flexWrap: 'wrap', gap: '0.5rem' }}>
        <div style={{ fontSize: '0.85rem' }}>
          <Link to="/labinsight/dashboard" style={{ color: 'var(--text-muted)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
            <ArrowLeft size={14} /> LabInsight Dashboard
          </Link>
          <span style={{ margin: '0 0.5rem', color: 'var(--text-light)' }}>/</span>
          <span style={{ color: 'var(--text-main)', fontWeight: 600 }}>Clinical Decision-Support Analysis</span>
        </div>

        <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
          <button 
            type="button" 
            className="btn btn-outline btn-sm"
            onClick={handlePrint}
            style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}
          >
            <Printer size={15} /> Print Summary
          </button>

          {isClinician && (
            <button 
              type="button" 
              className="btn btn-primary btn-sm"
              onClick={() => setShowReviewModal(true)}
              style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}
            >
              <UserCheck size={16} /> Record Doctor Review
            </button>
          )}
        </div>
      </div>

      {/* Header Overview Card */}
      <div className="card" style={{ padding: '1.5rem', marginBottom: '1.5rem', background: '#ffffff' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
              <h1 style={{ fontSize: '1.4rem', fontWeight: 800, color: 'var(--text-main)', margin: 0 }}>
                {analysis.laboratoryName || 'Diagnostic Laboratory Report Analysis'}
              </h1>
              <span className={`badge ${
                analysis.overallRiskLevel === 'NORMAL' ? 'badge-success' : 
                analysis.overallRiskLevel === 'CRITICAL_ATTENTION' ? 'badge-danger' : 'badge-warning'
              }`}>
                {analysis.overallRiskLevel === 'NORMAL' ? 'NORMAL PROFILE' : analysis.overallRiskLevel}
              </span>
            </div>

            <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginTop: '0.4rem', display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
              <span>Patient: <strong>{analysis.patientName}</strong></span>
              <span>Collected: <strong>{analysis.collectionDate || 'N/A'}</strong></span>
              <span>Reported: <strong>{analysis.reportDate || 'N/A'}</strong></span>
              <span>Ruleset: <strong>v{analysis.rulesetVersion}</strong></span>
            </div>
          </div>

          <div style={{ display: 'flex', gap: '0.75rem' }}>
            <div style={{ textAlign: 'center', padding: '0.5rem 1rem', background: '#f8fafc', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
              <div style={{ fontSize: '1.25rem', fontWeight: 800, color: analysis.abnormalCount > 0 ? '#d97706' : '#059669' }}>
                {analysis.abnormalCount}
              </div>
              <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)', fontWeight: 600 }}>ABNORMAL</div>
            </div>

            <div style={{ textAlign: 'center', padding: '0.5rem 1rem', background: '#f8fafc', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
              <div style={{ fontSize: '1.25rem', fontWeight: 800, color: analysis.criticalCount > 0 ? '#dc2626' : '#059669' }}>
                {analysis.criticalCount}
              </div>
              <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)', fontWeight: 600 }}>CRITICAL</div>
            </div>
          </div>
        </div>

        {/* View Switcher Tabs */}
        <div style={{ display: 'flex', gap: '0.5rem', marginTop: '1.5rem', borderTop: '1px solid #f1f5f9', paddingTop: '1rem' }}>
          <button 
            type="button"
            onClick={() => setActiveTab('patient')}
            style={{ 
              padding: '0.5rem 1.25rem', 
              fontSize: '0.85rem', 
              fontWeight: 600, 
              borderRadius: '6px', 
              border: 'none', 
              cursor: 'pointer',
              background: activeTab === 'patient' ? 'var(--primary-600)' : '#f1f5f9',
              color: activeTab === 'patient' ? '#ffffff' : 'var(--text-muted)',
              display: 'flex',
              alignItems: 'center',
              gap: '0.4rem',
              transition: 'all 0.2s'
            }}
          >
            <Sparkles size={16} /> Patient-Friendly Insights
          </button>

          <button 
            type="button"
            onClick={() => setActiveTab('clinician')}
            style={{ 
              padding: '0.5rem 1.25rem', 
              fontSize: '0.85rem', 
              fontWeight: 600, 
              borderRadius: '6px', 
              border: 'none', 
              cursor: 'pointer',
              background: activeTab === 'clinician' ? '#1e293b' : '#f1f5f9',
              color: activeTab === 'clinician' ? '#ffffff' : 'var(--text-muted)',
              display: 'flex',
              alignItems: 'center',
              gap: '0.4rem',
              transition: 'all 0.2s'
            }}
          >
            <Stethoscope size={16} /> Clinician Diagnostic Findings & Evidence
          </button>
        </div>
      </div>

      {/* Mandatory Non-Diagnostic Disclaimer Banner */}
      <div style={{ 
        background: '#f8fafc', 
        border: '1px solid #cbd5e1', 
        borderLeft: '4px solid #2563eb', 
        borderRadius: '8px', 
        padding: '0.85rem 1.25rem', 
        marginBottom: '1.5rem',
        display: 'flex',
        alignItems: 'flex-start',
        gap: '0.75rem'
      }}>
        <ShieldAlert size={20} color="#2563eb" style={{ flexShrink: 0, marginTop: '2px' }} />
        <div style={{ fontSize: '0.85rem', color: '#334155', lineHeight: 1.45 }}>
          <strong>Evidence-Grounded Clinical Decision-Support Notice:</strong> This report summary is generated by deterministic laboratory rules and peer-reviewed medical references. It is provided exclusively for educational and decision-support purposes and <strong>does not constitute a medical diagnosis or treatment recommendation</strong>. Always consult your qualified healthcare practitioner for diagnosis and treatment plans.
        </div>
      </div>

      {/* TAB 1: PATIENT-FRIENDLY VIEW */}
      {activeTab === 'patient' && (
        <div>
          {/* Executive Summary Card for Patients */}
          <div className="card" style={{ padding: '1.5rem', marginBottom: '1.5rem', background: '#fdf2f2', border: '1px solid #fecaca' }}>
            <h3 style={{ fontSize: '1rem', fontWeight: 700, color: '#991b1b', marginBottom: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <Activity size={18} color="#dc2626" /> Summary of Your Laboratory Results
            </h3>
            <p style={{ fontSize: '0.9rem', color: '#7f1d1d', lineHeight: 1.6, margin: 0 }}>
              {analysis.executiveSummaryPatient || 'Your laboratory report has been evaluated. Review the findings below with your doctor to understand what these measurements mean for your personal health.'}
            </p>
          </div>

          {/* Finding Cards */}
          <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: 'var(--text-main)', marginBottom: '1rem' }}>
            Detailed Test Explanations
          </h2>

          <div style={{ display: 'grid', gap: '1rem' }}>
            {analysis.findings && analysis.findings.length > 0 ? (
              analysis.findings.map((f, idx) => (
                <div key={idx} className="card" style={{ padding: '1.25rem', borderLeft: `4px solid ${f.severity === 'CRITICAL' ? '#dc2626' : f.severity === 'SEVERE' ? '#ea580c' : f.severity === 'MODERATE' ? '#d97706' : '#2563eb'}` }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.5rem' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <span style={{ fontSize: '1.05rem', fontWeight: 700, color: 'var(--text-main)' }}>
                        {f.testResultName}
                      </span>
                      {f.measuredValue && (
                        <span style={{ fontSize: '0.95rem', fontWeight: 600, color: 'var(--primary-700)', background: 'var(--primary-50)', padding: '0.15rem 0.5rem', borderRadius: '4px' }}>
                          Result: {f.measuredValue} {f.unit}
                        </span>
                      )}
                    </div>
                    <span className={`badge ${f.severity === 'CRITICAL' ? 'badge-danger' : 'badge-warning'}`}>
                      {f.findingType.replace(/_/g, ' ')}
                    </span>
                  </div>

                  <p style={{ fontSize: '0.9rem', color: '#334155', lineHeight: 1.55, margin: '0.5rem 0 1rem 0' }}>
                    {f.interpretationPatient}
                  </p>

                  {/* Possible Associations */}
                  {f.possibleClinicalAssociations && f.possibleClinicalAssociations.length > 0 && (
                    <div style={{ marginTop: '0.75rem', paddingTop: '0.75rem', borderTop: '1px solid #f1f5f9' }}>
                      <div style={{ fontSize: '0.75rem', fontWeight: 700, color: 'var(--text-muted)', marginBottom: '0.35rem', textTransform: 'uppercase' }}>
                        Topics to discuss with your healthcare provider:
                      </div>
                      <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                        {f.possibleClinicalAssociations.map((assoc, aIdx) => (
                          <span key={aIdx} style={{ fontSize: '0.78rem', background: '#f1f5f9', color: '#1e293b', padding: '0.2rem 0.5rem', borderRadius: '4px', fontWeight: 500 }}>
                            • {assoc}
                          </span>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              ))
            ) : (
              <div className="card" style={{ padding: '2rem', textAlign: 'center', color: 'var(--text-muted)' }}>
                <CheckCircle2 size={36} color="#059669" style={{ margin: '0 auto 0.5rem auto' }} />
                <div style={{ fontWeight: 600, color: '#059669' }}>All Analyte Measurements Within Normal Limits</div>
                <div style={{ fontSize: '0.85rem', marginTop: '0.25rem' }}>No abnormal or critical markers were detected in this diagnostic panel.</div>
              </div>
            )}
          </div>
        </div>
      )}

      {/* TAB 2: CLINICIAN EVIDENCE & DIAGNOSTIC FINDINGS VIEW */}
      {activeTab === 'clinician' && (
        <div>
          {/* Clinician Executive Summary */}
          <div className="card" style={{ padding: '1.5rem', marginBottom: '1.5rem', background: '#0f172a', color: '#ffffff' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem' }}>
              <Stethoscope size={18} color="#38bdf8" />
              <h3 style={{ fontSize: '1rem', fontWeight: 700, color: '#38bdf8', margin: 0 }}>
                Clinician Decision-Support Brief
              </h3>
            </div>
            <p style={{ fontSize: '0.88rem', color: '#cbd5e1', lineHeight: 1.6, margin: 0 }}>
              {analysis.executiveSummaryClinician || 'Diagnostic profile evaluated against deterministic laboratory rulesets. Review findings, differential associations, and cited clinical evidence below.'}
            </p>
          </div>

          {/* Clinician Findings Table */}
          <div className="card" style={{ overflow: 'hidden', marginBottom: '1.5rem' }}>
            <div style={{ padding: '1rem 1.25rem', borderBottom: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3 style={{ fontSize: '0.95rem', fontWeight: 700, margin: 0 }}>
                Structured Findings & Evidence Citations
              </h3>
              <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                Model: {analysis.modelVersion} • Ruleset: {analysis.rulesetVersion}
              </span>
            </div>

            <div style={{ padding: '1.25rem' }}>
              {analysis.findings && analysis.findings.length > 0 ? (
                <div style={{ display: 'grid', gap: '1.25rem' }}>
                  {analysis.findings.map((f, idx) => (
                    <div key={idx} style={{ border: '1px solid #e2e8f0', borderRadius: '8px', padding: '1.25rem', background: '#ffffff' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.75rem' }}>
                        <div>
                          <span style={{ fontSize: '1.1rem', fontWeight: 700, color: '#0f172a' }}>
                            {f.testResultName}
                          </span>
                          {(f.loincCode || f.canonicalTestCode) && (
                            <span style={{ fontSize: '0.75rem', color: '#64748b', marginLeft: '0.5rem' }}>
                              ({[f.canonicalTestCode ? `Code: ${f.canonicalTestCode}` : null, f.loincCode ? `LOINC: ${f.loincCode}` : null].filter(Boolean).join(' • ')})
                            </span>
                          )}
                          <div style={{ fontSize: '0.85rem', color: '#1e293b', marginTop: '0.2rem' }}>
                            Measured: <strong>{f.measuredValue} {f.unit}</strong> • Finding: <strong>{f.findingType}</strong>
                          </div>
                        </div>

                        <span className={`badge ${f.severity === 'CRITICAL' ? 'badge-danger' : f.severity === 'SEVERE' ? 'badge-danger' : 'badge-warning'}`}>
                          {f.severity}
                        </span>
                      </div>

                      <div style={{ fontSize: '0.88rem', color: '#334155', lineHeight: 1.55, marginBottom: '0.75rem' }}>
                        <strong>Clinical Assessment Note:</strong> {f.interpretationClinician}
                      </div>

                      {f.uncertaintyNotes && (
                        <div style={{ fontSize: '0.8rem', color: '#b45309', background: '#fffbeb', padding: '0.5rem 0.75rem', borderRadius: '6px', marginBottom: '0.75rem' }}>
                          <strong>Analytical Uncertainty Caution:</strong> {f.uncertaintyNotes}
                        </div>
                      )}

                      {/* Evidence Citations */}
                      {f.evidenceSources && f.evidenceSources.length > 0 && (
                        <div style={{ marginTop: '0.75rem', paddingTop: '0.75rem', borderTop: '1px solid #f1f5f9' }}>
                          <div style={{ fontSize: '0.75rem', fontWeight: 700, color: '#64748b', marginBottom: '0.35rem', display: 'flex', alignItems: 'center', gap: '0.3rem' }}>
                            <BookOpen size={13} /> GROUNDED CLINICAL REFERENCES:
                          </div>
                          <div style={{ display: 'grid', gap: '0.4rem' }}>
                            {f.evidenceSources.map((src, sIdx) => (
                              <div key={sIdx} style={{ fontSize: '0.78rem', color: '#475569', background: '#f8fafc', padding: '0.4rem 0.6rem', borderRadius: '4px', border: '1px solid #e2e8f0' }}>
                                <strong>[{src.source_id || src.sourceId}]</strong> {src.title} — <em>{src.publisher}</em> ({src.version_or_year || src.versionOrYear})
                                {src.url_or_doi && (
                                  <a href={src.url_or_doi} target="_blank" rel="noopener noreferrer" style={{ marginLeft: '0.5rem', color: '#2563eb' }}>
                                    View <ExternalLink size={10} style={{ display: 'inline' }} />
                                  </a>
                                )}
                              </div>
                            ))}
                          </div>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              ) : (
                <div style={{ textAlign: 'center', padding: '2rem', color: 'var(--text-muted)' }}>
                  No abnormal diagnostic findings identified.
                </div>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Formal Clinician Reviews Card */}
      <div className="card" style={{ padding: '1.5rem', marginTop: '1.5rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem', flexWrap: 'wrap', gap: '0.5rem' }}>
          <h3 style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-main)', margin: 0, display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
            <UserCheck size={18} color="#059669" /> Formal Physician Assessments & Reviews
          </h3>

          {isClinician && (
            <button 
              type="button" 
              className="btn btn-outline btn-sm"
              onClick={() => setShowReviewModal(true)}
              style={{ fontSize: '0.8rem' }}
            >
              + Record Assessment
            </button>
          )}
        </div>

        {analysis.reviews && analysis.reviews.length > 0 ? (
          <div style={{ display: 'grid', gap: '1rem' }}>
            {analysis.reviews.map((r, rIdx) => (
              <div key={rIdx} style={{ border: '1px solid #e2e8f0', borderRadius: '8px', padding: '1.25rem', background: '#f8fafc' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap' }}>
                  <div>
                    <span style={{ fontWeight: 700, color: 'var(--text-main)' }}>{r.reviewerName}</span>
                    <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginLeft: '0.5rem' }}>
                      License: {r.medicalLicenseNumber}
                    </span>
                  </div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                    <span className={`badge ${r.reviewStatus === 'APPROVED' ? 'badge-success' : r.reviewStatus === 'REJECTED' ? 'badge-danger' : 'badge-warning'}`}>
                      {r.reviewStatus}
                    </span>
                    <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                      {r.reviewedAt ? new Date(r.reviewedAt).toLocaleString() : ''}
                    </span>
                  </div>
                </div>

                <div style={{ fontSize: '0.88rem', color: '#1e293b', marginTop: '0.5rem' }}>
                  <strong>Physician Clinical Impression:</strong>
                  <p style={{ margin: '0.25rem 0', whiteSpace: 'pre-line' }}>{r.clinicalAssessment}</p>
                </div>

                {r.recommendationsForPatient && (
                  <div style={{ fontSize: '0.85rem', color: '#047857', background: '#ecfdf5', padding: '0.5rem 0.75rem', borderRadius: '6px', marginTop: '0.5rem' }}>
                    <strong>Recommendations for Patient:</strong> {r.recommendationsForPatient}
                  </div>
                )}
              </div>
            ))}
          </div>
        ) : (
          <div style={{ padding: '1.5rem', textAlign: 'center', color: 'var(--text-muted)', fontSize: '0.85rem', background: '#f8fafc', borderRadius: '8px' }}>
            No physician reviews have been recorded for this report yet.
            {isClinician && (
              <div style={{ marginTop: '0.5rem' }}>
                Click <strong>"Record Doctor Review"</strong> above to record your formal clinical sign-off.
              </div>
            )}
          </div>
        )}
      </div>

      {/* Review Modal for Clinicians */}
      {showReviewModal && (
        <div style={{ 
          position: 'fixed', 
          top: 0, 
          left: 0, 
          right: 0, 
          bottom: 0, 
          background: 'rgba(0,0,0,0.5)', 
          zIndex: 1000, 
          display: 'flex', 
          alignItems: 'center', 
          justifyContent: 'center',
          padding: '1rem'
        }}>
          <div className="card" style={{ width: '100%', maxWidth: '600px', maxHeight: '90vh', overflowY: 'auto', padding: '1.75rem' }}>
            <h3 style={{ fontSize: '1.15rem', fontWeight: 700, marginBottom: '1rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <UserCheck size={20} color="var(--primary-600)" />
              Record Physician Clinical Assessment
            </h3>

            <form onSubmit={handleSubmitReview}>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.35rem' }}>
                  Review Status
                </label>
                <select 
                  className="form-control"
                  value={reviewStatus}
                  onChange={(e) => setReviewStatus(e.target.value)}
                  style={{ fontSize: '0.85rem' }}
                >
                  <option value="APPROVED">APPROVED (Findings Validated)</option>
                  <option value="CORRECTION_REQUESTED">CORRECTION_REQUESTED (Requires Data Review)</option>
                  <option value="REJECTED">REJECTED (Pre-analytical / Specimen Issue)</option>
                </select>
              </div>

              <div style={{ marginBottom: '1rem' }}>
                <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.35rem' }}>
                  Formal Clinical Assessment *
                </label>
                <textarea 
                  className="form-control"
                  rows={4}
                  placeholder="Record your clinical diagnostic interpretation and physiological assessment..."
                  value={clinicalAssessment}
                  onChange={(e) => setClinicalAssessment(e.target.value)}
                  style={{ fontSize: '0.85rem' }}
                  required
                />
              </div>

              <div style={{ marginBottom: '1rem' }}>
                <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.35rem' }}>
                  Recommendations for Patient
                </label>
                <textarea 
                  className="form-control"
                  rows={2}
                  placeholder="e.g. Schedule follow-up CBC in 3 months; monitor iron-rich diet..."
                  value={recommendationsForPatient}
                  onChange={(e) => setRecommendationsForPatient(e.target.value)}
                  style={{ fontSize: '0.85rem' }}
                />
              </div>

              <div style={{ marginBottom: '1.5rem' }}>
                <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.35rem' }}>
                  Internal Clinical Notes (Physicians Only)
                </label>
                <input 
                  type="text"
                  className="form-control"
                  placeholder="Internal notes..."
                  value={internalNotes}
                  onChange={(e) => setInternalNotes(e.target.value)}
                  style={{ fontSize: '0.85rem' }}
                />
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button 
                  type="button" 
                  className="btn btn-outline btn-sm"
                  onClick={() => setShowReviewModal(false)}
                  disabled={submittingReview}
                >
                  Cancel
                </button>
                <button 
                  type="submit" 
                  className="btn btn-primary btn-sm"
                  disabled={submittingReview}
                  style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}
                >
                  {submittingReview ? 'Submitting...' : 'Sign & Submit Assessment'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

    </div>
  );
};
