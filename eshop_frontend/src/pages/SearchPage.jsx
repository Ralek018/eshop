import { useCallback } from 'react'
import { useSearchParams } from 'react-router'
import { useFetch } from '../hooks/useFetch.js'
import { searchProducts } from '../api/catalogApi.js'
import { parsePage } from '../utils/productListing.js'
import ProductCard from '../components/product/ProductCard.jsx'
import Pagination from '../components/common/Pagination.jsx'
import Loading from '../components/common/Loading.jsx'
import ErrorAlert from '../components/common/ErrorAlert.jsx'

const PAGE_SIZE = 12

export default function SearchPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const q = (searchParams.get('q') ?? '').trim()
  const page = parsePage(searchParams.get('page'))

  const fetchResults = useCallback(
    signal => searchProducts(q, { page: page - 1, size: PAGE_SIZE }, signal),
    [q, page],
  )
  const results = useFetch(fetchResults)

  function changePage(newPage) {
    const next = new URLSearchParams(searchParams)
    next.set('page', newPage)
    setSearchParams(next)
    window.scrollTo({ top: 0 })
  }

  return (
    <section>
      <h1 className="h3 mb-3">Results for “{q}”</h1>

      {results.loading && <Loading />}
      {results.error && <ErrorAlert error={results.error} />}

      {results.data && (
        <>
          <p className="text-muted">
            {results.data.totalElements} {results.data.totalElements === 1 ? 'product' : 'products'}
          </p>

          {results.data.content.length === 0 && (
            <p className="text-muted">No products match “{q}”.</p>
          )}

          <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-4 g-4">
            {results.data.content.map(product => (
              <div className="col" key={product.id}>
                <ProductCard product={product} />
              </div>
            ))}
          </div>

          <Pagination page={page} totalPages={results.data.totalPages} onPageChange={changePage} />
        </>
      )}
    </section>
  )
}