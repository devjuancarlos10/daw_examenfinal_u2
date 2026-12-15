import { useAuth } from './context/AuthContext'
import EstudiantesPage from './pages/EstudiantesPage'
import LoginPage from './pages/LoginPage'

export default function App() {
  const { autenticado } = useAuth()
  return autenticado ? <EstudiantesPage /> : <LoginPage />
}
