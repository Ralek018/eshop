import client from './client.js'

export async function register({ email, password }) {
  const { data } = await client.post('/auth/register', { email, password })
  return data
}

export async function login({ email, password }) {
  const { data } = await client.post('/auth/login', { email, password })
  return data
}

export async function logout() {
  await client.post('/auth/logout')
}

export async function getMe() {
  const { data } = await client.get('/user')
  return data
}