import { useState } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Navbar, type ActiveTab } from './components/Navbar';
import { ReportDetailModal } from './components/ReportDetailModal';
import { LoginPage } from './pages/LoginPage';
import { MapDashboardPage } from './pages/MapDashboardPage';
import { NewReportPage } from './pages/NewReportPage';
import { MyReportsPage } from './pages/MyReportsPage';
import { TriagePage } from './pages/TriagePage';

function MainShell() {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState<ActiveTab>('map');
  const [selectedReportId, setSelectedReportId] = useState<number | null>(null);
  const [refreshSignal, setRefreshSignal] = useState(0);

  if (!user) {
    return <LoginPage />;
  }

  const triggerRefresh = () => setRefreshSignal((prev) => prev + 1);

  return (
    <div className="min-h-screen bg-slate-50">
      <Navbar activeTab={activeTab} onSelectTab={setActiveTab} />

      <main className="mx-auto max-w-7xl px-4 py-6 sm:px-6">
        {activeTab === 'map' && (
          <MapDashboardPage
            onOpenNewReport={() => setActiveTab('new')}
            onSelectReport={setSelectedReportId}
            refreshSignal={refreshSignal}
          />
        )}

        {activeTab === 'new' && (
          <NewReportPage
            onCreated={() => {
              triggerRefresh();
              setActiveTab('map');
            }}
            onCancel={() => setActiveTab('map')}
            onSelectExistingReport={(id) => setSelectedReportId(id)}
          />
        )}

        {activeTab === 'mine' && (
          <MyReportsPage
            onSelectReport={setSelectedReportId}
            refreshSignal={refreshSignal}
          />
        )}

        {activeTab === 'triage' && user.role === 'TRIAGE' && (
          <TriagePage
            onSelectReport={setSelectedReportId}
            refreshSignal={refreshSignal}
          />
        )}
      </main>

      <ReportDetailModal
        reportId={selectedReportId}
        onClose={() => setSelectedReportId(null)}
        onUpdated={triggerRefresh}
      />
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <MainShell />
    </AuthProvider>
  );
}
