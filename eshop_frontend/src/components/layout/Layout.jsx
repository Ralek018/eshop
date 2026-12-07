import { Outlet } from 'react-router'
import Header from './Header.jsx'
import Footer from './Footer.jsx'
import { useAuth } from '../../context/AuthContext.jsx'

export default function Layout() {
  const { authError } = useAuth()

  return (
    <div className="d-flex flex-column min-vh-100">
      <Header />
      <main className="container flex-grow-1 py-4">
        {authError && (
          <div className="alert alert-warning">We couldn't reach the server. Please refresh the page in a moment.</div>
        )}
        <Outlet />
      </main>
      <Footer />
    </div>
  )
}