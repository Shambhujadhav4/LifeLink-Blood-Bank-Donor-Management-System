import React, { useState, useEffect } from 'react';
import api from '../../api/client';
import { Users, Heart, AlertCircle, CheckCircle2 } from 'lucide-react';

export const AdminDonorsPage = () => {
  const [donors, setDonors] = useState([]);
  const [bloodGroupFilter, setBloodGroupFilter] = useState('');
  const [eligibilityFilter, setEligibilityFilter] = useState('');
  const [loading, setLoading] = useState(true);
  const [alertMsg, setAlertMsg] = useState('');

  const [eligibilityModal, setEligibilityModal] = useState({
    open: false,
    donorId: null,
    status: 'ELIGIBLE',
    reason: '',
    deferralEndDate: '',
  });

  const loadDonors = async () => {
    setLoading(true);
    try {
      let query = `/admin/donors?page=0&size=50`;
      if (bloodGroupFilter) query += `&bloodGroup=${bloodGroupFilter}`;
      if (eligibilityFilter) query += `&eligibilityStatus=${eligibilityFilter}`;

      const { data } = await api.get(query);
      if (data.data?.content) setDonors(data.data.content);
    } catch (e) {
      setDonors([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDonors();
  }, [bloodGroupFilter, eligibilityFilter]);

  const handleUpdateEligibility = async (e) => {
    e.preventDefault();
    try {
      await api.patch(`/admin/donors/${eligibilityModal.donorId}/eligibility`, {
        eligibilityStatus: eligibilityModal.status,
        deferralReason: eligibilityModal.reason,
        deferralEndDate: eligibilityModal.deferralEndDate || null,
      });
      setAlertMsg('Donor clinical eligibility status updated.');
      setEligibilityModal({ open: false, donorId: null, status: 'ELIGIBLE', reason: '', deferralEndDate: '' });
      loadDonors();
    } catch (err) {
      alert(err.response?.data?.message || 'Eligibility update failed');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Registered Donor Registry</h1>
          <p className="page-subtitle">Demographics, donation counts, and clinical deferral administration</p>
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
        <select className="form-select" style={{ width: 'auto' }} value={bloodGroupFilter} onChange={(e) => setBloodGroupFilter(e.target.value)}>
          <option value="">All Blood Groups</option>
          <option value="A">Group A</option>
          <option value="B">Group B</option>
          <option value="AB">Group AB</option>
          <option value="O">Group O</option>
        </select>
        <select className="form-select" style={{ width: 'auto' }} value={eligibilityFilter} onChange={(e) => setEligibilityFilter(e.target.value)}>
          <option value="">All Eligibility Statuses</option>
          <option value="ELIGIBLE">Eligible</option>
          <option value="TEMPORARILY_DEFERRED">Temporarily Deferred</option>
          <option value="PERMANENTLY_DEFERRED">Permanently Deferred</option>
        </select>
      </div>

      <div className="card">
        <div className="table-responsive">
          <table className="table">
            <thead>
              <tr>
                <th>Donor Name</th>
                <th>Blood Type</th>
                <th>Gender</th>
                <th>Phone</th>
                <th>City</th>
                <th>Donations</th>
                <th>Last Donation</th>
                <th>Eligibility</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {donors.map((d) => (
                <tr key={d.id}>
                  <td style={{ fontWeight: 700 }}>{d.firstName} {d.lastName}</td>
                  <td style={{ fontWeight: 800 }}>{d.bloodGroup} {d.rhFactor}</td>
                  <td>{d.gender}</td>
                  <td>{d.phone}</td>
                  <td>{d.city}</td>
                  <td style={{ fontWeight: 700 }}>{d.totalDonations}</td>
                  <td>{d.lastDonationDate || 'First-time'}</td>
                  <td>
                    <span className={`badge ${d.eligibilityStatus === 'ELIGIBLE' ? 'badge-success' : d.eligibilityStatus === 'TEMPORARILY_DEFERRED' ? 'badge-warning' : 'badge-danger'}`}>
                      {d.eligibilityStatus}
                    </span>
                  </td>
                  <td>
                    <button
                      className="btn btn-outline btn-sm"
                      onClick={() => setEligibilityModal({
                        open: true,
                        donorId: d.id,
                        status: d.eligibilityStatus,
                        reason: d.deferralReason || '',
                        deferralEndDate: d.deferralEndDate || '',
                      })}
                    >
                      Update
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* ELIGIBILITY MODAL */}
      {eligibilityModal.open && (
        <div style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 }}>
          <div className="card" style={{ maxWidth: '450px', width: '90%', padding: '2rem' }}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800, marginBottom: '1rem' }}>
              Update Donor Eligibility
            </h3>
            <form onSubmit={handleUpdateEligibility}>
              <div className="form-group">
                <label className="form-label">Eligibility Status *</label>
                <select
                  className="form-select"
                  value={eligibilityModal.status}
                  onChange={(e) => setEligibilityModal({ ...eligibilityModal, status: e.target.value })}
                >
                  <option value="ELIGIBLE">ELIGIBLE</option>
                  <option value="TEMPORARILY_DEFERRED">TEMPORARILY_DEFERRED</option>
                  <option value="PERMANENTLY_DEFERRED">PERMANENTLY_DEFERRED</option>
                </select>
              </div>

              {eligibilityModal.status !== 'ELIGIBLE' && (
                <>
                  <div className="form-group">
                    <label className="form-label">Clinical Deferral Reason</label>
                    <textarea
                      className="form-textarea"
                      rows={2}
                      placeholder="e.g. Low hemoglobin, recent travel to endemic area, medication"
                      value={eligibilityModal.reason}
                      onChange={(e) => setEligibilityModal({ ...eligibilityModal, reason: e.target.value })}
                    />
                  </div>
                  {eligibilityModal.status === 'TEMPORARILY_DEFERRED' && (
                    <div className="form-group">
                      <label className="form-label">Deferral End Date</label>
                      <input
                        type="date"
                        className="form-input"
                        value={eligibilityModal.deferralEndDate}
                        onChange={(e) => setEligibilityModal({ ...eligibilityModal, deferralEndDate: e.target.value })}
                      />
                    </div>
                  )}
                </>
              )}

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button type="button" className="btn btn-outline" onClick={() => setEligibilityModal({ open: false, donorId: null, status: 'ELIGIBLE', reason: '', deferralEndDate: '' })}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Save Changes
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
