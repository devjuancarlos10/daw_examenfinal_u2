import axios from 'axios'

export const CLAVE_TOKEN = 'daw_token'
export const CLAVE_USUARIO = 'daw_usuario'

const cliente = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8081',
  headers: { 'Content-Type': 'application/json' },
  timeout: 10000,
})

// Adjunta el JWT guardado en LocalStorage a cada peticion.
cliente.interceptors.request.use((config) => {
  const token = localStorage.getItem(CLAVE_TOKEN)
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Si el backend responde 401 con una sesion abierta, el token vencio: se cierra la sesion.
cliente.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    const url = error.config?.url || ''
    const esAuth = url.includes('/login') || url.includes('/register')
    if (error.response?.status === 401 && !esAuth && localStorage.getItem(CLAVE_TOKEN)) {
      localStorage.removeItem(CLAVE_TOKEN)
      localStorage.removeItem(CLAVE_USUARIO)
      window.dispatchEvent(new Event('sesion-expirada'))
    }
    return Promise.reject(error)
  },
)

/** Devuelve un mensaje legible y los errores por campo de una respuesta de error. */
export function leerError(error) {
  if (!error.response) {
    return { mensaje: 'No se pudo conectar con el servidor. ¿Está encendido el backend?', campos: {} }
  }
  const datos = error.response.data || {}
  return { mensaje: datos.message || 'Ocurrió un error inesperado', campos: datos.errores || {} }
}

export default cliente
