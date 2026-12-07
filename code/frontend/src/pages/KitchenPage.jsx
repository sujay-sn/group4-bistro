import { useEffect, useRef, useState } from 'react'
import { advanceOrder, cancelKitchenOrder, undoKitchenCommand, watchKitchen } from '../api/client.js'

// The kitchen's own next step for an order. READY orders wait for the waiter to serve them.
const NEXT_STEP = { PLACED: 'Start cooking', PREPARING: 'Mark ready' }

// Roles the backend lets cancel an order.
const CAN_CANCEL = ['CHEF', 'MANAGER']

// One readable line for each kind of kitchen event.
function describe(update) {
  switch (update.event) {
    case 'SENT_TO_KITCHEN':
      return `${update.orderId} arrived for table ${update.tableNumber}`
    case 'CANCELLED':
      return `${update.orderId} was cancelled`
    case 'SEND_UNDONE':
      return `${update.orderId} was taken back off the rail`
    case 'CANCEL_UNDONE':
      return `${update.orderId} is back after its cancel was undone`
    case 'STATUS_CHANGED':
      return `${update.orderId} is now ${update.status.toLowerCase()}`
    default:
      return null
  }
}

export default function KitchenPage({ staff }) {
  const [tickets, setTickets] = useState(null)
  const [live, setLive] = useState(false)
  const [updates, setUpdates] = useState([])
  const [busy, setBusy] = useState(null)
  const [error, setError] = useState(null)
  const nextUpdateKey = useRef(0)

  // Open the live stream once; every message carries the whole queue, so the rail just redraws from it.
  useEffect(() => {
    return watchKitchen({
      onUpdate: (update) => {
        setTickets(update.orders)
        setLive(true)
        const text = describe(update)
        if (text) {
          nextUpdateKey.current += 1
          const entry = { key: nextUpdateKey.current, text, at: new Date() }
          setUpdates((earlier) => [entry, ...earlier].slice(0, 6))
        }
      },
      onConnectionChange: setLive,
    })
  }, [])

  // Runs one kitchen action. No reload afterwards: the stream brings the new queue.
  async function run(key, action) {
    setBusy(key)
    setError(null)
    try {
      await action()
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(null)
    }
  }

  if (tickets === null) {
    return <p className="muted">Connecting to the kitchen. If this stays, check the backend is running on port 8080.</p>
  }

  const canCancel = staff && CAN_CANCEL.includes(staff.role)

  return (
    <section className="kitchen">
      <div className="kitchen-head">
        <div>
          <h1>Kitchen</h1>
          <p className="muted">Orders appear here the moment they are sent, oldest first.</p>
        </div>
        <div className="kitchen-tools">
          <span className={live ? 'live on' : 'live'}>{live ? 'Live' : 'Reconnecting'}</span>
          <button className="nav-btn" onClick={() => run('undo', undoKitchenCommand)} disabled={busy !== null}>
            {busy === 'undo' ? 'Undoing...' : 'Undo last action'}
          </button>
        </div>
      </div>

      {error && <p className="error">{error}</p>}

      {tickets.length === 0 ? (
        <p className="kitchen-empty muted">No orders in the kitchen. New ones show up here on their own.</p>
      ) : (
        <ol className="ticket-rail">
          {tickets.map((ticket) => {
            const status = ticket.status.toLowerCase()
            const next = NEXT_STEP[ticket.status]
            return (
              <li key={ticket.orderId} className={`kitchen-ticket ticket-${status}`}>
                <div className="ticket-top">
                  <span className="ticket-table">Table {ticket.tableNumber}</span>
                  <span className={`status status-${status}`}>{ticket.status}</span>
                </div>
                <span className="muted small">{ticket.orderId}</span>
                <ul className="ticket-items">
                  {ticket.items.map((item, index) => (
                    <li key={index}>{item}</li>
                  ))}
                </ul>
                <div className="ticket-actions">
                  {next ? (
                    <button
                      className="primary-btn"
                      disabled={busy !== null}
                      onClick={() => run(ticket.orderId, () => advanceOrder(ticket.orderId))}
                    >
                      {busy === ticket.orderId ? 'Saving...' : next}
                    </button>
                  ) : (
                    <span className="muted small">Ready for the waiter to serve</span>
                  )}
                  {canCancel && (
                    <button
                      className="nav-btn danger"
                      disabled={busy !== null}
                      onClick={() => run(ticket.orderId, () => cancelKitchenOrder(ticket.orderId))}
                    >
                      Cancel
                    </button>
                  )}
                </div>
              </li>
            )
          })}
        </ol>
      )}

      <div className="kitchen-updates">
        <h2>Latest updates</h2>
        {updates.length === 0 ? (
          <p className="muted small">Changes made on any screen show up here as they happen.</p>
        ) : (
          <ul>
            {updates.map((update) => (
              <li key={update.key}>
                <span>{update.text}</span>
                <span className="muted small update-time">{update.at.toLocaleTimeString()}</span>
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  )
}