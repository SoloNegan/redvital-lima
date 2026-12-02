import {
  LayoutDashboard,
  ClipboardList,
  FileText,
  Bell,
  Settings,
  LogOut,
  ChevronLeft,
  ChevronRight,
  Building2,
} from 'lucide-react'

export type View = 'dashboard' | 'obras' | 'expediente' | 'alertas'

interface SidebarProps {
  currentView: View
  onNavigate: (view: View) => void
  collapsed: boolean
  onToggleCollapse: () => void
  alertCount?: number
}

const navItems: { id: View; label: string; icon: React.ElementType; badge?: number }[] = [
  { id: 'dashboard', label: 'Dashboard General', icon: LayoutDashboard },
  { id: 'obras', label: 'Gestión de Obras', icon: ClipboardList },
  { id: 'expediente', label: 'Detalle Expediente', icon: FileText },
  { id: 'alertas', label: 'Centro de Alertas', icon: Bell },
]

export default function Sidebar({ currentView, onNavigate, collapsed, onToggleCollapse, alertCount = 7 }: SidebarProps) {
  return (
    <aside
      className="relative flex-shrink-0 flex flex-col h-full transition-all duration-200 ease-in-out"
      style={{
        width: collapsed ? 64 : 240,
        background: 'linear-gradient(180deg, #0B3B60 0%, #072A46 100%)',
      }}
    >
      {/* Logo */}
      <div
        className={`flex items-center h-16 px-4 border-b border-white/10 flex-shrink-0 ${collapsed ? 'justify-center' : 'gap-3'}`}
      >
        <div className="flex-shrink-0 w-9 h-9 rounded-xl bg-white/15 flex items-center justify-center">
          <Building2 className="w-5 h-5 text-white" />
        </div>
        {!collapsed && (
          <div className="min-w-0">
            <div className="text-white font-semibold text-sm tracking-tight leading-tight">RedVital</div>
            <div className="text-blue-200/80 text-xs tracking-wide">Lima — MINSA</div>
          </div>
        )}
      </div>

      {/* Nav */}
      <nav className="flex-1 px-3 py-5 space-y-0.5 overflow-y-auto">
        {!collapsed && (
          <p className="px-3 pb-2 text-[10px] font-semibold text-blue-300/60 uppercase tracking-widest">
            Principal
          </p>
        )}
        {navItems.map((item) => {
          const Icon = item.icon
          const isActive = currentView === item.id
          const showBadge = item.id === 'alertas' && alertCount > 0
          return (
            <div key={item.id} className="relative group">
              <button
                onClick={() => onNavigate(item.id)}
                className={`w-full flex items-center rounded-lg text-sm font-medium transition-all duration-150 ${
                  collapsed ? 'justify-center p-3' : 'px-3 py-2.5 gap-3'
                } ${
                  isActive
                    ? 'bg-white/15 text-white shadow-sm'
                    : 'text-blue-100/80 hover:bg-white/10 hover:text-white'
                }`}
              >
                <Icon className="w-[18px] h-[18px] flex-shrink-0" />
                {!collapsed && <span className="flex-1 text-left">{item.label}</span>}
                {!collapsed && showBadge && (
                  <span className="ml-auto flex-shrink-0 bg-red-500 text-white text-[10px] font-semibold rounded-full min-w-[18px] h-[18px] flex items-center justify-center px-1">
                    {alertCount}
                  </span>
                )}
                {collapsed && showBadge && (
                  <span className="absolute top-1.5 right-1.5 bg-red-500 text-white text-[9px] font-bold rounded-full w-4 h-4 flex items-center justify-center">
                    {alertCount}
                  </span>
                )}
              </button>
              {collapsed && (
                <div className="pointer-events-none absolute left-full top-1/2 -translate-y-1/2 ml-3 hidden group-hover:block z-50">
                  <div className="bg-[#1E293B] text-white text-xs px-2.5 py-1.5 rounded-md whitespace-nowrap shadow-lg border border-white/10">
                    {item.label}
                  </div>
                </div>
              )}
            </div>
          )
        })}

        {!collapsed && (
          <p className="px-3 pt-5 pb-2 text-[10px] font-semibold text-blue-300/60 uppercase tracking-widest">
            Sistema
          </p>
        )}
        {collapsed && <div className="my-3 mx-2 border-t border-white/10" />}
        <div className="relative group">
          <button
            className={`w-full flex items-center rounded-lg text-sm font-medium text-blue-100/70 hover:bg-white/10 hover:text-white transition-all duration-150 ${
              collapsed ? 'justify-center p-3' : 'px-3 py-2.5 gap-3'
            }`}
          >
            <Settings className="w-[18px] h-[18px] flex-shrink-0" />
            {!collapsed && <span>Configuración</span>}
          </button>
          {collapsed && (
            <div className="pointer-events-none absolute left-full top-1/2 -translate-y-1/2 ml-3 hidden group-hover:block z-50">
              <div className="bg-[#1E293B] text-white text-xs px-2.5 py-1.5 rounded-md whitespace-nowrap shadow-lg border border-white/10">
                Configuración
              </div>
            </div>
          )}
        </div>
      </nav>

      {/* Footer */}
      <div className="px-3 pb-4 pt-3 border-t border-white/10 flex-shrink-0">
        <div className="relative group">
          <button
            className={`w-full flex items-center rounded-lg text-sm font-medium text-blue-100/70 hover:bg-white/10 hover:text-white transition-all duration-150 ${
              collapsed ? 'justify-center p-3' : 'px-3 py-2.5 gap-3'
            }`}
          >
            <LogOut className="w-[18px] h-[18px] flex-shrink-0" />
            {!collapsed && <span>Cerrar sesión</span>}
          </button>
          {collapsed && (
            <div className="pointer-events-none absolute left-full top-1/2 -translate-y-1/2 ml-3 hidden group-hover:block z-50">
              <div className="bg-[#1E293B] text-white text-xs px-2.5 py-1.5 rounded-md whitespace-nowrap shadow-lg border border-white/10">
                Cerrar sesión
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Collapse toggle */}
      <button
        onClick={onToggleCollapse}
        className="absolute -right-3 top-[72px] w-6 h-6 bg-white border border-slate-200 rounded-full flex items-center justify-center shadow-md hover:shadow-lg transition-shadow z-20"
        aria-label={collapsed ? 'Expandir menú' : 'Colapsar menú'}
      >
        {collapsed ? (
          <ChevronRight className="w-3 h-3 text-slate-500" />
        ) : (
          <ChevronLeft className="w-3 h-3 text-slate-500" />
        )}
      </button>
    </aside>
  )
}
