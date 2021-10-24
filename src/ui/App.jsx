import React, { useEffect, useState } from 'react'

function useSesiones() {
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let alive = true
    ;(async () => {
      setLoading(true)
      try {
        const res = await fetch('/api/sesiones')
        if (!res.ok) throw new Error(`GET /api/sesiones -> ${res.status}`)
        const json = await res.json()
        if (alive) setData(json)
      } catch (e) {
        if (alive) setError(e.message)
      } finally {
        if (alive) setLoading(false)
      }
    })()
    return () => { alive = false }
  }, [])

  return { data, loading, error }
}

function SesionCard({ s, selected, onSelect }) {
  return (
    <button
      onClick={() => onSelect(s)}
      className={`w-full text-left p-4 rounded-2xl border transition
        ${selected?.id === s.id ? 'border-indigo-500 ring-2 ring-indigo-200' : 'border-slate-200 hover:border-slate-400'}
        bg-white shadow-sm`}
    >
      <div className="flex items-center justify-between">
        <div>
          <div className="font-semibold">Sala {s.salaId}</div>
          <div className="text-sm text-slate-600">PeliculaId: {s.peliculaId}</div>
        </div>
        <div className="text-right">
          <div className="font-mono">{String(s.fechaHora).replace('T',' ')}</div>
          <div className="text-sm text-slate-600">Precio base: {Number(s.precioBase).toFixed(2)} €</div>
        </div>
      </div>
    </button>
  )
}

function CompraForm({ sesion }) {
  const [clienteId, setClienteId] = useState('')
  const [cantidad, setCantidad] = useState(2)
  const [status, setStatus] = useState(null)
  const [entradas, setEntradas] = useState([])

  const comprar = async (e) => {
    e.preventDefault()
    setStatus('loading')
    setEntradas([])
    try {
      const res = await fetch('/api/compra/bloque', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          sesionId: sesion.id,
          clienteId: Number(clienteId),
          cantidad: Number(cantidad),
        })
      })
      if (res.status === 409) {
        const msg = await res.text()
        throw new Error(msg || 'Conflicto (409)')
      }
      if (!res.ok) throw new Error(`POST /api/compra/bloque -> ${res.status}`)
      const json = await res.json()
      setEntradas(json)
      setStatus('ok')
    } catch (err) {
      setStatus(`error:${err.message}`)
    }
  }

  return (
    <form onSubmit={comprar} className="space-y-3 p-4 rounded-2xl bg-white border border-slate-200 shadow-sm">
      <h3 className="text-lg font-semibold">Comprar bloque contiguo</h3>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
        <label className="block">
          <span className="text-sm text-slate-700">Cliente ID</span>
          <input
            required
            type="number"
            min="1"
            value={clienteId}
            onChange={(e)=>setClienteId(e.target.value)}
            className="mt-1 w-full rounded-xl border-slate-300 focus:ring-2 focus:ring-indigo-200 focus:border-indigo-400"
            placeholder="Ej: 1"
          />
        </label>
        <label className="block">
          <span className="text-sm text-slate-700">Cantidad</span>
          <input
            required
            type="number"
            min="1" max="10"
            value={cantidad}
            onChange={(e)=>setCantidad(e.target.value)}
            className="mt-1 w-full rounded-xl border-slate-300 focus:ring-2 focus:ring-indigo-200 focus:border-indigo-400"
          />
        </label>
        <div className="flex items-end">
          <button
            disabled={!sesion || !clienteId || Number(cantidad) < 1 || status === 'loading'}
            className="w-full md:w-auto px-4 py-2 rounded-xl bg-indigo-600 text-white font-medium hover:bg-indigo-700 disabled:opacity-50"
          >
            {status === 'loading' ? 'Procesando…' : 'Comprar'}
          </button>
        </div>
      </div>

      {status?.startsWith('error:') && (
        <div className="p-3 rounded-lg bg-rose-50 text-rose-700 border border-rose-200">
          {status.replace('error:','')}
        </div>
      )}
      {status === 'ok' && (
        <div className="p-3 rounded-lg bg-emerald-50 text-emerald-800 border border-emerald-200">
          ¡Compra OK! Entradas:
          <ul className="list-disc ml-6">
            {entradas.map((e) => (
              <li key={e.id ?? `${e.sesionId}-${e.fila}-${e.columna}`}>
                Fila {e.fila}, Butaca {e.columna} — {Number(e.precio).toFixed(2)} €
              </li>
            ))}
          </ul>
        </div>
      )}
    </form>
  )
}

export default function App() {
  const { data: sesiones, loading, error } = useSesiones()
  const [selected, setSelected] = useState(null)

  return (
    <div className="max-w-5xl mx-auto p-6 space-y-6">
      <header className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">🎬 Cine Hex — Reservas</h1>
        <span className="text-sm text-slate-500">Backend: <code>localhost:8080</code></span>
      </header>

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Sesiones</h2>

        {loading && <div className="animate-pulse text-slate-500">Cargando sesiones…</div>}
        {error && <div className="p-3 rounded-lg bg-rose-50 text-rose-700 border border-rose-200">{String(error)}</div>}

        <div className="grid sm:grid-cols-2 gap-3">
          {sesiones.map(s => (
            <SesionCard key={s.id} s={s} selected={selected} onSelect={setSelected} />
          ))}
        </div>

        {!loading && sesiones.length === 0 && (
          <div className="text-slate-500">No hay sesiones. Crea alguna con el endpoint <code>POST /api/sesiones</code>.</div>
        )}
      </section>

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Compra</h2>
        {!selected ? (
          <div className="p-4 rounded-2xl border border-slate-200 bg-white text-slate-600">
            Selecciona una sesión para comprar.
          </div>
        ) : (
          <CompraForm sesion={selected} />
        )}
      </section>

      <footer className="pt-6 text-sm text-slate-500">
        Tip: si recibes <code>409 Solape</code>, ya existe una sesión a esa misma hora en la sala.  
        Y si ves <code>Saldo</code>, el cliente no tiene saldo suficiente.
      </footer>
    </div>
  )
}
