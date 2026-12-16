import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/client';
import { 
  Stethoscope, 
  CheckCircle2, 
  AlertTriangle, 
  Clock, 
  Eye, 
  ArrowRight, 
  UserCheck, 
  Search, 
  Filter,
  ShieldAlert,
  ArrowLeft
} from 'lucide-react';

export const DoctorReviewQueuePage = () => {
  const { user, role } = useAuth();

  const [analyses, setAnalyses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState('');
  const [searchTerm, setSearchTerm] = useState('');

  useEffect(() => {
    fetchQueue();
  }, []);

  const fetchQueue = async () => {
    setLoading(true);
    setErrorMessage('');
    try {
      const response = await api.get('/lab-analyses/reviews/pending?page=0&size=50');
      if (response.data?.success && response.data?.data?.content) {
        setAnalyses(response.data.data.content);
      }
    } catch (err) {
      setErrorMessage(err.response?.data?.message || 'Failed to load doctor review queue.');
    } finally {
      setLoading(false);
    }
  };

  const filteredAnalyses = analyses.filter((a) => {
    if (!searchTerm) return true;
    const term = searchTerm.toLowerCase();
    return (
      (a.patientName && a.patientName.toLowerCase().includes(term)) ||
      (a.laboratoryName && a.laboratoryName.toLowerCase().includes(term))
    );
  });

  return (
    <div className="container" style={{ maxWidth: '1200px', paddingBottom: '3rem' }}>
      
      {/* Breadcrumb Navigation */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem', flexWrap: 'wrap', gap: '0.5rem' }}>
        <div style={{ fontSize: '0.85rem' }}>
          <Link to="/labinsight/dashboard" style={{ color: 'var(--text-muted)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
            <ArrowLeft size={14} /> LabInsight Dashboard
          </Link>
          <span style={{ margin: '0 0.5rem', color: 'var(--text-light)' }}>/</span>
          <span style={{ color: 'var(--text-main)', fontWeight: 600 }}>Doctor Clinical Review Queue</span>
        </div>
      </div>

      {/* Page Header */}
      <div className="page-header" style={{ marginBottom: '1.5rem' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <span style={{ 
              background: 'linear-gradient(135deg, #059669, #047857)', 
              color: '#ffffff', 
              padding: '0.2rem 0.5rem', 
              borderRadius: '5px', 
              fontSize: '0.75rem', 
              fontWeight: 700 
            }}>
              PHYSICIAN PORTAL
            </span>
          </div>
          <h1 className="page-title" style={{ marginTop: '0.25rem' }}>
            Clinical Assessment & Review Queue
          </h1>
          <p className="page-subtitle">
            Review AI decision-support findings, confirm laboratory results, and record formal medical impressions.
          </p>
        </div>
      </div>

      {/* Mandatory Clinical Notice */}
      <div style={{ 
        background: '#f8fafc', 
        border: '1px solid #cbd5e1', 
        borderLeft: '4px solid #059669', 
        borderRadius: '8px', 
        padding: '0.85rem 1.25rem', 
        marginBottom: '1.5rem',
        display: 'flex',
        alignItems: 'flex-start',
        gap: '0.75rem'
      }}>
        <Stethoscope size={20} color="#059669" style={{ flexShrink: 0, marginTop: '2px' }} />
        <div style={{ fontSize: '0.85rem', color: '#334155', lineHeight: 1.45 }}>
          <strong>Licensed Clinician Verification Responsibility:</strong> AI interpretations are decision-support aids designed to highlight potential abnormalities. You are responsible for correlating findings with patient medical history, physical signs, and determining diagnostic and therapeutic management.
        </div>
      </div>

      {/* Filter and Search Bar */}
      <div className="card" style={{ padding: '1rem', marginBottom: '1.5rem', display: 'flex', gap: '1rem', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flex: '1', minWidth: '250px' }}>
          <Search size={18} color="var(--text-muted)" />
          <input 
            type="text"
            className="form-control"
            placeholder="Search queue by patient or laboratory..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
        </div>

        <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
          Total in queue: <strong>{filteredAnalyses.length}</strong> reports
        </div>
      </div>

      {/* Queue Table */}
      <div className="card" style={{ overflow: 'hidden' }}>
        {errorMessage && (
          <div style={{ padding: '1rem', background: '#fef2f2', color: '#dc2626', borderBottom: '1px solid #fecaca', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <AlertTriangle size={18} />
            {errorMessage}
          </div>
        )}

        {loading ? (
          <div style={{ padding: '3rem', textAlign: 'center', color: 'var(--text-muted)' }}>
            <div className="spinner" style={{ margin: '0 auto 1rem auto' }}></div>
            Loading clinical review queue...
          </div>
        ) : filteredAnalyses.length === 0 ? (
          <div style={{ padding: '3.5rem 2rem', textAlign: 'center', color: 'var(--text-muted)' }}>
            <UserCheck size={48} color="#059669" style={{ margin: '0 auto 1rem auto', opacity: 0.5 }} />
            <h3 style={{ fontSize: '1.1rem', fontWeight: 600, color: 'var(--text-main)', marginBottom: '0.5rem' }}>
              No Reports Awaiting Clinical Review
            </h3>
            <p style={{ fontSize: '0.88rem' }}>
              All analyzed patient reports have been reviewed or no new reports are pending.
            </p>
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table" style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.85rem' }}>
              <thead>
                <tr style={{ background: '#f8fafc', borderBottom: '1px solid var(--border-color)', textAlign: 'left' }}>
                  <th style={{ padding: '0.85rem 1rem' }}>PATIENT</th>
                  <th style={{ padding: '0.85rem 1rem' }}>LABORATORY & DATE</th>
                  <th style={{ padding: '0.85rem 1rem' }}>RISK LEVEL</th>
                  <th style={{ padding: '0.85rem 1rem' }}>ANALYTES</th>
                  <th style={{ padding: '0.85rem 1rem' }}>STATUS</th>
                  <th style={{ padding: '0.85rem 1rem', textAlign: 'right' }}>ACTION</th>
                </tr>
              </thead>
              <tbody>
                {filteredAnalyses.map((item) => (
                  <tr key={item.id} style={{ borderBottom: '1px solid var(--border-color)' }}>
                    <td style={{ padding: '1rem' }}>
                      <div style={{ fontWeight: 600, color: 'var(--text-main)' }}>
                        {item.patientName}
                      </div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                        Patient ID: {item.patientId?.substring(0, 8)}...
                      </div>
                    </td>

                    <td style={{ padding: '1rem' }}>
                      <div style={{ fontWeight: 500 }}>
                        {item.laboratoryName || 'Diagnostic Laboratory'}
                      </div>
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                        Collected: {item.collectionDate || 'N/A'}
                      </div>
                    </td>

                    <td style={{ padding: '1rem' }}>
                      <span className={`badge ${
                        item.overallRiskLevel === 'NORMAL' ? 'badge-success' : 
                        item.overallRiskLevel === 'CRITICAL_ATTENTION' ? 'badge-danger' : 'badge-warning'
                      }`}>
                        {item.overallRiskLevel}
                      </span>
                    </td>

                    <td style={{ padding: '1rem' }}>
                      <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap' }}>
                        {item.criticalCount > 0 && (
                          <span className="badge badge-danger" style={{ fontSize: '0.7rem' }}>
                            {item.criticalCount} Critical
                          </span>
                        )}
                        {item.abnormalCount > 0 && (
                          <span className="badge badge-warning" style={{ fontSize: '0.7rem' }}>
                            {item.abnormalCount} Abnormal
                          </span>
                        )}
                        {item.criticalCount === 0 && item.abnormalCount === 0 && (
                          <span className="badge badge-success" style={{ fontSize: '0.7rem' }}>
                            All Normal
                          </span>
                        )}
                      </div>
                    </td>

                    <td style={{ padding: '1rem' }}>
                      {item.reviews && item.reviews.length > 0 ? (
                        <span className="badge badge-success" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                          <CheckCircle2 size={12} /> {item.reviews[0].reviewStatus}
                        </span>
                      ) : (
                        <span className="badge badge-warning" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                          <Clock size={12} /> Awaiting Doctor Review
                        </span>
                      )}
                    </td>

                    <td style={{ padding: '1rem', textAlign: 'right' }}>
                      <Link 
                        to={`/labinsight/analyses/${item.id}`} 
                        className="btn btn-primary btn-sm"
                        style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', fontSize: '0.8rem' }}
                      >
                        <Eye size={14} /> Review & Assess
                      </Link>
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
