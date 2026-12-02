import { useState } from 'react'
import {
  AlertTriangle,
  TrendingDown,
  Clock,
  Zap,
  CheckCircle2,
  Bell,
  BrainCircuit,
  ChevronRight,
  Users,
  Megaphone,
} from 'lucide-react'
import { alerts, hospitals } from '../data'
import type { Alert } from '../data'

interface AlertasViewProps {
  onViewExpediente: (id: string) => void
}

const ALERT_ICONS = {
  Paralización: AlertTriangle,
  'Desvío Presupuestal': TrendingDown,
  Vencimiento: Clock,
  'Sin Avance': Zap,
}

function AlertCard({ alert, onAction }: { alert: Alert; onAction: () => void }) {
  const [resolved, setResolved] = useState(!alert.pending)
  const Icon = ALERT_ICONS[alert.type]

  const severityStyles = {
    CRÍTICO: {
      border: 'border-red-200',
      iconBg: 'bg-red-100',
      iconColor: 'text-red-600',
      badge: 'bg-red-100 text-red-700 border border-red-200',
      dot: 'bg-red-500',
      header: 'bg-red-50',
    },
    MODERADO: {
      border: 'border-amber-200',
      iconBg: 'bg-amber-100',
      iconColor: 'text-amber-600',
      badge: 'bg-amber-100 text-amber-700 border border-amber-200',
      dot: 'bg-amber-500',
      header: 'bg-amber-50/60',
    },
    BAJO: {
      border: 'border-emerald-200',
      iconBg: 'bg-emerald-100',
      iconColor: 'text-emerald-600',
      badge: 'bg-emerald-100 text-emerald-700 border border-emerald-200',
      dot: 'bg-emerald-500',
      header: 'bg-emerald-50/60',
    },
  }[alert.severity]

  return (
    <div className={`bg-white border rounded-xl shadow-sm overflow-hidden transition-all ${severityStyles.border} ${resolved ? 'opacity-60' : ''}`}>
      <div className={`flex items-start gap-4 p-4 ${severityStyles.header}`}>
        <div className={`flex-shrink-0 w-9 h-9 ${severityStyles.iconBg} rounded-xl flex items-center justify-center`}>
          <Icon className={`w-4.5 h-4.5 ${severityStyles.iconColor}`} style={{ width: 18, height: 18 }} />
        </div>
        <div className="flex-1 min-w-0">
          <div className="flex items-start justify-between gap-2">
            <div>
              <div className="flex items-center gap-2 flex-wrap">
                <span className={`text-[10px] font-semibold uppercase tracking-wide px-2 py-0.5 rounded-full ${severityStyles.badge}`}>
                  <span className={`inline-block w-1.5 h-1.5 rounded-full mr-1 ${severityStyles.dot}`} />
                  {alert.severity}
                </span>
                <span className="text-[10px] font-medium text-slate-500 bg-slate-100 px-2 py-0.5 rounded-full">
                  {alert.type}
                </span>
              </div>
              <p className="text-sm font-semibold text-slate-800 mt-1.5">{alert.hospitalName}</p>
              <p className="text-xs text-slate-600 mt-0.5 leading-relaxed">{alert.message}</p>
            </div>
            <div className="flex-shrink-0 text-right">
              <p className="text-[10px] text-slate-400">
                {alert.daysAgo === 0 ? 'Hoy' : alert.daysAgo === 1 ? 'Ayer' : `Hace ${alert.daysAgo} días`}
              </p>
              {resolved && (
                <span className="flex items-center gap-1 text-[10px] font-medium text-emerald-600 mt-1">
                  <CheckCircle2 className="w-3 h-3" />
                  Revisado
                </span>
              )}
            </div>
          </div>
        </div>
      </div>
      {!resolved && (
        <div className="flex items-center gap-2 px-4 py-2.5 bg-white border-t border-slate-100">
          <button
            onClick={onAction}
            className="flex items-center gap-1.5 text-xs font-semibold text-[#0B3B60] hover:text-[#0d4575] transition-colors"
          >
            Ver expediente
            <ChevronRight className="w-3 h-3" />
          </button>
          <span className="text-slate-200">|</span>
          <button
            onClick={() => setResolved(true)}
            className="flex items-center gap-1.5 text-xs font-medium text-slate-500 hover:text-emerald-600 transition-colors"
          >
            <CheckCircle2 className="w-3 h-3" />
            Marcar como revisado
          </button>
        </div>
      )}
    </div>
  )
}

