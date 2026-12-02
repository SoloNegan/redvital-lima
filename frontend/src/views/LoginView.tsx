import { useState } from 'react'
import type { FormEvent } from 'react'
import { Activity, Lock, Mail, MonitorPlay, Loader2 } from 'lucide-react'
import { useData } from '../context/DataContext'

const inputCls =
  'w-full pl-9 pr-3 py-2.5 text-sm text-slate-800 bg-slate-50 border border-slate-200 rounded-lg outline-none focus:border-[#0B3B60] focus:ring-2 focus:ring-[#0B3B60]/10 transition-all placeholder-slate-400'

export default function LoginView() {
  const { iniciarSesion, usarDemo, error, cargando } = useData()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [enviando, setEnviando] = useState(false)

  const enviar = async (e: FormEvent) => {
    e.preventDefault()
    setEnviando(true)
    try {
      await iniciarSesion(email, password)
    } catch {
      /* el mensaje se muestra desde el contexto */
    } finally {
      setEnviando(false)
    }
  }

  const ocupado = enviando || cargando

  return (
    <div className="min-h-screen flex items-center justify-center bg-[#F1F5F9] px-4">
      <div className="w-full max-w-sm">
        <div className="flex items-center gap-3 justify-center mb-6">
          <div className="w-11 h-11 rounded-xl bg-[#0B3B60] flex items-center justify-center">
            <Activity className="w-6 h-6 text-white" />
          </div>
          <div>
            <p className="text-lg font-bold text-[#0B3B60] leading-tight">RedVital Lima</p>
            <p className="text-xs text-slate-500">DataMédica · Monitoreo hospitalario</p>
          </div>
        </div>

        <form onSubmit={enviar} className="bg-white border border-slate-200 rounded-2xl shadow-sm p-6 space-y-4">
          <div>
            <h1 className="text-base font-semibold text-slate-800">Iniciar sesión</h1>
            <p className="text-xs text-slate-500 mt-0.5">Acceso para funcionarios del MINSA y las DIRIS</p>
          </div>

          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-slate-600 uppercase tracking-wide">Correo institucional</span>
            <div className="relative">
              <Mail className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input
                type="email"
                required
                autoComplete="username"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className={inputCls}
                placeholder="nombre@redvital.pe"
              />
            </div>
          </label>

          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-slate-600 uppercase tracking-wide">Contraseña</span>
            <div className="relative">
              <Lock className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
              <input
                type="password"
                required
                autoComplete="current-password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className={inputCls}
                placeholder="••••••••"
              />
            </div>
          </label>

          {error && (
            <p role="alert" className="text-xs text-red-700 bg-red-50 border border-red-200 rounded-lg px-3 py-2">
              {error}
            </p>
          )}

          <button
            type="submit"
            disabled={ocupado}
            className="w-full flex items-center justify-center gap-2 py-2.5 text-sm font-semibold text-white bg-[#0B3B60] rounded-lg hover:bg-[#0d4575] disabled:opacity-60 transition-colors"
          >
            {ocupado && <Loader2 className="w-4 h-4 animate-spin" />}
            Ingresar
          </button>

          <div className="relative py-1">
            <div className="absolute inset-0 flex items-center">
              <span className="w-full border-t border-slate-200" />
            </div>
            <span className="relative block w-fit mx-auto bg-white px-2 text-[10px] uppercase tracking-wide text-slate-400">o</span>
          </div>

          <button
            type="button"
            onClick={usarDemo}
            className="w-full flex items-center justify-center gap-2 py-2.5 text-sm font-medium text-slate-600 bg-white border border-slate-200 rounded-lg hover:bg-slate-50 transition-colors"
          >
            <MonitorPlay className="w-4 h-4" />
            Ver demostración sin conexión
          </button>
        </form>

        <p className="text-[11px] text-slate-400 text-center mt-4">
          Usuarios de prueba en el README del repositorio.
        </p>
      </div>
    </div>
  )
}
