import React, { useState, useEffect } from 'react';
import api from '../../api/client';
import { Droplet, Award, Heart, Calendar } from 'lucide-react';

export const DonorDonationsPage = () => {
  const [donations, setDonations] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDonations = async () => {
      try {
        const { data } = await api.get('/donors/me/donations?page=0&size=50');
        // Structure: ApiResponse<PageResponse<DonationResponse>>
        const list = data.data?.content || [];
        setDonations(list);
      } catch (e) {
        setDonations([]);
      } finally {
        setLoading(false);
      }
    };

    fetchDonations();
  }, []);

  const totalVolume = donations.reduce((acc, curr) => acc + (curr.volumeMl || 450), 0);

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Personal Donation History</h1>
          <p className="page-subtitle">Historical phlebotomy collections and clinical impact records</p>
        </div>
      </div>

      {/* Recognition Milestone Banner */}
      <div
        className="card"
        style={{
          background: 'linear-gradient(135deg, #fdf2f2 0%, #fff1f2 100%)',
          border: '1px solid #fecaca',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: '1.5rem',
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.25rem' }}>
          <div style={{ background: '#ffffff', color: '#d97706', padding: '1rem', borderRadius: '50%', boxShadow: 'var(--shadow-sm)' }}>
            <Award size={36} />
          </div>
          <div>
            <h3 style={{ fontSize: '1.25rem', fontWeight: 800 }}>
              {donations.length >= 5 ? 'LifeLink Gold Donor' : donations.length >= 3 ? 'LifeLink Silver Donor' : 'LifeLink Community Donor'}
            </h3>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
              You have completed <strong>{donations.length}</strong> donation sessions ({totalVolume} ml collected).
            </p>
          </div>
        </div>
        <div style={{ textAlign: 'right' }}>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', fontWeight: 600 }}>ESTIMATED LIVES IMPACTED</div>
          <div style={{ fontSize: '1.8rem', fontWeight: 800, color: 'var(--primary-600)' }}>
            ~{donations.length * 3} Patients
          </div>
        </div>
      </div>

      {/* Donations Table */}
      <div className="card">
        <h3 className="card-title" style={{ marginBottom: '1.25rem' }}>
          Collection Log
        </h3>

        {donations.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3rem 0', color: 'var(--text-muted)' }}>
            <Heart size={36} color="var(--primary-300)" style={{ margin: '0 auto 0.5rem auto' }} />
            <div>No previous donations recorded</div>
            <p style={{ fontSize: '0.85rem', marginTop: '0.25rem' }}>Your collections will appear here after medical screening and phlebotomy.</p>
          </div>
        ) : (
          <div className="table-responsive">
            <table className="table">
              <thead>
                <tr>
                  <th>Collection ID</th>
                  <th>Donation Date</th>
                  <th>Product Type</th>
                  <th>Volume Collected</th>
                  <th>Staff Authorizer</th>
                  <th>Clinical Notes</th>
                </tr>
              </thead>
              <tbody>
                {donations.map((d) => (
                  <tr key={d.id}>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{d.id.substring(0, 8)}...</td>
                    <td style={{ fontWeight: 700 }}>
                      {new Date(d.donationDate).toLocaleDateString()}
                    </td>
                    <td>
                      <span className="badge badge-info">{d.donationType}</span>
                    </td>
                    <td style={{ fontWeight: 700 }}>{d.volumeMl} ml</td>
                    <td>{d.recordedByName || 'Authorized Staff'}</td>
                    <td style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>
                      {d.notes || 'Routine clinical phlebotomy completed successfully'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};