const RECOMMENDATIONS = [
  {
    id: 'rec-1',
    hospital: hospitals.find((h) => h.id === 'sjl')!,
    reason: 'Retraso de 145 días afecta a más de 412,000 habitantes potenciales',
    action: 'Priorizar intervención y notificar a Gerente DIRIS Lima Este',
    priority: 'URGENTE',
    icon: Users,
  },
  {
    id: 'rec-2',
    hospital: hospitals.find((h) => h.id === 'loayza')!,
    reason: 'Adenda legal detenida 45 días en OGA-MINSA bloquea todo el expediente',
    action: 'Escalar a Director General MINSA para destrabe administrativo',
    priority: 'URGENTE',
    icon: Megaphone,
  },
  {
    id: 'rec-3',
    hospital: hospitals.find((h) => h.id === 'auxiliadora')!,
    reason: 'Segunda licitación declarada desierta. Riesgo de pérdida de presupuesto asignado',
    action: 'Revisar bases de licitación y convocar proceso simplificado',
    priority: 'ALTO',
    icon: Zap,
  },
]

export default function AlertasView({ onViewExpediente }: AlertasViewProps) {
  const [showResolved, setShowResolved] = useState(false)
  const pendingAlerts = alerts.filter((a) => a.pending)
  const allAlerts = showResolved ? alerts : pendingAlerts

  const critical = alerts.filter((a) => a.severity === 'CRÍTICO' && a.pending).length
  const moderate = alerts.filter((a) => a.severity === 'MODERADO' && a.pending).length

  return (
    <div className="space-y-5">
      {/* Header */}
      <div className="flex items-end justify-between">
        <div>
          <h1 className="text-2xl font-semibold text-slate-800">Centro de Alertas</h1>
          <p className="text-sm text-slate-500 mt-0.5">
            Monitoreo activo de eventos críticos y recomendaciones del sistema
          </p>
        </div>
        <label className="flex items-center gap-2 text-xs text-slate-500 cursor-pointer">
          <div
            onClick={() => setShowResolved((v) => !v)}
            className={`relative w-9 h-5 rounded-full transition-colors cursor-pointer ${showResolved ? 'bg-[#0B3B60]' : 'bg-slate-200'}`}
          >
            <span
              className={`absolute top-0.5 w-4 h-4 bg-white rounded-full shadow transition-transform ${showResolved ? 'translate-x-4' : 'translate-x-0.5'}`}
            />
          </div>
          Ver revisados
        </label>
      </div>

      {/* Summary strip */}
      <div className="grid grid-cols-4 gap-3">
        {[
          { label: 'Alertas totales activas', value: pendingAlerts.length, color: 'text-slate-800', bg: 'bg-white border-slate-200' },
          { label: 'Críticas pendientes', value: critical, color: 'text-red-600', bg: 'bg-red-50 border-red-100' },
          { label: 'Moderadas pendientes', value: moderate, color: 'text-amber-600', bg: 'bg-amber-50 border-amber-100' },
          { label: 'Revisadas esta semana', value: alerts.filter((a) => !a.pending).length, color: 'text-emerald-600', bg: 'bg-emerald-50 border-emerald-100' },
        ].map((s) => (
          <div key={s.label} className={`${s.bg} border rounded-xl px-5 py-4 shadow-sm`}>
            <p className="text-xs font-medium text-slate-500 mb-1">{s.label}</p>
            <p className={`text-2xl font-bold ${s.color}`}>{s.value}</p>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-5 gap-4">
        {/* Alerts list — 60% */}
        <div className="col-span-3 space-y-3">
          <div className="flex items-center gap-2">
            <Bell className="w-4 h-4 text-slate-400" />
            <h2 className="text-sm font-semibold text-slate-700">
              Alertas Activas
              {allAlerts.filter((a) => a.pending).length > 0 && (
                <span className="ml-2 bg-red-500 text-white text-[10px] font-bold rounded-full px-2 py-0.5">
                  {allAlerts.filter((a) => a.pending).length} pendientes
                </span>
              )}
            </h2>
          </div>
          {allAlerts.length === 0 ? (
            <div className="bg-white border border-slate-200 rounded-xl p-10 text-center shadow-sm">
              <CheckCircle2 className="w-10 h-10 text-emerald-400 mx-auto mb-3" />
              <p className="text-sm font-semibold text-slate-700">Sin alertas pendientes</p>
              <p className="text-xs text-slate-400 mt-1">Todas las alertas han sido revisadas</p>
            </div>
          ) : (
            allAlerts.map((alert) => (
              <AlertCard
                key={alert.id}
                alert={alert}
                onAction={() => onViewExpediente(alert.hospitalId)}
              />
            ))
          )}
        </div>

        {/* Recommendations — 40% */}
        <div className="col-span-2 space-y-3">
          <div className="flex items-center gap-2">
            <BrainCircuit className="w-4 h-4 text-[#0B3B60]" />
            <h2 className="text-sm font-semibold text-slate-700">Motor de Recomendación</h2>
          </div>
          <div className="bg-gradient-to-br from-[#0B3B60] to-[#1a5280] rounded-xl p-4 text-white shadow-lg">
            <div className="flex items-center gap-2 mb-3">
              <BrainCircuit className="w-4 h-4 text-blue-200" />
              <span className="text-xs font-semibold text-blue-100 uppercase tracking-wide">
                Análisis Automático del Sistema
              </span>
            </div>
            <p className="text-sm font-bold leading-snug">
              Se detectaron {critical} situaciones críticas que requieren intervención inmediata.
            </p>
            <p className="text-xs text-blue-200 mt-1.5 leading-relaxed">
              El algoritmo ha identificado los hospitales con mayor impacto poblacional y riesgo de pérdida
              presupuestal. Se recomienda priorizar las siguientes acciones de destrabe.
            </p>
          </div>

          {RECOMMENDATIONS.map((rec) => {
            const Icon = rec.icon
            return (
              <div key={rec.id} className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
                <div className="p-4">
                  <div className="flex items-start gap-3">
                    <div className="flex-shrink-0 w-9 h-9 bg-[#EFF6FF] rounded-xl flex items-center justify-center">
                      <Icon className="w-4.5 h-4.5 text-[#0B3B60]" style={{ width: 18, height: 18 }} />
                    </div>
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2">
                        <p className="text-xs font-bold text-slate-800">{rec.hospital.name}</p>
                        <span className={`text-[9px] font-bold px-1.5 py-0.5 rounded-full ${
                          rec.priority === 'URGENTE' ? 'bg-red-100 text-red-700' : 'bg-amber-100 text-amber-700'
                        }`}>
                          {rec.priority}
                        </span>
                      </div>
                      <p className="text-xs text-slate-500 mt-0.5 leading-relaxed">{rec.reason}</p>
                    </div>
                  </div>
                  <div className="mt-3 p-3 bg-slate-50 rounded-lg border border-slate-100">
                    <p className="text-[10px] font-semibold text-slate-500 uppercase tracking-wide mb-1">
                      Acción recomendada
                    </p>
                    <p className="text-xs font-medium text-slate-700 leading-relaxed">{rec.action}</p>
                  </div>
                </div>
                <div className="flex items-center gap-3 px-4 py-2.5 bg-slate-50/80 border-t border-slate-100">
                  <button
                    onClick={() => onViewExpediente(rec.hospital.id)}
                    className="flex items-center gap-1.5 text-xs font-semibold text-[#0B3B60] hover:underline transition-colors"
                  >
                    Destrabar Trámite / Ver Expediente
                    <ChevronRight className="w-3 h-3" />
                  </button>
                  <span className="text-slate-200 ml-auto">|</span>
                  <button className="text-xs font-medium text-slate-500 hover:text-slate-700 transition-colors">
                    Notificar Responsable
                  </button>
                </div>
              </div>
            )
          })}
        </div>
      </div>
    </div>
  )
}
