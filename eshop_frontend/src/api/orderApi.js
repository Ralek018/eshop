import client from './client.js'

export async function getMyOrders({ page, size }, signal) {
  const { data } = await client.get('/user/orders', { params: { page, size }, signal })
  return data
}

export async function getMyOrder(id, signal) {
  const { data } = await client.get(`/user/orders/${id}`, { signal })
  return data
}

export async function placeOrder(addressId) {
  const { data } = await client.post('/user/orders', { addressId })
  return data
}

export async function payOrder(id) {
  const { data } = await client.post(`/user/orders/${id}/pay`)
  return data
}

export async function cancelOrder(id) {
  const { data } = await client.post(`/user/orders/${id}/cancel`)
  return data
}
