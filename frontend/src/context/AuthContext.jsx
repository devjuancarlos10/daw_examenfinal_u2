import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { login as loginApi } from '../api/auth'
import { CLAVE_TOKEN, CLAVE_USUARIO } from '../api/cliente'

const AuthContext = createContext(null)

function leerUsuario() {
  try {
    return JSON.parse(localStorage.getItem(CLAVE_USUARIO))
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem(CLAVE_TOKEN))
  const [usuario, setUsuario] = useState(leerUsuario)
  const [expirada, setExpirada] = useState(false)

  const cerrarSesion = useCallback(() => {
    localStorage.removeItem(CLAVE_TOKEN)
    localStorage.removeItem(CLAVE_USUARIO)
    setToken(null)
    setUsuario(null)
  }, [])

  const iniciarSesion = useCallback(async (username, password) => {
    const datos = await loginApi(username, password)
    localStorage.setItem(CLAVE_TOKEN, datos.token)
    localStorage.setItem(CLAVE_USUARIO, JSON.stringify(datos.usuario))
    setToken(datos.token)
    setUsuario(datos.usuario)
    setExpirada(false)
  }, [])

  // El interceptor de Axios avisa cuando el backend rechaza un token vencido.
  useEffect(() => {
    const alExpirar = () => {
      cerrarSesion()
      setExpirada(true)
    }
    window.addEventListener('sesion-expirada', alExpirar)
    return () => window.removeEventListener('sesion-expirada', alExpirar)
  }, [cerrarSesion])

  const valor = useMemo(
    () => ({ token, usuario, autenticado: Boolean(token), expirada, iniciarSesion, cerrarSesion }),
    [token, usuario, expirada, iniciarSesion, cerrarSesion],
  )
  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext)
}
