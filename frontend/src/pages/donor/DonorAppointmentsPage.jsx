import React, { useState, useEffect } from 'react';
import api from '../../api/client';
import { Calendar, Clock, AlertCircle, CheckCircle2, XCircle } from 'lucide-react';

export const DonorAppointmentsPage = () => {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [alertMsg, setAlertMsg] = useState({ type: '', text: '' });

  // Booking form state
  const tomorrow = new Date();
  tomorrow.setDate(tomorrow.getDate() + 1);
  const minDateStr = tomorrow.toISOString().split('T')[0];

  const [formData, setFormData] = useState({
    preferredDate: minDateStr,
    preferredTimeSlot: '09:00 - 10:00',
  });
  const [submitting, setSubmitting] = useState(false);

  const loadAppointments = async () => {
    setLoading(true);
    try {
      const { data } = await api.get('/donors/me/appointments?page=0&size=20');
      // Notice data structure: ApiResponse<PageResponse<AppointmentResponse>>
      const list = data.data?.content || [];
      setAppointments(list);
    } catch (e) {
      setAppointments([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAppointments();
  }, []);

  const handleBook = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setAlertMsg({ type: '', text: '' });

    try {
      await api.post('/donors/me/appointments', formData);
      setAlertMsg({ type: 'success', text: 'Appointment request submitted! Center staff will review and confirm.' });
      loadAppointments();
    } catch (err) {
      setAlertMsg({
        type: 'danger',
        text: err.response?.data?.message || err.message || 'Unable to schedule appointment. You may have an active pending session or are within the 56-day rest window.',
      });
    } finally {
      setSubmitting(false);
    }
  };

  const handleCancel = async (id) => {
    if (!window.confirm('Are you sure you want to cancel this appointment session? Note: Cancellations must be made at least 24 hours in advance.')) {
      return;
    }

    try {
      await api.delete(`/donors/me/appointments/${id}`);
      setAlertMsg({ type: 'success', text: 'Appointment cancelled successfully.' });
      loadAppointments();
    } catch (err) {
      setAlertMsg({
        type: 'danger',
        text: err.response?.data?.message || 'Cancellation failed. Policy mandates cancellation at least 24 hours prior to appointment.',
      });
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Blood Donation Appointments</h1>
          <p className="page-subtitle">Schedule your blood donation visit at the LifeLink collection center</p>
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

      <div style={{ display: 'grid', gridTemplateColumns: 'minmax(300px, 380px) 1fr', gap: '2rem', alignItems: 'start' }}>
        
        {/* Booking Form Card */}
        <div className="card">
          <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
            <Calendar size={20} color="var(--primary-600)" /> Book Next Session
          </h3>

          <form onSubmit={handleBook}>
            <div className="form-group">
              <label className="form-label">Preferred Date *</label>
              <input
                type="date"
                min={minDateStr}
                className="form-input"
                value={formData.preferredDate}
                onChange={(e) => setFormData({ ...formData, preferredDate: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Preferred Time Slot *</label>
              <select
                className="form-select"
                value={formData.preferredTimeSlot}
                onChange={(e) => setFormData({ ...formData, preferredTimeSlot: e.target.value })}
                required
              >
                <option value="09:00 - 10:00">09:00 AM - 10:00 AM</option>
                <option value="10:00 - 11:00">10:00 AM - 11:00 AM</option>
                <option value="11:00 - 12:00">11:00 AM - 12:00 PM</option>
                <option value="14:00 - 15:00">02:00 PM - 03:00 PM</option>
                <option value="15:00 - 16:00">03:00 PM - 04:00 PM</option>
                <option value="16:00 - 17:00">04:00 PM - 05:00 PM</option>
              </select>
            </div>

            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: '1.25rem' }}>
              • Please arrive hydrated and have had a light meal.<br />
              • Bring a government photo ID.<br />
              • Screening will measure hemoglobin & vitals.
            </div>

            <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={submitting}>
              {submitting ? 'Submitting Request...' : 'Schedule Appointment'}
            </button>
          </form>
        </div>

        {/* Appointments History List */}
        <div className="card">
          <h3 className="card-title" style={{ marginBottom: '1.25rem' }}>
            My Appointment History
          </h3>

          {appointments.length === 0 ? (
            <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
              <Clock size={36} color="var(--primary-300)" style={{ margin: '0 auto 0.5rem auto' }} />
              <div>No appointment records found</div>
            </div>
          ) : (
            <div className="table-responsive">
              <table className="table">
                <thead>
                  <tr>
                    <th>Preferred Date</th>
                    <th>Time Slot</th>
                    <th>Scheduled Date</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {appointments.map((appt) => (
                    <tr key={appt.id}>
                      <td style={{ fontWeight: 700 }}>{appt.preferredDate}</td>
                      <td>{appt.preferredTimeSlot}</td>
                      <td>{appt.scheduledDate || 'Pending confirmation'}</td>
                      <td>
                        <span className={`badge ${appt.status === 'CONFIRMED' ? 'badge-success' : appt.status === 'REQUESTED' ? 'badge-warning' : appt.status === 'COMPLETED' ? 'badge-info' : 'badge-danger'}`}>
                          {appt.status}
                        </span>
                      </td>
                      <td>
                        {(appt.status === 'REQUESTED' || appt.status === 'CONFIRMED') && (
                          <button
                            className="btn btn-outline btn-sm"
                            style={{ color: 'var(--status-danger)', borderColor: '#fca5a5' }}
                            onClick={() => handleCancel(appt.id)}
                          >
                            Cancel
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

      </div>
    </div>
  );
};
