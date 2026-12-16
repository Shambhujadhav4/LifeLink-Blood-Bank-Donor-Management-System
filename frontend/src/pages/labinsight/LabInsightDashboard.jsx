import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/client';
import { 
  FileText, 
  UploadCloud, 
  CheckCircle2, 
  AlertTriangle, 
  Clock, 
  Eye, 
  ArrowRight, 
  Filter, 
  Search,
  Activity,
  ShieldAlert,
  GitCompare
} from 'lucide-react';

export const LabInsightDashboard = () => {
  const { user, role } = useAuth();
  const navigate = useNavigate();

  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [searchTerm, setSearchTerm] = useState('');

  useEffect(() => {
    fetchReports();
  }, [statusFilter]);

  const fetchReports = async () => {
    setLoading(true);
    setError('');
    try {
      let url = '/lab-reports?page=0&size=20';
      if (statusFilter !== 'ALL') {
        url += `&status=${statusFilter}`;
      }
      const response = await api.get(url);
      if (response.data?.success && response.data?.data?.content) {
        setReports(response.data.data.content);
      } else {
        setReports([]);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load laboratory reports.');
    } finally {
      setLoading(false);
    }
  };

  const filteredReports = reports.filter((r) => {
    if (!searchTerm) return true;
    const term = searchTerm.toLowerCase();
    return (
      (r.laboratoryName && r.laboratoryName.toLowerCase().includes(term)) ||
      (r.patientName && r.patientName.toLowerCase().includes(term)) ||
      (r.originalFileName && r.originalFileName.toLowerCase().includes(term)) ||
      (r.reportIdentifier && r.reportIdentifier.toLowerCase().includes(term))
    );
  });

  const totalCount = reports.length;
  const verifiedCount = reports.filter((r) => r.status === 'VERIFIED' || r.status === 'ANALYZED').length;
  const pendingCount = reports.filter((r) => r.status === 'UPLOADED' || r.status === 'EXTRACTED' || r.status === 'PROCESSING').length;
  const criticalCount = reports.reduce((acc, curr) => acc + (curr.criticalResultCount || 0), 0);

  const getStatusBadge = (status) => {
    switch (status) {
      case 'VERIFIED':
        return <span className="badge badge-success" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}><CheckCircle2 size={12} /> Verified</span>;
      case 'ANALYZED':
        return <span className="badge badge-info" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}><Activity size={12} /> Analyzed</span>;
      case 'EXTRACTED':
        return <span className="badge badge-warning" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}><Clock size={12} /> Needs Verification</span>;
      case 'PROCESSING':
        return <span className="badge" style={{ background: '#e0e7ff', color: '#4338ca', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}><Clock size={12} /> AI Processing</span>;
      case 'FAILED':
        return <span className="badge badge-danger" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}><AlertTriangle size={12} /> Extraction Failed</span>;
      default:
        return <span className="badge badge-secondary">{status}</span>;
    }
  };

  return (
    <div className="container" style={{ paddingBottom: '3rem' }}>
      
      {/* Page Header */}
      <div className="page-header" style={{ marginBottom: '1.5rem' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <span style={{ 
              background: 'linear-gradient(135deg, #e02424, #9b1c1c)', 
              color: '#ffffff', 
              padding: '0.25rem 0.5rem', 
              borderRadius: '6px', 
              fontSize: '0.75rem', 
              fontWeight: 700, 
              letterSpacing: '0.05em' 
            }}>
              AI DECISION-SUPPORT
            </span>
          </div>
          <h1 className="page-title" style={{ marginTop: '0.25rem' }}>
            LabInsight AI — Laboratory Report Intelligence
          </h1>
          <p className="page-subtitle">
            Extract, standardize, verify, and cross-compare multi-laboratory blood test reports with clinical evidence.
          </p>
        </div>

        <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}>
          <Link to="/labinsight/compare" className="btn btn-outline" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <GitCompare size={18} />
            Compare Reports
          </Link>
          <Link to="/labinsight/upload" className="btn btn-primary" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <UploadCloud size={18} />
            Upload Lab Report
          </Link>
        </div>
      </div>

      {/* Clinical Disclaimer Banner */}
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
          <strong>Clinical Decision-Support Scope Notice:</strong> LifeLink LabInsight AI is an evidence-based clinical decision-support and laboratory report interpretation assistant. It does <em>not</em> provide definitive medical diagnoses, nor does it recommend medications or therapeutic interventions automatically. All findings require review and confirmation by a qualified licensed physician.
        </div>
      </div>

      {/* Key Metrics Grid */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '1rem', marginBottom: '2rem' }}>
        <div className="card" style={{ padding: '1.25rem', borderLeft: '4px solid var(--primary-600)' }}>
          <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>Total Reports</div>
          <div style={{ fontSize: '1.85rem', fontWeight: 700, color: 'var(--text-main)', marginTop: '0.25rem' }}>
            {totalCount}
          </div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>Diagnostic tests recorded</div>
        </div>

        <div className="card" style={{ padding: '1.25rem', borderLeft: '4px solid #d97706' }}>
          <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>Pending Human Verification</div>
          <div style={{ fontSize: '1.85rem', fontWeight: 700, color: '#d97706', marginTop: '0.25rem' }}>
            {pendingCount}
          </div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>Requires patient/doctor check</div>
        </div>

        <div className="card" style={{ padding: '1.25rem', borderLeft: '4px solid #059669' }}>
          <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>Verified Reports</div>
          <div style={{ fontSize: '1.85rem', fontWeight: 700, color: '#059669', marginTop: '0.25rem' }}>
            {verifiedCount}
          </div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>Standardized & confirmed</div>
        </div>

        <div className="card" style={{ padding: '1.25rem', borderLeft: '4px solid #dc2626' }}>
          <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>Critical Attention Alerts</div>
          <div style={{ fontSize: '1.85rem', fontWeight: 700, color: '#dc2626', marginTop: '0.25rem' }}>
            {criticalCount}
          </div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>Exceeding critical panic limits</div>
        </div>
      </div>

      {/* Filter and Search Bar */}
      <div className="card" style={{ padding: '1rem', marginBottom: '1.5rem', display: 'flex', gap: '1rem', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flex: '1', minWidth: '250px' }}>
          <Search size={18} color="var(--text-muted)" />
          <input 
            type="text"
            className="form-control"
            placeholder="Search by laboratory, patient, or filename..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            style={{ width: '100%' }}
          />
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <Filter size={16} color="var(--text-muted)" />
          <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-muted)' }}>Status:</span>
          <select 
            className="form-control"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            style={{ width: 'auto', padding: '0.4rem 0.75rem' }}
          >
            <option value="ALL">All Statuses</option>
            <option value="EXTRACTED">Needs Verification</option>
            <option value="VERIFIED">Verified</option>
            <option value="ANALYZED">Analyzed</option>
            <option value="FAILED">Failed</option>
          </select>
        </div>
      </div>

      {/* Reports Table Card */}
      <div className="card" style={{ overflow: 'hidden' }}>
        {error && (
          <div style={{ padding: '1rem', background: '#fef2f2', color: '#dc2626', borderBottom: '1px solid #fecaca', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <AlertTriangle size={18} />
            {error}
          </div>
        )}

        {loading ? (
          <div style={{ padding: '3rem', textAlign: 'center', color: 'var(--text-muted)' }}>
            <div className="spinner" style={{ margin: '0 auto 1rem auto' }}></div>
            Loading laboratory reports...
          </div>
        ) : filteredReports.length === 0 ? (
          <div style={{ padding: '4rem 2rem', textAlign: 'center', color: 'var(--text-muted)' }}>
            <FileText size={48} style={{ margin: '0 auto 1rem auto', opacity: 0.3 }} />
            <h3 style={{ fontSize: '1.1rem', fontWeight: 600, color: 'var(--text-main)', marginBottom: '0.5rem' }}>
              No laboratory reports found
            </h3>
            <p style={{ fontSize: '0.9rem', maxWidth: '400px', margin: '0 auto 1.5rem auto' }}>
              Upload your blood test reports (PDF or image) to extract and standardize laboratory test markers.
            </p>
            <Link to="/labinsight/upload" className="btn btn-primary" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem' }}>
              <UploadCloud size={18} />
              Upload First Report
            </Link>
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table" style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ background: '#f8fafc', borderBottom: '1px solid var(--border-color)', textAlign: 'left' }}>
                  <th style={{ padding: '0.85rem 1rem', fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-muted)' }}>LABORATORY & DATE</th>
                  <th style={{ padding: '0.85rem 1rem', fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-muted)' }}>PATIENT</th>
                  <th style={{ padding: '0.85rem 1rem', fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-muted)' }}>TESTS EXTRACTED</th>
                  <th style={{ padding: '0.85rem 1rem', fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-muted)' }}>FINDINGS</th>
                  <th style={{ padding: '0.85rem 1rem', fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-muted)' }}>STATUS</th>
                  <th style={{ padding: '0.85rem 1rem', fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-muted)', textAlign: 'right' }}>ACTIONS</th>
                </tr>
              </thead>
              <tbody>
                {filteredReports.map((report) => (
                  <tr key={report.id} style={{ borderBottom: '1px solid var(--border-color)' }}>
                    <td style={{ padding: '1rem' }}>
                      <div style={{ fontWeight: 600, color: 'var(--text-main)' }}>
                        {report.laboratoryName || 'Diagnostic Laboratory'}
                      </div>
                      <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                        Collected: {report.collectionDate || (report.createdAt ? new Date(report.createdAt).toLocaleDateString() : 'N/A')}
                        {report.reportIdentifier && ` • ID: ${report.reportIdentifier}`}
                      </div>
                    </td>

                    <td style={{ padding: '1rem' }}>
                      <div style={{ fontWeight: 500 }}>{report.patientName || 'Patient'}</div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                        File: {report.originalFileName}
                      </div>
                    </td>

                    <td style={{ padding: '1rem' }}>
                      <span style={{ fontWeight: 600 }}>{report.testResultCount || 0}</span> analytes
                      {report.extractionConfidence !== null && (
                        <div style={{ fontSize: '0.75rem', color: report.extractionConfidence >= 0.85 ? '#059669' : '#d97706' }}>
                          Confidence: {Math.round((report.extractionConfidence || 1) * 100)}%
                        </div>
                      )}
                    </td>

                    <td style={{ padding: '1rem' }}>
                      <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap' }}>
                        {report.criticalResultCount > 0 && (
                          <span className="badge badge-danger" style={{ fontSize: '0.7rem' }}>
                            {report.criticalResultCount} Critical
                          </span>
                        )}
                        {report.abnormalResultCount > 0 && (
                          <span className="badge badge-warning" style={{ fontSize: '0.7rem' }}>
                            {report.abnormalResultCount} Abnormal
                          </span>
                        )}
                        {report.criticalResultCount === 0 && report.abnormalResultCount === 0 && (
                          <span className="badge badge-success" style={{ fontSize: '0.7rem' }}>
                            All Normal
                          </span>
                        )}
                      </div>
                    </td>

                    <td style={{ padding: '1rem' }}>
                      {getStatusBadge(report.status)}
                    </td>

                    <td style={{ padding: '1rem', textAlign: 'right' }}>
                      <div style={{ display: 'inline-flex', gap: '0.5rem', alignItems: 'center' }}>
                        {report.status === 'EXTRACTED' || report.status === 'UPLOADED' || report.status === 'FAILED' ? (
                          <Link 
                            to={`/labinsight/reports/${report.id}/verify`} 
                            className="btn btn-primary btn-sm"
                            style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', fontSize: '0.8rem' }}
                          >
                            Verify Results <ArrowRight size={14} />
                          </Link>
                        ) : (
                          <Link 
                            to={`/labinsight/reports/${report.id}/verify`} 
                            className="btn btn-outline btn-sm"
                            style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem', fontSize: '0.8rem' }}
                          >
                            <Eye size={14} /> View Details
                          </Link>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

    </div>
  );
};
