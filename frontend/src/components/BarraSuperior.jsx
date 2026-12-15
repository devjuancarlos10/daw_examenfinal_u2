import { useAuth } from '../context/AuthContext'

export default function BarraSuperior() {
  const { usuario, cerrarSesion } = useAuth()
  const inicial = (usuario?.nombre || usuario?.username || '?').charAt(0).toUpperCase()
  return (
    <header className="barra">
      <div className="barra__marca">
        <span className="logo logo--chico" aria-hidden="true">🎓</span>
        <div>
          <strong>Gestión de Estudiantes</strong>
          <small>UNCP · DAW</small>
        </div>
      </div>
      <div className="barra__usuario">
        <span className="avatar" aria-hidden="true">{inicial}</span>
        <span className="barra__nombre">{usuario?.nombre || usuario?.username}</span>
        <button className="boton boton--fantasma" onClick={cerrarSesion}>Cerrar sesión</button>
      </div>
    </header>
  )
}
