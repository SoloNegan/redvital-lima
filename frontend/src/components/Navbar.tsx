import { useState } from 'react'
import { Bell, ChevronDown, Search, LogOut } from 'lucide-react'
import { useData } from '../context/DataContext'
import type { DirisZone } from '../data'

const dirisOptions: DirisZone[] = ['Lima Centro', 'Lima Norte', 'Lima Sur', 'Lima Este']

interface NavbarProps {
  onAlertClick?: () => void
  alertCount?: number
}

export default function Navbar({ onAlertClick, alertCount = 7 }: NavbarProps) {
  const { usuario, fuente, cerrarSesion } = useData()
  const nombre = usuario?.nombreCompleto ?? 'Funcionario DIRIS'
  const rol = fuente === 'demo' ? 'Modo demostración' : usuario?.rol === 'ADMINISTRADOR' ? 'Administrador' : 'Funcionario DIRIS'
  const iniciales = nombre.split(' ').filter(Boolean).slice(0, 2).map((p) => p[0]).join('').toUpperCase()
  const [selectedDiris, setSelectedDiris] = useState<DirisZone>('Lima Centro')
  const [dirisOpen, setDirisOpen] = useState(false)

  return (
    <header className="h-16 flex-shrink-0 bg-white border-b border-slate-200 flex items-center px-6 gap-4">
      {/* Greeting */}
      <div className="flex-1 min-w-0">
        <h2 className="text-sm font-semibold text-slate-800 truncate">
          Bienvenido, {nombre}
        </h2>
        <p className="text-xs text-slate-400">
          {new Date().toLocaleDateString('es-PE', {
            weekday: 'long',
            year: 'numeric',
            month: 'long',
            day: 'numeric',
          })}
        </p>
      </div>

      {/* Search */}
      <div className="hidden md:flex items-center gap-2 bg-slate-50 border border-slate-200 rounded-lg px-3 py-1.5 w-56">
        <Search className="w-3.5 h-3.5 text-slate-400 flex-shrink-0" />
        <input
          type="text"
          placeholder="Buscar hospital u obra…"
          className="bg-transparent text-xs text-slate-600 placeholder-slate-400 outline-none w-full"
        />
      </div>

      {/* DIRIS Selector */}
      <div className="relative">
        <button
          onClick={() => setDirisOpen((o) => !o)}
          className="flex items-center gap-2 bg-[#F1F5F9] border border-slate-200 rounded-lg px-3 py-2 text-xs font-medium text-slate-700 hover:bg-slate-100 transition-colors"
        >
          <span className="w-2 h-2 rounded-full bg-[#0B3B60] flex-shrink-0" />
          {selectedDiris}
          <ChevronDown className="w-3.5 h-3.5 text-slate-400" />
        </button>
        {dirisOpen && (
          <div className="absolute right-0 top-full mt-1.5 w-44 bg-white border border-slate-200 rounded-xl shadow-lg z-50 py-1 overflow-hidden">
            {dirisOptions.map((d) => (
              <button
                key={d}
                onClick={() => { setSelectedDiris(d); setDirisOpen(false) }}
                className={`w-full flex items-center gap-2 px-4 py-2 text-xs transition-colors ${
                  d === selectedDiris
                    ? 'bg-[#EFF6FF] text-[#0B3B60] font-semibold'
                    : 'text-slate-600 hover:bg-slate-50'
                }`}
              >
                <span className={`w-1.5 h-1.5 rounded-full flex-shrink-0 ${d === selectedDiris ? 'bg-[#0B3B60]' : 'bg-slate-300'}`} />
                {d}
              </button>
            ))}
          </div>
        )}
      </div>

      {/* Notification bell */}
      <button
        onClick={onAlertClick}
        className="relative w-9 h-9 flex items-center justify-center rounded-lg bg-slate-50 border border-slate-200 text-slate-500 hover:bg-slate-100 hover:text-slate-700 transition-colors"
      >
        <Bell className="w-4 h-4" />
        {alertCount > 0 && (
          <span className="absolute -top-1 -right-1 bg-red-500 text-white text-[9px] font-bold rounded-full w-4 h-4 flex items-center justify-center border border-white">
            {alertCount}
          </span>
        )}
      </button>

      {/* User avatar */}
      <div className="flex items-center gap-2.5 pl-2 border-l border-slate-200">
        <div className="w-8 h-8 rounded-full bg-[#0B3B60] flex items-center justify-center text-white text-xs font-semibold flex-shrink-0">
          {iniciales}
        </div>
        <div className="hidden sm:block">
          <div className="text-xs font-semibold text-slate-800 leading-tight">{nombre}</div>
          <div className="text-[10px] text-slate-400 leading-tight">{rol}</div>
        </div>
        <button
          onClick={cerrarSesion}
          title="Cerrar sesión"
          aria-label="Cerrar sesión"
          className="w-8 h-8 flex items-center justify-center rounded-lg text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition-colors"
        >
          <LogOut className="w-4 h-4" />
        </button>
      </div>
    </header>
  )
}
