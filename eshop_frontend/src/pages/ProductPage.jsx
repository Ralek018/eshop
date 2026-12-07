import { useCallback } from 'react'
import { useParams } from 'react-router'
import { useFetch } from '../hooks/useFetch.js'
import { getCategories, getProduct } from '../api/catalogApi.js'
import { getCategoryPath } from '../utils/categoryTree.js'
import { formatPrice } from '../utils/format.js'
import Breadcrumbs from '../components/common/Breadcrumbs.jsx'
import StockBadge from '../components/product/StockBadge.jsx'
import SpecificationsTable from '../components/product/SpecificationsTable.jsx'
import Loading from '../components/common/Loading.jsx'
import ErrorAlert from '../components/common/ErrorAlert.jsx'
import AddToCart from '../components/product/AddToCart.jsx'

export default function ProductPage() {
  const { id } = useParams()   

  const fetchProduct = useCallback(signal => getProduct(id, signal), [id])
  const { data: product, error, loading } = useFetch(fetchProduct)
  const categories = useFetch(getCategories)   

  if (loading) return <Loading />

  if (error) {
    return error.response?.status === 404
      ? <p className="text-muted">Product not found.</p>
      : <ErrorAlert error={error} />
  }

  const path = categories.data ? getCategoryPath(categories.data, product.categoryId) : []
  const breadcrumbItems = [
    ...path.map(c => ({ label: c.name, to: `/categories/${c.id}` })),
    { label: product.name, to: `/products/${product.id}` },   
  ]

  return (
    <article>
      {categories.data && <Breadcrumbs items={breadcrumbItems} />}

      <div className="row g-4">
        <div className="col-lg-5">
          <div className="product-image">
            {product.imageUrl
              ? <img src={product.imageUrl} alt={product.name} />
              : <span className="text-muted">No image</span>}
          </div>
        </div>

        <div className="col-lg-7">
          <div className="text-muted">{product.manufacturer}</div>
          <h1 className="h3 mb-3">{product.name}</h1>

          <div className="d-flex align-items-center gap-3 mb-4">
            <span className="fs-3 fw-bold">{formatPrice(product.price)}</span>
            <StockBadge quantity={product.stockQuantity} />
          </div>
          
          <AddToCart product={product} />

          {product.description && <p>{product.description}</p>}
        </div>
      </div>

      <SpecificationsTable specifications={product.specifications} />
    </article>
  )
}