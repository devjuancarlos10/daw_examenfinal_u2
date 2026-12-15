import { useAuth } from './context/AuthContext'
import LoginPage from './pages/LoginPage'

export default function App() {
  const { autenticado } = useAuth()
  return autenticado ? <main>Sesión iniciada</main> : <LoginPage />
}
