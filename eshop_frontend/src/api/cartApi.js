import client from './client.js'

export async function getCart(signal) {
  const { data } = await client.get('/user/cart', { signal })
  return data
}

export async function addToCart(productId, quantity) {
  const { data } = await client.post('/user/cart/items', { productId, quantity })
  return data
}

export async function updateCartItem(productId, quantity) {
  const { data } = await client.put(`/user/cart/items/${productId}`, { quantity })
  return data
}

export async function removeCartItem(productId) {
  const { data } = await client.delete(`/user/cart/items/${productId}`)
  return data
}

export async function clearCart() {
  await client.delete('/user/cart')
}