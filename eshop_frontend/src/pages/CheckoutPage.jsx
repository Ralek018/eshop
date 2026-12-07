import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { useCart } from '../context/CartContext.jsx'
import { useFetch } from '../hooks/useFetch.js'
import { getAddresses, createAddress } from '../api/accountApi.js'
import { placeOrder } from '../api/orderApi.js'
import { formatPrice } from '../utils/format.js'
import AddressForm from '../components/account/AddressForm.jsx'
import AddressText from '../components/account/AddressText.jsx'
import Loading from '../components/common/Loading.jsx'
import ErrorAlert from '../components/common/ErrorAlert.jsx'

export default function CheckoutPage() {
  const navigate = useNavigate()
  const { cart, loaded, loadError, refresh } = useCart()
  const addresses = useFetch(getAddresses)
  const [chosenId, setChosenId] = useState(null)
  const [placing, setPlacing] = useState(false)
  const [error, setError] = useState(null)

  if (!loaded || addresses.loading) return <Loading />
  if (loadError) return <ErrorAlert error={loadError} />
  if (addresses.error) return <ErrorAlert error={addresses.error} />

  if (cart.lines.length === 0) {
    return <p className="text-muted">Your cart is empty. <Link to="/">Continue shopping</Link></p>
  }

  const list = addresses.data
  const selectedId = chosenId ?? list[0]?.id

  async function addFirstAddress(values) {
    await createAddress(values)
    addresses.reload()
  }

  async function submit() {
    setPlacing(true)
    setError(null)
    try {
      const order = await placeOrder(selectedId)
      navigate(`/account/orders/${order.id}`)
      refresh().catch(() => {})
    } catch (e) {
      setError(e)
      setPlacing(false)
    }
  }

  return (
    <section>
      <h1 className="h3 mb-4">Checkout</h1>
      {error && <ErrorAlert error={error} />}

      <div className="row g-4">
        <div className="col-lg-7">
          <h2 className="h5 mb-3">Shipping address</h2>

          {list.length === 0 ? (
            <div className="card">
              <div className="card-body">
                <p className="small text-muted">You have no saved address yet. Add one to continue.</p>
                <AddressForm onSave={addFirstAddress} />
              </div>
            </div>
          ) : (
            <>
              <div className="list-group">
                {list.map(address => (
                  <label key={address.id} className="list-group-item d-flex gap-3" style={{ cursor: 'pointer' }}>
                    <input
                      type="radio" name="address" className="form-check-input flex-shrink-0 mt-1"
                      checked={address.id === selectedId} onChange={() => setChosenId(address.id)}
                    />
                    <AddressText address={address} />
                  </label>
                ))}
              </div>
              <Link to="/account" className="small d-inline-block mt-2">Manage addresses in your profile</Link>
            </>
          )}
        </div>

        <div className="col-lg-5">
          <div className="card">
            <div className="card-body">
              <h2 className="h5 mb-3">Your order</h2>
              <ul className="list-unstyled small mb-3">
                {cart.lines.map(line => (
                  <li key={line.productId} className="d-flex justify-content-between gap-3 mb-1">
                    <span>{line.quantity} × {line.name}</span>
                    <span className="text-nowrap">{formatPrice(line.totalPerProduct)}</span>
                  </li>
                ))}
              </ul>
              <div className="d-flex justify-content-between fw-bold fs-5 border-top pt-2">
                <span>Total</span>
                <span>{formatPrice(cart.totalAmount, cart.currency)}</span>
              </div>
              <button
                type="button" className="btn btn-primary w-100 mt-3"
                disabled={!selectedId || placing} onClick={submit}
              >
                {placing ? 'Placing order…' : 'Place order'}
              </button>
              <p className="small text-muted mt-2 mb-0">You pay on the next page. Your items are held for 15 minutes.</p>
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
