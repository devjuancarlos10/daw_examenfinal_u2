import cliente from './cliente'

export const listarEstudiantes = (q) =>
  cliente.get('/students', { params: q ? { q } : {} }).then((r) => r.data)

export const crearEstudiante = (datos) => cliente.post('/students', datos).then((r) => r.data)

export const actualizarEstudiante = (id, datos) =>
  cliente.put(`/students/${id}`, datos).then((r) => r.data)

export const eliminarEstudiante = (id) => cliente.delete(`/students/${id}`)
