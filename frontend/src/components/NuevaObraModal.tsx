import { useRef, useState } from 'react'
import { X, ChevronDown, CalendarDays, DollarSign, FileText, Loader2 } from 'lucide-react'
import type { TipoIntervencion } from '../data'
import { useData } from '../context/DataContext'
import { ApiError } from '../services/api'

interface NuevaObraModalProps {
  onClose: () => void
}

type Tab = 'datos' | 'cronograma' | 'estado'

const TABS: { id: Tab; label: string; icon: React.ElementType }[] = [
  { id: 'datos', label: 'Datos Generales', icon: FileText },
  { id: 'cronograma', label: 'Cronograma y Presupuesto', icon: CalendarDays },
  { id: 'estado', label: 'Estado y Trámite', icon: DollarSign },
]

/** Fase del expediente → etapa del backend (TipoEtapa). */
const FASE_A_ETAPA: Record<string, string> = {
  'Estudio de Perfil': 'APROBACION_TECNICA',
  'Formulación del Expediente Técnico': 'APROBACION_TECNICA',
  'Aprobación del Expediente Técnico': 'APROBACION_TECNICA',
  'Proceso de Licitación (OSCE)': 'LICITACION',
  'Firma de Contrato': 'LICITACION',
  'Ejecución de Obra': 'EJECUCION',
  'Adenda por Mayores Gastos': 'ADENDA',
  'Recepción de Obra': 'RECEPCION',
  Liquidación: 'RECEPCION',
}

const faseOptions = [
  'Estudio de Perfil',
  'Formulación del Expediente Técnico',
  'Aprobación del Expediente Técnico',
  'Proceso de Licitación (OSCE)',
  'Firma de Contrato',
  'Ejecución de Obra',
  'Adenda por Mayores Gastos',
  'Recepción de Obra',
  'Liquidación',
]

interface FieldProps {
  label: string
  required?: boolean
  children: React.ReactNode
}

function Field({ label, required, children }: FieldProps) {
  return (
    <div className="space-y-1.5">
      <label className="block text-xs font-semibold text-slate-600 uppercase tracking-wide">
        {label} {required && <span className="text-red-500">*</span>}
      </label>
      {children}
    </div>
  )
}

const inputCls =
  'w-full px-3 py-2 text-sm text-slate-800 bg-slate-50 border border-slate-200 rounded-lg outline-none focus:border-[#0B3B60] focus:ring-2 focus:ring-[#0B3B60]/10 transition-all placeholder-slate-400'

const selectCls =
  'w-full px-3 py-2 text-sm text-slate-800 bg-slate-50 border border-slate-200 rounded-lg outline-none focus:border-[#0B3B60] focus:ring-2 focus:ring-[#0B3B60]/10 transition-all appearance-none cursor-pointer'

