import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/client';
import {
  Building2,
  Droplet,
  ClipboardList,
  CheckCircle2,
  AlertTriangle,
  Clock,
  ArrowRight,
  ShieldCheck,
  PlusCircle,
} from 'lucide-react';

export const HospitalDashboard = () => {
  const [profile, setProfile] = useState(null);
  const [requests, setRequests] = useState([]);
  const [stockSummary, setStockSummary] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchHospitalData = async () => {
      try {
        const [profRes, reqRes, invRes] = await Promise.all([
          api.get('/hospitals/me'),
          api.get('/hospitals/requests?page=0&size=5'),
          api.get('/hospitals/inventory/summary'),
        ]);

        if (profRes.data?.data) setProfile(profRes.data.data);
        if (reqRes.data?.content) setRequests(reqRes.data.content);
        else if (reqRes.data?.data?.content) setRequests(reqRes.data.data.content);
        if (invRes.data?.data) setStockSummary(invRes.data.data);
      } catch (e) {
        // Quiet fail
      } finally {
        setLoading(false);
      }
    };

    fetchHospitalData();
  }, []);

  const totalAvailableInBank = stockSummary.reduce((acc, curr) => acc + (curr.availableUnits || 0), 0);
  const isVerified = profile?.verificationStatus === 'VERIFIED';

  const pendingCount = requests.filter((r) => r.status === 'PENDING').length;
  const fulfilledCount = requests.filter((r) => r.status === 'FULFILLED').length;

  return (
    <div className="container">
      {/* Header with Verification Status */}
      <div className="page-header">
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.25rem' }}>
            <h1 className="page-title">{profile?.hospitalName || 'Hospital Partner Portal'}</h1>
            <span className={`badge ${isVerified ? 'badge-success' : profile?.verificationStatus === 'REJECTED' ? 'badge-danger' : 'badge-warning'}`}>
              {profile?.verificationStatus || 'PENDING'}
            </span>
          </div>
          <p className="page-subtitle">
            License: <code>{profile?.licenseNumber}</code> • {profile?.city}, {profile?.state} • Phone: {profile?.phone}
          </p>
        </div>
        <div>
          <Link
            to="/hospital/requests"
            className="btn btn-primary"
            style={{ opacity: isVerified ? 1 : 0.6, pointerEvents: isVerified ? 'auto' : 'none' }}
          >
            <PlusCircle size={16} /> New Blood Requisition
          </Link>
        </div>
      </div>

      {/* Verification Warning Alert if Pending */}
      {!isVerified && (
        <div className="alert alert-warning" style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <AlertTriangle size={20} />
          <div>
            <strong>Facility Verification Pending:</strong> Your medical establishment registration is currently undergoing credentials review by our clinical administration. Blood requisition dispatch will be automatically unlocked once verified.
          </div>
        </div>
      )}

      {/* Metrics Cards */}
      <div className="grid-3" style={{ marginBottom: '2rem' }}>
        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>PENDING ORDERS</div>
              <div style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--status-warning)', marginTop: '0.25rem' }}>
                {pendingCount}
              </div>
            </div>
            <div style={{ background: 'var(--status-warning-bg)', color: 'var(--status-warning)', padding: '0.75rem', borderRadius: '12px' }}>
              <Clock size={26} />
            </div>
          </div>
          <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)', marginTop: '0.75rem' }}>
            Requisitions awaiting clinical allocation
          </div>
        </div>

        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>FULFILLED DISPATCHES</div>
              <div style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--status-success)', marginTop: '0.25rem' }}>
                {fulfilledCount}
              </div>
            </div>
            <div style={{ background: 'var(--status-success-bg)', color: 'var(--status-success)', padding: '0.75rem', borderRadius: '12px' }}>
              <CheckCircle2 size={26} />
            </div>
          </div>
          <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)', marginTop: '0.75rem' }}>
            Completed transfusions received
          </div>
        </div>

        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>BANK AVAILABLE STOCK</div>
              <div style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--primary-600)', marginTop: '0.25rem' }}>
                {totalAvailableInBank} <span style={{ fontSize: '0.9rem', fontWeight: 600, color: 'var(--text-muted)' }}>units</span>
              </div>
            </div>
            <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', padding: '0.75rem', borderRadius: '12px' }}>
              <Droplet size={26} fill="var(--primary-600)" />
            </div>
          </div>
          <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)', marginTop: '0.75rem' }}>
            <Link to="/hospital/inventory" style={{ fontWeight: 600 }}>
              Browse real-time bank inventory →
            </Link>
          </div>
        </div>
      </div>

      {/* Recent Requisitions Section */}
      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Recent Facility Requisitions</h3>
          <Link to="/hospital/requests" style={{ fontSize: '0.875rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
            Track all orders <ArrowRight size={14} />
          </Link>
        </div>

        {requests.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
            <ClipboardList size={36} color="var(--primary-300)" style={{ margin: '0 auto 0.5rem auto' }} />
            <div>No blood supply requisitions submitted yet</div>
            {isVerified && (
              <Link to="/hospital/requests" className="btn btn-outline btn-sm" style={{ marginTop: '0.75rem' }}>
                Create First Requisition
              </Link>
            )}
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Requisition ID</th>
                  <th>Urgency</th>
                  <th>Required By</th>
                  <th>Submitted Date</th>
                  <th>Line Items</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {requests.map((r) => (
                  <tr key={r.id}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{r.id.substring(0, 8)}...</td>
                    <td>
                      <span className={`badge ${r.urgency === 'EMERGENCY' ? 'badge-danger' : r.urgency === 'URGENT' ? 'badge-warning' : 'badge-info'}`}>
                        {r.urgency}
                      </span>
                    </td>
                    <td style={{ fontWeight: 600 }}>{r.requiredByDate}</td>
                    <td>{new Date(r.requestDate).toLocaleDateString()}</td>
                    <td>{r.items?.length || 0} product(s)</td>
                    <td>
                      <span className={`badge ${r.status === 'FULFILLED' ? 'badge-success' : r.status === 'APPROVED' ? 'badge-info' : r.status === 'PARTIALLY_APPROVED' ? 'badge-warning' : r.status === 'PENDING' ? 'badge-warning' : 'badge-danger'}`}>
                        {r.status}
                      </span>
                    </td>
                    <td>
                      <Link to="/hospital/requests" className="btn btn-outline btn-sm">
                        Details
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
