import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api/client';
import { Droplet, Heart, ShieldCheck, Activity, Building2, Users } from 'lucide-react';

export const LandingPage = () => {
  const [stockSummary, setStockSummary] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchPublicInventory = async () => {
      try {
        const { data } = await api.get('/hospitals/inventory/summary');
        if (data.success) {
          setStockSummary(data.data);
        }
      } catch (e) {
        // Fallback for unauthorized/unseeded
      } finally {
        setLoading(false);
      }
    };

    fetchPublicInventory();
  }, []);

  const totalAvailable = stockSummary.reduce((acc, curr) => acc + (curr.availableUnits || 0), 0);

  return (
    <div>
      {/* Hero Section */}
      <section style={{ background: 'linear-gradient(135deg, #fdf2f2 0%, #ffffff 100%)', padding: '4rem 0', borderBottom: '1px solid var(--border-color)' }}>
        <div className="container" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '3rem', alignItems: 'center' }}>
          <div>
            <div style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem', background: '#fee2e2', color: 'var(--primary-800)', padding: '0.25rem 0.75rem', borderRadius: '9999px', fontSize: '0.8rem', fontWeight: 700, marginBottom: '1.25rem' }}>
              <Activity size={16} /> EMERGENCY READINESS PLATFORM
            </div>
            <h1 style={{ fontSize: '3rem', fontWeight: 800, lineHeight: 1.15, color: 'var(--text-main)', marginBottom: '1.25rem' }}>
              Connecting Blood Donors with <span style={{ color: 'var(--primary-600)' }}>Critical Care</span>.
            </h1>
            <p style={{ fontSize: '1.1rem', color: 'var(--text-muted)', lineHeight: 1.6, marginBottom: '2rem' }}>
              LifeLink orchestrates real-time blood inventory, donor eligibility workflows, and hospital supply requisitions with atomic pessimistic locking and clinical trace validation.
            </p>
            <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
              <Link to="/register/donor" className="btn btn-primary" style={{ padding: '0.875rem 1.75rem', fontSize: '1rem' }}>
                <Heart size={18} /> Register as Blood Donor
              </Link>
              <Link to="/register/hospital" className="btn btn-outline" style={{ padding: '0.875rem 1.75rem', fontSize: '1rem' }}>
                <Building2 size={18} /> Hospital Facility Access
              </Link>
            </div>
          </div>

          {/* Quick Metrics Card */}
          <div className="card" style={{ padding: '2rem', boxShadow: 'var(--shadow-lg)', border: '1px solid #fee2e2' }}>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 700, marginBottom: '1.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <Droplet size={20} color="var(--primary-600)" /> Live Blood Bank Status
            </h3>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.25rem', marginBottom: '1.5rem' }}>
              <div style={{ background: '#f8fafc', padding: '1.25rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-color)' }}>
                <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>AVAILABLE UNITS</div>
                <div style={{ fontSize: '2rem', fontWeight: 800, color: 'var(--primary-600)', marginTop: '0.25rem' }}>
                  {loading ? '...' : totalAvailable}
                </div>
              </div>
              <div style={{ background: '#f8fafc', padding: '1.25rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-color)' }}>
                <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', fontWeight: 600 }}>RESERVATION LOCK</div>
                <div style={{ fontSize: '1.1rem', fontWeight: 700, color: 'var(--status-success)', marginTop: '0.6rem' }}>
                  PESSIMISTIC DB LOCK
                </div>
              </div>
            </div>
            <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', borderTop: '1px solid var(--border-color)', paddingTop: '1rem' }}>
              All units screened for HIV, HBV, HCV, Syphilis and malaria prior to clinical release.
            </div>
          </div>
        </div>
      </section>

      {/* Pillars Section */}
      <section className="container" style={{ padding: '4rem 1rem' }}>
        <h2 style={{ fontSize: '2rem', fontWeight: 800, textAlign: 'center', marginBottom: '3rem' }}>
          Why Hospitals & Donors Trust LifeLink
        </h2>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '2rem' }}>
          <div className="card" style={{ marginBottom: 0 }}>
            <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', width: '48px', height: '48px', borderRadius: '10px', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1rem' }}>
              <ShieldCheck size={28} />
            </div>
            <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>Clinical Eligibility</h3>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.925rem', lineHeight: 1.6 }}>
              Strict 56-day whole blood rest tracking, automated age validation, and vital signs screening (Hb &ge; 12.5 g/dL, BP checks).
            </p>
          </div>

          <div className="card" style={{ marginBottom: 0 }}>
            <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', width: '48px', height: '48px', borderRadius: '10px', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1rem' }}>
              <Activity size={28} />
            </div>
            <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>Zero Double-Allocation</h3>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.925rem', lineHeight: 1.6 }}>
              Pessimistic database locking (`SELECT FOR UPDATE`) prevents competing emergency requests from claiming the same blood unit simultaneously.
            </p>
          </div>

          <div className="card" style={{ marginBottom: 0 }}>
            <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', width: '48px', height: '48px', borderRadius: '10px', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1rem' }}>
              <Droplet size={28} />
            </div>
            <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>Automated Shelf-Life</h3>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.925rem', lineHeight: 1.6 }}>
              Real-time component tracking: Platelets (5 days), RBCs (42 days), and Plasma (365 days) with automated nightly expiration sweeps.
            </p>
          </div>
        </div>
      </section>
    </div>
  );
};