export default function NuevaObraModal({ onClose }: NuevaObraModalProps) {
  const { hospitals, registrarObra, fuente } = useData()
  const [activeTab, setActiveTab] = useState<Tab>('datos')
  const [avance, setAvance] = useState(0)
  const [enviando, setEnviando] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const formRef = useRef<HTMLFormElement>(null)

  const guardar = async () => {
    const form = formRef.current
    if (!form) return
    const d = new FormData(form)
    const texto = (k: string) => String(d.get(k) ?? '').trim()
    const faltantes = [
      ['hospitalId', 'hospital'], ['cui', 'código CUI'], ['contratista', 'contratista'], ['tipo', 'tipo de intervención'],
      ['fechaFinEstimada', 'fecha estimada de entrega'], ['montoAsignado', 'presupuesto asignado'],
    ].filter(([k]) => !texto(k)).map(([, etiqueta]) => etiqueta)
    if (faltantes.length) {
      setError(`Complete: ${faltantes.join(', ')}.`)
      return
    }
    setEnviando(true)
    setError(null)
    try {
      await registrarObra({
        cui: texto('cui').toUpperCase(),
        hospitalId: texto('hospitalId'),
        tipo: texto('tipo') as TipoIntervencion,
        fechaFinEstimada: texto('fechaFinEstimada'),
        montoAsignado: Number(texto('montoAsignado')),
        montoEjecutado: Number(texto('montoEjecutado') || 0),
        contratista: texto('contratista'),
        supervisor: texto('supervisor'),
        avanceFisico: avance,
        etapa: FASE_A_ETAPA[texto('fase')],
        diasEnEtapa: Number(texto('diasSinAvance') || 0),
      })
      onClose()
    } catch (e) {
      if (e instanceof ApiError && e.status === 403) setError('Solo un administrador puede registrar obras.')
      else setError(e instanceof Error ? e.message : 'No se pudo registrar la obra.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <div
        className="absolute inset-0 bg-slate-900/60 backdrop-blur-sm"
        onClick={onClose}
      />

      {/* Modal */}
      <div className="relative w-full max-w-2xl bg-white rounded-2xl shadow-2xl overflow-hidden flex flex-col max-h-[90vh]">
        {/* Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-[#0B3B60]">
          <div>
            <h2 className="text-base font-semibold text-white">Registrar Nueva Obra</h2>
            <p className="text-xs text-blue-200/80 mt-0.5">Complete los datos para calcular el índice de criticidad</p>
          </div>
          <button
            onClick={onClose}
            className="w-8 h-8 flex items-center justify-center rounded-lg text-blue-200 hover:bg-white/15 hover:text-white transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Tabs */}
        <div className="flex border-b border-slate-100 bg-slate-50/50">
          {TABS.map((tab, i) => {
            const Icon = tab.icon
            const isActive = activeTab === tab.id
            return (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id)}
                className={`flex-1 flex items-center justify-center gap-2 py-3 text-xs font-semibold transition-all relative ${
                  isActive ? 'text-[#0B3B60]' : 'text-slate-400 hover:text-slate-600'
                }`}
              >
                <div
                  className={`w-5 h-5 rounded-full flex items-center justify-center text-[10px] font-bold flex-shrink-0 ${
                    isActive
                      ? 'bg-[#0B3B60] text-white'
                      : 'bg-slate-200 text-slate-500'
                  }`}
                >
                  {i + 1}
                </div>
                <span className="hidden sm:block">{tab.label}</span>
                {isActive && (
                  <span className="absolute bottom-0 left-0 right-0 h-0.5 bg-[#0B3B60]" />
                )}
              </button>
            )
          })}
        </div>

        {/* Body */}
        <form ref={formRef} onSubmit={(e) => e.preventDefault()} className="flex-1 overflow-y-auto px-6 py-5">
          <div className={activeTab === 'datos' ? 'space-y-4' : 'hidden'}>
              <Field label="Nombre de la Obra" required>
                <input
                  type="text"
                  className={inputCls}
                  placeholder="Ej. Ampliación Pabellón UCI — Bloque B"
                />
              </Field>
              <div className="grid grid-cols-2 gap-4">
                <Field label="Hospital Asignado" required>
                  <div className="relative">
                    <select name="hospitalId" className={selectCls}>
                      <option value="">Seleccionar hospital…</option>
                      {hospitals.map((h) => (
                        <option key={h.id} value={h.id}>{h.name}</option>
                      ))}
                    </select>
                    <ChevronDown className="absolute right-3 top-1/2 -translate-y-1/2 w-3.5 h-3.5 text-slate-400 pointer-events-none" />
                  </div>
                </Field>
                <Field label="Código CUI / INVIERTE.PE" required>
                  <input
                    type="text"
                    className={inputCls}
                    name="cui"
                    placeholder="CUI-0000000"
                  />
                </Field>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <Field label="Entidad Contratista" required>
                  <input
                    type="text"
                    className={inputCls}
                    name="contratista"
                    placeholder="Razón social del contratista"
                  />
                </Field>
                <Field label="Funcionario Supervisor">
                  <input
                    type="text"
                    className={inputCls}
                    name="supervisor"
                    placeholder="Nombre y cargo"
                  />
                </Field>
              </div>
              <Field label="Tipo de Intervención" required>
                <div className="flex gap-3">
                  {(['Construcción', 'Equipamiento', 'Mantenimiento Correctivo'] as const).map((t) => (
                    <label key={t} className="flex items-center gap-2 cursor-pointer group">
                      <input type="radio" name="tipo" value={t} className="accent-[#0B3B60] w-3.5 h-3.5" />
                      <span className="text-sm text-slate-600 group-hover:text-slate-800">{t}</span>
                    </label>
                  ))}
                </div>
              </Field>
              <Field label="Descripción Breve">
                <textarea
                  className={`${inputCls} resize-none`}
                  rows={3}
                  placeholder="Describe el alcance y objetivos principales de la obra…"
                />
              </Field>
            </div>

          <div className={activeTab === 'cronograma' ? 'space-y-4' : 'hidden'}>
              <div className="grid grid-cols-2 gap-4">
                <Field label="Fecha de Inicio" required>
                  <input type="date" className={inputCls} />
                </Field>
                <Field label="Fecha Estimada de Entrega" required>
                  <input type="date" name="fechaFinEstimada" className={inputCls} />
                </Field>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <Field label="Presupuesto Base Asignado (S/.)" required>
                  <input
                    type="number"
                    className={inputCls}
                    name="montoAsignado"
                    min="1"
                    placeholder="0.00"
                    step="1000"
                  />
                </Field>
                <Field label="Presupuesto Ejecutado a la Fecha (S/.)">
                  <input
                    type="number"
                    className={inputCls}
                    name="montoEjecutado"
                    min="0"
                    placeholder="0.00"
                    step="1000"
                  />
                </Field>
              </div>
              <Field label="Avance Físico Actual (%)">
                <div className="flex items-center gap-3">
                  <input
                    type="range"
                    min="0"
                    max="100"
                    name="avance"
                    value={avance}
                    onChange={(e) => setAvance(Number(e.target.value))}
                    className="flex-1 accent-[#0B3B60]"
                  />
                  <span className="text-sm font-semibold text-slate-700 w-10 text-right">{avance}%</span>
                </div>
              </Field>
              <div className="p-4 bg-amber-50 border border-amber-200 rounded-xl">
                <p className="text-xs font-semibold text-amber-800 mb-1">Nota sobre Adicionales</p>
                <p className="text-xs text-amber-700">
                  Si la obra tiene presupuestos adicionales aprobados o solicitados, regístrelos en la
                  sección de Detalle del Expediente una vez creada la obra.
                </p>
              </div>
            </div>

          <div className={activeTab === 'estado' ? 'space-y-4' : 'hidden'}>
              <Field label="Fase Actual del Expediente" required>
                <div className="relative">
                  <select name="fase" className={selectCls}>
                    <option value="">Seleccionar fase actual…</option>
                    {faseOptions.map((f) => (
                      <option key={f}>{f}</option>
                    ))}
                  </select>
                  <ChevronDown className="absolute right-3 top-1/2 -translate-y-1/2 w-3.5 h-3.5 text-slate-400 pointer-events-none" />
                </div>
              </Field>
              <div className="grid grid-cols-2 gap-4">
                <Field label="Días Sin Avance Registrado">
                  <input
                    type="number"
                    className={inputCls}
                    name="diasSinAvance"
                    placeholder="0"
                    min="0"
                  />
                </Field>
                <Field label="Entidad Responsable del Trámite">
                  <div className="relative">
                    <select className={selectCls}>
                      <option value="">Seleccionar entidad…</option>
                      {[
                        'OGA-MINSA', 'DIRIS Lima Centro', 'DIRIS Lima Norte',
                        'DIRIS Lima Sur', 'DIRIS Lima Este', 'MEF', 'OSCE',
                        'DGIEM-MINSA', 'Contraloría General', 'Poder Judicial',
                      ].map((e) => (
                        <option key={e}>{e}</option>
                      ))}
                    </select>
                    <ChevronDown className="absolute right-3 top-1/2 -translate-y-1/2 w-3.5 h-3.5 text-slate-400 pointer-events-none" />
                  </div>
                </Field>
              </div>
              <Field label="Motivo de la Paralización / Retraso">
                <textarea
                  className={`${inputCls} resize-none`}
                  rows={3}
                  placeholder="Describe brevemente el motivo del retraso o trámite pendiente…"
                />
              </Field>
              <Field label="Nivel de Prioridad Inicial">
                <div className="grid grid-cols-3 gap-3">
                  {[
                    { label: 'CRÍTICO', color: 'border-red-300 bg-red-50 text-red-700', dot: 'bg-red-500' },
                    { label: 'MODERADO', color: 'border-amber-300 bg-amber-50 text-amber-700', dot: 'bg-amber-500' },
                    { label: 'BAJO', color: 'border-emerald-300 bg-emerald-50 text-emerald-700', dot: 'bg-emerald-500' },
                  ].map((opt) => (
                    <label
                      key={opt.label}
                      className={`flex items-center gap-2 p-3 rounded-xl border-2 cursor-pointer hover:opacity-80 transition-opacity ${opt.color}`}
                    >
                      <input type="radio" name="prioridad" value={opt.label} className="sr-only" />
                      <span className={`w-2.5 h-2.5 rounded-full flex-shrink-0 ${opt.dot}`} />
                      <span className="text-xs font-semibold">{opt.label}</span>
                    </label>
                  ))}
                </div>
              </Field>
            </div>
        </form>

        {/* Footer */}
        <div className="px-6 py-4 border-t border-slate-100 bg-slate-50/50 flex items-center justify-between gap-3">
          <div className="flex gap-2">
            {TABS.map((tab, i) => (
              <button
                key={tab.id}
                onClick={() => setActiveTab(tab.id)}
                className={`w-2 h-2 rounded-full transition-all ${
                  activeTab === tab.id ? 'bg-[#0B3B60] w-5' : 'bg-slate-300'
                }`}
                aria-label={`Ir a pestaña ${i + 1}`}
              />
            ))}
          </div>
          {error && <p role="alert" className="text-xs text-red-600 flex-1 text-right">{error}</p>}
          {!error && fuente === 'demo' && (
            <p className="text-[11px] text-slate-400 flex-1 text-right">Modo demostración: la obra no se guarda en el servidor</p>
          )}
          <div className="flex gap-3 ml-auto">
            <button
              onClick={onClose}
              className="px-4 py-2 text-sm font-medium text-slate-600 bg-white border border-slate-200 rounded-lg hover:bg-slate-50 transition-colors"
            >
              Cancelar
            </button>
            {activeTab !== 'estado' ? (
              <button
                onClick={() => setActiveTab(activeTab === 'datos' ? 'cronograma' : 'estado')}
                className="px-4 py-2 text-sm font-semibold text-white bg-[#0B3B60] rounded-lg hover:bg-[#0d4575] transition-colors"
              >
                Siguiente →
              </button>
            ) : (
              <button
                onClick={guardar}
                disabled={enviando}
                className="px-5 py-2 text-sm font-semibold text-white bg-[#0B3B60] rounded-lg hover:bg-[#0d4575] disabled:opacity-60 transition-colors flex items-center gap-2"
              >
                {enviando && <Loader2 className="w-4 h-4 animate-spin" />}
                <span>Guardar y Calcular Criticidad</span>
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
