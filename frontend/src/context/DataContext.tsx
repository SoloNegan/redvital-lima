import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import * as local from '../data'
import type { Alert, Hospital, Obra } from '../data'
import * as api from '../services/api'

/** 'api' = datos del backend Spring Boot · 'demo' = datos locales del prototipo */
export type Fuente = 'api' | 'demo'

interface DataContextValue {
  fuente: Fuente | null
  usuario: api.UsuarioApi | null
  hospitals: Hospital[]
  obras: Obra[]
  alerts: Alert[]
  recomendaciones: api.Recomendacion[]
  cargando: boolean
  error: string | null
  iniciarSesion: (email: string, password: string) => Promise<void>
  usarDemo: () => void
  cerrarSesion: () => void
  recargar: () => Promise<void>
  revisarAlerta: (id: string) => Promise<void>
  registrarObra: (obra: api.NuevaObra) => Promise<void>
}

/** Recomendaciones del prototipo para el modo demostración. */
const RECOMENDACIONES_DEMO: api.Recomendacion[] = [
  {
    id: 'rec-1',
    hospitalId: 'sjl',
    hospitalName: 'Hospital San Juan de Lurigancho',
    reason: 'Retraso de 145 días afecta a más de 412,000 habitantes potenciales',
    action: 'Priorizar intervención y notificar a Gerente DIRIS Lima Este',
    priority: 'URGENTE',
  },
  {
    id: 'rec-2',
    hospitalId: 'loayza',
    hospitalName: 'Hospital Arzobispo Loayza',
    reason: 'Adenda legal detenida 45 días en OGA-MINSA bloquea todo el expediente',
    action: 'Escalar a Director General MINSA para destrabe administrativo',
    priority: 'URGENTE',
  },
  {
    id: 'rec-3',
    hospitalId: 'auxiliadora',
    hospitalName: 'Hospital María Auxiliadora',
    reason: 'Segunda licitación declarada desierta. Riesgo de pérdida de presupuesto asignado',
    action: 'Revisar bases de licitación y convocar proceso simplificado',
    priority: 'ALTO',
  },
]

const DataContext = createContext<DataContextValue | null>(null)

export function DataProvider({ children }: { children: ReactNode }) {
  // VITE_DEMO=true (GitHub Pages) abre directo en modo demostración, sin backend
  const [fuente, setFuente] = useState<Fuente | null>(import.meta.env.VITE_DEMO === 'true' ? 'demo' : null)
  const [usuario, setUsuario] = useState<api.UsuarioApi | null>(null)
  const [hospitals, setHospitals] = useState<Hospital[]>(local.hospitals)
  const [obras, setObras] = useState<Obra[]>(local.obras)
  const [alerts, setAlerts] = useState<Alert[]>(local.alerts)
  const [recomendaciones, setRecomendaciones] = useState<api.Recomendacion[]>(RECOMENDACIONES_DEMO)
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const recargar = useCallback(async () => {
    setCargando(true)
    setError(null)
    try {
      const datos = await api.cargarTodo()
      setHospitals(datos.hospitals)
      setObras(datos.obras)
      setAlerts(datos.alerts)
      setRecomendaciones(datos.recomendaciones)
      setFuente('api')
    } catch (e) {
      setError(e instanceof Error ? e.message : 'No se pudo conectar con la API')
      throw e
    } finally {
      setCargando(false)
    }
  }, [])

  // Si ya hay un token guardado en la pestaña, se intenta continuar la sesión.
  useEffect(() => {
    if (api.tieneSesion()) {
      recargar().catch(() => setFuente(null))
    }
  }, [recargar])

  const iniciarSesion = useCallback(
    async (email: string, password: string) => {
      setError(null)
      try {
        setUsuario(await api.iniciarSesion(email, password))
      } catch (e) {
        const mensaje =
          e instanceof api.ApiError && e.status < 500
            ? e.status === 401
              ? 'Correo o contraseña incorrectos'
              : e.message
            : 'No se pudo conectar con el servidor. ¿Está encendido el backend?'
        setError(mensaje)
        throw e
      }
      await recargar()
    },
    [recargar],
  )

  const usarDemo = useCallback(() => {
    setHospitals(local.hospitals)
    setObras(local.obras)
    setAlerts(local.alerts)
    setRecomendaciones(RECOMENDACIONES_DEMO)
    setError(null)
    setFuente('demo')
  }, [])

  const cerrarSesion = useCallback(() => {
    api.cerrarSesion()
    setUsuario(null)
    setFuente(null)
  }, [])

  const revisarAlerta = useCallback(
    async (id: string) => {
      if (fuente === 'api') {
        await api.marcarAlertaRevisada(id)
      }
      setAlerts((actuales) => actuales.map((a) => (a.id === id ? { ...a, pending: false } : a)))
    },
    [fuente],
  )

  const registrarObra = useCallback(
    async (nueva: api.NuevaObra) => {
      if (fuente === 'api') {
        await api.registrarObra(nueva)
        await recargar()
        return
      }
      const hospital = hospitals.find((h) => h.id === nueva.hospitalId)
      const obraLocal: Obra = {
        id: `obra-${Date.now()}`,
        cui: nueva.cui,
        hospital: hospital?.name ?? nueva.hospitalId,
        hospitalId: nueva.hospitalId,
        district: hospital?.district ?? '—',
        type: nueva.tipo,
        progress: nueva.avanceFisico,
        daysDelay: 0,
        estimatedDate: nueva.fechaFinEstimada.split('-').reverse().join('/'),
        currentDate: nueva.fechaFinEstimada.split('-').reverse().join('/'),
        budgetAssigned: nueva.montoAsignado,
        budgetExecuted: nueva.montoEjecutado,
        contractor: nueva.contratista,
        status: 'En Ejecución',
        supervisor: nueva.supervisor || '—',
      }
      setObras((actuales) => [obraLocal, ...actuales])
    },
    [fuente, hospitals, recargar],
  )

  const valor = useMemo<DataContextValue>(
    () => ({
      fuente,
      usuario,
      hospitals,
      obras,
      alerts,
      recomendaciones,
      cargando,
      error,
      iniciarSesion,
      usarDemo,
      cerrarSesion,
      recargar,
      revisarAlerta,
      registrarObra,
    }),
    [fuente, usuario, hospitals, obras, alerts, recomendaciones, cargando, error, iniciarSesion, usarDemo, cerrarSesion, recargar, revisarAlerta, registrarObra],
  )

  return <DataContext.Provider value={valor}>{children}</DataContext.Provider>
}

export function useData(): DataContextValue {
  const ctx = useContext(DataContext)
  if (!ctx) throw new Error('useData debe usarse dentro de <DataProvider>')
  return ctx
}
