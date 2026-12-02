import type { LucideIcon } from 'lucide-react'

interface KPICardProps {
  title: string
  value: string
  subtitle?: string
  icon: LucideIcon
  variant?: 'default' | 'critical' | 'warning' | 'success'
  trend?: { direction: 'up' | 'down'; label: string }
}

const variantStyles = {
  default: {
    bg: 'bg-white',
    border: 'border-slate-200',
    iconBg: 'bg-[#EFF6FF]',
    iconColor: 'text-[#0B3B60]',
    valueColor: 'text-slate-800',
    accent: 'bg-[#0B3B60]',
  },
  critical: {
    bg: 'bg-white',
    border: 'border-red-100',
    iconBg: 'bg-red-50',
    iconColor: 'text-red-600',
    valueColor: 'text-red-600',
    accent: 'bg-red-500',
  },
  warning: {
    bg: 'bg-white',
    border: 'border-amber-100',
    iconBg: 'bg-amber-50',
    iconColor: 'text-amber-600',
    valueColor: 'text-amber-600',
    accent: 'bg-amber-500',
  },
  success: {
    bg: 'bg-white',
    border: 'border-emerald-100',
    iconBg: 'bg-emerald-50',
    iconColor: 'text-emerald-600',
    valueColor: 'text-emerald-700',
    accent: 'bg-emerald-500',
  },
}

export default function KPICard({ title, value, subtitle, icon: Icon, variant = 'default', trend }: KPICardProps) {
  const s = variantStyles[variant]
  return (
    <div className={`relative ${s.bg} ${s.border} border rounded-xl p-5 shadow-sm overflow-hidden group hover:shadow-md transition-shadow`}>
      {/* Accent bar */}
      <div className={`absolute top-0 left-0 right-0 h-0.5 ${s.accent}`} />

      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <p className="text-xs font-medium text-slate-500 uppercase tracking-wider mb-2">{title}</p>
          <p className={`text-2xl font-bold tracking-tight leading-none ${s.valueColor}`}>{value}</p>
          {subtitle && <p className="text-xs text-slate-400 mt-1.5">{subtitle}</p>}
          {trend && (
            <div className="flex items-center gap-1 mt-2">
              <span className={`text-[10px] font-medium ${trend.direction === 'up' ? 'text-red-500' : 'text-emerald-600'}`}>
                {trend.direction === 'up' ? '▲' : '▼'} {trend.label}
              </span>
            </div>
          )}
        </div>
        <div className={`flex-shrink-0 w-10 h-10 ${s.iconBg} rounded-xl flex items-center justify-center`}>
          <Icon className={`w-5 h-5 ${s.iconColor}`} />
        </div>
      </div>
    </div>
  )
}
