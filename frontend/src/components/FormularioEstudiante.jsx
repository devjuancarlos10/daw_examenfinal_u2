import { useState } from 'react'
import { leerError } from '../api/cliente'
import { Campo } from '../pages/LoginPage'

const CARRERAS = [
  'Ingeniería de Sistemas',
  'Ingeniería Civil',
  'Ingeniería Industrial',
  'Ingeniería Eléctrica',
  'Administración de Empresas',
  'Contabilidad',
  'Economía',
  'Arquitectura',
  'Medicina Humana',
  'Enfermería',
  'Educación',
  'Derecho',
]

const VACIO = { codigo: '', dni: '', nombres: '', apellidos: '', correoElectronico: '', carreraProfesional: '' }

// Validacion en el navegador; el backend vuelve a validar todo.
function validar(f) {
  const e = {}
  if (!/^[0-9A-Za-z]{6,12}$/.test(f.codigo.trim())) e.codigo = 'De 6 a 12 letras o números.'
  if (!/^\d{8}$/.test(f.dni.trim())) e.dni = 'El DNI debe tener 8 dígitos.'
  if (!f.nombres.trim()) e.nombres = 'Ingresa los nombres.'
  if (!f.apellidos.trim()) e.apellidos = 'Ingresa los apellidos.'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(f.correoElectronico.trim())) e.correoElectronico = 'Correo no válido.'
  if (!f.carreraProfesional.trim()) e.carreraProfesional = 'Selecciona la carrera.'
  return e
}

export default function FormularioEstudiante({ inicial, onGuardar, onCancelar }) {
  const [form, setForm] = useState(() => (inicial ? { ...VACIO, ...inicial } : VACIO))
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState('')
  const [guardando, setGuardando] = useState(false)

  const cambiar = (e) => {
    const { name, value } = e.target
    const limpio = name === 'dni' ? value.replace(/\D/g, '').slice(0, 8) : value
    setForm({ ...form, [name]: limpio })
    if (errores[name]) setErrores({ ...errores, [name]: undefined })
  }

  const enviar = async (e) => {
    e.preventDefault()
    const encontrados = validar(form)
    setErrores(encontrados)
    setMensaje('')
    if (Object.keys(encontrados).length) return
    setGuardando(true)
    try {
      const { codigo, dni, nombres, apellidos, correoElectronico, carreraProfesional } = form
      await onGuardar({ codigo, dni, nombres, apellidos, correoElectronico, carreraProfesional })
    } catch (error) {
      const { mensaje: texto, campos } = leerError(error)
      setMensaje(texto)
      setErrores(campos)
      setGuardando(false)
    }
  }

  const carreras = CARRERAS.includes(form.carreraProfesional) || !form.carreraProfesional
    ? CARRERAS
    : [form.carreraProfesional, ...CARRERAS]

  return (
    <form className="formulario" onSubmit={enviar} noValidate>
      {mensaje && <div className="alerta alerta--error" role="alert">{mensaje}</div>}
      <div className="rejilla">
        <Campo etiqueta="Código" error={errores.codigo}>
          <input name="codigo" value={form.codigo} onChange={cambiar} placeholder="2026100015" maxLength={12} autoFocus />
        </Campo>
        <Campo etiqueta="DNI" error={errores.dni}>
          <input name="dni" value={form.dni} onChange={cambiar} placeholder="70451236" inputMode="numeric" />
        </Campo>
        <Campo etiqueta="Nombres" error={errores.nombres}>
          <input name="nombres" value={form.nombres} onChange={cambiar} maxLength={80} />
        </Campo>
        <Campo etiqueta="Apellidos" error={errores.apellidos}>
          <input name="apellidos" value={form.apellidos} onChange={cambiar} maxLength={80} />
        </Campo>
        <Campo etiqueta="Correo electrónico" error={errores.correoElectronico}>
          <input name="correoElectronico" type="email" value={form.correoElectronico} onChange={cambiar} placeholder="nombre@uncp.edu.pe" maxLength={120} />
        </Campo>
        <Campo etiqueta="Carrera profesional" error={errores.carreraProfesional}>
          <select name="carreraProfesional" value={form.carreraProfesional} onChange={cambiar}>
            <option value="">Selecciona…</option>
            {carreras.map((c) => <option key={c}>{c}</option>)}
          </select>
        </Campo>
      </div>
      <div className="formulario__acciones">
        <button type="button" className="boton" onClick={onCancelar} disabled={guardando}>Cancelar</button>
        <button className="boton boton--primario" disabled={guardando}>
          {guardando ? 'Guardando…' : inicial ? 'Guardar cambios' : 'Registrar estudiante'}
        </button>
      </div>
    </form>
  )
}
