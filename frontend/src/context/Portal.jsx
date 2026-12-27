import { createContext, useContext } from 'react'
export const Portal = createContext(null)
export function usePortal() {
  return useContext(Portal)
}
