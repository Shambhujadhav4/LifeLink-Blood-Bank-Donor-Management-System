import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/client';
import {
  Droplet,
  ClipboardList,
  Building2,
  Users,
  AlertTriangle,
  CheckCircle2,
  ArrowRight,
  Download,
  ShieldCheck,
} from 'lucide-react';

export const AdminDashboard = () => {
  const [summary, setSummary] = useState([]);
  const [pendingRequests, setPendingRequests] = useState([]);
  const [pendingHospitals, setPendingHospitals] = useState([]);
  const [quarantinedCount, setQuarantinedCount] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDashboardMetrics = async () => {
      try {
        const [invRes, reqRes, hospRes, quarRes] = await Promise.all([
          api.get('/admin/inventory/summary'),
          api.get('/admin/requests?status=PENDING&page=0&size=5'),
          api.get('/admin/hospitals?verificationStatus=PENDING&page=0&size=5'),
          api.get('/admin/inventory/units?status=QUARANTINED&page=0&size=1'),
        ]);

        if (invRes.data?.data) setSummary(invRes.data.data);
        if (reqRes.data?.data?.content) setPendingRequests(reqRes.data.data.content);
        if (hospRes.data?.data?.content) setPendingHospitals(hospRes.data.data.content);
        if (quarRes.data?.data?.totalElements !== undefined) {
          setQuarantinedCount(quarRes.data.data.totalElements);
        }
      } catch (e) {
        // Keep graceful state
      } finally {
        setLoading(false);
      }
    };

    fetchDashboardMetrics();
  }, []);

  const totalAvailable = summary.reduce((acc, curr) => acc + (curr.availableUnits || 0), 0);
  const lowStockCount = summary.filter((s) => s.lowStock).length;

  return (
    <div className="container">
      {/* Page Header */}
      <div className="page-header">
        <div>
          <h1 className="page-title">Administrator Command Center</h1>
          <p className="page-subtitle">Real-time inventory governance & clinical emergency dispatch</p>
        </div>
        <div style={{ display: 'flex', gap: '0.75rem' }}>
          <Link to="/admin/reports" className="btn btn-outline btn-sm">
            <Download size={16} /> Reports & CSV
          </Link>
          <Link to="/admin/inventory" className="btn btn-primary btn-sm">
            <Droplet size={16} /> Manage Inventory
          </Link>
        </div>
      </div>

      {/* Top 4 Metrics Cards */}
      <div className="grid-4" style={{ marginBottom: '2rem' }}>
        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>AVAILABLE BLOOD</div>
              <div style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--primary-600)', marginTop: '0.25rem' }}>
                {loading ? '...' : totalAvailable}
              </div>
            </div>
            <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', padding: '0.625rem', borderRadius: '10px' }}>
              <Droplet size={22} fill="var(--primary-600)" />
            </div>
          </div>
          <div style={{ fontSize: '0.8rem', color: lowStockCount > 0 ? 'var(--status-danger)' : 'var(--status-success)', marginTop: '0.75rem', fontWeight: 600 }}>
            {lowStockCount > 0 ? `${lowStockCount} items below safety threshold` : 'All blood categories optimal'}
          </div>
        </div>

        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>PENDING REQUESTS</div>
              <div style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--status-warning)', marginTop: '0.25rem' }}>
                {loading ? '...' : pendingRequests.length}
              </div>
            </div>
            <div style={{ background: 'var(--status-warning-bg)', color: 'var(--status-warning)', padding: '0.625rem', borderRadius: '10px' }}>
              <ClipboardList size={22} />
            </div>
          </div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: '0.75rem' }}>
            Awaiting clinical approval & reservation
          </div>
        </div>

        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>QUARANTINED UNITS</div>
              <div style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--status-info)', marginTop: '0.25rem' }}>
                {loading ? '...' : quarantinedCount}
              </div>
            </div>
            <div style={{ background: 'var(--status-info-bg)', color: 'var(--status-info)', padding: '0.625rem', borderRadius: '10px' }}>
              <ShieldCheck size={22} />
            </div>
          </div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: '0.75rem' }}>
            Awaiting screening & lab release review
          </div>
        </div>

        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>PENDING HOSPITALS</div>
              <div style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--text-main)', marginTop: '0.25rem' }}>
                {loading ? '...' : pendingHospitals.length}
              </div>
            </div>
            <div style={{ background: '#f1f5f9', color: 'var(--text-main)', padding: '0.625rem', borderRadius: '10px' }}>
              <Building2 size={22} />
            </div>
          </div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: '0.75rem' }}>
            Awaiting facility license verification
          </div>
        </div>
      </div>

      {/* Main Two-Column Workflow Section */}
      <div className="grid-2">
        {/* Pending Requisitions Queue */}
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Pending Hospital Requisitions</h3>
            <Link to="/admin/requests" style={{ fontSize: '0.875rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
              View all <ArrowRight size={14} />
            </Link>
          </div>

          {pendingRequests.length === 0 ? (
            <div style={{ textAlign: 'center', padding: '2.5rem 0', color: 'var(--text-muted)' }}>
              <CheckCircle2 size={36} color="var(--status-success)" style={{ margin: '0 auto 0.5rem auto' }} />
              <div>No pending requisitions awaiting review</div>
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
              {pendingRequests.map((req) => (
                <div
                  key={req.id}
                  style={{
                    padding: '1rem',
                    border: '1px solid var(--border-color)',
                    borderRadius: 'var(--radius-md)',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                  }}
                >
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.25rem' }}>
                      <span style={{ fontWeight: 700, fontSize: '0.95rem' }}>{req.hospitalName}</span>
                      <span className={`badge ${req.urgency === 'EMERGENCY' ? 'badge-danger' : req.urgency === 'URGENT' ? 'badge-warning' : 'badge-info'}`}>
                        {req.urgency}
                      </span>
                    </div>
                    <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>
                      Required by: {req.requiredByDate} • {req.items?.length || 0} line items
                    </div>
                  </div>
                  <Link to={`/admin/requests`} className="btn btn-primary btn-sm">
                    Review
                  </Link>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Pending Hospital Approvals */}
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Hospital Verification Approvals</h3>
            <Link to="/admin/hospitals" style={{ fontSize: '0.875rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
              View all <ArrowRight size={14} />
            </Link>
          </div>

          {pendingHospitals.length === 0 ? (
            <div style={{ textAlign: 'center', padding: '2.5rem 0', color: 'var(--text-muted)' }}>
              <CheckCircle2 size={36} color="var(--status-success)" style={{ margin: '0 auto 0.5rem auto' }} />
              <div>All registered hospital facilities are verified</div>
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
              {pendingHospitals.map((hosp) => (
                <div
                  key={hosp.id}
                  style={{
                    padding: '1rem',
                    border: '1px solid var(--border-color)',
                    borderRadius: 'var(--radius-md)',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                  }}
                >
                  <div>
                    <div style={{ fontWeight: 700, fontSize: '0.95rem', marginBottom: '0.25rem' }}>{hosp.hospitalName}</div>
                    <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>
                      License: {hosp.licenseNumber} • {hosp.city}, {hosp.state}
                    </div>
                  </div>
                  <Link to="/admin/hospitals" className="btn btn-outline btn-sm">
                    Inspect
                  </Link>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
