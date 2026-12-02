import { useState } from 'react'
import type { Hospital } from '../data'

interface LimaMapProps {
  hospitals: Hospital[]
  onSelectHospital?: (id: string) => void
}

function criticalityColor(score: number): string {
  if (score >= 75) return '#DC2626'
  if (score >= 40) return '#F59E0B'
  return '#10B981'
}

function criticalityRing(score: number): string {
  if (score >= 75) return 'rgba(220,38,38,0.25)'
  if (score >= 40) return 'rgba(245,158,11,0.25)'
  return 'rgba(16,185,129,0.25)'
}

export default function LimaMap({ hospitals, onSelectHospital }: LimaMapProps) {
  const [hovered, setHovered] = useState<Hospital | null>(null)
  const [tooltipPos, setTooltipPos] = useState({ x: 0, y: 0 })

  const handlePinEnter = (h: Hospital, e: React.MouseEvent) => {
    const svg = (e.currentTarget as SVGElement).closest('svg') as SVGSVGElement
    const rect = svg.getBoundingClientRect()
    const x = h.mapX
    const y = h.mapY
    setHovered(h)
    setTooltipPos({ x, y })
  }

  // Lima Metropolitan outline - approximate geographic polygon
  const limaOutline =
    'M 70,18 L 96,10 L 192,6 L 382,4 L 578,42 L 580,202 L 562,332 L 496,428 L 376,444 L 278,448 L 145,440 L 64,382 L 28,278 L 24,152 L 50,75 Z'

  // Zone polygons (subdivisions within Lima)
  const zonaNorte =
    'M 50,75 L 70,18 L 96,10 L 192,6 L 382,4 L 395,185 L 282,190 L 158,188 L 66,182 Z'
  const zonaEste =
    'M 382,4 L 578,42 L 580,202 L 562,332 L 496,428 L 390,325 L 395,185 Z'
  const zonaCentro =
    'M 50,75 L 66,182 L 158,188 L 282,190 L 395,185 L 390,325 L 285,340 L 164,335 L 64,305 L 28,278 L 24,152 Z'
  const zonaSur =
    'M 28,278 L 64,305 L 164,335 L 285,340 L 390,325 L 496,428 L 376,444 L 278,448 L 145,440 L 64,382 Z'

  // Pacific Ocean polygon (left side)
  const ocean =
    'M 0,0 L 70,0 L 70,18 L 50,75 L 24,152 L 28,278 L 64,382 L 145,440 L 145,480 L 0,480 Z'

  // Callao area inset
  const callao = 'M 24,152 L 50,152 L 66,182 L 64,230 L 50,265 L 28,278 Z'

  const formatBudget = (n: number) =>
    `S/. ${(n / 1000000).toFixed(1)}M`

  const tooltipW = 210
  const tooltipH = 100

  const tx = tooltipPos.x + 18 + tooltipW > 580 ? tooltipPos.x - tooltipW - 12 : tooltipPos.x + 18
  const ty = tooltipPos.y - 10 + tooltipH > 440 ? tooltipPos.y - tooltipH + 5 : tooltipPos.y - 10

  return (
    <div className="relative w-full h-full rounded-xl overflow-hidden bg-[#D8E8F5]">
      <svg
        viewBox="0 0 580 480"
        className="w-full h-full"
        preserveAspectRatio="xMidYMid meet"
        style={{ display: 'block' }}
      >
        {/* Background ocean */}
        <rect x="0" y="0" width="580" height="480" fill="#BFDBFE" />

        {/* Lima zones */}
        <path d={zonaNorte} fill="#E8EEF4" stroke="#C4CDD8" strokeWidth="0.8" />
        <path d={zonaEste} fill="#E4EAF0" stroke="#C4CDD8" strokeWidth="0.8" />
        <path d={zonaCentro} fill="#EDF2F7" stroke="#C4CDD8" strokeWidth="0.8" />
        <path d={zonaSur} fill="#E6EDF4" stroke="#C4CDD8" strokeWidth="0.8" />

        {/* Lima outer border */}
        <path d={limaOutline} fill="none" stroke="#94A3B8" strokeWidth="1.2" />

        {/* Callao territory */}
        <path d={callao} fill="#D8E5F0" stroke="#B0BFCC" strokeWidth="0.8" />

        {/* Ocean overlay (make it slightly transparent) */}
        <path d={ocean} fill="#BFDBFE" stroke="none" />

        {/* Coastline detail */}
        <path
          d="M 70,18 L 50,75 L 24,152 L 28,278 L 64,382 L 145,440"
          fill="none"
          stroke="#93C5FD"
          strokeWidth="1.5"
          strokeDasharray="none"
        />

        {/* Zone labels */}
        <text x="195" y="88" fill="#475569" fontSize="9.5" fontWeight="600" fontFamily="Inter, sans-serif" letterSpacing="1" textAnchor="middle" opacity="0.7">
          LIMA NORTE
        </text>
        <text x="490" y="175" fill="#475569" fontSize="9.5" fontWeight="600" fontFamily="Inter, sans-serif" letterSpacing="1" textAnchor="middle" opacity="0.7">
          LIMA ESTE
        </text>
        <text x="210" y="295" fill="#475569" fontSize="9.5" fontWeight="600" fontFamily="Inter, sans-serif" letterSpacing="1" textAnchor="middle" opacity="0.7">
          LIMA CENTRO
        </text>
        <text x="290" y="415" fill="#475569" fontSize="9.5" fontWeight="600" fontFamily="Inter, sans-serif" letterSpacing="1" textAnchor="middle" opacity="0.7">
          LIMA SUR
        </text>
        <text x="42" y="220" fill="#93C5FD" fontSize="8" fontWeight="600" fontFamily="Inter, sans-serif" letterSpacing="0.5" textAnchor="middle" opacity="0.9">
          CALLAO
        </text>

        {/* Pacific Ocean label (rotated) */}
        <text
          x="22"
          y="290"
          fill="#60A5FA"
          fontSize="8.5"
          fontWeight="600"
          fontFamily="Inter, sans-serif"
          letterSpacing="1.5"
          textAnchor="middle"
          opacity="0.7"
          transform="rotate(-72, 22, 290)"
        >
          OCÉANO PACÍFICO
        </text>

        {/* Hospital pins */}
        {hospitals.map((h) => {
          const color = criticalityColor(h.score)
          const ring = criticalityRing(h.score)
          const isHovered = hovered?.id === h.id
          return (
            <g
              key={h.id}
              transform={`translate(${h.mapX}, ${h.mapY})`}
              style={{ cursor: 'pointer' }}
              onMouseEnter={(e) => handlePinEnter(h, e)}
              onMouseLeave={() => setHovered(null)}
              onClick={() => onSelectHospital?.(h.id)}
            >
              {/* Pulse ring */}
              <circle r={isHovered ? 14 : 11} fill={ring} opacity={isHovered ? 1 : 0.7} />
              {/* Pin body */}
              <circle
                r="7"
                fill={color}
                stroke="white"
                strokeWidth="1.5"
                style={{ filter: 'drop-shadow(0 1px 3px rgba(0,0,0,0.25))' }}
              />
              {/* Score micro label */}
              <text
                y="0.4"
                textAnchor="middle"
                dominantBaseline="middle"
                fill="white"
                fontSize="5"
                fontWeight="700"
                fontFamily="Inter, sans-serif"
              >
                {h.score}
              </text>
            </g>
          )
        })}

        {/* Tooltip */}
        {hovered && (
          <g transform={`translate(${tx}, ${ty})`} style={{ pointerEvents: 'none' }}>
            <rect
              x="0"
              y="0"
              width={tooltipW}
              height={tooltipH}
              rx="8"
              fill="#1E293B"
              opacity="0.96"
              style={{ filter: 'drop-shadow(0 4px 12px rgba(0,0,0,0.3))' }}
            />
            <rect
              x="0"
              y="0"
              width={tooltipW}
              height="4"
              rx="4"
              fill={criticalityColor(hovered.score)}
            />
            <text x="12" y="22" fill="white" fontSize="9" fontWeight="700" fontFamily="Inter, sans-serif">
              {hovered.name.length > 26 ? hovered.name.slice(0, 24) + '…' : hovered.name}
            </text>
            <text x="12" y="36" fill="#94A3B8" fontSize="8" fontFamily="Inter, sans-serif">
              {hovered.district} · {hovered.diris}
            </text>
            {/* Stats */}
            <text x="12" y="56" fill="#CBD5E1" fontSize="7.5" fontWeight="600" fontFamily="Inter, sans-serif">ÍNDICE</text>
            <text x="12" y="68" fill={criticalityColor(hovered.score)} fontSize="14" fontWeight="800" fontFamily="Inter, sans-serif">
              {hovered.score}
              <tspan fontSize="8" fill="#64748B">/100</tspan>
            </text>
            <text x="78" y="56" fill="#CBD5E1" fontSize="7.5" fontWeight="600" fontFamily="Inter, sans-serif">RETRASO</text>
            <text x="78" y="68" fill="white" fontSize="13" fontWeight="700" fontFamily="Inter, sans-serif">
              {hovered.daysDelay}
              <tspan fontSize="8" fill="#64748B"> días</tspan>
            </text>
            <text x="148" y="56" fill="#CBD5E1" fontSize="7.5" fontWeight="600" fontFamily="Inter, sans-serif">PRESUP.</text>
            <text x="148" y="68" fill="white" fontSize="9" fontWeight="700" fontFamily="Inter, sans-serif">
              {formatBudget(hovered.budget)}
            </text>

            <text x="12" y="84" fill="#64748B" fontSize="7.5" fontFamily="Inter, sans-serif">
              {hovered.mainIssue.length > 36 ? hovered.mainIssue.slice(0, 34) + '…' : hovered.mainIssue}
            </text>
            <text x="12" y="95" fill="#94A3B8" fontSize="7" fontFamily="Inter, sans-serif">
              Click para ver expediente
            </text>
          </g>
        )}

        {/* Legend */}
        <g transform="translate(14, 448)">
          <rect x="0" y="0" width="180" height="26" rx="5" fill="white" opacity="0.88" />
          <circle cx="14" cy="13" r="5" fill="#DC2626" />
          <text x="23" y="17" fill="#475569" fontSize="7.5" fontFamily="Inter, sans-serif" fontWeight="500">Crítico (&gt;75)</text>
          <circle cx="80" cy="13" r="5" fill="#F59E0B" />
          <text x="89" y="17" fill="#475569" fontSize="7.5" fontFamily="Inter, sans-serif" fontWeight="500">Moderado (40‒74)</text>
          <circle cx="155" cy="13" r="5" fill="#10B981" />
          <text x="164" y="17" fill="#475569" fontSize="7.5" fontFamily="Inter, sans-serif" fontWeight="500" />
        </g>
        <g transform="translate(14, 448)">
          <rect x="0" y="0" width="186" height="26" rx="5" fill="white" opacity="0.88" />
          <circle cx="12" cy="13" r="5" fill="#DC2626" />
          <text x="21" y="17" fill="#475569" fontSize="7.5" fontFamily="Inter, sans-serif" fontWeight="500">Crítico &gt;75</text>
          <circle cx="74" cy="13" r="5" fill="#F59E0B" />
          <text x="83" y="17" fill="#475569" fontSize="7.5" fontFamily="Inter, sans-serif" fontWeight="500">Moderado 40‑74</text>
          <circle cx="155" cy="13" r="5" fill="#10B981" />
          <text x="164" y="17" fill="#475569" fontSize="7.5" fontFamily="Inter, sans-serif" fontWeight="500">Bajo &lt;40</text>
        </g>
      </svg>
    </div>
  )
}
