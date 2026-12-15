import cliente from './cliente'

export const login = (username, password) =>
  cliente.post('/login', { username, password }).then((r) => r.data)

export const registrar = (datos) => cliente.post('/register', datos).then((r) => r.data)
