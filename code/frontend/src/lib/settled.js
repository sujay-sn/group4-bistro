import { createContext, useContext } from 'react'

// True once the current screen has finished opening. A stamp that appears after that is a real
// state change and lands with a press; stamps already there when a screen opens stay still.
export const ScreenSettledContext = createContext(false)

export function useScreenSettled() {
  return useContext(ScreenSettledContext)
}
