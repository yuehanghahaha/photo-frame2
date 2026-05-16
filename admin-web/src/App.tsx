import { Navigate, Route, Routes } from 'react-router-dom';
import { BrowserRouter } from 'react-router-dom';
import { getAdminAccessToken, hasDevAdminIdentity } from './api/client';
import AdminLayout from './layouts/AdminLayout';
import DashboardPage from './pages/DashboardPage';
import TemplatePage from './pages/TemplatePage';
import CommunityPage from './pages/CommunityPage';
import FilePage from './pages/FilePage';
import LearningPage from './pages/LearningPage';
import UserPage from './pages/UserPage';
import StatisticsPage from './pages/StatisticsPage';
import SettingsPage from './pages/SettingsPage';
import LoginPage from './pages/LoginPage';
import SecurityPage from './pages/SecurityPage';
import RateLimitPage from './pages/RateLimitPage';

function RequireAdmin() {
  if (!hasDevAdminIdentity() && !getAdminAccessToken()) {
    return <Navigate to="/login" replace />;
  }
  return <AdminLayout />;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/" element={<RequireAdmin />}>
          <Route index element={<Navigate to="/dashboard" replace />} />
          <Route path="dashboard" element={<DashboardPage />} />
          <Route path="templates" element={<TemplatePage />} />
          <Route path="community" element={<CommunityPage />} />
          <Route path="learning" element={<LearningPage />} />
          <Route path="users" element={<UserPage />} />
          <Route path="files" element={<FilePage />} />
          <Route path="statistics" element={<StatisticsPage />} />
          <Route path="security" element={<SecurityPage />} />
          <Route path="rate-limits" element={<RateLimitPage />} />
          <Route path="settings" element={<SettingsPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
