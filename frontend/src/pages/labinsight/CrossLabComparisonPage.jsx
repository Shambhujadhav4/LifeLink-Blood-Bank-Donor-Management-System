import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/client';
import { 
  GitCompare, 
  ArrowLeft, 
  Calendar, 
  Building, 
  TrendingUp, 
  TrendingDown, 
  AlertTriangle, 
  CheckCircle2, 
  Info, 
  ShieldAlert, 
  Activity,
  ArrowRight,
  Layers,
  ChevronRight,
  RefreshCw
} from 'lucide-react';

export const CrossLabComparisonPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [availableReports, setAvailableReports] = useState([]);
  const [selectedBaselineId, setSelectedBaselineId] = useState('');
  const [selectedComparativeId, setSelectedComparativeId] = useState('');
  
  const [comparison, setComparison] = useState(null);
  const [loading, setLoading] = useState(false);
  const [loadingReports, setLoadingReports] = useState(true);
  const [errorMessage, setErrorMessage] = useState('');
  const [selectedChartAnalyte, setSelectedChartAnalyte] = useState('');

  useEffect(() => {
    fetchAvailableReports();
    if (id) {
      fetchComparisonById(id);
    }
  }, [id]);

  const fetchAvailableReports = async () => {
    setLoadingReports(true);
    try {
      const response = await api.get('/lab-reports?page=0&size=50');
      if (response.data?.success && response.data?.data?.content) {
        // Filter reports that have test results
        const valid = response.data.data.content.filter((r) => r.testResultCount > 0);
        setAvailableReports(valid);
        if (valid.length >= 2 && !id) {
          // Default: baseline = older report, comparative = newer report
          setSelectedBaselineId(valid[1].id);
          setSelectedComparativeId(valid[0].id);
        } else if (valid.length === 1 && !id) {
          setSelectedBaselineId(valid[0].id);
        }
      }
    } catch (err) {
      setErrorMessage('Failed to load laboratory reports list.');
    } finally {
      setLoadingReports(false);
    }
  };

  const fetchComparisonById = async (comparisonId) => {
    setLoading(true);
    setErrorMessage('');
    try {
      const response = await api.get(`/lab-reports/comparisons/${comparisonId}`);
      if (response.data?.success && response.data?.data) {
        const data = response.data.data;
        setComparison(data);
        setSelectedBaselineId(data.baselineReportId);
        setSelectedComparativeId(data.comparativeReportId);
        if (data.matchingTestsDelta && data.matchingTestsDelta.length > 0) {
          setSelectedChartAnalyte(data.matchingTestsDelta[0].canonicalTestCode || data.matchingTestsDelta[0].displayName);
        }
      }
    } catch (err) {
      setErrorMessage(err.response?.data?.message || 'Failed to load comparison details.');
    } finally {
      setLoading(false);
    }
  };

  const handleRunComparison = async (e) => {
    e.preventDefault();
    if (!selectedBaselineId || !selectedComparativeId) {
      setErrorMessage('Please select both a baseline report and a comparative report.');
      return;
    }

    if (selectedBaselineId === selectedComparativeId) {
      setErrorMessage('Baseline and comparative reports must be different.');
      return;
    }

    setLoading(true);
    setErrorMessage('');
    try {
      const payload = {
        baselineReportId: selectedBaselineId,
        comparativeReportId: selectedComparativeId
      };
      const response = await api.post('/lab-reports/comparisons', payload);
      if (response.data?.success && response.data?.data) {
        const data = response.data.data;
        setComparison(data);
        if (data.matchingTestsDelta && data.matchingTestsDelta.length > 0) {
          setSelectedChartAnalyte(data.matchingTestsDelta[0].canonicalTestCode || data.matchingTestsDelta[0].displayName);
        }
      }
    } catch (err) {
      setErrorMessage(err.response?.data?.message || 'Failed to perform cross-laboratory comparison.');
    } finally {
      setLoading(false);
    }
  };

  // Helper for Chart calculation
  const currentChartItem = comparison?.matchingTestsDelta?.find(
    (item) => (item.canonicalTestCode || item.displayName) === selectedChartAnalyte
  );

  return (
    <div className="container" style={{ maxWidth: '1280px', paddingBottom: '3rem' }}>
      
      {/* Breadcrumb Navigation */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem', flexWrap: 'wrap', gap: '0.5rem' }}>
        <div style={{ fontSize: '0.85rem' }}>
          <Link to="/labinsight/dashboard" style={{ color: 'var(--text-muted)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
            <ArrowLeft size={14} /> LabInsight Dashboard
          </Link>
          <span style={{ margin: '0 0.5rem', color: 'var(--text-light)' }}>/</span>
          <span style={{ color: 'var(--text-main)', fontWeight: 600 }}>Cross-Laboratory Comparison</span>
        </div>
      </div>

      {/* Page Header */}
      <div className="page-header" style={{ marginBottom: '1.5rem' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <span style={{ 
              background: 'linear-gradient(135deg, #2563eb, #1d4ed8)', 
              color: '#ffffff', 
              padding: '0.2rem 0.5rem', 
              borderRadius: '5px', 
              fontSize: '0.75rem', 
              fontWeight: 700 
            }}>
              DELTA ENGINE
            </span>
          </div>
          <h1 className="page-title" style={{ marginTop: '0.25rem' }}>
            Cross-Laboratory Comparison & Longitudinal Trends
          </h1>
          <p className="page-subtitle">
            Compare equivalent blood test results across different diagnostic laboratories, normalize measurement units, and detect physiological shifts.
          </p>
        </div>
      </div>

      {/* Clinical Notice Banner */}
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
          <strong>Cross-Laboratory Methodological Advisory:</strong> Numerical variations between different diagnostic centers may reflect analytical methodology (e.g. enzymatic assays vs. immunoassay calibration), reagent sensitivity, or differing reference ranges rather than true physiological progression. All significant divergences must be reviewed by a licensed clinician.
        </div>
      </div>

      {/* Report Selection Form Card */}
      <div className="card" style={{ padding: '1.5rem', marginBottom: '1.75rem' }}>
        <h2 style={{ fontSize: '1.05rem', fontWeight: 600, color: 'var(--text-main)', marginBottom: '1rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
          <GitCompare size={18} color="var(--primary-600)" />
          Select Reports for Comparison
        </h2>

        {errorMessage && (
          <div style={{ padding: '0.75rem 1rem', background: '#fef2f2', color: '#dc2626', border: '1px solid #fecaca', borderRadius: '6px', marginBottom: '1rem', display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.85rem' }}>
            <AlertTriangle size={16} />
            {errorMessage}
          </div>
        )}

        <form onSubmit={handleRunComparison}>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '1.25rem', alignItems: 'end' }}>
            
            {/* Baseline Report Selector */}
            <div>
              <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.35rem' }}>
                Baseline Report (Initial Reference)
              </label>
              <select 
                className="form-control"
                value={selectedBaselineId}
                onChange={(e) => setSelectedBaselineId(e.target.value)}
                disabled={loadingReports || loading}
                style={{ fontSize: '0.85rem', padding: '0.5rem 0.75rem' }}
              >
                <option value="">-- Choose Baseline Report --</option>
                {availableReports.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.laboratoryName || 'Diagnostic Lab'} • {r.collectionDate || (r.createdAt ? new Date(r.createdAt).toLocaleDateString() : 'Date N/A')} ({r.testResultCount} tests)
                  </option>
                ))}
              </select>
            </div>

            {/* Comparative Report Selector */}
            <div>
              <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)', display: 'block', marginBottom: '0.35rem' }}>
                Comparative Report (Follow-up / Second Lab)
              </label>
              <select 
                className="form-control"
                value={selectedComparativeId}
                onChange={(e) => setSelectedComparativeId(e.target.value)}
                disabled={loadingReports || loading}
                style={{ fontSize: '0.85rem', padding: '0.5rem 0.75rem' }}
              >
                <option value="">-- Choose Comparative Report --</option>
                {availableReports.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.laboratoryName || 'Diagnostic Lab'} • {r.collectionDate || (r.createdAt ? new Date(r.createdAt).toLocaleDateString() : 'Date N/A')} ({r.testResultCount} tests)
                  </option>
                ))}
              </select>
            </div>

            {/* Run Button */}
            <div>
              <button 
                type="submit" 
                className="btn btn-primary"
                disabled={loading || loadingReports || !selectedBaselineId || !selectedComparativeId}
                style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', width: '100%', padding: '0.55rem 1.25rem' }}
              >
                {loading ? (
                  <>
                    <RefreshCw size={16} className="spin" />
                    Calculating Delta...
                  </>
                ) : (
                  <>
                    <GitCompare size={16} />
                    Compare Reports
                  </>
                )}
              </button>
            </div>

          </div>
        </form>
      </div>

      {/* Comparison Results Section */}
      {comparison && (
        <div>
          
          {/* Comparison Overview Metrics */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '1rem', marginBottom: '1.75rem' }}>
            
            <div className="card" style={{ padding: '1.25rem', borderLeft: '4px solid #2563eb' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontWeight: 600 }}>MATCHING ANALYTES</div>
              <div style={{ fontSize: '1.85rem', fontWeight: 700, color: 'var(--text-main)', marginTop: '0.2rem' }}>
                {comparison.matchingTestsCount}
              </div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Mapped to canonical LOINC codes</div>
            </div>

            <div className="card" style={{ padding: '1.25rem', borderLeft: '4px solid #dc2626' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontWeight: 600 }}>SIGNIFICANT SHIFTS (&gt; 20%)</div>
              <div style={{ fontSize: '1.85rem', fontWeight: 700, color: (comparison.significantDiscrepancies?.length || 0) > 0 ? '#dc2626' : '#059669', marginTop: '0.2rem' }}>
                {comparison.significantDiscrepancies?.length || 0}
              </div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Noteworthy longitudinal deviations</div>
            </div>

            <div className="card" style={{ padding: '1.25rem', borderLeft: '4px solid #059669' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontWeight: 600 }}>BASELINE LAB & DATE</div>
              <div style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-main)', marginTop: '0.25rem' }}>
                {comparison.baselineLaboratoryName || 'Diagnostic Lab 1'}
              </div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{comparison.baselineCollectionDate || 'Date N/A'}</div>
            </div>

            <div className="card" style={{ padding: '1.25rem', borderLeft: '4px solid #7c3aed' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontWeight: 600 }}>COMPARATIVE LAB & DATE</div>
              <div style={{ fontSize: '1rem', fontWeight: 700, color: 'var(--text-main)', marginTop: '0.25rem' }}>
                {comparison.comparativeLaboratoryName || 'Diagnostic Lab 2'}
              </div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{comparison.comparativeCollectionDate || 'Date N/A'}</div>
            </div>

          </div>

          {/* Divergence Summary Box */}
          {comparison.clinicalDivergenceSummary && (
            <div className="card" style={{ padding: '1.25rem', marginBottom: '1.75rem', background: '#f8fafc', border: '1px solid #e2e8f0' }}>
              <h3 style={{ fontSize: '0.9rem', fontWeight: 700, color: 'var(--text-main)', marginBottom: '0.35rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                <Info size={16} color="#2563eb" /> Clinical Summary of Divergence
              </h3>
              <p style={{ fontSize: '0.85rem', color: '#334155', lineHeight: 1.5 }}>
                {comparison.clinicalDivergenceSummary}
              </p>
            </div>
          )}

          {/* Interactive Trend Visualizer */}
          <div className="card" style={{ padding: '1.5rem', marginBottom: '1.75rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem', flexWrap: 'wrap', gap: '0.75rem' }}>
              <div>
                <h3 style={{ fontSize: '1.05rem', fontWeight: 700, color: 'var(--text-main)', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                  <Activity size={18} color="var(--primary-600)" />
                  Longitudinal Trend Visualizer
                </h3>
                <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                  Interactive trajectory graph between baseline and comparative test dates
                </span>
              </div>

              {/* Analyte Dropdown for Chart */}
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)' }}>Analyte:</span>
                <select 
                  className="form-control"
                  style={{ width: 'auto', fontSize: '0.85rem', padding: '0.35rem 0.6rem' }}
                  value={selectedChartAnalyte}
                  onChange={(e) => setSelectedChartAnalyte(e.target.value)}
                >
                  {comparison.matchingTestsDelta?.map((item, idx) => (
                    <option key={idx} value={item.canonicalTestCode || item.displayName}>
                      {item.displayName} ({item.baselineUnit})
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {/* SVG Trend Graph Component */}
            {currentChartItem ? (
              <div style={{ background: '#ffffff', border: '1px solid #e2e8f0', borderRadius: '8px', padding: '1.5rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '1rem', fontSize: '0.85rem' }}>
                  <div>
                    <span style={{ fontWeight: 700, fontSize: '1.1rem' }}>{currentChartItem.displayName}</span>
                    <span style={{ color: 'var(--text-muted)', marginLeft: '0.5rem' }}>({currentChartItem.baselineUnit})</span>
                  </div>
                  <div>
                    <span style={{ 
                      fontWeight: 700, 
                      color: (currentChartItem.percentageChange || 0) > 0 ? '#dc2626' : (currentChartItem.percentageChange || 0) < 0 ? '#2563eb' : '#059669',
                      display: 'inline-flex',
                      alignItems: 'center',
                      gap: '0.2rem'
                    }}>
                      {(currentChartItem.percentageChange || 0) > 0 ? <TrendingUp size={16} /> : <TrendingDown size={16} />}
                      {currentChartItem.absoluteChange > 0 ? `+${currentChartItem.absoluteChange}` : currentChartItem.absoluteChange} {currentChartItem.baselineUnit} 
                      {currentChartItem.percentageChange !== null && ` (${currentChartItem.percentageChange > 0 ? `+${currentChartItem.percentageChange}` : currentChartItem.percentageChange}%)`}
                    </span>
                  </div>
                </div>

                {/* SVG Canvas */}
                <div style={{ width: '100%', height: '220px', position: 'relative' }}>
                  <svg width="100%" height="100%" viewBox="0 0 600 200" preserveAspectRatio="none">
                    {/* Background Grid */}
                    <line x1="50" y1="30" x2="550" y2="30" stroke="#f1f5f9" strokeWidth="1" />
                    <line x1="50" y1="90" x2="550" y2="90" stroke="#f1f5f9" strokeWidth="1" />
                    <line x1="50" y1="150" x2="550" y2="150" stroke="#f1f5f9" strokeWidth="1" />

                    {/* Trend Line */}
                    <line 
                      x1="120" 
                      y1={140 - Math.min(100, Math.max(10, (currentChartItem.baselineValue / (Math.max(currentChartItem.baselineValue, currentChartItem.comparativeValue) * 1.3 || 1)) * 120))} 
                      x2="480" 
                      y2={140 - Math.min(100, Math.max(10, (currentChartItem.comparativeValue / (Math.max(currentChartItem.baselineValue, currentChartItem.comparativeValue) * 1.3 || 1)) * 120))} 
                      stroke="#2563eb" 
                      strokeWidth="3" 
                      strokeDasharray="0"
                    />

                    {/* Baseline Point */}
                    <circle 
                      cx="120" 
                      cy={140 - Math.min(100, Math.max(10, (currentChartItem.baselineValue / (Math.max(currentChartItem.baselineValue, currentChartItem.comparativeValue) * 1.3 || 1)) * 120))} 
                      r="6" 
                      fill="#2563eb" 
                    />
                    {/* Comparative Point */}
                    <circle 
                      cx="480" 
                      cy={140 - Math.min(100, Math.max(10, (currentChartItem.comparativeValue / (Math.max(currentChartItem.baselineValue, currentChartItem.comparativeValue) * 1.3 || 1)) * 120))} 
                      r="6" 
                      fill="#7c3aed" 
                    />

                    {/* Point Labels */}
                    <text 
                      x="120" 
                      y={120 - Math.min(100, Math.max(10, (currentChartItem.baselineValue / (Math.max(currentChartItem.baselineValue, currentChartItem.comparativeValue) * 1.3 || 1)) * 120))} 
                      textAnchor="middle" 
                      fontSize="12" 
                      fontWeight="700" 
                      fill="#1e293b"
                    >
                      {currentChartItem.baselineValue} {currentChartItem.baselineUnit}
                    </text>

                    <text 
                      x="480" 
                      y={120 - Math.min(100, Math.max(10, (currentChartItem.comparativeValue / (Math.max(currentChartItem.baselineValue, currentChartItem.comparativeValue) * 1.3 || 1)) * 120))} 
                      textAnchor="middle" 
                      fontSize="12" 
                      fontWeight="700" 
                      fill="#1e293b"
                    >
                      {currentChartItem.comparativeValue} {currentChartItem.comparativeUnit}
                    </text>

                    {/* X Axis Labels */}
                    <text x="120" y="180" textAnchor="middle" fontSize="11" fill="#64748b">
                      Baseline: {comparison.baselineCollectionDate || 'Date 1'}
                    </text>
                    <text x="120" y="195" textAnchor="middle" fontSize="10" fill="#94a3b8">
                      ({comparison.baselineLaboratoryName})
                    </text>

                    <text x="480" y="180" textAnchor="middle" fontSize="11" fill="#64748b">
                      Comparative: {comparison.comparativeCollectionDate || 'Date 2'}
                    </text>
                    <text x="480" y="195" textAnchor="middle" fontSize="10" fill="#94a3b8">
                      ({comparison.comparativeLaboratoryName})
                    </text>
                  </svg>
                </div>

                {/* Reference ranges comparison footer */}
                <div style={{ marginTop: '1rem', paddingTop: '0.75rem', borderTop: '1px solid #f1f5f9', display: 'flex', justifyContent: 'space-between', fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                  <div>
                    Baseline Ref: <strong>{currentChartItem.baselineRefRange || 'Unspecified'}</strong>
                  </div>
                  <div>
                    Comparative Ref: <strong>{currentChartItem.comparativeRefRange || 'Unspecified'}</strong>
                  </div>
                </div>
              </div>
            ) : (
              <div style={{ padding: '2rem', textAlign: 'center', color: 'var(--text-muted)' }}>
                No matching analyte selected for plotting.
              </div>
            )}
          </div>

          {/* Longitudinal Delta Table Card */}
          <div className="card" style={{ overflow: 'hidden' }}>
            <div style={{ padding: '1rem 1.25rem', borderBottom: '1px solid var(--border-color)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3 style={{ fontSize: '0.95rem', fontWeight: 700, color: 'var(--text-main)', margin: 0 }}>
                Analyte Cross-Comparison Table
              </h3>
              <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                Showing <strong>{comparison.matchingTestsDelta?.length || 0}</strong> equivalent biomarkers
              </span>
            </div>

            <div className="table-responsive">
              <table className="table" style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.85rem' }}>
                <thead>
                  <tr style={{ background: '#f8fafc', borderBottom: '1px solid var(--border-color)', textAlign: 'left' }}>
                    <th style={{ padding: '0.75rem 1rem' }}>ANALYTE</th>
                    <th style={{ padding: '0.75rem 1rem' }}>BASELINE RESULT</th>
                    <th style={{ padding: '0.75rem 1rem' }}>COMPARATIVE RESULT</th>
                    <th style={{ padding: '0.75rem 1rem' }}>ABSOLUTE DELTA (&Delta;)</th>
                    <th style={{ padding: '0.75rem 1rem' }}>PERCENT CHANGE (%&Delta;)</th>
                    <th style={{ padding: '0.75rem 1rem' }}>METHODOLOGY & CONTEXT</th>
                  </tr>
                </thead>
                <tbody>
                  {comparison.matchingTestsDelta?.map((item, idx) => {
                    const isSig = item.is_statistically_significant || Math.abs(item.percentage_change || 0) >= 20.0;
                    return (
                      <tr key={idx} style={{ borderBottom: '1px solid var(--border-color)', background: isSig ? '#fffbeb' : 'transparent' }}>
                        
                        {/* Analyte Name */}
                        <td style={{ padding: '0.85rem 1rem' }}>
                          <div style={{ fontWeight: 600, color: 'var(--text-main)' }}>
                            {item.displayName}
                          </div>
                          {item.canonicalTestCode && (
                            <div style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>
                              LOINC: {item.canonicalTestCode}
                            </div>
                          )}
                        </td>

                        {/* Baseline */}
                        <td style={{ padding: '0.85rem 1rem' }}>
                          <span style={{ fontWeight: 600 }}>{item.baselineValue}</span> {item.baselineUnit}
                          {item.baselineRefRange && (
                            <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>
                              Ref: {item.baselineRefRange}
                            </div>
                          )}
                        </td>

                        {/* Comparative */}
                        <td style={{ padding: '0.85rem 1rem' }}>
                          <span style={{ fontWeight: 600 }}>{item.comparativeValue}</span> {item.comparativeUnit}
                          {item.comparativeRefRange && (
                            <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>
                              Ref: {item.comparativeRefRange}
                            </div>
                          )}
                        </td>

                        {/* Absolute Delta */}
                        <td style={{ padding: '0.85rem 1rem' }}>
                          <span style={{ fontWeight: 600 }}>
                            {item.absoluteChange > 0 ? `+${item.absoluteChange}` : item.absoluteChange}
                          </span> {item.baselineUnit}
                        </td>

                        {/* Percent Change */}
                        <td style={{ padding: '0.85rem 1rem' }}>
                          {item.percentageChange !== null ? (
                            <span 
                              className={`badge ${isSig ? 'badge-danger' : Math.abs(item.percentageChange) > 10 ? 'badge-warning' : 'badge-success'}`}
                              style={{ display: 'inline-flex', alignItems: 'center', gap: '0.2rem', fontSize: '0.78rem' }}
                            >
                              {item.percentageChange > 0 ? <TrendingUp size={12} /> : item.percentageChange < 0 ? <TrendingDown size={12} /> : null}
                              {item.percentageChange > 0 ? `+${item.percentageChange}%` : `${item.percentageChange}%`}
                            </span>
                          ) : (
                            <span style={{ color: 'var(--text-light)' }}>N/A</span>
                          )}
                        </td>

                        {/* Discrepancy Warnings */}
                        <td style={{ padding: '0.85rem 1rem' }}>
                          {item.methodologicalDiscrepancyWarning ? (
                            <div style={{ fontSize: '0.75rem', color: '#b45309', display: 'flex', alignItems: 'flex-start', gap: '0.3rem' }}>
                              <AlertTriangle size={14} style={{ flexShrink: 0, marginTop: '1px' }} />
                              {item.methodologicalDiscrepancyWarning}
                            </div>
                          ) : (
                            <span style={{ fontSize: '0.75rem', color: '#059669', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                              <CheckCircle2 size={13} /> Harmonized
                            </span>
                          )}
                        </td>

                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>

          </div>

        </div>
      )}

    </div>
  );
};
