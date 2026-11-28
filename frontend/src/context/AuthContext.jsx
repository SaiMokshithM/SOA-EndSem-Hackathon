import { createContext, useContext, useState, useEffect } from 'react'
import { authApi } from '../api/client'
import toast from 'react-hot-toast'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('token') || null)
  const [user, setUser] = useState(() => {
    try {
      const stored = localStorage.getItem('user')
      return stored ? JSON.parse(stored) : null
    } catch {
      return null
    }
  })
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (token && !user) {
      authApi.me().then(res => {
        const u = res.data
        setUser(u)
        localStorage.setItem('user', JSON.stringify(u))
      }).catch(() => {
        logout()
      })
    }
  }, [])

  const login = async (username, password) => {
    setLoading(true)
    try {
      const res = await authApi.login({ username, password })
      const { token: jwt, userId, username: uname, role } = res.data
      const userObj = { userId, username: uname, role }
      localStorage.setItem('token', jwt)
      localStorage.setItem('user', JSON.stringify(userObj))
      setToken(jwt)
      setUser(userObj)
      return userObj
    } finally {
      setLoading(false)
    }
  }

  const register = async (data) => {
    setLoading(true)
    try {
      const res = await authApi.register(data)
      return res.data
    } finally {
      setLoading(false)
    }
  }

  const logout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setToken(null)
    setUser(null)
    toast.success('Logged out successfully')
  }

  const isAdmin = () => user?.role === 'ADMIN'
  const isCreator = () => user?.role === 'CREATOR'
  const isBuyer = () => user?.role === 'BUYER'

  return (
    <AuthContext.Provider value={{ token, user, loading, login, register, logout, isAdmin, isCreator, isBuyer }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
