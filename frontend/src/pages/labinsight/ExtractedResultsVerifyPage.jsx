import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/client';
import { 
  FileText, 
  CheckCircle2, 
  AlertTriangle, 
  Plus, 
  Trash2, 
  ArrowLeft, 
  Save, 
  RefreshCw, 
  ExternalLink,
  ShieldAlert,
  Info,
  Building,
  Calendar,
  Layers,
  Sparkles
} from 'lucide-react';

export const ExtractedResultsVerifyPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, role } = useAuth();

  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [reprocessing, setReprocessing] = useState(false);
  const [analyzing, setAnalyzing] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');

  // Editable header fields
  const [laboratoryName, setLaboratoryName] = useState('');
  const [reportIdentifier, setReportIdentifier] = useState('');
  const [collectionDate, setCollectionDate] = useState('');
  const [reportDate, setReportDate] = useState('');
  const [specimenType, setSpecimenType] = useState('Blood');

  // Editable test rows
  const [testRows, setTestRows] = useState([]);

  useEffect(() => {
    fetchReportDetails();
  }, [id]);

  const fetchReportDetails = async () => {
    setLoading(true);
    setErrorMessage('');
    try {
      const response = await api.get(`/lab-reports/${id}`);
      if (response.data?.success && response.data?.data) {
        const data = response.data.data;
        setReport(data);
        setLaboratoryName(data.laboratoryName || 'Diagnostic Laboratory');
        setReportIdentifier(data.reportIdentifier || '');
        setCollectionDate(data.collectionDate || '');
        setReportDate(data.reportDate || '');
        setSpecimenType(data.specimenType || 'Blood');

        const initialRows = (data.testResults || []).map((tr) => ({
          id: tr.id,
          rawTestName: tr.rawTestName || '',
          canonicalTestCode: tr.canonicalTestCode || '',
          loincCode: tr.loincCode || '',
          rawValue: tr.rawValue || '',
          numericValue: tr.numericValue !== null ? tr.numericValue : '',
          rawUnit: tr.rawUnit || '',
          normalizedValue: tr.normalizedValue !== null ? tr.normalizedValue : tr.numericValue || '',
          normalizedUnit: tr.normalizedUnit || tr.rawUnit || '',
          refRangeLow: tr.refRangeLow !== null ? tr.refRangeLow : '',
          refRangeHigh: tr.refRangeHigh !== null ? tr.refRangeHigh : '',
          refRangeText: tr.refRangeText || '',
          originalLabFlag: tr.originalLabFlag || 'NORMAL',
          computedFlag: tr.computedFlag || 'UNKNOWN_REFERENCE_RANGE',
          confidenceScore: tr.confidenceScore || 1.0,
          manuallyCorrected: tr.manuallyCorrected || false
        }));
        setTestRows(initialRows);
      }
    } catch (err) {
      setErrorMessage(err.response?.data?.message || 'Failed to retrieve laboratory report.');
    } finally {
      setLoading(false);
    }
  };

  const handleRowChange = (index, field, value) => {
    setTestRows((prev) => {
      const updated = [...prev];
      updated[index] = {
        ...updated[index],
        [field]: value,
        manuallyCorrected: true
      };

      // Auto compute flag when numeric value and ranges are entered
      if (field === 'numericValue' || field === 'refRangeLow' || field === 'refRangeHigh') {
        const num = parseFloat(field === 'numericValue' ? value : updated[index].numericValue);
        const low = parseFloat(field === 'refRangeLow' ? value : updated[index].refRangeLow);
        const high = parseFloat(field === 'refRangeHigh' ? value : updated[index].refRangeHigh);

        if (!isNaN(num) && !isNaN(low) && !isNaN(high)) {
          if (num < low) {
            updated[index].computedFlag = 'LOW';
          } else if (num > high) {
            updated[index].computedFlag = 'HIGH';
          } else {
            updated[index].computedFlag = 'NORMAL';
          }
        }
      }

      return updated;
    });
  };

  const handleAddRow = () => {
    setTestRows((prev) => [
      ...prev,
      {
        id: null,
        rawTestName: '',
        canonicalTestCode: '',
        loincCode: '',
        rawValue: '',
        numericValue: '',
        rawUnit: '',
        normalizedValue: '',
        normalizedUnit: '',
        refRangeLow: '',
        refRangeHigh: '',
        refRangeText: '',
        originalLabFlag: 'NORMAL',
        computedFlag: 'UNKNOWN_REFERENCE_RANGE',
        confidenceScore: 1.0,
        manuallyCorrected: true
      }
    ]);
  };

  const handleDeleteRow = (index) => {
    setTestRows((prev) => prev.filter((_, i) => i !== index));
  };

  const handleConfirmAndSave = async () => {
    setSaving(true);
    setErrorMessage('');
    setSuccessMessage('');

    // Basic validation
    if (testRows.length === 0) {
      setErrorMessage('Please add at least one laboratory test result.');
      setSaving(false);
      return;
    }

    for (let i = 0; i < testRows.length; i++) {
      if (!testRows[i].rawTestName || !testRows[i].rawValue) {
        setErrorMessage(`Row ${i + 1} has an empty test name or measured value.`);
        setSaving(false);
        return;
      }
    }

    try {
      const payload = {
        laboratoryName,
        reportIdentifier,
        collectionDate: collectionDate || null,
        reportDate: reportDate || null,
        specimenType,
        results: testRows.map((r) => ({
          rawTestName: r.rawTestName,
          canonicalTestCode: r.canonicalTestCode || null,
          loincCode: r.loincCode || null,
          rawValue: r.rawValue,
          numericValue: r.numericValue !== '' ? parseFloat(r.numericValue) : null,
          rawUnit: r.rawUnit || null,
          normalizedValue: r.normalizedValue !== '' ? parseFloat(r.normalizedValue) : null,
          normalizedUnit: r.normalizedUnit || null,
          refRangeLow: r.refRangeLow !== '' ? parseFloat(r.refRangeLow) : null,
          refRangeHigh: r.refRangeHigh !== '' ? parseFloat(r.refRangeHigh) : null,
          refRangeText: r.refRangeText || null,
          originalLabFlag: r.originalLabFlag || 'NORMAL',
          computedFlag: r.computedFlag || 'UNKNOWN_REFERENCE_RANGE',
          testingMethod: null
        }))
      };

      const response = await api.put(`/lab-reports/${id}/results`, payload);
      if (response.data?.success) {
        setSuccessMessage('Laboratory test results verified and confirmed successfully!');
        setReport(response.data.data);
      }
    } catch (err) {
      setErrorMessage(err.response?.data?.message || 'Failed to save confirmed results.');
    } finally {
      setSaving(false);
    }
  };

  const handleRunAnalysis = async () => {
    setAnalyzing(true);
    setErrorMessage('');
    try {
      const response = await api.post(`/lab-reports/${id}/analyze`);
      if (response.data?.success && response.data?.data) {
        navigate(`/labinsight/reports/${id}/analysis`);
      }
    } catch (err) {
      setErrorMessage(err.response?.data?.message || 'Failed to generate clinical analysis.');
    } finally {
      setAnalyzing(false);
    }
  };

  const handleReprocess = async () => {
    if (!window.confirm('Re-run AI extraction from the original document? Unsaved changes in this table will be overwritten.')) {
      return;
    }

    setReprocessing(true);
    setErrorMessage('');
    try {
      const response = await api.post(`/lab-reports/${id}/reprocess`);
      if (response.data?.success) {
        setSuccessMessage('Document reprocessed by AI service successfully!');
        await fetchReportDetails();
      }
    } catch (err) {
      setErrorMessage(err.response?.data?.message || 'Reprocessing failed.');
    } finally {
      setReprocessing(false);
    }
  };

  const fileUrl = report ? `/api/v1/lab-reports/${id}/file` : '';
  const isPdf = report?.fileMimeType === 'application/pdf';

  if (loading) {
    return (
      <div className="container" style={{ padding: '4rem 1rem', textAlign: 'center' }}>
        <div className="spinner" style={{ margin: '0 auto 1rem auto' }}></div>
        <p style={{ color: 'var(--text-muted)' }}>Loading report and extracted results...</p>
      </div>
    );
  }

  return (
    <div className="container" style={{ maxWidth: '1400px', paddingBottom: '3rem' }}>
      
      {/* Breadcrumb and Top Navigation */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem', flexWrap: 'wrap', gap: '0.5rem' }}>
        <div style={{ fontSize: '0.85rem' }}>
          <Link to="/labinsight/dashboard" style={{ color: 'var(--text-muted)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
            <ArrowLeft size={14} /> Back to Reports
          </Link>
          <span style={{ margin: '0 0.5rem', color: 'var(--text-light)' }}>/</span>
          <span style={{ color: 'var(--text-main)', fontWeight: 600 }}>Verify Extracted Results</span>
        </div>

        <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
          <button 
            type="button" 
            className="btn btn-outline btn-sm"
            onClick={handleReprocess}
            disabled={reprocessing || saving}
            style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}
          >
            <RefreshCw size={14} className={reprocessing ? 'spin' : ''} />
            Re-run AI OCR
          </button>

          <button 
            type="button" 
            className="btn btn-primary btn-sm"
            onClick={handleConfirmAndSave}
            disabled={saving || reprocessing || analyzing}
            style={{ display: 'flex', alignItems: 'center', gap: '0.35rem', padding: '0.45rem 1rem' }}
          >
            <Save size={15} />
            {saving ? 'Saving...' : 'Confirm & Save Results'}
          </button>

          {(report?.status === 'VERIFIED' || report?.status === 'ANALYZED') && (
            <button 
              type="button" 
              className="btn btn-sm"
              onClick={handleRunAnalysis}
              disabled={analyzing}
              style={{ display: 'flex', alignItems: 'center', gap: '0.35rem', background: '#2563eb', color: '#ffffff' }}
            >
              <Sparkles size={15} />
              {analyzing ? 'Analyzing...' : report?.status === 'ANALYZED' ? 'View AI Clinical Analysis' : 'Run AI Analysis'}
            </button>
          )}
        </div>
      </div>

      {/* Header Info Banner */}
      <div className="card" style={{ padding: '1.25rem', marginBottom: '1.5rem', background: '#ffffff' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
              <span style={{ fontSize: '1.25rem', fontWeight: 700, color: 'var(--text-main)' }}>
                {laboratoryName || 'Diagnostic Laboratory Report'}
              </span>
              <span className={`badge ${report?.status === 'VERIFIED' ? 'badge-success' : 'badge-warning'}`}>
                {report?.status}
              </span>
              {report?.extractionConfidence !== null && (
                <span className="badge" style={{ 
                  background: report.extractionConfidence >= 0.85 ? '#ecfdf5' : '#fffbeb', 
                  color: report.extractionConfidence >= 0.85 ? '#059669' : '#d97706',
                  border: `1px solid ${report.extractionConfidence >= 0.85 ? '#a7f3d0' : '#fde68a'}`
                }}>
                  Confidence: {Math.round((report.extractionConfidence || 1) * 100)}%
                </span>
              )}
            </div>
            <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>
              Patient: <strong>{report?.patientName}</strong> • Original File: {report?.originalFileName} ({(report?.sizeBytes / 1024).toFixed(1)} KB)
            </div>
          </div>

          <a 
            href={fileUrl} 
            target="_blank" 
            rel="noopener noreferrer" 
            className="btn btn-outline btn-sm"
            style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', fontSize: '0.8rem' }}
          >
            <ExternalLink size={14} /> Open Original Document
          </a>
        </div>

        {/* Editable Metadata Bar */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '0.75rem', marginTop: '1rem', paddingTop: '1rem', borderTop: '1px solid #f1f5f9' }}>
          <div>
            <label style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.2rem' }}>
              Laboratory Name
            </label>
            <input 
              type="text" 
              className="form-control" 
              style={{ fontSize: '0.85rem', padding: '0.35rem 0.6rem' }}
              value={laboratoryName} 
              onChange={(e) => setLaboratoryName(e.target.value)} 
            />
          </div>

          <div>
            <label style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.2rem' }}>
              Report Identifier
            </label>
            <input 
              type="text" 
              className="form-control" 
              style={{ fontSize: '0.85rem', padding: '0.35rem 0.6rem' }}
              value={reportIdentifier} 
              onChange={(e) => setReportIdentifier(e.target.value)} 
            />
          </div>

          <div>
            <label style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.2rem' }}>
              Collection Date
            </label>
            <input 
              type="date" 
              className="form-control" 
              style={{ fontSize: '0.85rem', padding: '0.35rem 0.6rem' }}
              value={collectionDate} 
              onChange={(e) => setCollectionDate(e.target.value)} 
            />
          </div>

          <div>
            <label style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.2rem' }}>
              Report Date
            </label>
            <input 
              type="date" 
              className="form-control" 
              style={{ fontSize: '0.85rem', padding: '0.35rem 0.6rem' }}
              value={reportDate} 
              onChange={(e) => setReportDate(e.target.value)} 
            />
          </div>

          <div>
            <label style={{ fontSize: '0.75rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.2rem' }}>
              Specimen Type
            </label>
            <select 
              className="form-control" 
              style={{ fontSize: '0.85rem', padding: '0.35rem 0.6rem' }}
              value={specimenType} 
              onChange={(e) => setSpecimenType(e.target.value)}
            >
              <option value="Blood">Blood (Whole Blood / Serum / Plasma)</option>
              <option value="Serum">Serum</option>
              <option value="Plasma">Plasma</option>
              <option value="Urine">Urine</option>
            </select>
          </div>
        </div>
      </div>

      {/* Alert Banners */}
      {errorMessage && (
        <div style={{ padding: '0.85rem 1rem', background: '#fef2f2', color: '#dc2626', border: '1px solid #fecaca', borderRadius: '8px', marginBottom: '1.25rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <AlertTriangle size={18} />
          <span style={{ fontSize: '0.85rem' }}>{errorMessage}</span>
        </div>
      )}

      {successMessage && (
        <div style={{ padding: '0.85rem 1rem', background: '#ecfdf5', color: '#059669', border: '1px solid #a7f3d0', borderRadius: '8px', marginBottom: '1.25rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <CheckCircle2 size={18} />
          <span style={{ fontSize: '0.85rem' }}>{successMessage}</span>
        </div>
      )}

      {/* Split Screen Workspace: Left = Document Preview, Right = Extracted Results Editor */}
      <div style={{ display: 'grid', gridTemplateColumns: 'minmax(350px, 45%) 1fr', gap: '1.5rem', alignItems: 'start' }}>
        
        {/* Left Pane: Original Report Viewer */}
        <div className="card" style={{ padding: '1rem', height: 'calc(100vh - 280px)', minHeight: '650px', display: 'flex', flexDirection: 'column' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem', paddingBottom: '0.5rem', borderBottom: '1px solid var(--border-color)' }}>
            <span style={{ fontSize: '0.9rem', fontWeight: 600, color: 'var(--text-main)', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <FileText size={16} /> Original Document Preview
            </span>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
              {isPdf ? 'Embedded PDF' : 'Image Scan'}
            </span>
          </div>

          <div style={{ flex: 1, background: '#f1f5f9', borderRadius: '6px', overflow: 'hidden', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            {isPdf ? (
              <iframe 
                src={`${fileUrl}#toolbar=0`} 
                title="Original Lab Report PDF"
                style={{ width: '100%', height: '100%', border: 'none' }}
              />
            ) : (
              <div style={{ overflow: 'auto', width: '100%', height: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '1rem' }}>
                <img 
                  src={fileUrl} 
                  alt="Original Lab Report Scan" 
                  style={{ maxWidth: '100%', maxHeight: '100%', objectFit: 'contain', boxShadow: '0 4px 6px rgba(0,0,0,0.1)' }} 
                />
              </div>
            )}
          </div>
        </div>

        {/* Right Pane: Human-in-the-Loop Tabular Editor */}
        <div className="card" style={{ padding: '1rem', height: 'calc(100vh - 280px)', minHeight: '650px', display: 'flex', flexDirection: 'column' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem', paddingBottom: '0.5rem', borderBottom: '1px solid var(--border-color)' }}>
            <div>
              <span style={{ fontSize: '0.9rem', fontWeight: 600, color: 'var(--text-main)', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                <Sparkles size={16} color="var(--primary-600)" />
                Human-in-the-Loop Test Verifier
              </span>
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                Verify and correct extracted values against the original document on the left.
              </span>
            </div>

            <button 
              type="button" 
              className="btn btn-outline btn-sm"
              onClick={handleAddRow}
              style={{ display: 'flex', alignItems: 'center', gap: '0.25rem', fontSize: '0.75rem' }}
            >
              <Plus size={14} /> Add Analyte
            </button>
          </div>

          {/* Table Container */}
          <div style={{ flex: 1, overflowY: 'auto' }}>
            <table className="table" style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.85rem' }}>
              <thead>
                <tr style={{ background: '#f8fafc', borderBottom: '1px solid var(--border-color)', position: 'sticky', top: 0, zIndex: 10 }}>
                  <th style={{ padding: '0.5rem', width: '28%' }}>ANALYTE / TEST</th>
                  <th style={{ padding: '0.5rem', width: '18%' }}>VALUE</th>
                  <th style={{ padding: '0.5rem', width: '14%' }}>UNIT</th>
                  <th style={{ padding: '0.5rem', width: '22%' }}>REF INTERVAL</th>
                  <th style={{ padding: '0.5rem', width: '12%' }}>FLAG</th>
                  <th style={{ padding: '0.5rem', width: '6%', textAlign: 'center' }}></th>
                </tr>
              </thead>
              <tbody>
                {testRows.map((row, index) => {
                  const isLowConf = (row.confidenceScore || 1.0) < 0.85 && !row.manuallyCorrected;
                  return (
                    <tr 
                      key={index} 
                      style={{ 
                        borderBottom: '1px solid #f1f5f9',
                        background: isLowConf ? '#fffbeb' : row.manuallyCorrected ? '#f0fdf4' : 'transparent'
                      }}
                    >
                      {/* Test Name */}
                      <td style={{ padding: '0.5rem' }}>
                        <input 
                          type="text" 
                          className="form-control"
                          style={{ fontSize: '0.82rem', padding: '0.3rem 0.5rem', fontWeight: 600 }}
                          placeholder="e.g. Hemoglobin"
                          value={row.rawTestName}
                          onChange={(e) => handleRowChange(index, 'rawTestName', e.target.value)}
                        />
                        {row.canonicalTestCode && (
                          <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)', marginTop: '0.2rem' }}>
                            LOINC: {row.loincCode || row.canonicalTestCode}
                          </div>
                        )}
                      </td>

                      {/* Measured Value */}
                      <td style={{ padding: '0.5rem' }}>
                        <input 
                          type="text" 
                          className="form-control"
                          style={{ fontSize: '0.82rem', padding: '0.3rem 0.5rem' }}
                          placeholder="Value"
                          value={row.rawValue}
                          onChange={(e) => {
                            const val = e.target.value;
                            handleRowChange(index, 'rawValue', val);
                            const parsed = parseFloat(val);
                            if (!isNaN(parsed)) {
                              handleRowChange(index, 'numericValue', parsed);
                            }
                          }}
                        />
                      </td>

                      {/* Unit */}
                      <td style={{ padding: '0.5rem' }}>
                        <input 
                          type="text" 
                          className="form-control"
                          style={{ fontSize: '0.82rem', padding: '0.3rem 0.5rem' }}
                          placeholder="Unit"
                          value={row.rawUnit || ''}
                          onChange={(e) => handleRowChange(index, 'rawUnit', e.target.value)}
                        />
                      </td>

                      {/* Reference Range Low - High */}
                      <td style={{ padding: '0.5rem' }}>
                        <div style={{ display: 'flex', gap: '0.25rem', alignItems: 'center' }}>
                          <input 
                            type="number" 
                            step="any"
                            className="form-control"
                            style={{ fontSize: '0.78rem', padding: '0.25rem 0.35rem', width: '50%' }}
                            placeholder="Low"
                            value={row.refRangeLow}
                            onChange={(e) => handleRowChange(index, 'refRangeLow', e.target.value)}
                          />
                          <span style={{ color: 'var(--text-light)' }}>-</span>
                          <input 
                            type="number" 
                            step="any"
                            className="form-control"
                            style={{ fontSize: '0.78rem', padding: '0.25rem 0.35rem', width: '50%' }}
                            placeholder="High"
                            value={row.refRangeHigh}
                            onChange={(e) => handleRowChange(index, 'refRangeHigh', e.target.value)}
                          />
                        </div>
                      </td>

                      {/* Flag Selector */}
                      <td style={{ padding: '0.5rem' }}>
                        <select 
                          className="form-control"
                          style={{ 
                            fontSize: '0.75rem', 
                            padding: '0.3rem 0.4rem',
                            color: row.computedFlag === 'LOW' || row.computedFlag === 'HIGH' ? '#dc2626' : row.computedFlag === 'NORMAL' ? '#059669' : 'inherit',
                            fontWeight: 600
                          }}
                          value={row.computedFlag}
                          onChange={(e) => handleRowChange(index, 'computedFlag', e.target.value)}
                        >
                          <option value="NORMAL">NORMAL</option>
                          <option value="LOW">LOW</option>
                          <option value="HIGH">HIGH</option>
                          <option value="CRITICAL_REVIEW_REQUIRED">CRITICAL</option>
                          <option value="UNKNOWN_REFERENCE_RANGE">UNKNOWN</option>
                        </select>
                      </td>

                      {/* Action: Delete */}
                      <td style={{ padding: '0.5rem', textAlign: 'center' }}>
                        <button 
                          type="button" 
                          onClick={() => handleDeleteRow(index)}
                          style={{ background: 'none', border: 'none', color: '#94a3b8', cursor: 'pointer', padding: '0.25rem' }}
                          title="Remove row"
                        >
                          <Trash2 size={15} hover={{ color: '#dc2626' }} />
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>

          {/* Bottom Summary & Confirmation */}
          <div style={{ paddingTop: '0.85rem', marginTop: '0.5rem', borderTop: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
              Total Analytes: <strong>{testRows.length}</strong>
            </span>

            <button 
              type="button" 
              className="btn btn-primary"
              onClick={handleConfirmAndSave}
              disabled={saving || reprocessing}
              style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', padding: '0.5rem 1.25rem' }}
            >
              <CheckCircle2 size={16} />
              {saving ? 'Verifying...' : 'Save & Confirm Results'}
            </button>
          </div>

        </div>

      </div>

    </div>
  );
};
