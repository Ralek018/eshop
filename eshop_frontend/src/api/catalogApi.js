import client from './client.js'

export async function getCategories(signal) {
  const { data } = await client.get('/categories', { signal })
  return data 
}

export async function getProducts({ page = 0, size = 9, sort = 'createdAt,desc' } = {}, signal) {
  const { data } = await client.get('/products', { params: { page, size, sort }, signal })
  return data 
}

export async function getProduct(productId, signal) {
  const { data } = await client.get(`/products/${productId}`, { signal })
  return data 
}

export async function getCategoryProducts(categoryId, query, signal) {
  const { data } = await client.get(`/categories/${categoryId}/products?${query}`, { signal })
  return data 
}

export async function getCategoryFilters(categoryId, signal) {
  const { data } = await client.get(`/categories/${categoryId}/filters`, { signal })
  return data
}

export async function searchProducts(q, { page = 0, size = 12 } = {}, signal) {
  const { data } = await client.get('/products/search', { params: { q, page, size }, signal })
  return data 
}