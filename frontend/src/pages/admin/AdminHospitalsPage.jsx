import React, { useState, useEffect } from 'react';
import api from '../../api/client';
import { Building2, CheckCircle2, XCircle, ShieldCheck, Phone, MapPin } from 'lucide-react';

export const AdminHospitalsPage = () => {
  const [hospitals, setHospitals] = useState([]);
  const [statusFilter, setStatusFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const [alertMsg, setAlertMsg] = useState('');

  const [rejectModal, setRejectModal] = useState({ open: false, hospitalId: null, reason: '' });

  const loadHospitals = async () => {
    setLoading(true);
    try {
      let query = `/admin/hospitals?page=0&size=50`;
      if (statusFilter) query += `&verificationStatus=${statusFilter}`;
      const { data } = await api.get(query);
      if (data.data?.content) setHospitals(data.data.content);
    } catch (e) {
      setHospitals([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadHospitals();
  }, [statusFilter]);

  const handleVerify = async (id) => {
    try {
      await api.patch(`/admin/hospitals/${id}/verify`);
      setAlertMsg('Hospital facility verified! They are now authorized to submit blood requisitions.');
      loadHospitals();
    } catch (err) {
      alert(err.response?.data?.message || 'Verification failed');
    }
  };

  const handleReject = async (e) => {
    e.preventDefault();
    try {
      await api.patch(`/admin/hospitals/${rejectModal.hospitalId}/reject`, {
        reason: rejectModal.reason,
      });
      setAlertMsg('Hospital facility rejected.');
      setRejectModal({ open: false, hospitalId: null, reason: '' });
      loadHospitals();
    } catch (err) {
      alert(err.response?.data?.message || 'Rejection failed');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Hospital Partner Verification</h1>
          <p className="page-subtitle">Inspect healthcare facility credentials and license authentication</p>
        </div>
      </div>

      {alertMsg && (
        <div className="alert alert-success" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span>{alertMsg}</span>
          <button onClick={() => setAlertMsg('')} style={{ background: 'transparent', border: 'none', fontWeight: 700 }}>
            ✕
          </button>
        </div>
      )}

      {/* Filter */}
      <div style={{ marginBottom: '1.5rem' }}>
        <select className="form-select" style={{ width: 'auto' }} value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="">All Verification Statuses</option>
          <option value="PENDING">Pending Verification</option>
          <option value="VERIFIED">Verified Partners</option>
          <option value="REJECTED">Rejected</option>
        </select>
      </div>

      <div className="card">
        <div className="table-responsive">
          <table className="table">
            <thead>
              <tr>
                <th>Hospital Name</th>
                <th>License / Reg No</th>
                <th>Location</th>
                <th>Phone</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {hospitals.map((h) => (
                <tr key={h.id}>
                  <td style={{ fontWeight: 700 }}>{h.hospitalName}</td>
                  <td><code>{h.licenseNumber}</code></td>
                  <td>{h.city}, {h.state}</td>
                  <td>{h.phone}</td>
                  <td>
                    <span className={`badge ${h.verificationStatus === 'VERIFIED' ? 'badge-success' : h.verificationStatus === 'PENDING' ? 'badge-warning' : 'badge-danger'}`}>
                      {h.verificationStatus}
                    </span>
                  </td>
                  <td>
                    {h.verificationStatus === 'PENDING' && (
                      <div style={{ display: 'flex', gap: '0.5rem' }}>
                        <button className="btn btn-primary btn-sm" onClick={() => handleVerify(h.id)}>
                          Verify
                        </button>
                        <button
                          className="btn btn-outline btn-sm"
                          style={{ color: 'var(--status-danger)' }}
                          onClick={() => setRejectModal({ open: true, hospitalId: h.id, reason: '' })}
                        >
                          Reject
                        </button>
                      </div>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* REJECT MODAL */}
      {rejectModal.open && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }}>
          <div className="card" style={{ maxWidth: '450px', width: '90%', padding: '2rem' }}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, marginBottom: '1rem', color: 'var(--status-danger)' }}>
              Reject Hospital Application
            </h3>
            <form onSubmit={handleReject}>
              <div className="form-group">
                <label className="form-label">Mandatory Rejection Justification *</label>
                <textarea
                  className="form-textarea"
                  rows={3}
                  placeholder="e.g. Expired medical establishment license or unverified emergency department"
                  value={rejectModal.reason}
                  onChange={(e) => setRejectModal({ ...rejectModal, reason: e.target.value })}
                  required
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button type="button" className="btn btn-outline" onClick={() => setRejectModal({ open: false, hospitalId: null, reason: '' })}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-danger">
                  Confirm Rejection
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
