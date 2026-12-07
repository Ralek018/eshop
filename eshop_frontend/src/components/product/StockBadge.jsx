const LOW_STOCK = 5

export default function StockBadge({ quantity }) {
  if (quantity <= 0) return <span className="badge text-bg-secondary">Out of stock</span>
  if (quantity <= LOW_STOCK) return <span className="badge text-bg-warning">Only {quantity} left</span>
  return <span className="badge text-bg-success">In stock</span>
}