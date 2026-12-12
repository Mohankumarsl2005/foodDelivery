import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'

import { apiClient } from '../services/apiClient'
import { getToken, removeToken, setToken } from '../utils/storage'
import type { User } from '../types/models'

type AuthResult = {
  accessToken: string
  tokenType: string
  expiresIn: number
}

type AuthContextValue = {
  user: User | null
  loading: boolean
  isAuthenticated: boolean
  isAdmin: boolean
  isCustomer: boolean
  isOwner: boolean
  login: (email: string, password: string) => Promise<User>
  register: (input: { name: string; email: string; password: string; phoneNumber?: string }) => Promise<User>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState<boolean>(Boolean(getToken()))

  const logout = useCallback(() => {
    removeToken()
    setUser(null)
  }, [])

  useEffect(() => {
    const token = getToken()
    if (!token) {
      setLoading(false)
      return
    }

    let cancelled = false
    apiClient
      .get<User>('/users/me')
      .then((profile) => {
        if (!cancelled) setUser(profile)
      })
      .catch(() => {
        if (!cancelled) {
          removeToken()
          setUser(null)
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [])

  const applySession = useCallback(async (auth: AuthResult): Promise<User> => {
    setToken(auth.accessToken)
    const profile = await apiClient.get<User>('/users/me')
    setUser(profile)
    return profile
  }, [])

  const login = useCallback(
    async (email: string, password: string) => {
      const auth = await apiClient.post<AuthResult>('/auth/login', { email, password })
      return applySession(auth)
    },
    [applySession],
  )

  const register = useCallback(
    async (input: { name: string; email: string; password: string; phoneNumber?: string }) => {
      await apiClient.post<User>('/users/register', input)
      return login(input.email, input.password)
    },
    [login],
  )

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      loading,
      isAuthenticated: user !== null,
      isAdmin: user?.role === 'ADMIN',
      isCustomer: user?.role === 'CUSTOMER',
      isOwner: user?.role === 'RESTAURANT_OWNER',
      login,
      register,
      logout,
    }),
    [user, loading, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider')
  }
  return context
}
