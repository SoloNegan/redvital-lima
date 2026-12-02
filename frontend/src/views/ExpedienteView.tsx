import { useState } from 'react'
import {
  FileDown,
  CheckCircle2,
  Clock,
  AlertCircle,
  Circle,
  Camera,
  FileText,
  Download,
  TrendingUp,
  ChevronLeft,
} from 'lucide-react'
import { useData } from '../context/DataContext'

interface ExpedienteViewProps {
  hospitalId: string | null
  onBack?: () => void
}

const WORKFLOW_STEPS = [
  {
    id: 1,
    label: 'Aprobación Técnica',
    entity: 'DGIEM-MINSA',
    date: '14 Feb 2024',
    status: 'done' as const,
  },
  {
    id: 2,
    label: 'Asignación Presupuestal',
    entity: 'MEF / SIAF',
    date: '02 Mar 2024',
    status: 'done' as const,
  },
  {
    id: 3,
    label: 'Licitación Contratista',
    entity: 'OSCE',
    date: '28 May 2024',
    status: 'done' as const,
  },
  {
    id: 4,
    label: 'Adenda por Mayores Gastos',
    entity: 'OGA-MINSA',
    date: 'Detenido 45 días',
    status: 'blocked' as const,
    alert: 'Trámite trabado en Oficina General de Administración (OGA-MINSA)',
  },
  {
    id: 5,
    label: 'Recepción de Obra',
    entity: 'Comité de Recepción',
    date: 'Pendiente',
    status: 'pending' as const,
  },
]

const EVIDENCES = [
  { id: 'ev1', title: 'Estado Pabellón UCI — Bloque B', date: '15 Sep 2025', type: 'Foto', color: 'bg-slate-200' },
  { id: 'ev2', title: 'Cierre de zanjas sin protección', date: '10 Sep 2025', type: 'Foto', color: 'bg-slate-300' },
  { id: 'ev3', title: 'Informe de paralización CUI-2234891', date: '05 Sep 2025', type: 'PDF', color: 'bg-blue-100' },
  { id: 'ev4', title: 'Equipos abandonados en obra', date: '28 Aug 2025', type: 'Foto', color: 'bg-slate-200' },
  { id: 'ev5', title: 'Acta de constatación DIRIS', date: '22 Aug 2025', type: 'PDF', color: 'bg-blue-100' },
  { id: 'ev6', title: 'Vista fachada principal paralizada', date: '18 Aug 2025', type: 'Foto', color: 'bg-slate-300' },
]

function StepIcon({ status }: { status: 'done' | 'blocked' | 'pending' }) {
  if (status === 'done') return <CheckCircle2 className="w-5 h-5 text-emerald-500" />
  if (status === 'blocked') return <AlertCircle className="w-5 h-5 text-red-500" />
  return <Circle className="w-5 h-5 text-slate-300" />
}

function BarChart({ data }: { data: { label: string; value: number; color: string }[] }) {
  const max = Math.max(...data.map((d) => d.value))
  const fmt = (n: number) => `S/. ${(n / 1000000).toFixed(1)}M`
  return (
    <div className="flex items-end gap-4 h-36">
      {data.map((d) => {
        const heightPct = max > 0 ? (d.value / max) * 100 : 0
        return (
          <div key={d.label} className="flex-1 flex flex-col items-center gap-2">
            <span className="text-xs font-bold text-slate-700">{fmt(d.value)}</span>
            <div className="w-full flex items-end" style={{ height: 80 }}>
              <div
                className={`w-full rounded-t-lg ${d.color} transition-all`}
                style={{ height: `${heightPct}%`, minHeight: d.value > 0 ? 4 : 0 }}
              />
            </div>
            <span className="text-[10px] font-medium text-slate-500 text-center leading-tight">{d.label}</span>
          </div>
        )
      })}
    </div>
  )
}

