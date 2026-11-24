import React, { useState, useEffect } from 'react';
import api from '../../api/client';
import { Droplet, Filter, ShieldCheck, AlertCircle } from 'lucide-react';

export const HospitalInventoryPage = () => {
  const [summary, setSummary] = useState([]);
  const [loading, setLoading] = useState(true);
  const [bloodGroupFilter, setBloodGroupFilter] = useState('');
  const [componentFilter, setComponentFilter] = useState('');

  useEffect(() => {
    const fetchInventory = async () => {
      try {
        const { data } = await api.get('/hospitals/inventory/summary');
        if (data.success && data.data) {
          setSummary(data.data);
        }
      } catch (e) {
        setSummary([]);
      } finally {
        setLoading(false);
      }
    };

    fetchInventory();
  }, []);

  const filtered = summary.filter((item) => {
    if (bloodGroupFilter && item.bloodGroup !== bloodGroupFilter) return false;
    if (componentFilter && item.componentType !== componentFilter) return false;
    return true;
  });

  const totalAvailable = summary.reduce((acc, curr) => acc + (curr.availableUnits || 0), 0);

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Blood Bank Available Inventory</h1>
          <p className="page-subtitle">Live view of clinically verified units in storage available for requisition</p>
        </div>
        <div style={{ background: 'var(--primary-50)', color: 'var(--primary-700)', padding: '0.5rem 1rem', borderRadius: 'var(--radius-md)', fontWeight: 700, fontSize: '0.95rem' }}>
          Total Available: {totalAvailable} units
        </div>
      </div>

      {/* Filter Row */}
      <div style={{ display: 'flex', gap: '1rem', marginBottom: '1.5rem', flexWrap: 'wrap' }}>
        <select className="form-select" style={{ width: 'auto' }} value={bloodGroupFilter} onChange={(e) => setBloodGroupFilter(e.target.value)}>
          <option value="">All ABO Groups</option>
          <option value="A">Group A</option>
          <option value="B">Group B</option>
          <option value="AB">Group AB</option>
          <option value="O">Group O</option>
        </select>
        <select className="form-select" style={{ width: 'auto' }} value={componentFilter} onChange={(e) => setComponentFilter(e.target.value)}>
          <option value="">All Component Types</option>
          <option value="RED_BLOOD_CELLS">Packed Red Blood Cells (RBC)</option>
          <option value="WHOLE_BLOOD">Whole Blood</option>
          <option value="PLASMA">Fresh Frozen Plasma</option>
          <option value="PLATELETS">Platelet Concentrate</option>
          <option value="CRYOPRECIPITATE">Cryoprecipitate</option>
        </select>
      </div>

      {/* Inventory Matrix Table */}
      <div className="card">
        <div className="table-responsive">
          <table className="table">
            <thead>
              <tr>
                <th>Blood Group</th>
                <th>Rh Factor</th>
                <th>Component Product</th>
                <th>Available in Bank</th>
                <th>Supply Status</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((row, idx) => (
                <tr key={idx}>
                  <td style={{ fontWeight: 800, fontSize: '1.1rem' }}>{row.bloodGroup}</td>
                  <td style={{ fontWeight: 600 }}>{row.rhFactor}</td>
                  <td>{row.componentType}</td>
                  <td style={{ fontWeight: 800, fontSize: '1.1rem', color: row.availableUnits > 0 ? 'var(--status-success)' : 'var(--status-danger)' }}>
                    {row.availableUnits} units
                  </td>
                  <td>
                    {row.availableUnits >= 10 ? (
                      <span className="badge badge-success">Abundant Supply</span>
                    ) : row.availableUnits > 0 ? (
                      <span className="badge badge-warning">Moderate</span>
                    ) : (
                      <span className="badge badge-danger">Out of Stock</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
