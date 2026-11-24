import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { Building2, CheckCircle2, ShieldAlert } from 'lucide-react';

export const HospitalRegisterPage = () => {
  const { registerHospital } = useAuth();
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    email: '',
    password: '',
    hospitalName: '',
    licenseNumber: '',
    phone: '',
    contactEmail: '',
    addressLine1: '',
    city: '',
    state: '',
    zipCode: '',
  });

  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await registerHospital(formData);
      setSuccess('Hospital registration submitted! Awaiting administrator verification. Redirecting to login...');
      setTimeout(() => navigate('/login'), 2500);
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container" style={{ maxWidth: '650px', padding: '2rem 1rem' }}>
      <div className="card" style={{ padding: '2.5rem', boxShadow: 'var(--shadow-lg)' }}>
        
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div style={{ display: 'inline-flex', background: 'var(--primary-50)', color: 'var(--primary-600)', padding: '0.75rem', borderRadius: '12px', marginBottom: '0.75rem' }}>
            <Building2 size={32} />
          </div>
          <h2 style={{ fontSize: '1.75rem', fontWeight: 800 }}>Hospital Facility Onboarding</h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            Connect your healthcare center for verified emergency blood supply access.
          </p>
        </div>

        {error && (
          <div className="alert alert-danger">
            <ShieldAlert size={18} />
            <span>{error}</span>
          </div>
        )}

        {success && (
          <div className="alert alert-success">
            <CheckCircle2 size={18} />
            <span>{success}</span>
          </div>
        )}

        <form onSubmit={handleSubmit}>
          {/* User Account */}
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Authorized Account Email *</label>
              <input type="email" name="email" className="form-input" value={formData.email} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Password *</label>
              <input type="password" name="password" className="form-input" value={formData.password} onChange={handleChange} required minLength={8} />
            </div>
          </div>

          {/* Facility Details */}
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Hospital / Clinic Name *</label>
              <input type="text" name="hospitalName" className="form-input" value={formData.hospitalName} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Medical License / Reg Number *</label>
              <input type="text" name="licenseNumber" className="form-input" value={formData.licenseNumber} onChange={handleChange} required />
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Emergency Phone *</label>
              <input type="tel" name="phone" className="form-input" value={formData.phone} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Facility Contact Email</label>
              <input type="email" name="contactEmail" className="form-input" value={formData.contactEmail} onChange={handleChange} />
            </div>
          </div>

          {/* Physical Address */}
          <div className="form-group">
            <label className="form-label">Street Address *</label>
            <input type="text" name="addressLine1" className="form-input" value={formData.addressLine1} onChange={handleChange} required />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label">City *</label>
              <input type="text" name="city" className="form-input" value={formData.city} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">State *</label>
              <input type="text" name="state" className="form-input" value={formData.state} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Zip Code *</label>
              <input type="text" name="zipCode" className="form-input" value={formData.zipCode} onChange={handleChange} required />
            </div>
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} disabled={loading}>
            {loading ? 'Submitting Facility...' : 'Submit Hospital for Verification'}
          </button>
        </form>

        <div style={{ marginTop: '1.5rem', textAlign: 'center', fontSize: '0.875rem', color: 'var(--text-muted)' }}>
          Already registered?{' '}
          <Link to="/login" style={{ fontWeight: 600 }}>
            Sign In
          </Link>
        </div>

      </div>
    </div>
  );
};
