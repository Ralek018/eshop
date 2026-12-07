import { useState } from 'react'
import { Link } from 'react-router'
import { useAuth } from '../../context/AuthContext.jsx'
import { useCart } from '../../context/CartContext.jsx'

export default function AddToCart({ product }) {
  const { user } = useAuth()
  const { addItem } = useCart()
  const [quantity, setQuantity] = useState(1)
  const [busy, setBusy] = useState(false)
  const [status, setStatus] = useState(null)   

  if (user?.role === 'ROLE_ADMIN') {
    return (
      <Link to={`/admin/products/${product.id}`} className="btn btn-outline-secondary mb-4">
        <i className="bi bi-pencil me-1" aria-hidden="true"></i>Edit product
      </Link>
    )
  }

  if (product.stockQuantity === 0) {
    return <button type="button" className="btn btn-secondary mb-4" disabled>Out of stock</button>
  }

  if (!user) {
    return <Link to="/login" className="btn btn-primary mb-4">Log in to buy</Link>
  }

  async function handleAdd() {
    setBusy(true)
    setStatus(null)
    try {
      await addItem(product.id, quantity)
      setStatus({ type: 'success', text: 'Added to cart.' })
    } catch (error) {
      setStatus({ type: 'danger', text: error.response?.data?.detail ?? 'Could not add to cart.' })
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="mb-4">
      <div className="d-flex gap-2">
        <input
          type="number" min="1" max={product.stockQuantity}
          className="form-control" style={{ width: '5.5rem' }} aria-label="Quantity"
          value={quantity}
          onChange={e => setQuantity(Math.max(1, Number(e.target.value) || 1))}
        />
        <button type="button" className="btn btn-primary" onClick={handleAdd} disabled={busy}>
          <i className="bi bi-cart-plus me-1" aria-hidden="true"></i>
          {busy ? 'Adding…' : 'Add to cart'}
        </button>
      </div>

      {status && (
        <div className={`small mt-2 text-${status.type}`}>
          {status.text} {status.type === 'success' && <Link to="/cart">Go to cart</Link>}
        </div>
      )}
    </div>
  )
}