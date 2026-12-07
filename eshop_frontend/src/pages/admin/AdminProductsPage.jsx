import { useCallback, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { useFetch } from '../../hooks/useFetch.js'
import { getCategories } from '../../api/catalogApi.js'
import { getAdminProducts, setProductActive } from '../../api/adminApi.js'
import { parsePage } from '../../utils/productListing.js'
import { formatPrice } from '../../utils/format.js'
import Pagination from '../../components/common/Pagination.jsx'
import Loading from '../../components/common/Loading.jsx'
import ErrorAlert from '../../components/common/ErrorAlert.jsx'

const PAGE_SIZE = 20

export default function AdminProductsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const page = parsePage(searchParams.get('page'))
  const [busyId, setBusyId] = useState(null)          
  const [actionError, setActionError] = useState(null)

  const fetchProducts = useCallback(
    signal => getAdminProducts({ page: page - 1, size: PAGE_SIZE }, signal),
    [page],
  )
  const products = useFetch(fetchProducts)
  const categories = useFetch(getCategories)

  const categoryName = id => categories.data?.find(c => c.id === id)?.name ?? `#${id}`

  async function toggleActive(product) {
    setBusyId(product.id)
    setActionError(null)
    try {
      await setProductActive(product.id, !product.active)
      products.reload()
    } catch (error) {
      setActionError(error)
    } finally {
      setBusyId(null)
    }
  }

  function changePage(newPage) {
    setSearchParams({ page: newPage })
    window.scrollTo({ top: 0 })
  }

  return (
    <section>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h1 className="h3 mb-0">Products</h1>
        <Link to="/admin/products/new" className="btn btn-primary">
          <i className="bi bi-plus-lg me-1" aria-hidden="true"></i>New product
        </Link>
      </div>

      {actionError && <ErrorAlert error={actionError} />}
      {products.loading && <Loading />}
      {products.error && <ErrorAlert error={products.error} />}

      {products.data && (
        <>
          <p className="text-muted">{products.data.totalElements} products</p>

          <div className="table-responsive">
            <table className="table table-hover align-middle">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Category</th>
                  <th className="text-end">Price</th>
                  <th className="text-end">Stock</th>
                  <th>Status</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {products.data.content.map(product => (
                  <tr key={product.id}>
                    <td>
                      <div className="small text-muted">{product.manufacturer}</div>
                      <Link to={`/admin/products/${product.id}`}>{product.name}</Link>
                    </td>
                    <td>{categoryName(product.categoryId)}</td>
                    <td className="text-end">{formatPrice(product.price)}</td>
                    <td className="text-end">{product.stockQuantity}</td>
                    <td>
                      {product.active
                        ? <span className="badge text-bg-success">Active</span>
                        : <span className="badge text-bg-secondary">Inactive</span>}
                    </td>
                    <td className="text-end text-nowrap">
                      <Link to={`/admin/products/${product.id}`} className="btn btn-sm btn-outline-secondary me-2">
                        Edit
                      </Link>
                      <button
                        type="button"
                        className={`btn btn-sm ${product.active ? 'btn-outline-danger' : 'btn-outline-success'}`}
                        disabled={busyId === product.id}
                        onClick={() => toggleActive(product)}
                      >
                        {product.active ? 'Deactivate' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <Pagination page={page} totalPages={products.data.totalPages} onPageChange={changePage} />
        </>
      )}
    </section>
  )
}