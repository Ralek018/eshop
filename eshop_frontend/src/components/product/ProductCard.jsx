import { Link } from 'react-router'
import StockBadge from './StockBadge.jsx'
import { formatPrice } from '../../utils/format.js'

export default function ProductCard({ product }) {
  const { id, name, manufacturer, price, stockQuantity, imageUrl } = product

  return (
    <div className="card h-100 shadow-sm overflow-hidden">
      <Link to={`/products/${id}`} className="product-card-image">
        {imageUrl
          ? <img src={imageUrl} alt={name} loading="lazy" />
          : <span className="text-muted small">No image</span>}
      </Link>

      <div className="card-body d-flex flex-column">
        <div className="text-muted small">{manufacturer}</div>
        <h3 className="h6 card-title">
          <Link to={`/products/${id}`} className="text-decoration-none text-body">{name}</Link>
        </h3>
        <div className="mt-auto d-flex justify-content-between align-items-center">
          <span className="fw-bold">{formatPrice(price)}</span>
          <StockBadge quantity={stockQuantity} />
        </div>
      </div>
    </div>
  )
}