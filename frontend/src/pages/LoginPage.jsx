import { useState } from 'react'
import { registrar } from '../api/auth'
import { leerError } from '../api/cliente'
import { useAuth } from '../context/AuthContext'

const VACIO = { nombre: '', username: '', password: '' }

export default function LoginPage() {
  const { iniciarSesion, expirada } = useAuth()
  const [modo, setModo] = useState('login')
  const [form, setForm] = useState(VACIO)
  const [errores, setErrores] = useState({})
  const [mensaje, setMensaje] = useState(expirada ? 'Tu sesión expiró. Vuelve a ingresar.' : '')
  const [exito, setExito] = useState('')
  const [enviando, setEnviando] = useState(false)

  const esRegistro = modo === 'registro'

  const cambiar = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const alternar = () => {
    setModo(esRegistro ? 'login' : 'registro')
    setErrores({})
    setMensaje('')
    setExito('')
  }

  const enviar = async (e) => {
    e.preventDefault()
    setEnviando(true)
    setErrores({})
    setMensaje('')
    setExito('')
    try {
      if (esRegistro) {
        await registrar(form)
        setModo('login')
        setForm({ ...VACIO, username: form.username.toLowerCase() })
        setExito('Cuenta creada. Ahora inicia sesión.')
      } else {
        await iniciarSesion(form.username, form.password)
      }
    } catch (error) {
      const { mensaje: texto, campos } = leerError(error)
      setMensaje(texto)
      setErrores(campos)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="auth">
      <section className="auth__marca">
        <div className="logo" aria-hidden="true">🎓</div>
        <h1>Gestión de Estudiantes</h1>
        <p>Universidad Nacional del Centro del Perú · Desarrollo de Aplicaciones Web</p>
        <ul>
          <li>Autenticación con JWT</li>
          <li>Spring Boot + MySQL</li>
          <li>CRUD completo de estudiantes</li>
        </ul>
      </section>

      <section className="auth__panel">
        <form className="tarjeta auth__form" onSubmit={enviar} noValidate>
          <h2>{esRegistro ? 'Crear cuenta' : 'Iniciar sesión'}</h2>
          <p className="texto-suave">
            {esRegistro ? 'Regístrate para administrar estudiantes.' : 'Ingresa con tu usuario y contraseña.'}
          </p>

          {exito && <div className="alerta alerta--ok">{exito}</div>}
          {mensaje && <div className="alerta alerta--error" role="alert">{mensaje}</div>}

          {esRegistro && (
            <Campo etiqueta="Nombre completo" error={errores.nombre}>
              <input name="nombre" value={form.nombre} onChange={cambiar} autoComplete="name" required />
            </Campo>
          )}
          <Campo etiqueta="Usuario" error={errores.username}>
            <input name="username" value={form.username} onChange={cambiar} autoComplete="username" required />
          </Campo>
          <Campo
            etiqueta="Contraseña"
            error={errores.password}
            ayuda={esRegistro ? 'Mínimo 8 caracteres, con letras y números.' : ''}
          >
            <input
              name="password"
              type="password"
              value={form.password}
              onChange={cambiar}
              autoComplete={esRegistro ? 'new-password' : 'current-password'}
              required
            />
          </Campo>

          <button className="boton boton--primario boton--bloque" disabled={enviando}>
            {enviando ? 'Procesando…' : esRegistro ? 'Registrarme' : 'Ingresar'}
          </button>

          <p className="auth__cambio">
            {esRegistro ? '¿Ya tienes cuenta?' : '¿No tienes cuenta?'}{' '}
            <button type="button" className="enlace" onClick={alternar}>
              {esRegistro ? 'Inicia sesión' : 'Regístrate'}
            </button>
          </p>
        </form>
      </section>
    </div>
  )
}

export function Campo({ etiqueta, error, ayuda, children }) {
  return (
    <label className={`campo${error ? ' campo--error' : ''}`}>
      <span>{etiqueta}</span>
      {children}
      {error ? <small className="campo__error">{error}</small> : ayuda && <small>{ayuda}</small>}
    </label>
  )
}
