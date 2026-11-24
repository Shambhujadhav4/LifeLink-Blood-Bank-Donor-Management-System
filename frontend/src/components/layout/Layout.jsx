import React from 'react';
import { Outlet } from 'react-router-dom';
import { Navbar } from './Navbar';
import { Heart } from 'lucide-react';

export const Layout = () => {
  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      <Navbar />
      <main style={{ flex: 1, padding: '1.5rem 0' }}>
        <Outlet />
      </main>
      <footer style={{ background: '#ffffff', borderTop: '1px solid var(--border-color)', padding: '2rem 0', marginTop: 'auto' }}>
        <div className="container" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: 'var(--text-muted)', fontSize: '0.875rem' }}>
            <span>LifeLink Blood Bank & Donor Management System</span>
            <span>•</span>
            <span>Crafted with</span>
            <Heart size={14} color="var(--primary-600)" fill="var(--primary-600)" />
            <span>for clinical safety</span>
          </div>
          <div style={{ color: 'var(--text-light)', fontSize: '0.825rem' }}>
            © {new Date().getFullYear()} LifeLink Monolith. All rights reserved.
          </div>
        </div>
      </footer>
    </div>
  );
};
