/** Shared loading/error state used by pages and hooks. */
export type AxiosLikeState<T> = {
  data: T | null
  loading: boolean
  error: string | null
  reload?: () => void
}
