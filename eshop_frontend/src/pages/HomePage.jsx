import { useFetch } from '../hooks/useFetch.js'
import { getCategories, getProducts } from '../api/catalogApi.js'
import { buildCategoryTree } from '../utils/categoryTree.js'
import CategoryMenu from '../components/category/CategoryMenu.jsx'
import ProductCard from '../components/product/ProductCard.jsx'
import Loading from '../components/common/Loading.jsx'
import ErrorAlert from '../components/common/ErrorAlert.jsx'

const fetchNewestProducts = signal => getProducts({ size: 9, sort: 'createdAt,desc' }, signal)

export default function HomePage() {
  const categories = useFetch(getCategories)
  const products = useFetch(fetchNewestProducts)

  return (
    <div className="row g-4">
      <aside className="col-lg-3">
        {categories.loading && <Loading />}
        {categories.error && <ErrorAlert error={categories.error} />}
        {categories.data && <CategoryMenu categories={buildCategoryTree(categories.data)} />}
      </aside>

      <section className="col-lg-9">
        <h2 className="h4 mb-3">New arrivals</h2>
        {products.loading && <Loading />}
        {products.error && <ErrorAlert error={products.error} />}
        {products.data && products.data.content.length === 0 && (
          <p className="text-muted">No products yet.</p>
        )}
        {products.data && (
          <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 g-4">
            {products.data.content.map(product => (
              <div className="col" key={product.id}>
                <ProductCard product={product} />
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}
