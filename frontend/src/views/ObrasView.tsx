import { useState } from 'react'
import { Search, Plus, MoreVertical, Edit3, GitBranch, Paperclip, ChevronUp, ChevronDown } from 'lucide-react'
import { useData } from '../context/DataContext'
import type { ObraStatus, TipoIntervencion } from '../data'
import NuevaObraModal from '../components/NuevaObraModal'

interface ObrasViewProps {
  onViewExpediente: (id: string) => void
}

function StatusBadge({ status }: { status: ObraStatus }) {
  const s = {
    'En Ejecución': 'bg-emerald-100 text-emerald-700 border border-emerald-200',
    Paralizada: 'bg-red-100 text-red-700 border border-red-200',
    'En Arbitraje': 'bg-purple-100 text-purple-700 border border-purple-200',
    'Trámite Detenido': 'bg-amber-100 text-amber-700 border border-amber-200',
  }[status]
  const dot = {
    'En Ejecución': 'bg-emerald-500',
    Paralizada: 'bg-red-500',
    'En Arbitraje': 'bg-purple-500',
    'Trámite Detenido': 'bg-amber-500',
  }[status]
  return (
    <span className={`inline-flex items-center gap-1.5 px-2 py-0.5 rounded-full text-[10px] font-semibold ${s}`}>
      <span className={`w-1.5 h-1.5 rounded-full ${dot}`} />
      {status}
    </span>
  )
}

function TipoBadge({ tipo }: { tipo: TipoIntervencion }) {
  const s = {
    Construcción: 'bg-blue-50 text-blue-700',
    Equipamiento: 'bg-violet-50 text-violet-700',
    'Mantenimiento Correctivo': 'bg-slate-100 text-slate-600',
  }[tipo]
  return (
    <span className={`px-2 py-0.5 rounded text-[10px] font-medium ${s}`}>{tipo}</span>
  )
}

function ProgressBar({ value }: { value: number }) {
  const color = value < 30 ? 'bg-red-500' : value < 60 ? 'bg-amber-500' : 'bg-emerald-500'
  return (
    <div className="flex items-center gap-2">
      <div className="flex-1 h-1.5 bg-slate-100 rounded-full overflow-hidden">
        <div className={`h-full ${color} rounded-full transition-all`} style={{ width: `${value}%` }} />
      </div>
      <span className="text-xs font-semibold text-slate-600 w-8 text-right">{value}%</span>
    </div>
  )
}

function BudgetCell({ assigned, executed }: { assigned: number; executed: number }) {
  const pct = assigned > 0 ? Math.round((executed / assigned) * 100) : 0
  const deviance = pct > 100 ? pct - 100 : 0
  const fmt = (n: number) => `S/. ${(n / 1000000).toFixed(1)}M`
  return (
    <div>
      <div className="text-xs font-semibold text-slate-800">{fmt(assigned)}</div>
      <div className="flex items-center gap-1.5 mt-0.5">
        <div className="w-12 h-1 bg-slate-100 rounded-full overflow-hidden">
          <div
            className={`h-full rounded-full ${pct > 90 ? 'bg-red-500' : pct > 70 ? 'bg-amber-500' : 'bg-emerald-500'}`}
            style={{ width: `${Math.min(pct, 100)}%` }}
          />
        </div>
        <span className={`text-[10px] font-medium ${deviance > 0 ? 'text-red-600' : 'text-slate-400'}`}>
          {pct}% ejec.{deviance > 0 && ` (+${deviance}%)`}
        </span>
      </div>
    </div>
  )
}

type SortKey = 'daysDelay' | 'progress' | 'budgetAssigned'
type SortDir = 'asc' | 'desc'

const ALL_STATUSES: ObraStatus[] = ['En Ejecución', 'Paralizada', 'En Arbitraje', 'Trámite Detenido']

