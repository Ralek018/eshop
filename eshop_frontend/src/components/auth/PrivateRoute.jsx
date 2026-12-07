import { Navigate, Outlet } from 'react-router'
import { useAuth } from '../../context/AuthContext.jsx'
import Loading from '../common/Loading.jsx'

export default function PrivateRoute({ role }) {
  const { user, checking } = useAuth()

  if (checking) return <Loading />
  if (!user) return <Navigate to="/login" replace />
  if (role && user.role !== role) return <p className="text-muted">This page isn't available for your account.</p>

  return <Outlet />
}
