import { useEffect, useState } from 'react'
type FetchStateData<T> = {
  data: T | null
  loading: boolean
  error: string | null
}

type FetchState<T> = FetchStateData<T> & { reload: () => void }

/**
 * Runs an async loader once (or when `deps` change) and tracks
 * loading/error state for pages.
 */
export function useFetch<T>(loader: () => Promise<T>, deps: unknown[] = []): FetchState<T> {
  const [state, setState] = useState<FetchStateData<T>>({
    data: null,
    loading: true,
    error: null,
  })
  const [nonce, setNonce] = useState(0)

  useEffect(() => {
    let cancelled = false
    setState((current) => ({ ...current, loading: true, error: null }))

    loader()
      .then((data) => {
        if (!cancelled) setState({ data, loading: false, error: null })
      })
      .catch((error: unknown) => {
        if (!cancelled) {
          setState({
            data: null,
            loading: false,
            error: error instanceof Error ? error.message : 'Something went wrong',
          })
        }
      })

    return () => {
      cancelled = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, nonce])

  const reload = () => setNonce((n) => n + 1)
  return { ...state, reload }
}
