import { Navigate, Outlet } from 'react-router'
import { useAuth } from '../../context/AuthContext.jsx'
import Loading from '../common/Loading.jsx'

export default function AdminRoute() {
  const { user, checking } = useAuth()

  if (checking) return <Loading />
  if (!user) return <Navigate to="/login" replace />
  if (user.role !== 'ROLE_ADMIN') return <p className="text-muted">This page is for admins only.</p>

  return <Outlet />
}