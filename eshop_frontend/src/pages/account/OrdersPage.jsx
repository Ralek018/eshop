import { useCallback } from 'react'
import { Link, useSearchParams } from 'react-router'
import { useFetch } from '../../hooks/useFetch.js'
import { getMyOrders } from '../../api/orderApi.js'
import { parsePage } from '../../utils/productListing.js'
import { formatDate, formatPrice } from '../../utils/format.js'
import OrderStatusBadge from '../../components/order/OrderStatusBadge.jsx'
import Pagination from '../../components/common/Pagination.jsx'
import Loading from '../../components/common/Loading.jsx'
import ErrorAlert from '../../components/common/ErrorAlert.jsx'

const PAGE_SIZE = 10

export default function OrdersPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const page = parsePage(searchParams.get('page'))

  const fetchOrders = useCallback(
    signal => getMyOrders({ page: page - 1, size: PAGE_SIZE }, signal),
    [page],
  )
  const { data, error, loading } = useFetch(fetchOrders)

  if (loading) return <Loading />
  if (error) return <ErrorAlert error={error} />

  return (
    <section>
      <h1 className="h3 mb-4">My orders</h1>

      {data.content.length === 0 ? (
        <p className="text-muted">You haven't ordered anything yet. <Link to="/">Start shopping</Link></p>
      ) : (
        <div className="table-responsive">
          <table className="table align-middle">
            <thead>
              <tr>
                <th>Order</th>
                <th>Date</th>
                <th>Status</th>
                <th className="text-end">Total</th>
              </tr>
            </thead>
            <tbody>
              {data.content.map(order => (
                <tr key={order.id}>
                  <td><Link to={`/account/orders/${order.id}`}>#{order.id}</Link></td>
                  <td>{formatDate(order.createdAt)}</td>
                  <td><OrderStatusBadge status={order.status} /></td>
                  <td className="text-end fw-semibold">{formatPrice(order.totalAmount, order.currency)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <Pagination page={page} totalPages={data.totalPages} onPageChange={number => setSearchParams({ page: number })} />
    </section>
  )
}
