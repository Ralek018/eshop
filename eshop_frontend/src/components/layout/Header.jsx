import { Link, NavLink, useNavigate } from 'react-router'
import SearchBar from './SearchBar.jsx'
import { useAuth } from '../../context/AuthContext.jsx'
import { useCart } from '../../context/CartContext.jsx'

export default function Header() {
  const { user, checking, logout } = useAuth()
  const { cart } = useCart()
  const navigate = useNavigate()
  const isAdmin = user?.role === 'ROLE_ADMIN'

  async function handleLogout() {
    await logout()
    navigate('/')
  }

  return (
    <nav className="navbar bg-body border-bottom py-2">
      <div className="container gap-3">
        <Link className="navbar-brand fw-bold me-0" to="/">E-shop</Link>

        <div className="header-search">
          <SearchBar />
        </div>

        {!checking && (
          <div className="d-flex align-items-center gap-3">
            {isAdmin && (
              <NavLink to="/admin/products" className="nav-icon" title="Admin panel">
                <i className="bi bi-speedometer2 fs-5" aria-hidden="true"></i>
                <span className="small d-none d-md-inline">Admin panel</span>
              </NavLink>
            )}

            {user ? (
              <div className="dropdown">
                <button
                  type="button" className="btn btn-link nav-icon p-0 border-0 dropdown-toggle"
                  data-bs-toggle="dropdown" aria-expanded="false"
                >
                  <i className="bi bi-person-circle fs-5" aria-hidden="true"></i>
                  <span className="small d-none d-md-inline">{user.email}</span>
                  {isAdmin && <span className="badge text-bg-dark">Admin</span>}
                </button>

                <ul className="dropdown-menu dropdown-menu-end">
                  <li>
                    <Link className="dropdown-item" to="/account">
                      <i className="bi bi-person me-2" aria-hidden="true"></i>My profile
                    </Link>
                  </li>
                  {!isAdmin && (
                    <li>
                      <Link className="dropdown-item" to="/account/orders">
                        <i className="bi bi-box-seam me-2" aria-hidden="true"></i>My orders
                      </Link>
                    </li>
                  )}
                  <li><hr className="dropdown-divider" /></li>
                  <li>
                    <button type="button" className="dropdown-item" onClick={handleLogout}>
                      <i className="bi bi-box-arrow-right me-2" aria-hidden="true"></i>Log out
                    </button>
                  </li>
                </ul>
              </div>
            ) : (
              <NavLink to="/login" className="nav-icon" aria-label="Log in" title="Log in">
                <i className="bi bi-person fs-5" aria-hidden="true"></i>
              </NavLink>
            )}

            {!isAdmin && (
              <NavLink to="/cart" className="nav-icon" aria-label="Cart" title="Cart">
                <i className="bi bi-cart3 fs-5" aria-hidden="true"></i>
                {cart.count > 0 && (
                  <span className="badge rounded-pill bg-danger-subtle text-danger-emphasis">{cart.count}</span>
                )}
              </NavLink>
            )}
          </div>
        )}
      </div>
    </nav>
  )
}
