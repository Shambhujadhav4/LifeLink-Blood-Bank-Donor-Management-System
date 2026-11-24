import React, { useState, useEffect } from 'react';
import api from '../../api/client';
import {
  ClipboardList,
  PlusCircle,
  AlertTriangle,
  CheckCircle2,
  Trash2,
  Clock,
  RotateCcw,
} from 'lucide-react';

export const HospitalRequestsPage = () => {
  const [requests, setRequests] = useState([]);
  const [statusFilter, setStatusFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const [alertMsg, setAlertMsg] = useState({ type: '', text: '' });

  // Create Requisition Modal State
  const [createModal, setCreateModal] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const todayStr = new Date().toISOString().split('T')[0];
  const [formData, setFormData] = useState({
    urgency: 'NORMAL',
    requiredByDate: todayStr,
    items: [
      { bloodGroup: 'O', rhFactor: 'POSITIVE', componentType: 'RED_BLOOD_CELLS', quantityRequested: 1, notes: '' },
    ],
  });

  const loadRequests = async () => {
    setLoading(true);
    try {
      let query = `/hospitals/requests?page=0&size=50`;
      if (statusFilter) query += `&status=${statusFilter}`;

      const { data } = await api.get(query);
      const list = data.content || data.data?.content || [];
      setRequests(list);
    } catch (e) {
      setRequests([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRequests();
  }, [statusFilter]);

  const handleAddItem = () => {
    setFormData((prev) => ({
      ...prev,
      items: [
        ...prev.items,
        { bloodGroup: 'O', rhFactor: 'POSITIVE', componentType: 'RED_BLOOD_CELLS', quantityRequested: 1, notes: '' },
      ],
    }));
  };

  const handleRemoveItem = (index) => {
    if (formData.items.length === 1) return;
    setFormData((prev) => ({
      ...prev,
      items: prev.items.filter((_, i) => i !== index),
    }));
  };

  const handleItemChange = (index, field, value) => {
    setFormData((prev) => {
      const updated = [...prev.items];
      updated[index][field] = field === 'quantityRequested' ? parseInt(value, 10) || 1 : value;
      return { ...prev, items: updated };
    });
  };

  const handleCreateSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setAlertMsg({ type: '', text: '' });

    try {
      await api.post('/hospitals/requests', formData);
      setAlertMsg({ type: 'success', text: 'Blood supply requisition submitted successfully! Center dispatch notified.' });
      setCreateModal(false);
      setFormData({
        urgency: 'NORMAL',
        requiredByDate: todayStr,
        items: [
          { bloodGroup: 'O', rhFactor: 'POSITIVE', componentType: 'RED_BLOOD_CELLS', quantityRequested: 1, notes: '' },
        ],
      });
      loadRequests();
    } catch (err) {
      setAlertMsg({
        type: 'danger',
        text: err.response?.data?.message || err.message || 'Failed to submit requisition. Facility may not be verified.',
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleCancelRequest = async (id) => {
    if (!window.confirm('Are you sure you want to cancel this pending requisition?')) return;

    try {
      await api.patch(`/hospitals/requests/${id}/cancel`);
      setAlertMsg({ type: 'success', text: 'Requisition cancelled successfully.' });
      loadRequests();
    } catch (err) {
      setAlertMsg({
        type: 'danger',
        text: err.response?.data?.message || 'Cancellation failed. Only PENDING requisitions can be cancelled.',
      });
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Blood Requisitions & Supply Tracking</h1>
          <p className="page-subtitle">Submit clinical blood requests and track atomic reservation and fulfillment progress</p>
        </div>
        <div>
          <button className="btn btn-primary" onClick={() => setCreateModal(true)}>
            <PlusCircle size={16} /> New Requisition
          </button>
        </div>
      </div>

      {alertMsg.text && (
        <div className={`alert alert-${alertMsg.type}`} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span>{alertMsg.text}</span>
          <button onClick={() => setAlertMsg({ type: '', text: '' })} style={{ background: 'transparent', border: 'none', fontWeight: 700 }}>
            ✕
          </button>
        </div>
      )}

      {/* Filter Row */}
      <div style={{ marginBottom: '1.5rem' }}>
        <select className="form-select" style={{ width: 'auto' }} value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="">All Requisition Statuses</option>
          <option value="PENDING">Pending Approval</option>
          <option value="APPROVED">Approved</option>
          <option value="PARTIALLY_APPROVED">Partially Approved</option>
          <option value="FULFILLED">Fulfilled (Dispatched)</option>
          <option value="CANCELLED">Cancelled</option>
          <option value="REJECTED">Rejected</option>
        </select>
      </div>

      {/* Requisitions List */}
      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
        {requests.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', padding: '3.5rem 1rem', color: 'var(--text-muted)' }}>
            <ClipboardList size={40} color="var(--primary-300)" style={{ margin: '0 auto 0.75rem auto' }} />
            <div style={{ fontSize: '1.1rem', fontWeight: 600 }}>No blood requisitions found</div>
            <p style={{ fontSize: '0.85rem', marginTop: '0.25rem' }}>Create an emergency or routine requisition to request blood units.</p>
          </div>
        ) : (
          requests.map((r) => (
            <div key={r.id} className="card" style={{ marginBottom: 0 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '1rem' }}>
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.25rem' }}>
                    <span style={{ fontWeight: 800, fontSize: '1.1rem' }}>Requisition #{r.id.substring(0, 8)}</span>
                    <span className={`badge ${r.urgency === 'EMERGENCY' ? 'badge-danger' : r.urgency === 'URGENT' ? 'badge-warning' : 'badge-info'}`}>
                      {r.urgency}
                    </span>
                    <span className={`badge ${r.status === 'FULFILLED' ? 'badge-success' : r.status === 'APPROVED' ? 'badge-info' : r.status === 'PENDING' ? 'badge-warning' : 'badge-danger'}`}>
                      {r.status}
                    </span>
                  </div>
                  <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>
                    Submitted: {new Date(r.requestDate).toLocaleString()} • Required By: <strong>{r.requiredByDate}</strong>
                  </div>
                </div>

                {r.status === 'PENDING' && (
                  <button
                    className="btn btn-outline btn-sm"
                    style={{ color: 'var(--status-danger)', borderColor: '#fca5a5' }}
                    onClick={() => handleCancelRequest(r.id)}
                  >
                    Cancel Requisition
                  </button>
                )}
              </div>

              {/* Line Items Details */}
              <div style={{ background: '#f8fafc', padding: '1rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-color)' }}>
                <div style={{ fontSize: '0.825rem', fontWeight: 700, color: 'var(--text-muted)', marginBottom: '0.5rem', textTransform: 'uppercase' }}>
                  Requested Products & Fulfillment Status
                </div>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                  {r.items?.map((item) => (
                    <div
                      key={item.id}
                      style={{
                        display: 'flex',
                        justifyContent: 'space-between',
                        alignItems: 'center',
                        background: '#ffffff',
                        padding: '0.75rem 1rem',
                        borderRadius: 'var(--radius-sm)',
                        border: '1px solid var(--border-color)',
                      }}
                    >
                      <div>
                        <span style={{ fontWeight: 700 }}>{item.bloodGroup} {item.rhFactor}</span>
                        <span style={{ margin: '0 0.5rem', color: 'var(--text-light)' }}>•</span>
                        <span>{item.componentType}</span>
                        {item.notes && <span style={{ marginLeft: '0.5rem', fontSize: '0.8rem', color: 'var(--text-muted)' }}>({item.notes})</span>}
                      </div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                        <span style={{ fontSize: '0.875rem' }}>
                          Fulfilled: <strong>{item.quantityFulfilled}</strong> / {item.quantityRequested} units
                        </span>
                        <span className={`badge ${item.quantityFulfilled >= item.quantityRequested ? 'badge-success' : item.quantityFulfilled > 0 ? 'badge-warning' : 'badge-info'}`}>
                          {item.quantityFulfilled >= item.quantityRequested ? 'Fulfilled' : item.quantityFulfilled > 0 ? 'Partial' : 'Awaiting'}
                        </span>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          ))
        )}
      </div>

      {/* CREATE REQUISITION MODAL */}
      {createModal && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }}>
          <div className="card" style={{ maxWidth: '650px', width: '92%', maxHeight: '90vh', overflowY: 'auto', padding: '2rem' }}>
            <h3 style={{ fontSize: '1.35rem', fontWeight: 800, marginBottom: '0.25rem' }}>
              Create Blood Supply Requisition
            </h3>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.875rem', marginBottom: '1.5rem' }}>
              Submit emergency or planned blood product requisition to the central blood bank.
            </p>

            <form onSubmit={handleCreateSubmit}>
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Urgency Level *</label>
                  <select
                    className="form-select"
                    value={formData.urgency}
                    onChange={(e) => setFormData({ ...formData, urgency: e.target.value })}
                    required
                  >
                    <option value="NORMAL">NORMAL (Routine stock replenishment)</option>
                    <option value="URGENT">URGENT (Scheduled surgery &lt; 24h)</option>
                    <option value="EMERGENCY">EMERGENCY (Immediate trauma / acute hemorrhage)</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Required By Date *</label>
                  <input
                    type="date"
                    min={todayStr}
                    className="form-input"
                    value={formData.requiredByDate}
                    onChange={(e) => setFormData({ ...formData, requiredByDate: e.target.value })}
                    required
                  />
                </div>
              </div>

              {/* Dynamic Line Items */}
              <div style={{ marginBottom: '1.5rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
                  <label className="form-label" style={{ margin: 0 }}>Required Blood Products ({formData.items.length})</label>
                  <button type="button" className="btn btn-outline btn-sm" onClick={handleAddItem}>
                    + Add Product
                  </button>
                </div>

                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                  {formData.items.map((item, idx) => (
                    <div
                      key={idx}
                      style={{
                        padding: '1rem',
                        border: '1px solid var(--border-color)',
                        borderRadius: 'var(--radius-md)',
                        background: '#f8fafc',
                        position: 'relative',
                      }}
                    >
                      <div className="form-row" style={{ marginBottom: '0.5rem' }}>
                        <div>
                          <label style={{ fontSize: '0.75rem', fontWeight: 600 }}>Blood Group</label>
                          <select
                            className="form-select"
                            value={item.bloodGroup}
                            onChange={(e) => handleItemChange(idx, 'bloodGroup', e.target.value)}
                          >
                            <option value="A">A</option>
                            <option value="B">B</option>
                            <option value="AB">AB</option>
                            <option value="O">O</option>
                          </select>
                        </div>

                        <div>
                          <label style={{ fontSize: '0.75rem', fontWeight: 600 }}>Rh Factor</label>
                          <select
                            className="form-select"
                            value={item.rhFactor}
                            onChange={(e) => handleItemChange(idx, 'rhFactor', e.target.value)}
                          >
                            <option value="POSITIVE">Positive (+)</option>
                            <option value="NEGATIVE">Negative (-)</option>
                          </select>
                        </div>

                        <div>
                          <label style={{ fontSize: '0.75rem', fontWeight: 600 }}>Component</label>
                          <select
                            className="form-select"
                            value={item.componentType}
                            onChange={(e) => handleItemChange(idx, 'componentType', e.target.value)}
                          >
                            <option value="RED_BLOOD_CELLS">Packed RBC</option>
                            <option value="WHOLE_BLOOD">Whole Blood</option>
                            <option value="PLASMA">Plasma</option>
                            <option value="PLATELETS">Platelets</option>
                            <option value="CRYOPRECIPITATE">Cryoprecipitate</option>
                          </select>
                        </div>

                        <div>
                          <label style={{ fontSize: '0.75rem', fontWeight: 600 }}>Quantity</label>
                          <input
                            type="number"
                            min={1}
                            className="form-input"
                            value={item.quantityRequested}
                            onChange={(e) => handleItemChange(idx, 'quantityRequested', e.target.value)}
                            required
                          />
                        </div>
                      </div>

                      <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
                        <input
                          type="text"
                          className="form-input"
                          placeholder="Clinical indication / Patient notes (optional)"
                          value={item.notes}
                          onChange={(e) => handleItemChange(idx, 'notes', e.target.value)}
                          style={{ fontSize: '0.85rem' }}
                        />
                        {formData.items.length > 1 && (
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            style={{ color: 'var(--status-danger)' }}
                            onClick={() => handleRemoveItem(idx)}
                          >
                            <Trash2 size={16} />
                          </button>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button type="button" className="btn btn-outline" onClick={() => setCreateModal(false)}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={submitting}>
                  {submitting ? 'Submitting Requisition...' : 'Submit Requisition'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
