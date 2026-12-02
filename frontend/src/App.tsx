import { useState } from 'react'
import Sidebar, { type View } from './components/Sidebar'
import Navbar from './components/Navbar'
import DashboardView from './views/DashboardView'
import ObrasView from './views/ObrasView'
import ExpedienteView from './views/ExpedienteView'
import AlertasView from './views/AlertasView'
import LoginView from './views/LoginView'
import { DataProvider, useData } from './context/DataContext'

function Plataforma() {
  const { fuente, alerts } = useData()
  const [currentView, setCurrentView] = useState<View>('dashboard')
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)
  const [selectedHospitalId, setSelectedHospitalId] = useState<string | null>('loayza')

  if (!fuente) {
    return <LoginView />
  }

  const pendientes = alerts.filter((a) => a.pending).length

  const handleViewExpediente = (id: string) => {
    setSelectedHospitalId(id)
    setCurrentView('expediente')
  }

  const handleAlertClick = () => {
    setCurrentView('alertas')
  }

  return (
    <div className="flex h-screen overflow-hidden bg-[#F1F5F9]">
      <Sidebar
        currentView={currentView}
        onNavigate={setCurrentView}
        collapsed={sidebarCollapsed}
        onToggleCollapse={() => setSidebarCollapsed((c) => !c)}
        alertCount={pendientes}
      />

      <div className="flex-1 flex flex-col overflow-hidden">
        <Navbar onAlertClick={handleAlertClick} alertCount={pendientes} />

        <main className="flex-1 overflow-y-auto">
          <div className="max-w-[1360px] mx-auto px-6 py-5">
            {currentView === 'dashboard' && (
              <DashboardView onViewExpediente={handleViewExpediente} />
            )}
            {currentView === 'obras' && (
              <ObrasView onViewExpediente={handleViewExpediente} />
            )}
            {currentView === 'expediente' && (
              <ExpedienteView
                hospitalId={selectedHospitalId}
                onBack={() => setCurrentView('obras')}
              />
            )}
            {currentView === 'alertas' && (
              <AlertasView onViewExpediente={handleViewExpediente} />
            )}
          </div>
        </main>
      </div>
    </div>
  )
}

export default function App() {
  return (
    <DataProvider>
      <Plataforma />
    </DataProvider>
  )
}
