import { useState } from 'react'
import { Link, Navigate } from 'react-router'
import { useAuth } from '../context/AuthContext.jsx'
import { useCart } from '../context/CartContext.jsx'
import { formatPrice } from '../utils/format.js'
import Loading from '../components/common/Loading.jsx'
import ErrorAlert from '../components/common/ErrorAlert.jsx'

export default function CartPage() {
  const { user, checking } = useAuth()
  const { cart, loaded, loadError, updateItem, removeItem, clear } = useCart()
  const [busyId, setBusyId] = useState(null)   
  const [error, setError] = useState(null)

  if (checking) return <Loading />
  if (!user) return <Navigate to="/login" replace />
  if (!loaded) return <Loading />
  if (loadError) return <ErrorAlert error={loadError} />

  async function change(productId, action) {
    setBusyId(productId)
    setError(null)
    try {
      await action()
    } catch (e) {
      setError(e)
    } finally {
      setBusyId(null)
    }
  }

  async function clearAll() {
    if (!window.confirm('Remove everything from your cart?')) return
    await change('all', clear)
  }

  if (cart.lines.length === 0) {
    return (
      <div className="text-center py-5">
        <i className="bi bi-cart3 display-4 text-muted" aria-hidden="true"></i>
        <h1 className="h4 mt-3">Your cart is empty</h1>
        <Link to="/" className="btn btn-primary mt-2">Start shopping</Link>
      </div>
    )
  }

  return (
    <section>
      <h1 className="h3 mb-4">Your cart</h1>
      {error && <ErrorAlert error={error} />}

      <div className="row g-4">
        <div className="col-lg-8">
          <ul className="list-group">
            {cart.lines.map(line => {
              const busy = busyId === line.productId
              return (
                <li key={line.productId} className="list-group-item d-flex flex-wrap align-items-center gap-3 py-3">
                  <Link to={`/products/${line.productId}`} className="cart-thumb flex-shrink-0">
                    {line.imageUrl && <img src={line.imageUrl} alt={line.name} />}
                  </Link>

                  <div className="flex-grow-1">
                    <div className="small text-muted">{line.manufacturer}</div>
                    <Link to={`/products/${line.productId}`} className="text-body text-decoration-none fw-semibold">
                      {line.name}
                    </Link>
                    <div className="small text-muted">{formatPrice(line.unitPrice)} each</div>
                    {!line.available && (
                      <div className="small text-danger">No longer available, please remove it</div>
                    )}
                    {line.available && line.quantity > line.stockQuantity && (
                      <div className="small text-danger">Only {line.stockQuantity} left in stock</div>
                    )}
                  </div>

                  <div className="d-inline-flex align-items-center gap-2">
                    <button
                      type="button" className="btn btn-sm btn-outline-secondary"
                      disabled={busy || line.quantity === 1} aria-label="One less"
                      onClick={() => change(line.productId, () => updateItem(line.productId, line.quantity - 1))}
                    >−</button>
                    <span className="fw-semibold text-center" style={{ minWidth: '2ch' }}>{line.quantity}</span>
                    <button
                      type="button" className="btn btn-sm btn-outline-secondary"
                      disabled={busy} aria-label="One more"
                      onClick={() => change(line.productId, () => updateItem(line.productId, line.quantity + 1))}
                    >+</button>
                  </div>

                  <div className="fw-bold text-end" style={{ minWidth: '6rem' }}>
                    {formatPrice(line.totalPerProduct)}
                  </div>

                  <button
                    type="button" className="btn btn-link text-danger p-0"
                    disabled={busy} aria-label={`Remove ${line.name}`} title="Remove"
                    onClick={() => change(line.productId, () => removeItem(line.productId))}
                  >
                    <i className="bi bi-trash" aria-hidden="true"></i>
                  </button>
                </li>
              )
            })}
          </ul>
        </div>

        <div className="col-lg-4">
          <div className="card">
            <div className="card-body">
              <h2 className="h5 mb-3">Summary</h2>
              <div className="d-flex justify-content-between">
                <span>Items</span>
                <span>{cart.count}</span>
              </div>
              <div className="d-flex justify-content-between fw-bold fs-5 mt-2">
                <span>Total</span>
                <span>{formatPrice(cart.totalAmount, cart.currency)}</span>
              </div>
              <Link to="/checkout" className="btn btn-primary w-100 mt-3">Go to checkout</Link>
              <button
                type="button" className="btn btn-outline-danger w-100 mt-2"
                disabled={busyId !== null} onClick={clearAll}
              >
                Clear cart
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}