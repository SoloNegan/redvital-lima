import type { Alert, CriticalityLevel, DirisZone, Hospital, HospitalLevel, Obra, ObraStatus, TipoIntervencion } from '../data'

/** URL base de la API. En desarrollo el proxy de Vite envía /api a http://localhost:8080. */
const API_URL = `${import.meta.env.VITE_API_URL ?? ''}/api/v1`
const CLAVE_TOKEN = 'redvital.token'

export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message)
  }
}

// ----------------------------------------------------------------------------- token

function leerToken(): string | null {
  try {
    return sessionStorage.getItem(CLAVE_TOKEN)
  } catch {
    return null
  }
}

function guardarToken(token: string | null) {
  try {
    if (token) sessionStorage.setItem(CLAVE_TOKEN, token)
    else sessionStorage.removeItem(CLAVE_TOKEN)
  } catch {
    /* almacenamiento no disponible: la sesión dura lo que la pestaña */
  }
}

let token: string | null = leerToken()

export const tieneSesion = () => token !== null

export function cerrarSesion() {
  token = null
  guardarToken(null)
}

async function solicitar<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
  const cabeceras = new Headers(opciones.headers)
  if (token) cabeceras.set('Authorization', `Bearer ${token}`)
  if (opciones.body && !(opciones.body instanceof FormData)) cabeceras.set('Content-Type', 'application/json')

  const respuesta = await fetch(`${API_URL}${ruta}`, { ...opciones, headers: cabeceras })
  if (!respuesta.ok) {
    let detalle = respuesta.statusText
    try {
      const problema = await respuesta.json()
      detalle = problema.detail ?? problema.title ?? detalle
    } catch {
      /* respuesta sin cuerpo */
    }
    if (respuesta.status === 401 && ruta !== '/auth/login') cerrarSesion()
    throw new ApiError(respuesta.status, detalle)
  }
  return respuesta.status === 204 ? (undefined as T) : respuesta.json()
}

// ----------------------------------------------------------------------- recursos API

export interface UsuarioApi {
  id: number
  email: string
  nombreCompleto: string
  rol: 'ADMINISTRADOR' | 'FUNCIONARIO_DIRIS'
  diris: string | null
}

interface TokenApi {
  token: string
  usuario: UsuarioApi
}

interface RankingApi {
  hospitalId: string
  nombre: string
  nombreCorto: string
  distrito: string
  zona: Hospital['zone']
  diris: DirisZone
  nivel: HospitalLevel
  indice: number
  criticidad: CriticalityLevel
  diasRetraso: number
  presupuesto: number
  problemaPrincipal: string
  poblacion: number
  mapaX: number
  mapaY: number
}

interface ObraApi {
  id: string
  cui: string
  hospitalId: string
  hospital: string
  distrito: string
  tipo: 'CONSTRUCCION' | 'EQUIPAMIENTO' | 'MANTENIMIENTO_CORRECTIVO'
  estado: 'EN_EJECUCION' | 'PARALIZADA' | 'EN_ARBITRAJE' | 'TRAMITE_DETENIDO' | 'CONCLUIDA'
  avanceFisico: number
  diasRetraso: number
  fechaFinEstimada: string | null
  fechaFinActualizada: string | null
  montoAsignado: number
  montoEjecutado: number
  contratista: string
  supervisor: string | null
}

interface AlertaApi {
  id: number
  hospitalId: string
  hospital: string
  tipoEtiqueta: Alert['type']
  criticidad: CriticalityLevel
  mensaje: string
  estado: 'PENDIENTE' | 'REVISADA'
  diasDesdeGeneracion: number
}

interface RecomendacionApi {
  prioridad: number
  hospitalId: string
  hospital: string
  indice: number
  motivo: string
  accionSugerida: string
}

export interface Recomendacion {
  id: string
  hospitalId: string
  hospitalName: string
  reason: string
  action: string
  priority: 'URGENTE' | 'ALTO'
}

// ------------------------------------------------------------------------- mapeadores

const TIPOS: Record<ObraApi['tipo'], TipoIntervencion> = {
  CONSTRUCCION: 'Construcción',
  EQUIPAMIENTO: 'Equipamiento',
  MANTENIMIENTO_CORRECTIVO: 'Mantenimiento Correctivo',
}

const ESTADOS: Record<ObraApi['estado'], ObraStatus> = {
  EN_EJECUCION: 'En Ejecución',
  PARALIZADA: 'Paralizada',
  EN_ARBITRAJE: 'En Arbitraje',
  TRAMITE_DETENIDO: 'Trámite Detenido',
  CONCLUIDA: 'En Ejecución',
}

export const TIPO_A_API: Record<TipoIntervencion, ObraApi['tipo']> = {
  Construcción: 'CONSTRUCCION',
  Equipamiento: 'EQUIPAMIENTO',
  'Mantenimiento Correctivo': 'MANTENIMIENTO_CORRECTIVO',
}

