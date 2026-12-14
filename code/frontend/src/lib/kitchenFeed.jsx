import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react'
import { watchKitchen } from '../api/client.js'

// One live connection to the kitchen for the whole app, open while someone is signed in.
// Screens and the toasts subscribe to it instead of each opening a connection of their own.
const KitchenFeedContext = createContext(null)

export function KitchenFeedProvider({ active, children }) {
  const listeners = useRef(new Set())
  const latest = useRef(null)
  const [live, setLive] = useState(false)

  useEffect(() => {
    if (!active) return undefined
    const close = watchKitchen({
      onUpdate: (update) => {
        latest.current = update
        for (const listener of [...listeners.current]) listener(update)
      },
      onConnectionChange: setLive,
    })
    return () => {
      close()
      latest.current = null
      setLive(false)
    }
  }, [active])

  const subscribe = useCallback((listener) => {
    listeners.current.add(listener)
    // Every message carries the whole queue, so a screen opened later starts from the latest one.
    if (latest.current) listener({ ...latest.current, event: 'CONNECTED' })
    return () => listeners.current.delete(listener)
  }, [])

  const feed = useMemo(() => ({ live, subscribe }), [live, subscribe])
  return <KitchenFeedContext.Provider value={feed}>{children}</KitchenFeedContext.Provider>
}

// Calls onUpdate with every kitchen event while the component is on screen. Returns whether the
// connection is live.
export function useKitchenFeed(onUpdate) {
  const feed = useContext(KitchenFeedContext)
  const handler = useRef(onUpdate)
  useEffect(() => {
    handler.current = onUpdate
  })
  const subscribe = feed?.subscribe
  useEffect(() => {
    if (!subscribe) return undefined
    return subscribe((update) => handler.current(update))
  }, [subscribe])
  return feed?.live ?? false
}
