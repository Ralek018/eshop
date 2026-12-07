import client from './client.js'

export async function changeEmail(email) {
  const { data } = await client.patch('/user/email', { email })
  return data
}

export async function changePassword(currentPassword, newPassword) {
  await client.patch('/user/password', { currentPassword, newPassword })
}

export async function getAddresses(signal) {
  const { data } = await client.get('/user/addresses', { signal })
  return data
}

export async function createAddress(address) {
  const { data } = await client.post('/user/addresses', address)
  return data
}

export async function updateAddress(id, address) {
  const { data } = await client.put(`/user/addresses/${id}`, address)
  return data
}

export async function makeDefaultAddress(id) {
  await client.patch(`/user/addresses/${id}/default`)
}

export async function deleteAddress(id) {
  await client.delete(`/user/addresses/${id}`)
}
