import React, { useState, useEffect } from 'react';
import api from '../../api/client';
import {
  Droplet,
  ShieldCheck,
  AlertTriangle,
  Trash2,
  Settings,
  Filter,
  CheckCircle2,
  XCircle,
  Clock,
} from 'lucide-react';

export const AdminInventoryPage = () => {
  const [activeTab, setActiveTab] = useState('matrix'); // 'matrix' | 'units' | 'quarantine' | 'thresholds'
  const [summary, setSummary] = useState([]);
  const [units, setUnits] = useState([]);
  const [thresholds, setThresholds] = useState([]);
  const [loading, setLoading] = useState(true);
  const [alertMsg, setAlertMsg] = useState('');

  // Unit filter states
  const [statusFilter, setStatusFilter] = useState('');
  const [bloodGroupFilter, setBloodGroupFilter] = useState('');
  const [componentFilter, setComponentFilter] = useState('');

  // Modals state
  const [discardModal, setDiscardModal] = useState({ open: false, unitId: null, reason: '' });
  const [thresholdModal, setThresholdModal] = useState({ open: false, data: null });
  const [reviewModal, setReviewModal] = useState({ open: false, unit: null, decision: 'RELEASE', reason: '' });

  const loadData = async () => {
    setLoading(true);
    try {
      const [sumRes, threshRes] = await Promise.all([
        api.get('/admin/inventory/summary'),
        api.get('/admin/inventory/thresholds'),
      ]);
      if (sumRes.data?.data) setSummary(sumRes.data.data);
      if (threshRes.data?.data) setThresholds(threshRes.data.data);
    } catch (e) {
      // Quiet fail
    } finally {
      setLoading(false);
    }
  };

  const loadUnits = async (status = statusFilter) => {
    setLoading(true);
    try {
      let query = `/admin/inventory/units?page=0&size=50`;
      if (status) query += `&status=${status}`;
      if (bloodGroupFilter) query += `&bloodGroup=${bloodGroupFilter}`;
      if (componentFilter) query += `&componentType=${componentFilter}`;

      const { data } = await api.get(query);
      if (data.data?.content) setUnits(data.data.content);
    } catch (e) {
      setUnits([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  useEffect(() => {
    if (activeTab === 'units') {
      loadUnits(statusFilter);
    } else if (activeTab === 'quarantine') {
      loadUnits('QUARANTINED');
    }
  }, [activeTab, statusFilter, bloodGroupFilter, componentFilter]);

  const handleDiscard = async (e) => {
    e.preventDefault();
    if (!discardModal.reason || discardModal.reason.length < 5) {
      alert('Mandatory discard justification requires at least 5 characters');
      return;
    }

    try {
      await api.patch(`/admin/inventory/units/${discardModal.unitId}/discard`, {
        reason: discardModal.reason,
      });
      setAlertMsg('Unit discarded and logged in release review audit trail.');
      setDiscardModal({ open: false, unitId: null, reason: '' });
      loadUnits();
      loadData();
    } catch (err) {
      alert(err.response?.data?.message || 'Discard failed');
    }
  };

  const handleReleaseReview = async (e) => {
    e.preventDefault();
    try {
      await api.post('/admin/inventory/release-reviews', {
        bloodUnitId: reviewModal.unit.id,
        decision: reviewModal.decision,
        reason: reviewModal.reason,
      });
      setAlertMsg(`Release decision ${reviewModal.decision} executed successfully.`);
      setReviewModal({ open: false, unit: null, decision: 'RELEASE', reason: '' });
      loadUnits('QUARANTINED');
      loadData();
    } catch (err) {
      alert(err.response?.data?.message || 'Release review execution failed');
    }
  };

  const handleUpdateThreshold = async (e) => {
    e.preventDefault();
    try {
      await api.put('/admin/inventory/thresholds', thresholdModal.data);
      setAlertMsg('Minimum safety stock threshold updated.');
      setThresholdModal({ open: false, data: null });
      loadData();
    } catch (err) {
      alert(err.response?.data?.message || 'Threshold update failed');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Blood Inventory Governance</h1>
          <p className="page-subtitle">Multi-component stock monitoring, quarantine release review & safety thresholds</p>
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

      {/* Navigation Tabs */}
      <div style={{ display: 'flex', gap: '0.5rem', borderBottom: '1px solid var(--border-color)', marginBottom: '1.5rem' }}>
        <button
          className="btn"
          style={{
            borderRadius: 'var(--radius-md) var(--radius-md) 0 0',
            borderBottom: activeTab === 'matrix' ? '2px solid var(--primary-600)' : 'none',
            background: activeTab === 'matrix' ? '#ffffff' : 'transparent',
            color: activeTab === 'matrix' ? 'var(--primary-600)' : 'var(--text-muted)',
            fontWeight: 700,
          }}
          onClick={() => setActiveTab('matrix')}
        >
          <Droplet size={18} /> Stock Matrix
        </button>
        <button
          className="btn"
          style={{
            borderRadius: 'var(--radius-md) var(--radius-md) 0 0',
            borderBottom: activeTab === 'quarantine' ? '2px solid var(--primary-600)' : 'none',
            background: activeTab === 'quarantine' ? '#ffffff' : 'transparent',
            color: activeTab === 'quarantine' ? 'var(--primary-600)' : 'var(--text-muted)',
            fontWeight: 700,
          }}
          onClick={() => setActiveTab('quarantine')}
        >
          <ShieldCheck size={18} /> Quarantine & Lab Release
        </button>
        <button
          className="btn"
          style={{
            borderRadius: 'var(--radius-md) var(--radius-md) 0 0',
            borderBottom: activeTab === 'units' ? '2px solid var(--primary-600)' : 'none',
            background: activeTab === 'units' ? '#ffffff' : 'transparent',
            color: activeTab === 'units' ? 'var(--primary-600)' : 'var(--text-muted)',
            fontWeight: 700,
          }}
          onClick={() => setActiveTab('units')}
        >
          <Filter size={18} /> Unit Explorer & Discard
        </button>
        <button
          className="btn"
          style={{
            borderRadius: 'var(--radius-md) var(--radius-md) 0 0',
            borderBottom: activeTab === 'thresholds' ? '2px solid var(--primary-600)' : 'none',
            background: activeTab === 'thresholds' ? '#ffffff' : 'transparent',
            color: activeTab === 'thresholds' ? 'var(--primary-600)' : 'var(--text-muted)',
            fontWeight: 700,
          }}
          onClick={() => setActiveTab('thresholds')}
        >
          <Settings size={18} /> Safety Thresholds
        </button>
      </div>

      {/* TAB 1: STOCK MATRIX */}
      {activeTab === 'matrix' && (
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Real-Time Blood Inventory Matrix</h3>
            <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
              Green: &ge; Minimum Threshold • Red: Below Minimum Threshold
            </span>
          </div>

          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Blood Group</th>
                  <th>Rh Factor</th>
                  <th>Component</th>
                  <th>Available Units</th>
                  <th>Quarantined</th>
                  <th>Reserved</th>
                  <th>Min Threshold</th>
                  <th>Status Alert</th>
                </tr>
              </thead>
              <tbody>
                {summary.map((row, idx) => (
                  <tr key={idx} style={{ backgroundColor: row.lowStock ? '#fff1f2' : 'transparent' }}>
                    <td style={{ fontWeight: 700, fontSize: '1rem' }}>{row.bloodGroup}</td>
                    <td>{row.rhFactor}</td>
                    <td>{row.componentType}</td>
                    <td style={{ fontWeight: 800, fontSize: '1.05rem', color: row.lowStock ? 'var(--status-danger)' : 'var(--status-success)' }}>
                      {row.availableUnits}
                    </td>
                    <td>{row.quarantinedUnits}</td>
                    <td>{row.reservedUnits}</td>
                    <td>{row.minimumThreshold}</td>
                    <td>
                      {row.lowStock ? (
                        <span className="badge badge-danger" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                          <AlertTriangle size={12} /> Low Stock
                        </span>
                      ) : (
                        <span className="badge badge-success">Optimal</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 2: QUARANTINE & RELEASE REVIEW */}
      {activeTab === 'quarantine' && (
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Quarantined Blood Units Pending Clinical Review</h3>
            <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
              Units must receive lab clearance before entering AVAILABLE stock
            </span>
          </div>

          {units.length === 0 ? (
            <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
              <CheckCircle2 size={40} color="var(--status-success)" style={{ margin: '0 auto 0.75rem auto' }} />
              <div style={{ fontSize: '1.1rem', fontWeight: 600 }}>All blood units have been clinically reviewed</div>
              <p style={{ fontSize: '0.875rem', marginTop: '0.25rem' }}>No pending quarantined donations in storage</p>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table">
                <thead>
                  <tr>
                    <th>Unit ID</th>
                    <th>Blood Type</th>
                    <th>Component</th>
                    <th>Volume (ml)</th>
                    <th>Collection Date</th>
                    <th>Expiry Date</th>
                    <th>Location</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {units.map((u) => (
                    <tr key={u.id}>
                      <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{u.id.substring(0, 8)}...</td>
                      <td style={{ fontWeight: 700 }}>{u.bloodGroup} {u.rhFactor}</td>
                      <td>{u.componentType}</td>
                      <td>{u.volumeMl} ml</td>
                      <td>{u.collectionDate}</td>
                      <td>{u.expiryDate}</td>
                      <td>{u.storageLocation}</td>
                      <td>
                        <button
                          className="btn btn-primary btn-sm"
                          onClick={() => setReviewModal({ open: true, unit: u, decision: 'RELEASE', reason: 'Passed viral screening' })}
                        >
                          Review & Release
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* TAB 3: UNIT EXPLORER & DISCARD */}
      {activeTab === 'units' && (
        <div className="card">
          <div className="card-header" style={{ flexWrap: 'wrap', gap: '1rem' }}>
            <h3 className="card-title">Unit Registry & Traceability</h3>
            <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
              <select className="form-select" style={{ width: 'auto' }} value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
                <option value="">All Statuses</option>
                <option value="AVAILABLE">Available</option>
                <option value="QUARANTINED">Quarantined</option>
                <option value="RESERVED">Reserved</option>
                <option value="ISSUED">Issued</option>
                <option value="EXPIRED">Expired</option>
                <option value="DISCARDED">Discarded</option>
              </select>
              <select className="form-select" style={{ width: 'auto' }} value={bloodGroupFilter} onChange={(e) => setBloodGroupFilter(e.target.value)}>
                <option value="">All ABO Groups</option>
                <option value="A">Group A</option>
                <option value="B">Group B</option>
                <option value="AB">Group AB</option>
                <option value="O">Group O</option>
              </select>
            </div>
          </div>

          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Unit ID</th>
                  <th>Blood Group</th>
                  <th>Component</th>
                  <th>Volume</th>
                  <th>Collection</th>
                  <th>Expiry</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {units.map((u) => (
                  <tr key={u.id}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{u.id.substring(0, 8)}...</td>
                    <td style={{ fontWeight: 700 }}>{u.bloodGroup} {u.rhFactor}</td>
                    <td>{u.componentType}</td>
                    <td>{u.volumeMl} ml</td>
                    <td>{u.collectionDate}</td>
                    <td>{u.expiryDate}</td>
                    <td>
                      <span className={`badge ${u.status === 'AVAILABLE' ? 'badge-success' : u.status === 'QUARANTINED' ? 'badge-info' : u.status === 'RESERVED' ? 'badge-warning' : 'badge-danger'}`}>
                        {u.status}
                      </span>
                    </td>
                    <td>
                      {u.status !== 'ISSUED' && u.status !== 'DISCARDED' && (
                        <button
                          className="btn btn-outline btn-sm"
                          style={{ color: 'var(--status-danger)', borderColor: '#fca5a5' }}
                          onClick={() => setDiscardModal({ open: true, unitId: u.id, reason: '' })}
                        >
                          <Trash2 size={14} /> Discard
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 4: SAFETY THRESHOLDS */}
      {activeTab === 'thresholds' && (
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Minimum Stock Alert Thresholds</h3>
            <button
              className="btn btn-primary btn-sm"
              onClick={() => setThresholdModal({
                open: true,
                data: { bloodGroup: 'O', rhFactor: 'POSITIVE', componentType: 'RED_BLOOD_CELLS', minimumUnits: 5 },
              })}
            >
              Add / Update Threshold
            </button>
          </div>

          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Blood Group</th>
                  <th>Rh Factor</th>
                  <th>Component Type</th>
                  <th>Safety Threshold (Units)</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {thresholds.map((t) => (
                  <tr key={t.id}>
                    <td style={{ fontWeight: 700 }}>{t.bloodGroup}</td>
                    <td>{t.rhFactor}</td>
                    <td>{t.componentType}</td>
                    <td style={{ fontWeight: 800 }}>{t.minimumUnits} units</td>
                    <td>
                      <button
                        className="btn btn-outline btn-sm"
                        onClick={() => setThresholdModal({ open: true, data: t })}
                      >
                        Edit
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* DISCARD MODAL */}
      {discardModal.open && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }}>
          <div className="card" style={{ maxWidth: '450px', width: '90%', padding: '2rem' }}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, marginBottom: '1rem', color: 'var(--status-danger)' }}>
              Confirm Blood Unit Discard
            </h3>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem', marginBottom: '1.25rem' }}>
              Discarding unit <code>{discardModal.unitId}</code>. This action updates status to DISCARDED and registers an immutable clinical audit record.
            </p>
            <form onSubmit={handleDiscard}>
              <div className="form-group">
                <label className="form-label">Mandatory Justification Reason *</label>
                <textarea
                  className="form-textarea"
                  rows={3}
                  placeholder="e.g. Broken cold-chain seal, hemolyzed sample, or reactive serology"
                  value={discardModal.reason}
                  onChange={(e) => setDiscardModal({ ...discardModal, reason: e.target.value })}
                  required
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button type="button" className="btn btn-outline" onClick={() => setDiscardModal({ open: false, unitId: null, reason: '' })}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-danger">
                  Confirm Discard
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* RELEASE REVIEW MODAL */}
      {reviewModal.open && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }}>
          <div className="card" style={{ maxWidth: '500px', width: '90%', padding: '2rem' }}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, marginBottom: '1rem' }}>
              Clinical Unit Release Review
            </h3>
            <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginBottom: '1.25rem' }}>
              Review unit <strong>{reviewModal.unit?.bloodGroup} {reviewModal.unit?.rhFactor} {reviewModal.unit?.componentType}</strong>.
            </p>
            <form onSubmit={handleReleaseReview}>
              <div className="form-group">
                <label className="form-label">Review Decision *</label>
                <select
                  className="form-select"
                  value={reviewModal.decision}
                  onChange={(e) => setReviewModal({ ...reviewModal, decision: e.target.value })}
                >
                  <option value="RELEASE">RELEASE (Mark AVAILABLE for transfusion)</option>
                  <option value="REJECT">REJECT (Mark DISCARDED)</option>
                  <option value="HOLD">HOLD (Retain in quarantine for repeat testing)</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Clinical / Laboratory Notes</label>
                <textarea
                  className="form-textarea"
                  rows={3}
                  value={reviewModal.reason}
                  onChange={(e) => setReviewModal({ ...reviewModal, reason: e.target.value })}
                  placeholder="e.g. Non-reactive for all viral panels. Approved for issuance."
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button type="button" className="btn btn-outline" onClick={() => setReviewModal({ open: false, unit: null, decision: 'RELEASE', reason: '' })}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Commit Decision
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* THRESHOLD MODAL */}
      {thresholdModal.open && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }}>
          <div className="card" style={{ maxWidth: '450px', width: '90%', padding: '2rem' }}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, marginBottom: '1rem' }}>
              Configure Stock Alert Threshold
            </h3>
            <form onSubmit={handleUpdateThreshold}>
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Blood Group</label>
                  <select
                    className="form-select"
                    value={thresholdModal.data?.bloodGroup}
                    onChange={(e) => setThresholdModal({ ...thresholdModal, data: { ...thresholdModal.data, bloodGroup: e.target.value } })}
                  >
                    <option value="A">A</option>
                    <option value="B">B</option>
                    <option value="AB">AB</option>
                    <option value="O">O</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Rh Factor</label>
                  <select
                    className="form-select"
                    value={thresholdModal.data?.rhFactor}
                    onChange={(e) => setThresholdModal({ ...thresholdModal, data: { ...thresholdModal.data, rhFactor: e.target.value } })}
                  >
                    <option value="POSITIVE">POSITIVE</option>
                    <option value="NEGATIVE">NEGATIVE</option>
                  </select>
                </div>
              </div>
              <div className="form-group">
                <label className="form-label">Component</label>
                <select
                  className="form-select"
                  value={thresholdModal.data?.componentType}
                  onChange={(e) => setThresholdModal({ ...thresholdModal, data: { ...thresholdModal.data, componentType: e.target.value } })}
                >
                  <option value="RED_BLOOD_CELLS">RED_BLOOD_CELLS</option>
                  <option value="WHOLE_BLOOD">WHOLE_BLOOD</option>
                  <option value="PLASMA">PLASMA</option>
                  <option value="PLATELETS">PLATELETS</option>
                  <option value="CRYOPRECIPITATE">CRYOPRECIPITATE</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Minimum Safety Units *</label>
                <input
                  type="number"
                  min={1}
                  className="form-input"
                  value={thresholdModal.data?.minimumUnits || 5}
                  onChange={(e) => setThresholdModal({ ...thresholdModal, data: { ...thresholdModal.data, minimumUnits: parseInt(e.target.value, 10) } })}
                  required
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button type="button" className="btn btn-outline" onClick={() => setThresholdModal({ open: false, data: null })}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Save Threshold
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
