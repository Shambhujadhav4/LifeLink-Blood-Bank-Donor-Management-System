import React, { useState, useRef } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/client';
import { 
  UploadCloud, 
  FileText, 
  CheckCircle2, 
  AlertTriangle, 
  ShieldAlert, 
  Info, 
  ArrowRight,
  FileCheck,
  RefreshCw,
  Building,
  Calendar
} from 'lucide-react';

export const LabReportUploadPage = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  const fileInputRef = useRef(null);
  const [selectedFile, setSelectedFile] = useState(null);
  const [dragActive, setDragActive] = useState(false);
  const [consentGranted, setConsentGranted] = useState(false);
  
  // Optional pre-filled metadata
  const [laboratoryName, setLaboratoryName] = useState('');
  const [collectionDate, setCollectionDate] = useState('');
  
  // Upload status
  const [uploading, setUploading] = useState(false);
  const [uploadProgressText, setUploadProgressText] = useState('');
  const [errorMessage, setErrorMessage] = useState('');

  const handleDrag = (e) => {
    e.preventDefault();
    e.stopPropagation();
    if (e.type === 'dragenter' || e.type === 'dragover') {
      setDragActive(true);
    } else if (e.type === 'dragleave') {
      setDragActive(false);
    }
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setDragActive(false);

    if (e.dataTransfer.files && e.dataTransfer.files[0]) {
      validateAndSetFile(e.dataTransfer.files[0]);
    }
  };

  const handleFileChange = (e) => {
    if (e.target.files && e.target.files[0]) {
      validateAndSetFile(e.target.files[0]);
    }
  };

  const validateAndSetFile = (file) => {
    setErrorMessage('');
    const validTypes = ['application/pdf', 'image/png', 'image/jpeg', 'image/jpg'];
    if (!validTypes.includes(file.type)) {
      setErrorMessage('Invalid file format. Please upload a PDF document, PNG image, or JPEG photo.');
      setSelectedFile(null);
      return;
    }

    const maxSize = 10 * 1024 * 1024; // 10MB
    if (file.size > maxSize) {
      setErrorMessage('File size exceeds the 10 MB limit. Please upload a compressed or lower-resolution report.');
      setSelectedFile(null);
      return;
    }

    setSelectedFile(file);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!selectedFile) {
      setErrorMessage('Please select a laboratory report file to upload.');
      return;
    }

    if (!consentGranted) {
      setErrorMessage('Please acknowledge the clinical decision-support consent to proceed.');
      return;
    }

    setUploading(true);
    setUploadProgressText('Uploading document to private encrypted storage...');
    setErrorMessage('');

    try {
      const formData = new FormData();
      formData.append('file', selectedFile);

      setTimeout(() => {
        setUploadProgressText('Scanning report with PyMuPDF digital parser & OCR...');
      }, 1200);

      const response = await api.post('/lab-reports', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      if (response.data?.success && response.data?.data) {
        const report = response.data.data;
        setUploadProgressText('Extraction complete! Redirecting to human-in-the-loop verification...');
        setTimeout(() => {
          navigate(`/labinsight/reports/${report.id}/verify`);
        }, 800);
      } else {
        setErrorMessage(response.data?.message || 'Report upload completed with unexpected result.');
        setUploading(false);
      }
    } catch (err) {
      const msg = err.response?.data?.message || 'Failed to upload and process laboratory report. Please check AI service connectivity.';
      setErrorMessage(msg);
      setUploading(false);
    }
  };

  return (
    <div className="container" style={{ maxWidth: '850px', paddingBottom: '3rem' }}>
      
      {/* Navigation Breadcrumb */}
      <div style={{ marginBottom: '1rem', fontSize: '0.85rem' }}>
        <Link to="/labinsight/dashboard" style={{ color: 'var(--text-muted)' }}>LabInsight AI</Link>
        <span style={{ margin: '0 0.5rem', color: 'var(--text-light)' }}>/</span>
        <span style={{ color: 'var(--text-main)', fontWeight: 600 }}>Upload Lab Report</span>
      </div>

      <div className="page-header" style={{ marginBottom: '1.5rem' }}>
        <div>
          <h1 className="page-title">Upload Diagnostic Laboratory Report</h1>
          <p className="page-subtitle">
            Upload your complete blood count (CBC), lipid profile, metabolic panel, or glycemic report.
          </p>
        </div>
      </div>

      {/* Clinical Scope Notice Banner */}
      <div style={{ 
        background: '#f8fafc', 
        border: '1px solid #cbd5e1', 
        borderLeft: '4px solid #2563eb', 
        borderRadius: '8px', 
        padding: '1rem 1.25rem', 
        marginBottom: '2rem',
        display: 'flex',
        alignItems: 'flex-start',
        gap: '0.85rem'
      }}>
        <ShieldAlert size={22} color="#2563eb" style={{ flexShrink: 0, marginTop: '2px' }} />
        <div style={{ fontSize: '0.85rem', color: '#334155', lineHeight: 1.5 }}>
          <strong>Clinical Decision-Support Scope & Responsibility:</strong>
          <br />
          1. This tool extracts structured analyte measurements, normalizes measurement units, and compares results to diagnostic references.
          <br />
          2. It <strong>never makes definitive medical diagnoses</strong> and <strong>never prescribes medication</strong>.
          <br />
          3. Extracted values must always be confirmed by you or your healthcare provider prior to clinical interpretation.
        </div>
      </div>

      {/* Main Upload Card */}
      <div className="card" style={{ padding: '2rem' }}>
        
        {errorMessage && (
          <div style={{ 
            padding: '1rem', 
            background: '#fef2f2', 
            color: '#dc2626', 
            border: '1px solid #fecaca', 
            borderRadius: '6px', 
            marginBottom: '1.5rem',
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem'
          }}>
            <AlertTriangle size={18} />
            <span style={{ fontSize: '0.9rem' }}>{errorMessage}</span>
          </div>
        )}

        <form onSubmit={handleSubmit}>

          {/* Drag & Drop Zone */}
          <div 
            onDragEnter={handleDrag}
            onDragLeave={handleDrag}
            onDragOver={handleDrag}
            onDrop={handleDrop}
            onClick={() => fileInputRef.current?.click()}
            style={{
              border: `2px dashed ${dragActive ? 'var(--primary-600)' : selectedFile ? '#059669' : '#cbd5e1'}`,
              borderRadius: '12px',
              padding: '2.5rem 1.5rem',
              textAlign: 'center',
              background: dragActive ? '#fef2f2' : selectedFile ? '#f0fdf4' : '#f8fafc',
              cursor: uploading ? 'not-allowed' : 'pointer',
              transition: 'all 0.2s ease',
              marginBottom: '1.75rem'
            }}
          >
            <input 
              ref={fileInputRef}
              type="file" 
              accept=".pdf,image/png,image/jpeg,image/jpg"
              onChange={handleFileChange}
              disabled={uploading}
              style={{ display: 'none' }}
            />

            {selectedFile ? (
              <div>
                <FileCheck size={48} color="#059669" style={{ margin: '0 auto 0.75rem auto' }} />
                <div style={{ fontSize: '1.05rem', fontWeight: 600, color: '#065f46' }}>
                  {selectedFile.name}
                </div>
                <div style={{ fontSize: '0.85rem', color: '#047857', marginTop: '0.25rem' }}>
                  {(selectedFile.size / (1024 * 1024)).toFixed(2)} MB • {selectedFile.type.toUpperCase()}
                </div>
                <button 
                  type="button" 
                  className="btn btn-outline btn-sm"
                  style={{ marginTop: '0.75rem' }}
                  onClick={(e) => {
                    e.stopPropagation();
                    setSelectedFile(null);
                  }}
                  disabled={uploading}
                >
                  Change File
                </button>
              </div>
            ) : (
              <div>
                <UploadCloud size={48} color="var(--primary-600)" style={{ margin: '0 auto 0.75rem auto' }} />
                <div style={{ fontSize: '1.1rem', fontWeight: 600, color: 'var(--text-main)' }}>
                  Drag and drop your lab report here, or <span style={{ color: 'var(--primary-600)' }}>browse</span>
                </div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginTop: '0.5rem' }}>
                  Supports PDF reports (digital text & scanned) and high-resolution images (PNG, JPEG up to 10 MB)
                </p>
              </div>
            )}
          </div>

          {/* Upload Progress Bar if processing */}
          {uploading && (
            <div style={{ marginBottom: '1.75rem', padding: '1rem', background: '#f8fafc', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.5rem' }}>
                <RefreshCw size={16} className="spin" color="var(--primary-600)" />
                <span style={{ fontSize: '0.9rem', fontWeight: 600, color: 'var(--text-main)' }}>
                  {uploadProgressText}
                </span>
              </div>
              <div style={{ height: '6px', width: '100%', background: '#e2e8f0', borderRadius: '3px', overflow: 'hidden' }}>
                <div 
                  style={{ 
                    height: '100%', 
                    width: '100%', 
                    background: 'linear-gradient(90deg, var(--primary-600), #2563eb)',
                    animation: 'progressPulse 1.5s infinite ease-in-out'
                  }} 
                />
              </div>
            </div>
          )}

          {/* Consent Checkbox */}
          <div style={{ 
            background: '#ffffff', 
            border: '1px solid var(--border-color)', 
            borderRadius: '8px', 
            padding: '1rem', 
            marginBottom: '1.75rem' 
          }}>
            <label style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem', cursor: 'pointer' }}>
              <input 
                type="checkbox"
                checked={consentGranted}
                onChange={(e) => setConsentGranted(e.target.checked)}
                disabled={uploading}
                style={{ marginTop: '3px', width: '18px', height: '18px', accentColor: 'var(--primary-600)' }}
              />
              <span style={{ fontSize: '0.85rem', color: 'var(--text-main)', lineHeight: 1.4 }}>
                <strong>Data Processing & Educational Decision-Support Consent:</strong>
                <br />
                I authorize the digital extraction and unit standardization of this laboratory document. I understand that the system highlights potential reference discrepancies for discussion with a doctor, and does not replace professional medical consultation.
              </span>
            </label>
          </div>

          {/* Submit Actions */}
          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '1rem', alignItems: 'center' }}>
            <Link to="/labinsight/dashboard" className="btn btn-outline" style={{ opacity: uploading ? 0.5 : 1 }}>
              Cancel
            </Link>
            <button 
              type="submit" 
              className="btn btn-primary"
              disabled={!selectedFile || !consentGranted || uploading}
              style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', padding: '0.65rem 1.5rem' }}
            >
              {uploading ? (
                <>
                  <RefreshCw size={18} className="spin" />
                  Processing Report...
                </>
              ) : (
                <>
                  Upload & Extract Data <ArrowRight size={18} />
                </>
              )}
            </button>
          </div>

        </form>

      </div>

    </div>
  );
};
