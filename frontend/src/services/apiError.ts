/** Error shape returned by the backend GlobalExceptionHandler. */
export type ErrorResponseBody = {
  status: number
  error: string
  message: string
  path?: string
  timestamp?: string
}

/** Thrown for every non-2xx API response. */
export class ApiError extends Error {
  readonly status: number
  readonly path?: string

  constructor(status: number, message: string, path?: string) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.path = path
  }
}

export function toApiError(status: number, body: unknown): ApiError {
  const payload = body as Partial<ErrorResponseBody> | null
  const message =
    payload && typeof payload.message === 'string' && payload.message.length > 0
      ? payload.message
      : `Request failed (${status})`
  return new ApiError(status, message, payload?.path)
}