export default function ExpedienteView({ hospitalId, onBack }: ExpedienteViewProps) {
  const { hospitals, obras } = useData()
  const [activePhotoTab, setActivePhotoTab] = useState<'fotos' | 'informes'>('fotos')

  const hospital = hospitals.find((h) => h.id === hospitalId) ?? hospitals[0]
  const obra = obras.find((o) => o.hospitalId === hospital.id) ?? obras[0]

  const critColor =
    hospital.score >= 75 ? 'bg-red-600 text-white' : hospital.score >= 40 ? 'bg-amber-500 text-white' : 'bg-emerald-600 text-white'
  const borderColor =
    hospital.score >= 75 ? 'border-red-200 bg-red-50' : hospital.score >= 40 ? 'border-amber-200 bg-amber-50' : 'border-emerald-200 bg-emerald-50'

  const chartData = [
    { label: 'Presupuesto Asignado', value: obra.budgetAssigned, color: 'bg-[#0B3B60]' },
    { label: 'Presupuesto Ejecutado', value: obra.budgetExecuted, color: 'bg-emerald-500' },
    { label: 'Adicional Solicitado', value: obra.budgetAssigned * 0.14, color: 'bg-amber-400' },
    { label: 'Desvío Estimado', value: obra.budgetAssigned * 0.08, color: 'bg-red-400' },
  ]

  const fmt = (n: number) =>
    new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN', maximumFractionDigits: 0 }).format(n)

  const execPct = obra.budgetAssigned > 0
    ? Math.round((obra.budgetExecuted / obra.budgetAssigned) * 100)
    : 0

  return (
    <div className="space-y-5">
      {/* Back + header */}
      <div>
        {onBack && (
          <button
            onClick={onBack}
            className="flex items-center gap-1.5 text-xs font-medium text-slate-500 hover:text-slate-700 mb-3 transition-colors"
          >
            <ChevronLeft className="w-3.5 h-3.5" /> Volver al listado
          </button>
        )}
        <div className="flex items-start justify-between gap-4">
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-3 flex-wrap">
              <h1 className="text-xl font-semibold text-slate-800">
                Ampliación Pabellón UCI — {hospital.name}
              </h1>
              <span className={`flex-shrink-0 inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold ${critColor}`}>
                <span className="w-1.5 h-1.5 rounded-full bg-white/60" />
                {hospital.criticality} — ÍNDICE {hospital.score}/100
              </span>
            </div>
            <p className="text-sm text-slate-500 mt-1">
              {obra.cui} · {hospital.district} · {hospital.diris} · Nivel {hospital.level}
            </p>
          </div>
          <button className="flex-shrink-0 flex items-center gap-2 px-4 py-2 bg-[#0B3B60] text-white text-sm font-semibold rounded-lg hover:bg-[#0d4575] transition-colors shadow-sm">
            <FileDown className="w-4 h-4" />
            Generar Reporte para Contraloría
          </button>
        </div>
      </div>

      {/* Alert banner */}
      <div className={`flex items-start gap-3 p-4 rounded-xl border ${borderColor}`}>
        <AlertCircle className="w-5 h-5 text-red-500 flex-shrink-0 mt-0.5" />
        <div>
          <p className="text-sm font-semibold text-red-800">Trámite actualmente detenido</p>
          <p className="text-xs text-red-600 mt-0.5">
            La <strong>Adenda por Mayores Gastos</strong> lleva <strong>45 días sin movimiento</strong> en la
            Oficina General de Administración (OGA-MINSA). Última actualización: 12 agosto 2025.
          </p>
        </div>
      </div>

      {/* 3-column grid: Stepper + Financials + Quick stats */}
      <div className="grid grid-cols-3 gap-4">
        {/* Stepper */}
        <div className="col-span-2 bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
          <div className="px-5 py-3.5 border-b border-slate-100">
            <h2 className="text-sm font-semibold text-slate-800">Trazabilidad de Trámites</h2>
            <p className="text-xs text-slate-400 mt-0.5">Flujo de aprobación del expediente</p>
          </div>
          <div className="px-6 py-5">
            <div className="relative">
              {/* Connector line */}
              <div className="absolute left-[18px] top-5 bottom-5 w-0.5 bg-slate-100" />
              <div className="space-y-0">
                {WORKFLOW_STEPS.map((step, i) => (
                  <div key={step.id} className={`relative flex gap-4 ${i < WORKFLOW_STEPS.length - 1 ? 'pb-5' : ''}`}>
                    {/* Icon */}
                    <div className="flex-shrink-0 w-9 h-9 rounded-full flex items-center justify-center bg-white border-2 relative z-10 border-slate-200">
                      <StepIcon status={step.status} />
                    </div>
                    {/* Content */}
                    <div
                      className={`flex-1 min-w-0 rounded-xl p-3.5 border ${
                        step.status === 'blocked'
                          ? 'bg-red-50 border-red-200'
                          : step.status === 'done'
                          ? 'bg-emerald-50/50 border-emerald-100'
                          : 'bg-slate-50 border-slate-100'
                      }`}
                    >
                      <div className="flex items-start justify-between gap-2">
                        <div>
                          <div className="flex items-center gap-2">
                            <span
                              className={`text-xs font-bold ${
                                step.status === 'blocked'
                                  ? 'text-red-600'
                                  : step.status === 'done'
                                  ? 'text-emerald-700'
                                  : 'text-slate-400'
                              }`}
                            >
                              Paso {step.id}
                            </span>
                            {step.status === 'blocked' && (
                              <span className="text-[10px] font-bold text-white bg-red-500 px-2 py-0.5 rounded-full uppercase tracking-wide">
                                DETENIDO
                              </span>
                            )}
                          </div>
                          <p className="text-sm font-semibold text-slate-800 mt-0.5">{step.label}</p>
                          <p className="text-xs text-slate-500 mt-0.5">{step.entity}</p>
                        </div>
                        <div className="flex-shrink-0 flex items-center gap-1.5 text-xs text-slate-500">
                          <Clock className="w-3 h-3" />
                          {step.date}
                        </div>
                      </div>
                      {step.alert && (
                        <div className="mt-2.5 flex items-center gap-2 text-xs text-red-700 font-medium bg-red-100 rounded-lg px-3 py-2">
                          <AlertCircle className="w-3.5 h-3.5 flex-shrink-0" />
                          {step.alert}
                        </div>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>

        {/* Quick stats panel */}
        <div className="flex flex-col gap-4">
          {/* Stats */}
          <div className="bg-white border border-slate-200 rounded-xl shadow-sm p-5 space-y-4">
            <h2 className="text-sm font-semibold text-slate-800">Resumen de Obra</h2>
            <div className="space-y-3">
              <div>
                <div className="flex items-center justify-between mb-1">
                  <span className="text-xs text-slate-500">Avance físico</span>
                  <span className="text-xs font-bold text-slate-800">{obra.progress}%</span>
                </div>
                <div className="h-2 bg-slate-100 rounded-full overflow-hidden">
                  <div
                    className="h-full bg-[#0B3B60] rounded-full"
                    style={{ width: `${obra.progress}%` }}
                  />
                </div>
              </div>
              <div>
                <div className="flex items-center justify-between mb-1">
                  <span className="text-xs text-slate-500">Ejecución presupuestal</span>
                  <span className="text-xs font-bold text-slate-800">{execPct}%</span>
                </div>
                <div className="h-2 bg-slate-100 rounded-full overflow-hidden">
                  <div
                    className={`h-full rounded-full ${execPct > 90 ? 'bg-red-500' : 'bg-emerald-500'}`}
                    style={{ width: `${Math.min(execPct, 100)}%` }}
                  />
                </div>
              </div>
            </div>
            <div className="grid grid-cols-2 gap-2 pt-1">
              {[
                { label: 'Días retraso', value: `${obra.daysDelay}d`, color: 'text-red-600' },
                { label: 'Fecha estimada', value: obra.estimatedDate, color: 'text-slate-700' },
                { label: 'Presup. asig.', value: `${(obra.budgetAssigned / 1000000).toFixed(1)}M`, color: 'text-slate-700' },
                { label: 'Presup. ejec.', value: `${(obra.budgetExecuted / 1000000).toFixed(1)}M`, color: 'text-slate-700' },
              ].map((item) => (
                <div key={item.label} className="bg-slate-50 rounded-lg p-2.5">
                  <p className="text-[10px] text-slate-400 font-medium">{item.label}</p>
                  <p className={`text-sm font-bold mt-0.5 ${item.color}`}>{item.value}</p>
                </div>
              ))}
            </div>
          </div>

          {/* Contratista */}
          <div className="bg-white border border-slate-200 rounded-xl shadow-sm p-4">
            <p className="text-xs font-semibold text-slate-500 uppercase tracking-wide mb-3">Entidad Ejecutora</p>
            <p className="text-sm font-bold text-slate-800">{obra.contractor}</p>
            <p className="text-xs text-slate-500 mt-0.5">Supervisor: {obra.supervisor}</p>
            <div className="mt-3 pt-3 border-t border-slate-100">
              <p className="text-xs text-slate-500">Estado del contrato</p>
              <p className="text-xs font-semibold text-red-600 mt-0.5">{obra.status}</p>
            </div>
          </div>
        </div>
      </div>

      {/* Financial chart + Evidence */}
      <div className="grid grid-cols-5 gap-4">
        {/* Chart */}
        <div className="col-span-2 bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
          <div className="px-5 py-3.5 border-b border-slate-100 flex items-center gap-2">
            <TrendingUp className="w-4 h-4 text-[#0B3B60]" />
            <h2 className="text-sm font-semibold text-slate-800">Análisis Financiero</h2>
          </div>
          <div className="p-5">
            <BarChart data={chartData} />
            <div className="mt-4 pt-4 border-t border-slate-100 grid grid-cols-2 gap-3">
              <div>
                <p className="text-[10px] text-slate-400 font-medium uppercase tracking-wide">Desvío presupuestal</p>
                <p className="text-lg font-bold text-red-600 mt-0.5">+8.4%</p>
                <p className="text-[10px] text-slate-400">sobre el presupuesto base</p>
              </div>
              <div>
                <p className="text-[10px] text-slate-400 font-medium uppercase tracking-wide">Adicional pendiente</p>
                <p className="text-lg font-bold text-amber-600 mt-0.5">+14.2%</p>
                <p className="text-[10px] text-slate-400">en trámite de aprobación</p>
              </div>
            </div>
          </div>
        </div>

        {/* Evidence grid */}
        <div className="col-span-3 bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
          <div className="px-5 py-3.5 border-b border-slate-100 flex items-center justify-between">
            <h2 className="text-sm font-semibold text-slate-800">Evidencias y Deterioro</h2>
            <div className="flex gap-1">
              {(['fotos', 'informes'] as const).map((tab) => (
                <button
                  key={tab}
                  onClick={() => setActivePhotoTab(tab)}
                  className={`px-3 py-1 rounded-lg text-xs font-semibold transition-colors ${
                    activePhotoTab === tab
                      ? 'bg-[#0B3B60] text-white'
                      : 'text-slate-500 hover:bg-slate-100'
                  }`}
                >
                  {tab === 'fotos' ? 'Fotografías' : 'Informes PDF'}
                </button>
              ))}
            </div>
          </div>
          <div className="p-4">
            <div className="grid grid-cols-3 gap-3">
              {EVIDENCES.filter((e) =>
                activePhotoTab === 'fotos' ? e.type === 'Foto' : e.type === 'PDF'
              ).map((ev) => (
                <div
                  key={ev.id}
                  className="group relative rounded-xl overflow-hidden border border-slate-100 hover:border-slate-300 transition-colors cursor-pointer"
                >
                  {ev.type === 'Foto' ? (
                    <div className={`${ev.color} aspect-video flex items-center justify-center`}>
                      <Camera className="w-8 h-8 text-slate-400" />
                    </div>
                  ) : (
                    <div className="bg-blue-50 aspect-video flex items-center justify-center">
                      <FileText className="w-8 h-8 text-blue-400" />
                    </div>
                  )}
                  <div className="p-2.5">
                    <p className="text-[10px] font-semibold text-slate-700 leading-tight">{ev.title}</p>
                    <div className="flex items-center justify-between mt-1">
                      <span className="text-[9px] text-slate-400">{ev.date}</span>
                      <button className="opacity-0 group-hover:opacity-100 transition-opacity">
                        <Download className="w-3 h-3 text-[#0B3B60]" />
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
