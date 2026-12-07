import { useCallback, useState } from 'react'
import { Link, useParams } from 'react-router'
import { useFetch } from '../../hooks/useFetch.js'
import { getMyOrder, payOrder, cancelOrder } from '../../api/orderApi.js'
import { formatDate, formatPrice } from '../../utils/format.js'
import OrderStatusBadge from '../../components/order/OrderStatusBadge.jsx'
import AddressText from '../../components/account/AddressText.jsx'
import Loading from '../../components/common/Loading.jsx'
import ErrorAlert from '../../components/common/ErrorAlert.jsx'

export default function OrderPage() {
  const { id } = useParams()
  const fetchOrder = useCallback(signal => getMyOrder(id, signal), [id])
  const { data: order, error, loading, reload } = useFetch(fetchOrder)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState(null)

  if (loading) return <Loading />
  if (error) return <ErrorAlert error={error} />

  async function run(action, successText) {
    setBusy(true)
    setMessage(null)
    try {
      await action()
      setMessage({ type: 'success', text: successText })
    } catch (e) {
      setMessage({ type: 'danger', text: e.response?.data?.detail ?? 'Something went wrong. Please try again.' })
    } finally {
      setBusy(false)
      reload()
    }
  }

  function pay() {
    run(() => payOrder(order.id), 'Payment successful. Thank you for your order!')
  }

  function cancel() {
    if (window.confirm('Cancel this order?')) run(() => cancelOrder(order.id), 'Your order was cancelled.')
  }

  return (
    <section>
      <Link to="/account/orders" className="small">&larr; My orders</Link>

      <div className="d-flex flex-wrap align-items-center gap-3 mt-2 mb-4">
        <h1 className="h3 mb-0">Order #{order.id}</h1>
        <OrderStatusBadge status={order.status} />
        <span className="small text-muted">{formatDate(order.createdAt)}</span>
      </div>

      {message && <div className={`alert alert-${message.type}`}>{message.text}</div>}

      {order.status === 'PENDING_PAYMENT' && (
        <div className="card border-warning mb-4">
          <div className="card-body d-flex flex-wrap align-items-center gap-3">
            <div className="flex-grow-1">
              <div className="fw-semibold">Waiting for payment</div>
              <div className="small text-muted">
                Your items are reserved until {formatDate(order.reservationExpiresAt)}.
                After that the order is cancelled automatically.
              </div>
              <div className="small text-muted">
                Demo payment: no real money moves, and about 1 in 5 payments is declined on purpose.
              </div>
            </div>
            <button type="button" className="btn btn-success" disabled={busy} onClick={pay}>
              {busy ? 'Working…' : `Pay ${formatPrice(order.totalAmount, order.currency)}`}
            </button>
            <button type="button" className="btn btn-outline-danger" disabled={busy} onClick={cancel}>
              Cancel order
            </button>
          </div>
        </div>
      )}

      <div className="row g-4">
        <div className="col-lg-8">
          <ul className="list-group">
            {order.lines.map(line => (
              <li key={line.productId} className="list-group-item d-flex align-items-center gap-3">
                <div className="flex-grow-1">
                  <div className="small text-muted">{line.manufacturer}</div>
                  <Link to={`/products/${line.productId}`} className="text-body text-decoration-none fw-semibold">
                    {line.productName}
                  </Link>
                  <div className="small text-muted">
                    {line.quantity} × {formatPrice(line.unitPrice, order.currency)}
                  </div>
                </div>
                <div className="fw-bold">{formatPrice(line.lineTotal, order.currency)}</div>
              </li>
            ))}
            <li className="list-group-item d-flex justify-content-between fw-bold fs-5">
              <span>Total</span>
              <span>{formatPrice(order.totalAmount, order.currency)}</span>
            </li>
          </ul>
        </div>

        <div className="col-lg-4">
          <div className="card">
            <div className="card-body">
              <h2 className="h6 text-muted text-uppercase mb-2">Shipping to</h2>
              <AddressText address={order.shippingAddress} />
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
