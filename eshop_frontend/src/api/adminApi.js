import client from './client.js'

export async function getAdminProducts({ page = 0, size = 20 } = {}, signal) {
  const { data } = await client.get('/admin/products', { params: { page, size }, signal })
  return data 
}

export async function getAdminProduct(id, signal) {
  const { data } = await client.get(`/admin/products/${id}`, { signal })
  return data
}

export async function createProduct(product) {
  const { data } = await client.post('/admin/products', product)
  return data
}

export async function updateProduct(id, product) {
  const { data } = await client.put(`/admin/products/${id}`, product)
  return data
}

export async function changePrice(id, price) {
  const { data } = await client.patch(`/admin/products/${id}/price`, { price })
  return data
}

export async function addStock(id, quantity) {
  const { data } = await client.patch(`/admin/products/${id}/stock`, { quantity })
  return data
}

export async function setProductActive(id, active) {
  const { data } = await client.patch(`/admin/products/${id}/${active ? 'activate' : 'deactivate'}`)
  return data
}

export async function getSpecificationDefinitions(categoryId, signal) {
  const { data } = await client.get(`/admin/categories/${categoryId}/specifications`, { signal })
  return data
}