const fecha = (iso: string | null) => (iso ? iso.split('-').reverse().join('/') : '—')

const aHospital = (r: RankingApi): Hospital => ({
  id: r.hospitalId,
  name: r.nombre,
  shortName: r.nombreCorto,
  district: r.distrito,
  zone: r.zona,
  diris: r.diris,
  score: Math.round(r.indice),
  daysDelay: r.diasRetraso,
  budget: Number(r.presupuesto),
  mapX: r.mapaX,
  mapY: r.mapaY,
  mainIssue: r.problemaPrincipal,
  level: r.nivel,
  criticality: r.criticidad,
  population: r.poblacion,
})

const aObra = (o: ObraApi): Obra => ({
  id: o.id,
  cui: o.cui,
  hospital: o.hospital,
  hospitalId: o.hospitalId,
  district: o.distrito,
  type: TIPOS[o.tipo],
  progress: o.avanceFisico,
  daysDelay: o.diasRetraso,
  estimatedDate: fecha(o.fechaFinEstimada),
  currentDate: fecha(o.fechaFinActualizada),
  budgetAssigned: Number(o.montoAsignado),
  budgetExecuted: Number(o.montoEjecutado),
  contractor: o.contratista,
  status: ESTADOS[o.estado],
  supervisor: o.supervisor ?? '—',
})

const aAlerta = (a: AlertaApi): Alert => ({
  id: String(a.id),
  hospitalId: a.hospitalId,
  hospitalName: a.hospital,
  type: a.tipoEtiqueta,
  severity: a.criticidad,
  message: a.mensaje,
  daysAgo: a.diasDesdeGeneracion,
  pending: a.estado === 'PENDIENTE',
})

// ------------------------------------------------------------------------- operaciones

export async function iniciarSesion(email: string, password: string): Promise<UsuarioApi> {
  const r = await solicitar<TokenApi>('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) })
  token = r.token
  guardarToken(r.token)
  return r.usuario
}

const aRecomendacion = (r: RecomendacionApi): Recomendacion => ({
  id: `rec-${r.prioridad}`,
  hospitalId: r.hospitalId,
  hospitalName: r.hospital,
  reason: r.motivo,
  action: r.accionSugerida,
  priority: r.prioridad === 1 || r.indice >= 85 ? 'URGENTE' : 'ALTO',
})

export async function cargarTodo() {
  const [ranking, obras, alertas, recomendaciones] = await Promise.all([
    solicitar<RankingApi[]>('/ranking'),
    solicitar<ObraApi[]>('/obras'),
    solicitar<AlertaApi[]>('/alertas'),
    solicitar<RecomendacionApi[]>('/recomendaciones?limite=3'),
  ])
  return {
    hospitals: ranking.map(aHospital),
    obras: obras.map(aObra),
    alerts: alertas.map(aAlerta),
    recomendaciones: recomendaciones.map(aRecomendacion),
  }
}

export const marcarAlertaRevisada = (id: string) =>
  solicitar<AlertaApi>(`/alertas/${id}`, { method: 'PATCH', body: JSON.stringify({ estado: 'REVISADA' }) })

export interface NuevaObra {
  cui: string
  hospitalId: string
  tipo: TipoIntervencion
  fechaFinEstimada: string
  montoAsignado: number
  montoEjecutado: number
  contratista: string
  supervisor: string
  avanceFisico: number
  etapa?: string
  diasEnEtapa?: number
}

/** Registra la obra (POST), su avance (PUT) y la etapa actual del expediente (POST etapas). */
export async function registrarObra(n: NuevaObra): Promise<void> {
  const creada = await solicitar<ObraApi>('/obras', {
    method: 'POST',
    body: JSON.stringify({
      cui: n.cui,
      hospitalId: n.hospitalId,
      tipo: TIPO_A_API[n.tipo],
      fechaFinEstimada: n.fechaFinEstimada,
      montoAsignado: n.montoAsignado,
      montoEjecutado: n.montoEjecutado,
      contratista: n.contratista,
      supervisor: n.supervisor || null,
    }),
  })
  if (n.avanceFisico > 0) {
    await solicitar(`/obras/${creada.id}`, {
      method: 'PUT',
      body: JSON.stringify({ avanceFisico: n.avanceFisico, diasRetraso: 0 }),
    })
  }
  if (n.etapa) {
    const inicio = new Date()
    inicio.setDate(inicio.getDate() - (n.diasEnEtapa ?? 0))
    await solicitar(`/obras/${creada.id}/expediente/etapas`, {
      method: 'POST',
      body: JSON.stringify({ tipo: n.etapa, fechaInicio: inicio.toISOString().slice(0, 10) }),
    })
  }
}
