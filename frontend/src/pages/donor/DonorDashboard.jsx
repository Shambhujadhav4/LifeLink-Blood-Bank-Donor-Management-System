import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/client';
import {
  Heart,
  Droplet,
  Calendar,
  CheckCircle2,
  AlertCircle,
  Clock,
  ArrowRight,
  ShieldCheck,
  Award,
} from 'lucide-react';

export const DonorDashboard = () => {
  const [profile, setProfile] = useState(null);
  const [eligibility, setEligibility] = useState(null);
  const [recentAppointments, setRecentAppointments] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDonorData = async () => {
      try {
        const [profRes, eligRes, apptRes] = await Promise.all([
          api.get('/donors/me'),
          api.get('/donors/me/eligibility'),
          api.get('/donors/me/appointments?page=0&size=3'),
        ]);

        if (profRes.data?.data) setProfile(profRes.data.data);
        if (eligRes.data?.data) setEligibility(eligRes.data.data);
        if (apptRes.data?.data?.content) setRecentAppointments(apptRes.data.data.content);
      } catch (e) {
        // Quiet fail
      } finally {
        setLoading(false);
      }
    };

    fetchDonorData();
  }, []);

  const totalDonations = profile?.totalDonations || 0;
  const estimatedLivesSaved = totalDonations * 3;

  return (
    <div className="container">
      {/* Header */}
      <div className="page-header">
        <div>
          <h1 className="page-title">Donor Health Portal</h1>
          <p className="page-subtitle">Track your donation milestones, eligibility timeline, and scheduled sessions</p>
        </div>
        <div>
          <Link to="/donor/appointments" className="btn btn-primary">
            <Calendar size={16} /> Book Donation Session
          </Link>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid-3" style={{ marginBottom: '2rem' }}>
        {/* Blood Group Badge */}
        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>BLOOD TYPE</div>
              <div style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--primary-600)', marginTop: '0.25rem' }}>
                {profile?.bloodGroup || 'O'} {profile?.rhFactor === 'POSITIVE' ? '+' : profile?.rhFactor === 'NEGATIVE' ? '-' : '+'}
              </div>
            </div>
            <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', padding: '0.75rem', borderRadius: '12px' }}>
              <Droplet size={26} fill="var(--primary-600)" />
            </div>
          </div>
          <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)', marginTop: '0.75rem' }}>
            Registered donor: {profile?.firstName} {profile?.lastName}
          </div>
        </div>

        {/* Eligibility Status */}
        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>DONATION ELIGIBILITY</div>
              <div style={{ fontSize: '1.4rem', fontWeight: 800, color: eligibility?.eligible ? 'var(--status-success)' : 'var(--status-warning)', marginTop: '0.5rem' }}>
                {eligibility?.eligible ? 'ELIGIBLE NOW' : `${eligibility?.daysUntilEligible || 0} DAYS REMAINING`}
              </div>
            </div>
            <div style={{ background: eligibility?.eligible ? 'var(--status-success-bg)' : 'var(--status-warning-bg)', color: eligibility?.eligible ? 'var(--status-success)' : 'var(--status-warning)', padding: '0.75rem', borderRadius: '12px' }}>
              <ShieldCheck size={26} />
            </div>
          </div>
          <div style={{ fontSize: '0.825rem', color: 'var(--text-muted)', marginTop: '0.75rem' }}>
            {eligibility?.statusMessage || '56-day clinical rest window applies'}
          </div>
        </div>

        {/* Lifetime Impact */}
        <div className="card" style={{ marginBottom: 0 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
            <div>
              <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>LIFETIME IMPACT</div>
              <div style={{ fontSize: '2.25rem', fontWeight: 800, color: 'var(--text-main)', marginTop: '0.25rem' }}>
                {totalDonations} <span style={{ fontSize: '1rem', fontWeight: 600, color: 'var(--text-muted)' }}>donations</span>
              </div>
            </div>
            <div style={{ background: '#fef3c7', color: '#d97706', padding: '0.75rem', borderRadius: '12px' }}>
              <Award size={26} />
            </div>
          </div>
          <div style={{ fontSize: '0.825rem', color: 'var(--status-success)', fontWeight: 600, marginTop: '0.75rem' }}>
            Up to ~{estimatedLivesSaved} clinical lives supported
          </div>
        </div>
      </div>

      {/* Main Two-Column Workflow Section */}
      <div className="grid-2">
        {/* Next Donation & Eligibility Rest Window */}
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Rest Period & Health Guidelines</h3>
            <Link to="/donor/eligibility" style={{ fontSize: '0.875rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
              Check criteria <ArrowRight size={14} />
            </Link>
          </div>

          <div style={{ padding: '0.5rem 0' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '1.25rem' }}>
              <div style={{ background: eligibility?.eligible ? 'var(--status-success-bg)' : '#fffbeb', borderRadius: '50%', padding: '0.875rem', color: eligibility?.eligible ? 'var(--status-success)' : '#d97706' }}>
                <Clock size={32} />
              </div>
              <div>
                <div style={{ fontWeight: 700, fontSize: '1.05rem' }}>
                  {eligibility?.eligible ? 'You are clinically ready to donate!' : `Next eligible date: ${eligibility?.nextEligibleDate || 'Pending'}`}
                </div>
                <div style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>
                  {eligibility?.eligible
                    ? 'Blood centers have emergency demand for your blood group.'
                    : `Medical protocol mandates a 56-day recovery interval for iron replenishment.`}
                </div>
              </div>
            </div>

            {/* Rest Period Progress Indicator */}
            {!eligibility?.eligible && eligibility?.daysUntilEligible > 0 && (
              <div style={{ marginTop: '1rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: '0.35rem' }}>
                  <span>56-Day Rest Interval</span>
                  <span>{56 - eligibility.daysUntilEligible} / 56 days completed</span>
                </div>
                <div style={{ background: '#e2e8f0', height: '8px', borderRadius: '4px', overflow: 'hidden' }}>
                  <div
                    style={{
                      background: 'var(--primary-600)',
                      height: '100%',
                      width: `${Math.max(5, ((56 - eligibility.daysUntilEligible) / 56) * 100)}%`,
                    }}
                  />
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Scheduled Appointments Preview */}
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Recent Appointment Requests</h3>
            <Link to="/donor/appointments" style={{ fontSize: '0.875rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
              All sessions <ArrowRight size={14} />
            </Link>
          </div>

          {recentAppointments.length === 0 ? (
            <div style={{ textAlign: 'center', padding: '2.5rem 0', color: 'var(--text-muted)' }}>
              <Calendar size={36} color="var(--primary-300)" style={{ margin: '0 auto 0.5rem auto' }} />
              <div>No upcoming appointments scheduled</div>
              <Link to="/donor/appointments" className="btn btn-outline btn-sm" style={{ marginTop: '0.75rem' }}>
                Schedule Now
              </Link>
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
              {recentAppointments.map((appt) => (
                <div
                  key={appt.id}
                  style={{
                    padding: '0.875rem',
                    border: '1px solid var(--border-color)',
                    borderRadius: 'var(--radius-md)',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                  }}
                >
                  <div>
                    <div style={{ fontWeight: 700, fontSize: '0.925rem' }}>{appt.preferredDate}</div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Slot: {appt.preferredTimeSlot}</div>
                  </div>
                  <span className={`badge ${appt.status === 'CONFIRMED' ? 'badge-success' : appt.status === 'REQUESTED' ? 'badge-warning' : appt.status === 'COMPLETED' ? 'badge-info' : 'badge-danger'}`}>
                    {appt.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
