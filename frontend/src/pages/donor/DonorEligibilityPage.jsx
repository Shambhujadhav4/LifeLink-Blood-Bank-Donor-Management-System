import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ShieldCheck, CheckCircle2, AlertTriangle, Calendar, HelpCircle } from 'lucide-react';

export const DonorEligibilityPage = () => {
  const [answers, setAnswers] = useState({
    age: false,
    weight: false,
    restWindow: false,
    healthy: false,
    noTattoo: false,
    noMedication: false,
  });

  const handleChange = (key) => {
    setAnswers((prev) => ({ ...prev, [key]: !prev[key] }));
  };

  const allChecked = Object.values(answers).every(Boolean);

  return (
    <div className="container" style={{ maxWidth: '800px' }}>
      <div className="page-header">
        <div>
          <h1 className="page-title">Donation Eligibility Self-Assessment</h1>
          <p className="page-subtitle">Verify that you meet essential health standards prior to your blood drive visit</p>
        </div>
      </div>

      <div className="card" style={{ marginBottom: '2rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '1.25rem' }}>
          <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', padding: '0.5rem', borderRadius: '10px' }}>
            <ShieldCheck size={24} />
          </div>
          <div>
            <h3 style={{ fontSize: '1.15rem', fontWeight: 700 }}>Pre-Donation Health Checklist</h3>
            <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)' }}>
              Check each requirement below to evaluate your clinical readiness today:
            </p>
          </div>
        </div>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <label style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', cursor: 'pointer', padding: '0.75rem', borderRadius: 'var(--radius-md)', background: answers.age ? '#f0fdf4' : '#f8fafc', border: '1px solid var(--border-color)' }}>
            <input type="checkbox" checked={answers.age} onChange={() => handleChange('age')} style={{ marginTop: '0.25rem' }} />
            <div>
              <div style={{ fontWeight: 600, fontSize: '0.925rem' }}>Age Requirement (18 - 65 years)</div>
              <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>You must be at least 18 years old to donate blood autonomously.</div>
            </div>
          </label>

          <label style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', cursor: 'pointer', padding: '0.75rem', borderRadius: 'var(--radius-md)', background: answers.weight ? '#f0fdf4' : '#f8fafc', border: '1px solid var(--border-color)' }}>
            <input type="checkbox" checked={answers.weight} onChange={() => handleChange('weight')} style={{ marginTop: '0.25rem' }} />
            <div>
              <div style={{ fontWeight: 600, fontSize: '0.925rem' }}>Minimum Body Weight (50 kg / 110 lbs)</div>
              <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>Ensures that collecting a 450 ml unit represents &le; 13% of total blood volume.</div>
            </div>
          </label>

          <label style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', cursor: 'pointer', padding: '0.75rem', borderRadius: 'var(--radius-md)', background: answers.restWindow ? '#f0fdf4' : '#f8fafc', border: '1px solid var(--border-color)' }}>
            <input type="checkbox" checked={answers.restWindow} onChange={() => handleChange('restWindow')} style={{ marginTop: '0.25rem' }} />
            <div>
              <div style={{ fontWeight: 600, fontSize: '0.925rem' }}>56-Day Recovery Rest Window</div>
              <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>At least 8 weeks have elapsed since your last whole blood donation session.</div>
            </div>
          </label>

          <label style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', cursor: 'pointer', padding: '0.75rem', borderRadius: 'var(--radius-md)', background: answers.healthy ? '#f0fdf4' : '#f8fafc', border: '1px solid var(--border-color)' }}>
            <input type="checkbox" checked={answers.healthy} onChange={() => handleChange('healthy')} style={{ marginTop: '0.25rem' }} />
            <div>
              <div style={{ fontWeight: 600, fontSize: '0.925rem' }}>General Well-Being Today</div>
              <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>Free of cold, flu, fever, acute sore throat, or active infection symptoms.</div>
            </div>
          </label>

          <label style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', cursor: 'pointer', padding: '0.75rem', borderRadius: 'var(--radius-md)', background: answers.noTattoo ? '#f0fdf4' : '#f8fafc', border: '1px solid var(--border-color)' }}>
            <input type="checkbox" checked={answers.noTattoo} onChange={() => handleChange('noTattoo')} style={{ marginTop: '0.25rem' }} />
            <div>
              <div style={{ fontWeight: 600, fontSize: '0.925rem' }}>No Tattoos or Piercings in Past 6 Months</div>
              <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>Clinical protocol protects against bloodborne pathogens and window-period serology.</div>
            </div>
          </label>

          <label style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', cursor: 'pointer', padding: '0.75rem', borderRadius: 'var(--radius-md)', background: answers.noMedication ? '#f0fdf4' : '#f8fafc', border: '1px solid var(--border-color)' }}>
            <input type="checkbox" checked={answers.noMedication} onChange={() => handleChange('noMedication')} style={{ marginTop: '0.25rem' }} />
            <div>
              <div style={{ fontWeight: 600, fontSize: '0.925rem' }}>Medication & Travel Clearance</div>
              <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)' }}>Not currently on strong antibiotic cycles or recent travel to malaria-endemic zones.</div>
            </div>
          </label>
        </div>
      </div>

      {/* Result Card */}
      <div className="card" style={{ textAlign: 'center', padding: '2rem' }}>
        {allChecked ? (
          <div>
            <div style={{ display: 'inline-flex', background: 'var(--status-success-bg)', color: 'var(--status-success)', padding: '1rem', borderRadius: '50%', marginBottom: '1rem' }}>
              <CheckCircle2 size={40} />
            </div>
            <h3 style={{ fontSize: '1.4rem', fontWeight: 800, color: 'var(--status-success)' }}>
              You Meet Primary Eligibility Criteria!
            </h3>
            <p style={{ color: 'var(--text-muted)', maxWidth: '500px', margin: '0.5rem auto 1.5rem auto', fontSize: '0.925rem' }}>
              Final clearance will be conducted on-site by our medical officer via quick hemoglobin test (&ge; 12.5 g/dL) and blood pressure check.
            </p>
            <Link to="/donor/appointments" className="btn btn-primary" style={{ padding: '0.75rem 1.75rem' }}>
              <Calendar size={18} /> Schedule Your Visit Now
            </Link>
          </div>
        ) : (
          <div>
            <div style={{ display: 'inline-flex', background: '#fffbeb', color: '#d97706', padding: '1rem', borderRadius: '50%', marginBottom: '1rem' }}>
              <AlertTriangle size={40} />
            </div>
            <h3 style={{ fontSize: '1.3rem', fontWeight: 800 }}>Please Complete All Criteria</h3>
            <p style={{ color: 'var(--text-muted)', maxWidth: '450px', margin: '0.5rem auto 0 auto', fontSize: '0.9rem' }}>
              Confirm all 6 requirements above to ensure your safety and recipient patient safety before booking an appointment.
            </p>
          </div>
        )}
      </div>
    </div>
  );
};
