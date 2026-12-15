// Moves made from this screen, remembered for a few seconds. The kitchen stream echoes every
// move back to every screen; the toasts show only the ones you just made yourself, as a
// confirmation that the server has done it.

const REMEMBER_MS = 3000
const recent = new Map()

// key: an order id, or 'undo' for the kitchen's undo (which doesn't name an order up front).
export function markMine(key) {
  recent.set(key, Date.now() + REMEMBER_MS)
}

export function isMine(key) {
  const until = recent.get(key)
  if (until === undefined) return false
  if (until < Date.now()) {
    recent.delete(key)
    return false
  }
  return true
}
