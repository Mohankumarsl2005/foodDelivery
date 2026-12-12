export type LoginPayload = {
  email: string
  password: string
}

export type RegisterPayload = {
  name: string
  email: string
  password: string
  phoneNumber?: string
}

export type AuthResult = {
  accessToken: string
  tokenType: string
  expiresIn: number
}
