export const SORT_OPTIONS = [
  { value: 'newest', label: 'Newest', api: 'createdAt,desc' },
  { value: 'price-asc', label: 'Price: low to high', api: 'price,asc' },
  { value: 'price-desc', label: 'Price: high to low', api: 'price,desc' },
  { value: 'name-asc', label: 'Name: A to Z', api: 'name,asc' },
]

export function getSortOption(value) {
  return SORT_OPTIONS.find(option => option.value === value) ?? SORT_OPTIONS[0]
}

export function parsePage(value) {
  const page = Number(value)
  return Number.isInteger(page) && page >= 1 ? page : 1
}

export function buildProductQuery(searchParams, pageSize) {
  const query = new URLSearchParams(searchParams)            
  query.set('page', parsePage(searchParams.get('page')) - 1)  
  query.set('size', pageSize)
  query.set('sort', getSortOption(searchParams.get('sort')).api)
  return query.toString()  
}

export function toggleParam(searchParams, name, value) {
  const next = new URLSearchParams(searchParams)
  if (next.getAll(name).includes(value)) {
    next.delete(name, value)   
  } else {
    next.append(name, value)   
  }
  next.delete('page')          
  return next
}

export function setPriceRange(searchParams, min, max) {
  const next = new URLSearchParams(searchParams)
  if (min) next.set('minPrice', min)
  else next.delete('minPrice')
  if (max) next.set('maxPrice', max)
  else next.delete('maxPrice')
  next.delete('page')   
  return next
}