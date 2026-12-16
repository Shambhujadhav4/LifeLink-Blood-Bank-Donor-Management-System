import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { Layout } from './components/layout/Layout';
import { ProtectedRoute } from './components/common/ProtectedRoute';

// Public Pages
import { LandingPage } from './pages/public/LandingPage';
import { LoginPage } from './pages/auth/LoginPage';
import { DonorRegisterPage } from './pages/auth/DonorRegisterPage';
import { HospitalRegisterPage } from './pages/auth/HospitalRegisterPage';
import { NotFoundPage } from './pages/common/NotFoundPage';

// Admin Pages (Stage 11)
import { AdminDashboard } from './pages/admin/AdminDashboard';
import { AdminInventoryPage } from './pages/admin/AdminInventoryPage';
import { AdminRequestsPage } from './pages/admin/AdminRequestsPage';
import { AdminHospitalsPage } from './pages/admin/AdminHospitalsPage';
import { AdminDonorsPage } from './pages/admin/AdminDonorsPage';
import { AdminReportsPage } from './pages/admin/AdminReportsPage';

// Donor Pages (Stage 12)
import { DonorDashboard } from './pages/donor/DonorDashboard';
import { DonorAppointmentsPage } from './pages/donor/DonorAppointmentsPage';
import { DonorDonationsPage } from './pages/donor/DonorDonationsPage';
import { DonorEligibilityPage } from './pages/donor/DonorEligibilityPage';

// Hospital Pages (Stage 13)
import { HospitalDashboard } from './pages/hospital/HospitalDashboard';
import { HospitalInventoryPage } from './pages/hospital/HospitalInventoryPage';
import { HospitalRequestsPage } from './pages/hospital/HospitalRequestsPage';

// LabInsight AI Pages (Stage 14 / LabInsight AI)
import { LabInsightDashboard } from './pages/labinsight/LabInsightDashboard';
import { LabReportUploadPage } from './pages/labinsight/LabReportUploadPage';
import { ExtractedResultsVerifyPage } from './pages/labinsight/ExtractedResultsVerifyPage';
import { CrossLabComparisonPage } from './pages/labinsight/CrossLabComparisonPage';
import { LabAnalysisDetailPage } from './pages/labinsight/LabAnalysisDetailPage';
import { DoctorReviewQueuePage } from './pages/labinsight/DoctorReviewQueuePage';

export default function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          <Route element={<Layout />}>
            {/* Public Routes */}
            <Route path="/" element={<LandingPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register/donor" element={<DonorRegisterPage />} />
            <Route path="/register/hospital" element={<HospitalRegisterPage />} />

            {/* Admin Routes (Stage 11 Active) */}
            <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
              <Route path="/admin/dashboard" element={<AdminDashboard />} />
              <Route path="/admin/inventory" element={<AdminInventoryPage />} />
              <Route path="/admin/requests" element={<AdminRequestsPage />} />
              <Route path="/admin/donors" element={<AdminDonorsPage />} />
              <Route path="/admin/hospitals" element={<AdminHospitalsPage />} />
              <Route path="/admin/reports" element={<AdminReportsPage />} />
            </Route>

            {/* Donor Routes (Stage 12 Active) */}
            <Route element={<ProtectedRoute allowedRoles={['DONOR']} />}>
              <Route path="/donor/dashboard" element={<DonorDashboard />} />
              <Route path="/donor/appointments" element={<DonorAppointmentsPage />} />
              <Route path="/donor/donations" element={<DonorDonationsPage />} />
              <Route path="/donor/eligibility" element={<DonorEligibilityPage />} />
            </Route>

            {/* Hospital Routes (Stage 13 Active) */}
            <Route element={<ProtectedRoute allowedRoles={['HOSPITAL']} />}>
              <Route path="/hospital/dashboard" element={<HospitalDashboard />} />
              <Route path="/hospital/inventory" element={<HospitalInventoryPage />} />
              <Route path="/hospital/requests" element={<HospitalRequestsPage />} />
            </Route>

            {/* LabInsight AI Decision-Support Routes */}
            <Route element={<ProtectedRoute allowedRoles={['ADMIN', 'DONOR', 'PATIENT', 'DOCTOR', 'HOSPITAL']} />}>
              <Route path="/labinsight/dashboard" element={<LabInsightDashboard />} />
              <Route path="/labinsight/upload" element={<LabReportUploadPage />} />
              <Route path="/labinsight/reports/:id/verify" element={<ExtractedResultsVerifyPage />} />
              <Route path="/labinsight/compare" element={<CrossLabComparisonPage />} />
              <Route path="/labinsight/comparisons/:id" element={<CrossLabComparisonPage />} />
              <Route path="/labinsight/reports/:id/analysis" element={<LabAnalysisDetailPage />} />
              <Route path="/labinsight/analyses/:id" element={<LabAnalysisDetailPage />} />
              <Route path="/labinsight/reviews" element={<DoctorReviewQueuePage />} />
            </Route>

            {/* 404 Not Found */}
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Routes>
      </Router>
    </AuthProvider>
  );
}
