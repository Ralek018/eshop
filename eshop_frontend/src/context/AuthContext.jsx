import { createContext, useContext, useEffect, useState } from 'react'
import * as authApi from '../api/authApi.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [checking, setChecking] = useState(true)
  const [authError, setAuthError] = useState(null)

  useEffect(() => {
    authApi.getMe()
      .then(setUser)
      .catch(error => {
        setUser(null)
        const status = error.response?.status
        if (status !== 401 && status !== 404) setAuthError(error)
      })
      .finally(() => setChecking(false))
  }, [])

  async function login(credentials) {
    setUser(await authApi.login(credentials))
    setAuthError(null)
  }

  async function registerAccount(credentials) {
    await authApi.register(credentials)
    await login(credentials)
  }

  async function logout() {
    try {
      await authApi.logout()
    } finally {
      setUser(null)
    }
  }

  return (
    <AuthContext.Provider value={{ user, checking, authError, login, registerAccount, logout, updateUser: setUser }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}