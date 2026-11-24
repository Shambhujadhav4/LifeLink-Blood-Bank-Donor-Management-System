import React from 'react';
import { Link } from 'react-router-dom';
import { AlertCircle } from 'lucide-react';

export const NotFoundPage = () => {
  return (
    <div className="container" style={{ textAlign: 'center', padding: '5rem 1rem' }}>
      <div style={{ display: 'inline-flex', background: 'var(--primary-50)', color: 'var(--primary-600)', padding: '1rem', borderRadius: '50%', marginBottom: '1.5rem' }}>
        <AlertCircle size={48} />
      </div>
      <h1 style={{ fontSize: '2.5rem', fontWeight: 800, marginBottom: '0.75rem' }}>404 - Page Not Found</h1>
      <p style={{ color: 'var(--text-muted)', maxWidth: '450px', margin: '0 auto 2rem auto' }}>
        The clinical page or requisition you are looking for does not exist or has been relocated.
      </p>
      <Link to="/" className="btn btn-primary">
        Return to Safety (Home)
      </Link>
    </div>
  );
};
