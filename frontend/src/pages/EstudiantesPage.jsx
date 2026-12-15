import { useCallback, useEffect, useState } from 'react'
import { actualizarEstudiante, crearEstudiante, eliminarEstudiante, listarEstudiantes } from '../api/estudiantes'
import { leerError } from '../api/cliente'
import Avisos from '../components/Avisos'
import BarraSuperior from '../components/BarraSuperior'
import FormularioEstudiante from '../components/FormularioEstudiante'
import Modal from '../components/Modal'
import TablaEstudiantes from '../components/TablaEstudiantes'

export default function EstudiantesPage() {
  const [estudiantes, setEstudiantes] = useState([])
  const [busqueda, setBusqueda] = useState('')
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  // null = cerrado, {} = nuevo, {id,...} = edicion
  const [editando, setEditando] = useState(null)
  const [porEliminar, setPorEliminar] = useState(null)
  const [eliminando, setEliminando] = useState(false)
  const [avisos, setAvisos] = useState([])

  const cerrarAviso = useCallback((id) => setAvisos((lista) => lista.filter((a) => a.id !== id)), [])
  const avisar = useCallback((texto, tipo = 'ok') => {
    const id = Date.now() + Math.random()
    setAvisos((lista) => [...lista, { id, texto, tipo }])
    setTimeout(() => cerrarAviso(id), 4000)
  }, [cerrarAviso])

  const cargar = useCallback(async (q) => {
    setCargando(true)
    setError('')
    try {
      setEstudiantes(await listarEstudiantes(q))
    } catch (e) {
      setError(leerError(e).mensaje)
    } finally {
      setCargando(false)
    }
  }, [])

  // Busca al dejar de escribir (300 ms) para no saturar el backend.
  useEffect(() => {
    const t = setTimeout(() => cargar(busqueda.trim()), 300)
    return () => clearTimeout(t)
  }, [busqueda, cargar])

  const guardar = async (datos) => {
    if (editando?.id) {
      await actualizarEstudiante(editando.id, datos)
      avisar('Estudiante actualizado correctamente')
    } else {
      await crearEstudiante(datos)
      avisar('Estudiante registrado correctamente')
    }
    setEditando(null)
    await cargar(busqueda.trim())
  }

  const confirmarEliminacion = async () => {
    setEliminando(true)
    try {
      await eliminarEstudiante(porEliminar.id)
      avisar(`Se eliminó a ${porEliminar.nombres} ${porEliminar.apellidos}`)
      setPorEliminar(null)
      await cargar(busqueda.trim())
    } catch (e) {
      avisar(leerError(e).mensaje, 'error')
    } finally {
      setEliminando(false)
    }
  }

  return (
    <>
      <BarraSuperior />
      <main className="contenido">
        <div className="encabezado">
          <div>
            <h1>Estudiantes</h1>
            <p className="texto-suave">{estudiantes.length} registro(s)</p>
          </div>
          <button className="boton boton--primario" onClick={() => setEditando({})}>+ Nuevo estudiante</button>
        </div>

        <div className="tarjeta">
          <div className="herramientas">
            <input
              type="search"
              className="buscador"
              placeholder="Buscar por código, DNI, nombre o carrera…"
              value={busqueda}
              onChange={(e) => setBusqueda(e.target.value)}
              aria-label="Buscar estudiantes"
            />
          </div>
          {error && <div className="alerta alerta--error">{error}</div>}
          <TablaEstudiantes estudiantes={estudiantes} cargando={cargando} onEditar={setEditando} onEliminar={setPorEliminar} />
        </div>
      </main>

      {editando && (
        <Modal titulo={editando.id ? 'Editar estudiante' : 'Registrar estudiante'} onCerrar={() => setEditando(null)} ancho="ancho">
          <FormularioEstudiante inicial={editando.id ? editando : null} onGuardar={guardar} onCancelar={() => setEditando(null)} />
        </Modal>
      )}

      {porEliminar && (
        <Modal titulo="Eliminar estudiante" onCerrar={() => !eliminando && setPorEliminar(null)}>
          <p className="confirmacion">
            ¿Seguro que deseas eliminar a <strong>{porEliminar.nombres} {porEliminar.apellidos}</strong>{' '}
            (código {porEliminar.codigo})? Esta acción no se puede deshacer.
          </p>
          <div className="formulario__acciones">
            <button className="boton" onClick={() => setPorEliminar(null)} disabled={eliminando}>Cancelar</button>
            <button className="boton boton--peligro-solido" onClick={confirmarEliminacion} disabled={eliminando}>
              {eliminando ? 'Eliminando…' : 'Sí, eliminar'}
            </button>
          </div>
        </Modal>
      )}

      <Avisos avisos={avisos} onCerrar={cerrarAviso} />
    </>
  )
}
