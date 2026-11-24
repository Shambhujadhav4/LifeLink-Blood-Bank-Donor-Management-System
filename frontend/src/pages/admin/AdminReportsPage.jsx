import React from 'react';
import api from '../../api/client';
import { Download, FileSpreadsheet, Droplet, Heart, Building2 } from 'lucide-react';

export const AdminReportsPage = () => {

  const downloadCsv = async (endpoint, filename) => {
    try {
      const response = await api.get(endpoint, {
        responseType: 'blob',
      });
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', filename);
      document.body.appendChild(link);
      link.click();
      link.parentNode.removeChild(link);
    } catch (e) {
      alert('Failed to generate CSV export. Please try again.');
    }
  };

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Reports & CSV Analytics</h1>
          <p className="page-subtitle">Download standardized RFC-4180 clinical audits and operational data</p>
        </div>
      </div>

      <div className="grid-3">
        {/* Report 1 */}
        <div className="card">
          <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', width: '48px', height: '48px', borderRadius: '10px', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1.25rem' }}>
            <Droplet size={24} fill="var(--primary-600)" />
          </div>
          <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>Live Blood Inventory Matrix</h3>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '1.5rem', lineHeight: 1.5 }}>
            Complete stock audit breakdown by blood group, Rh factor, component type, available count, quarantined, reserved, and threshold alerts.
          </p>
          <button
            className="btn btn-primary"
            style={{ width: '100%' }}
            onClick={() => downloadCsv('/admin/reports/inventory/csv', 'lifelink-inventory-summary.csv')}
          >
            <Download size={16} /> Export Inventory CSV
          </button>
        </div>

        {/* Report 2 */}
        <div className="card">
          <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', width: '48px', height: '48px', borderRadius: '10px', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1.25rem' }}>
            <Heart size={24} fill="var(--primary-600)" />
          </div>
          <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>Donation Collections Audit</h3>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '1.5rem', lineHeight: 1.5 }}>
            Phlebotomy collection log featuring donor demographics, volumes (ml), donation types, medical notes, and staff authorizations.
          </p>
          <button
            className="btn btn-primary"
            style={{ width: '100%' }}
            onClick={() => downloadCsv('/admin/reports/donations/csv', 'lifelink-donations-report.csv')}
          >
            <Download size={16} /> Export Donations CSV
          </button>
        </div>

        {/* Report 3 */}
        <div className="card">
          <div style={{ background: 'var(--primary-50)', color: 'var(--primary-600)', width: '48px', height: '48px', borderRadius: '10px', display: 'flex', alignItems: 'center', justifyContent: 'center', marginBottom: '1.25rem' }}>
            <Building2 size={24} />
          </div>
          <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>Hospital Requisitions Log</h3>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginBottom: '1.5rem', lineHeight: 1.5 }}>
            Emergency requisition history, fulfillment metrics, hospital details, clinical urgency tags, and dispatch timelines.
          </p>
          <button
            className="btn btn-primary"
            style={{ width: '100%' }}
            onClick={() => downloadCsv('/admin/reports/requests/csv', 'lifelink-hospital-requests.csv')}
          >
            <Download size={16} /> Export Requisitions CSV
          </button>
        </div>
      </div>
    </div>
  );
};