export default function ObrasView({ onViewExpediente }: ObrasViewProps) {
  const { obras } = useData()
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState<ObraStatus | 'Todos'>('Todos')
  const [showModal, setShowModal] = useState(false)
  const [openMenu, setOpenMenu] = useState<string | null>(null)
  const [sort, setSort] = useState<{ key: SortKey; dir: SortDir }>({ key: 'daysDelay', dir: 'desc' })

  const filtered = obras
    .filter((o) =>
      search === '' ||
      o.hospital.toLowerCase().includes(search.toLowerCase()) ||
      o.cui.toLowerCase().includes(search.toLowerCase()) ||
      o.contractor.toLowerCase().includes(search.toLowerCase())
    )
    .filter((o) => statusFilter === 'Todos' || o.status === statusFilter)
    .sort((a, b) => {
      const diff = a[sort.key] - b[sort.key]
      return sort.dir === 'desc' ? -diff : diff
    })

  const toggleSort = (key: SortKey) => {
    setSort((prev) =>
      prev.key === key ? { key, dir: prev.dir === 'desc' ? 'asc' : 'desc' } : { key, dir: 'desc' }
    )
  }

  const SortIcon = ({ col }: { col: SortKey }) =>
    sort.key === col ? (
      sort.dir === 'desc' ? (
        <ChevronDown className="w-3 h-3 text-[#0B3B60]" />
      ) : (
        <ChevronUp className="w-3 h-3 text-[#0B3B60]" />
      )
    ) : (
      <ChevronDown className="w-3 h-3 text-slate-300" />
    )

  return (
    <div className="space-y-4">
      {/* Header */}
      <div className="flex items-end justify-between">
        <div>
          <h1 className="text-2xl font-semibold text-slate-800">Gestión de Obras</h1>
          <p className="text-sm text-slate-500 mt-0.5">
            Bandeja central de obras hospitalarias registradas
          </p>
        </div>
        <button
          onClick={() => setShowModal(true)}
          className="flex items-center gap-2 px-4 py-2 bg-[#0B3B60] text-white text-sm font-semibold rounded-lg hover:bg-[#0d4575] transition-colors shadow-sm"
        >
          <Plus className="w-4 h-4" />
          Registrar Nueva Obra
        </button>
      </div>

      {/* Toolbar */}
      <div className="bg-white border border-slate-200 rounded-xl shadow-sm">
        <div className="flex items-center gap-3 px-4 py-3 border-b border-slate-100">
          {/* Search */}
          <div className="flex items-center gap-2 flex-1 bg-slate-50 border border-slate-200 rounded-lg px-3 py-2">
            <Search className="w-3.5 h-3.5 text-slate-400 flex-shrink-0" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Buscar por hospital, CUI o contratista…"
              className="flex-1 bg-transparent text-sm text-slate-700 placeholder-slate-400 outline-none"
            />
          </div>
          {/* Status filter chips */}
          <div className="flex items-center gap-1.5">
            <button
              onClick={() => setStatusFilter('Todos')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${
                statusFilter === 'Todos'
                  ? 'bg-[#0B3B60] text-white'
                  : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
              }`}
            >
              Todos
            </button>
            {ALL_STATUSES.map((s) => (
              <button
                key={s}
                onClick={() => setStatusFilter(s)}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors ${
                  statusFilter === s
                    ? 'bg-[#0B3B60] text-white'
                    : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                }`}
              >
                {s}
              </button>
            ))}
          </div>
          <div className="text-xs text-slate-400 font-medium flex-shrink-0">
            {filtered.length} resultado{filtered.length !== 1 ? 's' : ''}
          </div>
        </div>

        {/* Table */}
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-slate-100 bg-slate-50/60">
                <th className="text-left px-5 py-3 text-[10px] font-semibold text-slate-500 uppercase tracking-wider whitespace-nowrap">
                  CUI / Hospital
                </th>
                <th className="text-left px-3 py-3 text-[10px] font-semibold text-slate-500 uppercase tracking-wider">
                  Tipo
                </th>
                <th
                  className="text-left px-3 py-3 text-[10px] font-semibold text-slate-500 uppercase tracking-wider cursor-pointer hover:text-slate-700 whitespace-nowrap"
                  onClick={() => toggleSort('progress')}
                >
                  <span className="flex items-center gap-1">
                    Avance <SortIcon col="progress" />
                  </span>
                </th>
                <th
                  className="text-left px-3 py-3 text-[10px] font-semibold text-slate-500 uppercase tracking-wider cursor-pointer hover:text-slate-700 whitespace-nowrap"
                  onClick={() => toggleSort('daysDelay')}
                >
                  <span className="flex items-center gap-1">
                    Retraso <SortIcon col="daysDelay" />
                  </span>
                </th>
                <th
                  className="text-left px-3 py-3 text-[10px] font-semibold text-slate-500 uppercase tracking-wider cursor-pointer hover:text-slate-700 whitespace-nowrap"
                  onClick={() => toggleSort('budgetAssigned')}
                >
                  <span className="flex items-center gap-1">
                    Presupuesto <SortIcon col="budgetAssigned" />
                  </span>
                </th>
                <th className="text-left px-3 py-3 text-[10px] font-semibold text-slate-500 uppercase tracking-wider">
                  Contratista
                </th>
                <th className="text-left px-3 py-3 text-[10px] font-semibold text-slate-500 uppercase tracking-wider">
                  Estado
                </th>
                <th className="px-3 py-3 text-[10px] font-semibold text-slate-500 uppercase tracking-wider w-10" />
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filtered.map((obra) => (
                <tr
                  key={obra.id}
                  className="hover:bg-slate-50/80 transition-colors group"
                >
                  {/* CUI / Hospital */}
                  <td className="px-5 py-3.5">
                    <div className="font-mono text-[10px] text-slate-400 mb-0.5">{obra.cui}</div>
                    <button
                      onClick={() => onViewExpediente(obra.hospitalId)}
                      className="text-xs font-semibold text-slate-800 hover:text-[#0B3B60] hover:underline text-left transition-colors"
                    >
                      {obra.hospital}
                    </button>
                    <div className="text-[10px] text-slate-400 mt-0.5">{obra.district}</div>
                  </td>
                  {/* Tipo */}
                  <td className="px-3 py-3.5">
                    <TipoBadge tipo={obra.type} />
                  </td>
                  {/* Avance */}
                  <td className="px-3 py-3.5 min-w-[110px]">
                    <ProgressBar value={obra.progress} />
                  </td>
                  {/* Retraso */}
                  <td className="px-3 py-3.5 whitespace-nowrap">
                    <span
                      className={`inline-flex items-center gap-1 text-xs font-bold px-2 py-0.5 rounded ${
                        obra.daysDelay > 100
                          ? 'bg-red-100 text-red-700'
                          : obra.daysDelay > 30
                          ? 'bg-amber-100 text-amber-700'
                          : 'bg-slate-100 text-slate-600'
                      }`}
                    >
                      {obra.daysDelay}d
                    </span>
                    <div className="text-[10px] text-slate-400 mt-0.5">
                      Est: {obra.estimatedDate}
                    </div>
                  </td>
                  {/* Presupuesto */}
                  <td className="px-3 py-3.5">
                    <BudgetCell assigned={obra.budgetAssigned} executed={obra.budgetExecuted} />
                  </td>
                  {/* Contratista */}
                  <td className="px-3 py-3.5">
                    <div className="text-xs text-slate-700 font-medium">{obra.contractor}</div>
                    <div className="text-[10px] text-slate-400">{obra.supervisor}</div>
                  </td>
                  {/* Estado */}
                  <td className="px-3 py-3.5">
                    <StatusBadge status={obra.status} />
                  </td>
                  {/* Actions */}
                  <td className="px-3 py-3.5 text-right">
                    <div className="relative inline-block">
                      <button
                        onClick={() => setOpenMenu(openMenu === obra.id ? null : obra.id)}
                        className="w-7 h-7 flex items-center justify-center rounded-lg text-slate-400 hover:bg-slate-100 hover:text-slate-600 transition-colors"
                      >
                        <MoreVertical className="w-4 h-4" />
                      </button>
                      {openMenu === obra.id && (
                        <div className="absolute right-0 top-full mt-1 w-44 bg-white border border-slate-200 rounded-xl shadow-lg z-20 py-1 overflow-hidden">
                          <button
                            onClick={() => { onViewExpediente(obra.hospitalId); setOpenMenu(null) }}
                            className="w-full flex items-center gap-2.5 px-4 py-2 text-xs text-slate-700 hover:bg-slate-50 transition-colors"
                          >
                            <GitBranch className="w-3.5 h-3.5 text-slate-400" />
                            Ver Trazabilidad
                          </button>
                          <button className="w-full flex items-center gap-2.5 px-4 py-2 text-xs text-slate-700 hover:bg-slate-50 transition-colors">
                            <Edit3 className="w-3.5 h-3.5 text-slate-400" />
                            Editar Obra
                          </button>
                          <button className="w-full flex items-center gap-2.5 px-4 py-2 text-xs text-slate-700 hover:bg-slate-50 transition-colors">
                            <Paperclip className="w-3.5 h-3.5 text-slate-400" />
                            Adjuntar Evidencias
                          </button>
                        </div>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          {filtered.length === 0 && (
            <div className="py-16 text-center">
              <p className="text-sm font-medium text-slate-500">No se encontraron obras con los filtros seleccionados.</p>
              <button
                onClick={() => { setSearch(''); setStatusFilter('Todos') }}
                className="mt-3 text-xs text-[#0B3B60] hover:underline font-medium"
              >
                Limpiar filtros
              </button>
            </div>
          )}
        </div>
      </div>

      {/* Modal */}
      {showModal && <NuevaObraModal onClose={() => setShowModal(false)} />}
    </div>
  )
}
