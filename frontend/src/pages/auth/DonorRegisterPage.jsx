import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { Heart, CheckCircle2, ShieldAlert } from 'lucide-react';

export const DonorRegisterPage = () => {
  const { registerDonor } = useAuth();
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    dateOfBirth: '',
    gender: 'MALE',
    bloodGroup: 'O',
    rhFactor: 'POSITIVE',
    phone: '',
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
      await registerDonor(formData);
      setSuccess('Donor registration successful! Redirecting to login...');
      setTimeout(() => navigate('/login'), 2000);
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
            <Heart size={32} fill="var(--primary-600)" />
          </div>
          <h2 style={{ fontSize: '1.75rem', fontWeight: 800 }}>Register as Blood Donor</h2>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
            Join the clinical network of life-savers. All demographics are securely encrypted.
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
          {/* Account Details */}
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Email Address *</label>
              <input type="email" name="email" className="form-input" value={formData.email} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Password *</label>
              <input type="password" name="password" className="form-input" value={formData.password} onChange={handleChange} required minLength={8} />
            </div>
          </div>

          {/* Personal Info */}
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">First Name *</label>
              <input type="text" name="firstName" className="form-input" value={formData.firstName} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Last Name *</label>
              <input type="text" name="lastName" className="form-input" value={formData.lastName} onChange={handleChange} required />
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Date of Birth (Must be &ge; 18) *</label>
              <input type="date" name="dateOfBirth" className="form-input" value={formData.dateOfBirth} onChange={handleChange} required />
            </div>
            <div className="form-group">
              <label className="form-label">Gender *</label>
              <select name="gender" className="form-select" value={formData.gender} onChange={handleChange} required>
                <option value="MALE">Male</option>
                <option value="FEMALE">Female</option>
                <option value="OTHER">Other</option>
              </select>
            </div>
          </div>

          {/* Blood Type */}
          <div className="form-row">
            <div className="form-group">
              <label className="form-label">Blood Group *</label>
              <select name="bloodGroup" className="form-select" value={formData.bloodGroup} onChange={handleChange} required>
                <option value="A">A</option>
                <option value="B">B</option>
                <option value="AB">AB</option>
                <option value="O">O</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Rh Factor *</label>
              <select name="rhFactor" className="form-select" value={formData.rhFactor} onChange={handleChange} required>
                <option value="POSITIVE">Positive (+)</option>
                <option value="NEGATIVE">Negative (-)</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Phone Number *</label>
              <input type="tel" name="phone" className="form-input" value={formData.phone} onChange={handleChange} required />
            </div>
          </div>

          {/* Address */}
          <div className="form-group">
            <label className="form-label">Street Address</label>
            <input type="text" name="addressLine1" className="form-input" value={formData.addressLine1} onChange={handleChange} />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label className="form-label">City</label>
              <input type="text" name="city" className="form-input" value={formData.city} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label className="form-label">State</label>
              <input type="text" name="state" className="form-input" value={formData.state} onChange={handleChange} />
            </div>
            <div className="form-group">
              <label className="form-label">Zip Code</label>
              <input type="text" name="zipCode" className="form-input" value={formData.zipCode} onChange={handleChange} />
            </div>
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: '1rem' }} disabled={loading}>
            {loading ? 'Submitting Registration...' : 'Complete Donor Registration'}
          </button>
        </form>

        <div style={{ marginTop: '1.5rem', textAlign: 'center', fontSize: '0.875rem', color: 'var(--text-muted)' }}>
          Already have an account?{' '}
          <Link to="/login" style={{ fontWeight: 600 }}>
            Sign In
          </Link>
        </div>

      </div>
    </div>
  );
};
