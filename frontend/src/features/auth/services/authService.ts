import { apiClient } from '../../../services/apiClient'
import type { AuthResult, LoginPayload, RegisterPayload } from '../types'
import type { User } from '../../../types/models'

/** Authenticates and returns the JWT session payload. */
export function login(payload: LoginPayload): Promise<AuthResult> {
  return apiClient.post<AuthResult>('/auth/login', payload)
}

/** Creates a CUSTOMER account. */
export function register(payload: RegisterPayload): Promise<User> {
  return apiClient.post<User>('/users/register', payload)
}

/** Profile of the authenticated user. */
export function getCurrentUser(): Promise<User> {
  return apiClient.get<User>('/users/me')
}
