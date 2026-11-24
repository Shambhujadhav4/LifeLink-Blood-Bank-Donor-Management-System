import React, { useState, useEffect } from 'react';
import api from '../../api/client';
import {
  ClipboardList,
  CheckCircle2,
  XCircle,
  Clock,
  Send,
  RotateCcw,
  ShieldAlert,
  Building2,
  AlertTriangle,
} from 'lucide-react';

export const AdminRequestsPage = () => {
  const [requests, setRequests] = useState([]);
  const [selectedRequest, setSelectedRequest] = useState(null);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState('');
  const [urgencyFilter, setUrgencyFilter] = useState('');
  const [alertMsg, setAlertMsg] = useState('');

  // Modals
  const [rejectModal, setRejectModal] = useState({ open: false, requestId: null, reason: '' });
  const [issueModal, setIssueModal] = useState({ open: false, reservationId: null, recipientReference: '', clinicalNotes: '' });

  const loadRequests = async () => {
    setLoading(true);
    try {
      let query = `/admin/requests?page=0&size=50`;
      if (statusFilter) query += `&status=${statusFilter}`;
      if (urgencyFilter) query += `&urgency=${urgencyFilter}`;

      const { data } = await api.get(query);
      if (data.data?.content) {
        setRequests(data.data.content);
        if (selectedRequest) {
          const updated = data.data.content.find((r) => r.id === selectedRequest.id);
          setSelectedRequest(updated || data.data.content[0]);
        } else if (data.data.content.length > 0) {
          setSelectedRequest(data.data.content[0]);
        }
      }
    } catch (e) {
      setRequests([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRequests();
  }, [statusFilter, urgencyFilter]);

  const handleApprove = async (id) => {
    try {
      await api.post(`/admin/requests/${id}/approve`);
      setAlertMsg('Requisition approved. Inventory reservation can now proceed.');
      loadRequests();
    } catch (err) {
      alert(err.response?.data?.message || 'Approval failed');
    }
  };

  const handleReject = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/admin/requests/${rejectModal.requestId}/reject`, {
        reason: rejectModal.reason,
      });
      setAlertMsg('Requisition rejected.');
      setRejectModal({ open: false, requestId: null, reason: '' });
      loadRequests();
    } catch (err) {
      alert(err.response?.data?.message || 'Rejection failed');
    }
  };

  const handleReserveUnits = async (itemId) => {
    try {
      await api.post(`/admin/requests/items/${itemId}/reserve`, {});
      setAlertMsg('Units locked and reserved atomically (FEFO selection applied).');
      loadRequests();
    } catch (err) {
      alert(err.response?.data?.message || 'Unit reservation failed');
    }
  };

  const handleIssueUnit = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/admin/requests/reservations/${issueModal.reservationId}/issue`, {
        recipientReference: issueModal.recipientReference,
        clinicalNotes: issueModal.clinicalNotes,
      });
      setAlertMsg('Blood unit issued for patient transfusion.');
      setIssueModal({ open: false, reservationId: null, recipientReference: '', clinicalNotes: '' });
      loadRequests();
    } catch (err) {
      alert(err.response?.data?.message || 'Issuance failed');
    }
  };

  const handleCancelReservation = async (reservationId) => {
    const reason = prompt('Enter justification for cancelling this reservation (Unit will return to AVAILABLE stock):');
    if (!reason) return;

    try {
      await api.post(`/admin/requests/reservations/${reservationId}/cancel`, { reason });
      setAlertMsg('Reservation cancelled and blood unit released back to inventory.');
      loadRequests();
    } catch (err) {
      alert(err.response?.data?.message || 'Cancellation failed');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Hospital Requisitions & Dispatch Console</h1>
          <p className="page-subtitle">Pessimistic concurrency reservation engine & clinical issuance audit</p>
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

      {/* Filter Row */}
      <div style={{ display: 'flex', gap: '1rem', marginBottom: '1.5rem', flexWrap: 'wrap' }}>
        <select className="form-select" style={{ width: 'auto' }} value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
          <option value="">All Statuses</option>
          <option value="PENDING">Pending</option>
          <option value="APPROVED">Approved</option>
          <option value="PARTIALLY_APPROVED">Partially Approved</option>
          <option value="FULFILLED">Fulfilled</option>
          <option value="REJECTED">Rejected</option>
          <option value="CANCELLED">Cancelled</option>
        </select>
        <select className="form-select" style={{ width: 'auto' }} value={urgencyFilter} onChange={(e) => setUrgencyFilter(e.target.value)}>
          <option value="">All Urgencies</option>
          <option value="NORMAL">Normal</option>
          <option value="URGENT">Urgent</option>
          <option value="EMERGENCY">Emergency</option>
        </select>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.4fr', gap: '1.5rem', alignItems: 'start' }}>
        {/* Left: Requisition List */}
        <div className="card" style={{ padding: '1rem' }}>
          <h3 className="card-title" style={{ padding: '0.5rem 0.5rem 1rem 0.5rem' }}>
            Requisition Queue ({requests.length})
          </h3>

          {requests.length === 0 ? (
            <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
              No requisitions match filters
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', maxHeight: '70vh', overflowY: 'auto' }}>
              {requests.map((r) => {
                const isSelected = selectedRequest?.id === r.id;
                return (
                  <div
                    key={r.id}
                    onClick={() => setSelectedRequest(r)}
                    style={{
                      padding: '1rem',
                      borderRadius: 'var(--radius-md)',
                      border: isSelected ? '2px solid var(--primary-600)' : '1px solid var(--border-color)',
                      background: isSelected ? 'var(--primary-50)' : '#ffffff',
                      cursor: 'pointer',
                      transition: 'all 0.15s ease',
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.25rem' }}>
                      <span style={{ fontWeight: 700, fontSize: '0.95rem' }}>{r.hospitalName}</span>
                      <span className={`badge ${r.urgency === 'EMERGENCY' ? 'badge-danger' : r.urgency === 'URGENT' ? 'badge-warning' : 'badge-info'}`}>
                        {r.urgency}
                      </span>
                    </div>
                    <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)', display: 'flex', justifyContent: 'space-between' }}>
                      <span>Required by: {r.requiredByDate}</span>
                      <span className="badge badge-success" style={{ background: '#f1f5f9', color: 'var(--text-main)', fontSize: '0.7rem' }}>
                        {r.status}
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Right: Selected Requisition Details & Dispatch Actions */}
        {selectedRequest ? (
          <div className="card">
            <div className="card-header" style={{ flexWrap: 'wrap', gap: '0.5rem' }}>
              <div>
                <h3 className="card-title">{selectedRequest.hospitalName}</h3>
                <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>
                  City: {selectedRequest.hospitalCity} • License: {selectedRequest.hospitalLicenseNumber}
                </div>
              </div>
              <div style={{ display: 'flex', gap: '0.5rem' }}>
                {selectedRequest.status === 'PENDING' && (
                  <>
                    <button className="btn btn-outline btn-sm" style={{ color: 'var(--status-danger)' }} onClick={() => setRejectModal({ open: true, requestId: selectedRequest.id, reason: '' })}>
                      Reject
                    </button>
                    <button className="btn btn-primary btn-sm" onClick={() => handleApprove(selectedRequest.id)}>
                      Approve
                    </button>
                  </>
                )}
              </div>
            </div>

            {/* Requisition Line Items */}
            <div style={{ marginBottom: '1.5rem' }}>
              <h4 style={{ fontSize: '0.95rem', fontWeight: 700, marginBottom: '0.75rem' }}>Requested Blood Products</h4>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                {selectedRequest.items?.map((item) => (
                  <div
                    key={item.id}
                    style={{
                      padding: '1rem',
                      borderRadius: 'var(--radius-md)',
                      border: '1px solid var(--border-color)',
                      background: '#f8fafc',
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                      <span style={{ fontWeight: 700, fontSize: '1rem' }}>
                        {item.bloodGroup} {item.rhFactor} • {item.componentType}
                      </span>
                      <span style={{ fontSize: '0.85rem', fontWeight: 600 }}>
                        Fulfilled: {item.quantityFulfilled} / Requested: {item.quantityRequested}
                      </span>
                    </div>

                    {/* Progress Bar */}
                    <div style={{ background: '#e2e8f0', height: '6px', borderRadius: '3px', overflow: 'hidden', marginBottom: '0.75rem' }}>
                      <div
                        style={{
                          background: item.quantityFulfilled >= item.quantityRequested ? 'var(--status-success)' : 'var(--primary-600)',
                          height: '100%',
                          width: `${Math.min(100, (item.quantityFulfilled / item.quantityRequested) * 100)}%`,
                        }}
                      />
                    </div>

                    {/* Reserve Action Button */}
                    {item.quantityFulfilled + (item.reservations?.filter((r) => r.status === 'ACTIVE').length || 0) < item.quantityRequested && (
                      <button
                        className="btn btn-primary btn-sm"
                        style={{ marginTop: '0.25rem' }}
                        onClick={() => handleReserveUnits(item.id)}
                      >
                        Reserve Next Available Unit (FEFO)
                      </button>
                    )}

                    {/* Active Reservations & Issuance */}
                    {item.reservations?.length > 0 && (
                      <div style={{ marginTop: '0.75rem', paddingTop: '0.75rem', borderTop: '1px dashed var(--border-color)' }}>
                        <div style={{ fontSize: '0.8rem', fontWeight: 700, color: 'var(--text-muted)', marginBottom: '0.4rem' }}>
                          RESERVED BLOOD UNITS (Pessimistic Lock Active):
                        </div>
                        {item.reservations.map((res) => (
                          <div
                            key={res.id}
                            style={{
                              display: 'flex',
                              justifyContent: 'space-between',
                              alignItems: 'center',
                              background: '#ffffff',
                              padding: '0.5rem 0.75rem',
                              borderRadius: 'var(--radius-sm)',
                              border: '1px solid var(--border-color)',
                              marginBottom: '0.35rem',
                              fontSize: '0.825rem',
                            }}
                          >
                            <span>Unit: <code>{res.bloodUnitId?.substring(0, 8)}</code> ({res.status})</span>
                            <div style={{ display: 'flex', gap: '0.5rem' }}>
                              {res.status === 'ACTIVE' && (
                                <>
                                  <button
                                    className="btn btn-outline btn-sm"
                                    style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem' }}
                                    onClick={() => handleCancelReservation(res.id)}
                                  >
                                    <RotateCcw size={12} /> Release
                                  </button>
                                  <button
                                    className="btn btn-primary btn-sm"
                                    style={{ padding: '0.2rem 0.5rem', fontSize: '0.75rem' }}
                                    onClick={() => setIssueModal({ open: true, reservationId: res.id, recipientReference: '', clinicalNotes: '' })}
                                  >
                                    <Send size={12} /> Issue
                                  </button>
                                </>
                              )}
                              {res.status === 'ISSUED' && (
                                <span className="badge badge-success" style={{ fontSize: '0.65rem' }}>
                                  Transfused
                                </span>
                              )}
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          </div>
        ) : (
          <div className="card" style={{ textAlign: 'center', padding: '3rem', color: 'var(--text-muted)' }}>
            Select a requisition from the queue to inspect line items and dispatch units
          </div>
        )}
      </div>

      {/* REJECT MODAL */}
      {rejectModal.open && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }}>
          <div className="card" style={{ maxWidth: '450px', width: '90%', padding: '2rem' }}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, marginBottom: '1rem', color: 'var(--status-danger)' }}>
              Reject Blood Requisition
            </h3>
            <form onSubmit={handleReject}>
              <div className="form-group">
                <label className="form-label">Mandatory Clinical Reason *</label>
                <textarea
                  className="form-textarea"
                  rows={3}
                  placeholder="e.g. Incompatible cross-match requirement, lack of emergency clinical indication"
                  value={rejectModal.reason}
                  onChange={(e) => setRejectModal({ ...rejectModal, reason: e.target.value })}
                  required
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button type="button" className="btn btn-outline" onClick={() => setRejectModal({ open: false, requestId: null, reason: '' })}>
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

      {/* ISSUE MODAL */}
      {issueModal.open && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }}>
          <div className="card" style={{ maxWidth: '450px', width: '90%', padding: '2rem' }}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, marginBottom: '1rem' }}>
              Issue Blood Unit for Transfusion
            </h3>
            <form onSubmit={handleIssueUnit}>
              <div className="form-group">
                <label className="form-label">Recipient Reference (Patient Name / MRN) *</label>
                <input
                  type="text"
                  className="form-input"
                  placeholder="e.g. John Doe / MRN-98421"
                  value={issueModal.recipientReference}
                  onChange={(e) => setIssueModal({ ...issueModal, recipientReference: e.target.value })}
                  required
                />
              </div>
              <div className="form-group">
                <label className="form-label">Clinical / Ward Notes</label>
                <textarea
                  className="form-textarea"
                  rows={2}
                  placeholder="e.g. Emergency OT #3, cross-match verified"
                  value={issueModal.clinicalNotes}
                  onChange={(e) => setIssueModal({ ...issueModal, clinicalNotes: e.target.value })}
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button type="button" className="btn btn-outline" onClick={() => setIssueModal({ open: false, reservationId: null, recipientReference: '', clinicalNotes: '' })}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Dispatch Unit
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
