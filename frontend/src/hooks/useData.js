import { useState, useEffect } from 'react'
import { request } from '../services/api'

export function useData(url, version = 0) {
  const [result, set] = useState({})
  useEffect(() => {
    if (!url) return
    let live = true
    set((previous) => (previous.url === url ? { ...previous, error: null } : { url }))
    request(url)
      .then((data) => {
        if (live) set({ data, url })
      })
      .catch((error) => {
        if (live) set({ error: error.message, url })
      })
    return () => {
      live = false
    }
  }, [url, version])
  if (!url) return { data: [] }
  return result.url === url ? result : {}
}
