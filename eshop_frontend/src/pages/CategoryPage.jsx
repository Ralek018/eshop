import { useCallback } from 'react'
import { useParams, useSearchParams } from 'react-router'
import { useFetch } from '../hooks/useFetch.js'
import { getCategories, getCategoryProducts, getCategoryFilters } from '../api/catalogApi.js'
import { getCategoryPath, getNavigationCategories } from '../utils/categoryTree.js'
import { SORT_OPTIONS, getSortOption, parsePage, buildProductQuery, toggleParam, setPriceRange } from '../utils/productListing.js'
import Breadcrumbs from '../components/common/Breadcrumbs.jsx'
import CategoryChips from '../components/category/CategoryChips.jsx'
import ProductFilters from '../components/category/ProductFilters.jsx'
import ProductCard from '../components/product/ProductCard.jsx'
import Pagination from '../components/common/Pagination.jsx'
import Loading from '../components/common/Loading.jsx'
import ErrorAlert from '../components/common/ErrorAlert.jsx'

const PAGE_SIZE = 12

export default function CategoryPage() {
  const { id } = useParams()
  const categoryId = Number(id)   

  const [searchParams, setSearchParams] = useSearchParams()
  const page = parsePage(searchParams.get('page'))
  const sortOption = getSortOption(searchParams.get('sort'))
  const query = buildProductQuery(searchParams, PAGE_SIZE)

  const categories = useFetch(getCategories)

  const fetchProducts = useCallback(
    signal => getCategoryProducts(categoryId, query, signal),
    [categoryId, query],
  )
  const products = useFetch(fetchProducts)

  const fetchFilters = useCallback(
    signal => getCategoryFilters(categoryId, signal),
    [categoryId],
  )
  const filters = useFetch(fetchFilters)

  function changePage(newPage) {
    const next = new URLSearchParams(searchParams)  
    next.set('page', newPage)
    setSearchParams(next)
    window.scrollTo({ top: 0 })
  }

  function changeSort(event) {
    const next = new URLSearchParams(searchParams)
    next.set('sort', event.target.value)
    next.delete('page')   
    setSearchParams(next)
  }

    function changePrice(min, max) {
    setSearchParams(setPriceRange(searchParams, min, max))
  }

  function toggleFilter(name, value) {
    setSearchParams(toggleParam(searchParams, name, value))
  }

  function clearFilters() {
    const next = new URLSearchParams()   
    if (searchParams.has('sort')) next.set('sort', searchParams.get('sort'))   
    setSearchParams(next)
  }

  const category = categories.data?.find(c => c.id === categoryId)

  if (categories.data && !category) {
    return <p className="text-muted">Category not found.</p>
  }

  const path = category ? getCategoryPath(categories.data, categoryId) : []
  const chips = category ? getNavigationCategories(categories.data, category) : []

  return (
    <section>
      {categories.error && <ErrorAlert error={categories.error} />}

      {category && (
        <>
          <Breadcrumbs items={path.map(c => ({ label: c.name, to: `/categories/${c.id}` }))} />
          <h1 className="h3 mb-3">{category.name}</h1>
          <CategoryChips categories={chips} activeId={categoryId} />
        </>
      )}

      <div className="row g-4">
        <div className="col-lg-3">
          {filters.error && <ErrorAlert error={filters.error} />}
          {filters.data && (
            <ProductFilters
              filters={filters.data}
              searchParams={searchParams}
              onToggle={toggleFilter}
              onPriceChange={changePrice}
              onClear={clearFilters}
            />
          )}
        </div>

        <div className="col-lg-9">
          {products.loading && <Loading />}
          {products.error && <ErrorAlert error={products.error} />}

          {products.data && (
            <>
              <div className="d-flex justify-content-between align-items-center mb-3">
                <span className="text-muted">
                  {products.data.totalElements} {products.data.totalElements === 1 ? 'product' : 'products'}
                </span>

                <select
                  className="form-select w-auto"
                  value={sortOption.value}
                  onChange={changeSort}
                  aria-label="Sort products"
                >
                  {SORT_OPTIONS.map(option => (
                    <option key={option.value} value={option.value}>{option.label}</option>
                  ))}
                </select>
              </div>

              {products.data.content.length === 0 && (
                <p className="text-muted">No products match. Try removing some filters.</p>
              )}

              <div className="row row-cols-1 row-cols-sm-2 row-cols-lg-3 g-4">
                {products.data.content.map(product => (
                  <div className="col" key={product.id}>
                    <ProductCard product={product} />
                  </div>
                ))}
              </div>

              <Pagination page={page} totalPages={products.data.totalPages} onPageChange={changePage} />
            </>
          )}
        </div>
      </div>
    </section>
  )
}