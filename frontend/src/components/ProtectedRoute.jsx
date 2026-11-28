import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute({ role, children }) {
  const { token, user } = useAuth()

  if (!token) return <Navigate to="/login" replace />

  if (role && user?.role !== role && user?.role !== 'ADMIN') {
    return <Navigate to="/dashboard" replace />
  }

  return children ? children : <Outlet />
}
