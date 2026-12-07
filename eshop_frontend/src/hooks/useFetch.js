import { useCallback, useEffect, useState } from 'react'

export function useFetch(fetcher) {
  const [result, setResult] = useState({ fetcher: null, data: null, error: null })
  const [reloadCount, setReloadCount] = useState(0)

  useEffect(() => {
    const controller = new AbortController()

    fetcher(controller.signal)
      .then(data => {
        if (!controller.signal.aborted) setResult({ fetcher, data, error: null })
      })
      .catch(error => {
        if (!controller.signal.aborted) setResult({ fetcher, data: null, error })
      })

    return () => controller.abort()
  }, [fetcher, reloadCount])

  const reload = useCallback(() => setReloadCount(count => count + 1), [])

  const loading = result.fetcher !== fetcher
  return {
    data: loading ? null : result.data,
    error: loading ? null : result.error,
    loading,
    reload,
  }
}