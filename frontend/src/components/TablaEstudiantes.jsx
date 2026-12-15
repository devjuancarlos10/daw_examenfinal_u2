export default function TablaEstudiantes({ estudiantes, cargando, onEditar, onEliminar }) {
  if (cargando) {
    return <div className="vacio">Cargando estudiantes…</div>
  }
  if (estudiantes.length === 0) {
    return <div className="vacio">No hay estudiantes que coincidan con la búsqueda.</div>
  }
  return (
    <div className="tabla-contenedor">
      <table className="tabla">
        <thead>
          <tr>
            <th>Código</th>
            <th>DNI</th>
            <th>Apellidos y nombres</th>
            <th>Correo electrónico</th>
            <th>Carrera profesional</th>
            <th className="tabla__acciones">Acciones</th>
          </tr>
        </thead>
        <tbody>
          {estudiantes.map((e) => (
            <tr key={e.id}>
              <td data-label="Código"><span className="chip">{e.codigo}</span></td>
              <td data-label="DNI">{e.dni}</td>
              <td data-label="Estudiante" className="tabla__nombre">{e.apellidos}, {e.nombres}</td>
              <td data-label="Correo"><a href={`mailto:${e.correoElectronico}`}>{e.correoElectronico}</a></td>
              <td data-label="Carrera">{e.carreraProfesional}</td>
              <td className="tabla__acciones">
                <button className="boton boton--chico" onClick={() => onEditar(e)}>Editar</button>
                <button className="boton boton--chico boton--peligro" onClick={() => onEliminar(e)}>Eliminar</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
