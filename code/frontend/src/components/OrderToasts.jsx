import { useCallback, useEffect, useRef, useState } from 'react'
import { href } from '../router.js'
import { useKitchenFeed } from '../lib/kitchenFeed.jsx'
import { isMine } from '../lib/myMoves.js'
import { PatternTag } from '../lib/patternLens.jsx'
import { toastFor } from '../lib/toastRules.js'

// At most this many slips at once; the oldest routine one goes first, a ready plate last.
const MAX_SHOWN = 3
const SHOW_MS = 5000
const SHOW_URGENT_MS = 10000

function keepNewest(toasts) {
  const kept = [...toasts]
  while (kept.length > MAX_SHOWN) {
    const oldestRoutine = kept.findLastIndex((t) => !t.urgent)
    kept.splice(oldestRoutine === -1 ? kept.length - 1 : oldestRoutine, 1)
  }
  return kept
}

// One printed slip. Its timer pauses while the pointer or keyboard focus is on it.
function Chit({ toast, onDismiss }) {
  const remaining = useRef(toast.urgent ? SHOW_URGENT_MS : SHOW_MS)
  const dismiss = useRef(onDismiss)
  const [paused, setPaused] = useState(false)

  useEffect(() => {
    dismiss.current = onDismiss
  })

  useEffect(() => {
    if (paused) return undefined
    const started = Date.now()
    const timer = setTimeout(() => dismiss.current(), remaining.current)
    return () => {
      clearTimeout(timer)
      remaining.current -= Date.now() - started
    }
  }, [paused])

  const pause = () => setPaused(true)
  const resume = (e) => {
    if (!e.currentTarget.contains(e.relatedTarget)) setPaused(false)
  }

  return (
    <li
      className={`chit chit--${toast.tone.toLowerCase()}${toast.urgent ? ' chit--urgent' : ''}`}
      onMouseEnter={pause}
      onMouseLeave={() => setPaused(false)}
      onFocus={pause}
      onBlur={resume}
    >
      <div className="chit__paper">
        <p className="chit__head">
          <span className="chit__who">
            T{toast.table} · {toast.orderId}
          </span>
          <time className="chit__time">{toast.at.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</time>
          <button type="button" className="chit__close" onClick={onDismiss} aria-label={`Dismiss: table ${toast.table}, ${toast.text}`}>
            ×
          </button>
        </p>
        <p className="chit__text">
          {toast.text}
          {toast.detail && <span className="chit__detail"> · {toast.detail}</span>}
        </p>
        {toast.link && (
          <a className="chit__link" href={href(toast.link.page, ...toast.link.params)} onClick={onDismiss}>
            {toast.link.label}
          </a>
        )}
      </div>
    </li>
  )
}

// Order news from other screens, as small slips in the corner. Listens to the same kitchen
// stream as the screens, so to the kitchen it is one more observer.
export default function OrderToasts({ staff, page }) {
  const [toasts, setToasts] = useState([])
  const [announcement, setAnnouncement] = useState({ text: '', urgent: false })
  const nextId = useRef(0)

  const dismiss = useCallback((id) => setToasts((all) => all.filter((t) => t.id !== id)), [])

  useKitchenFeed((update) => {
    // Only confirm moves made from this screen; the kitchen's undo doesn't name an order up front.
    const undo = update.event === 'SEND_UNDONE' || update.event === 'CANCEL_UNDONE'
    if (!isMine(undo ? 'undo' : update.orderId)) return
    const toast = toastFor(update, staff, page)
    if (!toast) return
    nextId.current += 1
    const shown = { ...toast, id: nextId.current, at: new Date() }
    setToasts((all) => keepNewest([shown, ...all]))
    setAnnouncement({ text: `Table ${toast.table}, ${toast.orderId}: ${toast.text}`, urgent: toast.urgent })
  })

  // Signing out clears the slips.
  useEffect(() => {
    if (!staff) setToasts([])
  }, [staff])

  // Esc puts away the newest slip.
  useEffect(() => {
    if (toasts.length === 0) return undefined
    function onKey(e) {
      if (e.key !== 'Escape' || e.defaultPrevented) return
      if (e.target.closest('input, textarea, select, [contenteditable]')) return
      dismiss(toasts[0].id)
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [toasts, dismiss])

  return (
    <>
      <div className="visually-hidden" aria-live="polite">
        {!announcement.urgent && announcement.text}
      </div>
      <div className="visually-hidden" aria-live="assertive">
        {announcement.urgent && announcement.text}
      </div>
      {toasts.length > 0 && (
        <section className="chits" aria-label="Order updates">
          <PatternTag name="Observer" note="one more listener on the kitchen" />
          <ol className="chits__list">
            {toasts.map((toast) => (
              <Chit key={toast.id} toast={toast} onDismiss={() => dismiss(toast.id)} />
            ))}
          </ol>
        </section>
      )}
    </>
  )
}
