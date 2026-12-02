import { useState } from 'react'
import {
  Building2,
  AlertTriangle,
  DollarSign,
  Bell,
  ChevronRight,
  Filter,
} from 'lucide-react'
import KPICard from '../components/KPICard'
import LimaMap from '../components/LimaMap'
import { useData } from '../context/DataContext'
import type { CriticalityLevel, DirisZone } from '../data'

interface DashboardViewProps {
  onViewExpediente: (id: string) => void
}

function criticalityBadge(level: CriticalityLevel) {
  const s = {
    CRÍTICO: 'bg-red-100 text-red-700 border border-red-200',
    MODERADO: 'bg-amber-100 text-amber-700 border border-amber-200',
    BAJO: 'bg-emerald-100 text-emerald-700 border border-emerald-200',
  }[level]
  return (
    <span className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-semibold uppercase tracking-wide ${s}`}>
      <span className={`w-1.5 h-1.5 rounded-full ${
        level === 'CRÍTICO' ? 'bg-red-500' : level === 'MODERADO' ? 'bg-amber-500' : 'bg-emerald-500'
      }`} />
      {level}
    </span>
  )
}

function ScoreBadge({ score }: { score: number }) {
  const color =
    score >= 75 ? 'bg-red-600 text-white' : score >= 40 ? 'bg-amber-500 text-white' : 'bg-emerald-600 text-white'
  return (
    <span className={`inline-flex items-baseline gap-0.5 px-2.5 py-1 rounded-lg text-sm font-bold ${color}`}>
      {score}
      <span className="text-[10px] font-medium opacity-80">/100</span>
    </span>
  )
}

type LevelFilter = 'Todos' | 'I' | 'II' | 'III'

export default function DashboardView({ onViewExpediente }: DashboardViewProps) {
  const { hospitals } = useData()
  const [dirisFilter, setDirisFilter] = useState<DirisZone | 'Todos'>('Todos')
  const [levelFilter, setLevelFilter] = useState<LevelFilter>('Todos')
  const [critFilter, setCritFilter] = useState<CriticalityLevel | 'Todos'>('Todos')

  const filtered = hospitals
    .filter((h) => dirisFilter === 'Todos' || h.diris === dirisFilter)
    .filter((h) => levelFilter === 'Todos' || h.level === levelFilter)
    .filter((h) => critFilter === 'Todos' || h.criticality === critFilter)

  const ranked = [...filtered].sort((a, b) => b.score - a.score)

  const totalBudgetAtRisk = hospitals
    .filter((h) => h.criticality === 'CRÍTICO')
    .reduce((sum, h) => sum + h.budget, 0)

  const formatMoney = (n: number) =>
    new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN', maximumFractionDigits: 0 }).format(n)

  return (
    <div className="space-y-5">
      {/* Page header */}
      <div className="flex items-end justify-between">
        <div>
          <h1 className="text-2xl font-semibold text-slate-800">Dashboard General</h1>
          <p className="text-sm text-slate-500 mt-0.5">
            Monitoreo de obras hospitalarias · Lima Metropolitana
          </p>
        </div>
        {/* Filters */}
        <div className="flex items-center gap-2">
          <Filter className="w-3.5 h-3.5 text-slate-400" />
          <span className="text-xs text-slate-400 font-medium">Filtrar:</span>
          {/* DIRIS filter */}
          <select
            value={dirisFilter}
            onChange={(e) => setDirisFilter(e.target.value as DirisZone | 'Todos')}
            className="text-xs border border-slate-200 rounded-lg px-2.5 py-1.5 bg-white text-slate-700 outline-none focus:border-[#0B3B60]"
          >
            <option value="Todos">Todas las DIRIS</option>
            <option>Lima Centro</option>
            <option>Lima Norte</option>
            <option>Lima Sur</option>
            <option>Lima Este</option>
          </select>
          {/* Level filter */}
          <select
            value={levelFilter}
            onChange={(e) => setLevelFilter(e.target.value as LevelFilter)}
            className="text-xs border border-slate-200 rounded-lg px-2.5 py-1.5 bg-white text-slate-700 outline-none focus:border-[#0B3B60]"
          >
            <option value="Todos">Todos los niveles</option>
            <option value="I">Nivel I</option>
            <option value="II">Nivel II</option>
            <option value="III">Nivel III</option>
          </select>
          {/* Criticality filter */}
          <select
            value={critFilter}
            onChange={(e) => setCritFilter(e.target.value as CriticalityLevel | 'Todos')}
            className="text-xs border border-slate-200 rounded-lg px-2.5 py-1.5 bg-white text-slate-700 outline-none focus:border-[#0B3B60]"
          >
            <option value="Todos">Toda criticidad</option>
            <option value="CRÍTICO">Crítico</option>
            <option value="MODERADO">Moderado</option>
            <option value="BAJO">Bajo</option>
          </select>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-4 gap-4">
        <KPICard
          title="Total Hospitales"
          value="38"
          subtitle="Monitoreados en Lima Metro"
          icon={Building2}
          variant="default"
        />
        <KPICard
          title="Obras en Riesgo Crítico"
          value="14"
          subtitle="Con índice ≥ 75 puntos"
          icon={AlertTriangle}
          variant="critical"
          trend={{ direction: 'up', label: '+2 vs mes anterior' }}
        />
        <KPICard
          title="Presupuesto en Riesgo"
          value="S/. 185.4M"
          subtitle="Comprometido en obras críticas"
          icon={DollarSign}
          variant="warning"
        />
        <KPICard
          title="Alertas Pendientes"
          value="7"
          subtitle="Sin resolver esta semana"
          icon={Bell}
          variant="critical"
        />
      </div>

      {/* Main content: Map + Ranking */}
      <div className="grid grid-cols-5 gap-4" style={{ minHeight: 460 }}>
        {/* Map — 60% */}
        <div className="col-span-3 bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden flex flex-col">
          <div className="flex items-center justify-between px-5 py-3.5 border-b border-slate-100">
            <div>
              <h2 className="text-sm font-semibold text-slate-800">Mapa de Criticidad</h2>
              <p className="text-xs text-slate-400 mt-0.5">Hospitales geolocalizados por índice de afectación</p>
            </div>
            <div className="flex items-center gap-3 text-xs text-slate-500">
              <span className="flex items-center gap-1.5">
                <span className="w-2 h-2 rounded-full bg-red-500" />
                Crítico
              </span>
              <span className="flex items-center gap-1.5">
                <span className="w-2 h-2 rounded-full bg-amber-500" />
                Moderado
              </span>
              <span className="flex items-center gap-1.5">
                <span className="w-2 h-2 rounded-full bg-emerald-500" />
                Bajo
              </span>
            </div>
          </div>
          <div className="flex-1 p-3">
            <LimaMap hospitals={filtered} onSelectHospital={onViewExpediente} />
          </div>
        </div>

        {/* Ranking — 40% */}
        <div className="col-span-2 bg-white rounded-xl border border-slate-200 shadow-sm flex flex-col overflow-hidden">
          <div className="px-5 py-3.5 border-b border-slate-100 flex items-center justify-between flex-shrink-0">
            <div>
              <h2 className="text-sm font-semibold text-slate-800">Ranking de Criticidad</h2>
              <p className="text-xs text-slate-400 mt-0.5">{ranked.length} hospitales · orden descendente</p>
            </div>
          </div>
          <div className="flex-1 overflow-y-auto divide-y divide-slate-100">
            {ranked.map((h, i) => (
              <div
                key={h.id}
                className="flex items-center gap-3 px-5 py-3 hover:bg-slate-50 transition-colors group"
              >
                {/* Rank */}
                <span
                  className={`flex-shrink-0 w-7 h-7 rounded-lg flex items-center justify-center text-xs font-bold ${
                    i === 0
                      ? 'bg-red-100 text-red-600'
                      : i === 1
                      ? 'bg-orange-100 text-orange-600'
                      : i === 2
                      ? 'bg-amber-100 text-amber-600'
                      : 'bg-slate-100 text-slate-500'
                  }`}
                >
                  #{i + 1}
                </span>
                {/* Hospital info */}
                <div className="flex-1 min-w-0">
                  <p className="text-xs font-semibold text-slate-800 truncate">{h.name}</p>
                  <p className="text-[10px] text-slate-400 truncate mt-0.5">
                    {h.district} · {h.mainIssue.length > 28 ? h.mainIssue.slice(0, 26) + '…' : h.mainIssue}
                  </p>
                </div>
                {/* Score */}
                <div className="flex-shrink-0 flex flex-col items-end gap-1">
                  <ScoreBadge score={h.score} />
                  <button
                    onClick={() => onViewExpediente(h.id)}
                    className="text-[10px] font-medium text-[#0B3B60] hover:underline flex items-center gap-0.5 opacity-0 group-hover:opacity-100 transition-opacity"
                  >
                    Ver expediente
                    <ChevronRight className="w-3 h-3" />
                  </button>
                </div>
              </div>
            ))}
          </div>
          {/* Footer summary */}
          <div className="px-5 py-3 border-t border-slate-100 bg-slate-50 flex-shrink-0">
            <div className="flex items-center justify-between text-xs">
              <span className="text-slate-500">Presupuesto total en riesgo</span>
              <span className="font-bold text-slate-800">{formatMoney(totalBudgetAtRisk)}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
