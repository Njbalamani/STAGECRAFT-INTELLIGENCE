import { Loader2 } from 'lucide-react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { useAuth } from './hooks/useAuth';
import { AiStudioPage } from './pages/AiStudioPage';
import { ApprovalsPage } from './pages/ApprovalsPage';
import { AuditPage } from './pages/AuditPage';
import { BudgetsPage } from './pages/BudgetsPage';
import { CrewPage } from './pages/CrewPage';
import { DashboardPage } from './pages/DashboardPage';
import { EquipmentPage } from './pages/EquipmentPage';
import { LightingPage } from './pages/LightingPage';
import { LoginPage } from './pages/LoginPage';
import { MediaPage } from './pages/MediaPage';
import { ProductionsPage } from './pages/ProductionsPage';
import { RehearsalsPage } from './pages/RehearsalsPage';
import { SafetyPage } from './pages/SafetyPage';
import { SettingsPage } from './pages/SettingsPage';
import { StageDesignerPage } from './pages/StageDesignerPage';
import { StagesPage } from './pages/StagesPage';
import { VenuesPage } from './pages/VenuesPage';
import { VendorsPage } from './pages/VendorsPage';

function Protected() {
  const { token, loading } = useAuth();
  if (loading) {
    return (
      <div className="boot-screen">
        <Loader2 className="spin" size={26} />
        <span>Calibrating stage systems…</span>
      </div>
    );
  }
  if (!token) return <Navigate to="/login" replace />;
  return <Layout />;
}

export function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<Protected />}>
        <Route index element={<DashboardPage />} />
        <Route path="productions" element={<ProductionsPage />} />
        <Route path="productions/:id" element={<ProductionsPage />} />
        <Route path="venues" element={<VenuesPage />} />
        <Route path="stages" element={<StagesPage />} />
        <Route path="designer" element={<StageDesignerPage />} />
        <Route path="lighting" element={<LightingPage />} />
        <Route path="rehearsals" element={<RehearsalsPage />} />
        <Route path="crew" element={<CrewPage />} />
        <Route path="equipment" element={<EquipmentPage />} />
        <Route path="vendors" element={<VendorsPage />} />
        <Route path="budgets" element={<BudgetsPage />} />
        <Route path="safety" element={<SafetyPage />} />
        <Route path="approvals" element={<ApprovalsPage />} />
        <Route path="ai" element={<AiStudioPage />} />
        <Route path="media" element={<MediaPage />} />
        <Route path="audit" element={<AuditPage />} />
        <Route path="settings" element={<SettingsPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
