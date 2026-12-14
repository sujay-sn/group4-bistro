import { useEffect, useRef, useState } from 'react'
import { advanceOrder, cancelKitchenOrder, undoKitchenCommand, watchKitchen } from '../api/client.js'
import { Ticket, TicketLines, TicketNote } from '../components/Ticket.jsx'
import { elapsed, minutesSince } from '../lib/format.js'
import { canMakeNextStep, nextStepLabel, waitingFor } from '../lib/orders.js'
import { PatternTag } from '../lib/patternLens.jsx'
import { useNow } from '../lib/useNow.js'

// Roles the backend lets cancel an order.
const CAN_CANCEL = ['CHEF', 'MANAGER']

// A ticket that has waited this long gets a red timer.
const LATE_AFTER_MINUTES = 10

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

// The kitchen's undo reverses its most recent command. Sends and cancels are commands; status
// changes are not. After an undo the command beneath is unknown here, so the label goes generic.
function commandFrom(update) {
  if (update.event === 'SENT_TO_KITCHEN') return `send ${update.orderId}`
  if (update.event === 'CANCELLED') return `cancel ${update.orderId}`
  if (update.event === 'SEND_UNDONE' || update.event === 'CANCEL_UNDONE') return null
  return undefined
}

function RailTicket({ ticket, staff, busy, onAdvance, onCancel, now }) {
  const [confirming, setConfirming] = useState(false)
  const mayAdvance = canMakeNextStep(ticket, staff) && ticket.status !== 'READY'
  const mayCancel = staff && CAN_CANCEL.includes(staff.role)
  const waited = elapsed(ticket.sentAt, now)
  const late = minutesSince(ticket.sentAt, now) >= LATE_AFTER_MINUTES

  // Asking twice is the confirmation; the question goes away on its own after a few seconds.
  useEffect(() => {
    if (!confirming) return undefined
    const timer = setTimeout(() => setConfirming(false), 4000)
    return () => clearTimeout(timer)
  }, [confirming])

  return (
    <Ticket
      variant="rail"
      table={ticket.tableNumber}
      orderId={ticket.orderId}
      status={ticket.status}
      corner={
        waited && (
          <span className={`ticket__timer${late ? ' is-late' : ''}`} title="Time since it reached the kitchen">
            {waited}
          </span>
        )
      }
      footer={
        <>
          {mayAdvance ? (
            <button className="btn btn--primary btn--block" disabled={busy} onClick={() => onAdvance(ticket.orderId)}>
              {nextStepLabel(ticket)}
            </button>
          ) : (
            ticket.nextStep && <p className="ticket__waiting">{waitingFor(ticket)}</p>
          )}
          {mayCancel && (
            <button
              className={`btn btn--quiet btn--danger btn--small${confirming ? ' is-confirming' : ''}`}
              disabled={busy}
              onClick={() => (confirming ? onCancel(ticket.orderId) : setConfirming(true))}
            >
              {confirming ? 'Tap again to cancel' : 'Cancel order'}
            </button>
          )}
        </>
      }
    >
      <TicketLines lines={ticket.lines} />
      <TicketNote>{ticket.notes}</TicketNote>
    </Ticket>
  )
}

export default function KitchenPage({ staff }) {
  const [tickets, setTickets] = useState(null)
  const [live, setLive] = useState(false)
  const [updates, setUpdates] = useState([])
  const [lastCommand, setLastCommand] = useState(null)
  const [busy, setBusy] = useState(null)
  const [error, setError] = useState(null)
  const nextUpdateKey = useRef(0)
  const now = useNow(1000)

  // Open the live stream once; every message carries the whole queue, so the rail just redraws from it.
  useEffect(() => {
    return watchKitchen({
      onUpdate: (update) => {
        setTickets(update.orders)
        setLive(true)
        const command = commandFrom(update)
        if (command !== undefined) setLastCommand(command)
        const text = describe(update)
        if (text) {
          nextUpdateKey.current += 1
          const entry = { key: nextUpdateKey.current, text, at: new Date() }
          setUpdates((earlier) => [entry, ...earlier].slice(0, 8))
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
    return <p className="page-status">Connecting to the kitchen. If this doesn't clear, start the backend on port 8080.</p>
  }

  const onRail = tickets.filter((t) => t.status !== 'READY')
  const atPass = tickets.filter((t) => t.status === 'READY')
  const ticketProps = (ticket) => ({
    ticket,
    staff,
    now,
    busy: busy !== null,
    onAdvance: (id) => run(id, () => advanceOrder(id)),
    onCancel: (id) => run(id, () => cancelKitchenOrder(id)),
  })

  return (
    <div className="kitchen">
      <div className="page-head">
        <div>
          <h1 className="page-title">
            Kitchen <PatternTag name="Singleton" note="one shared kitchen" />
          </h1>
          <p className="page-lede">Oldest ticket on the left. New orders arrive on their own.</p>
        </div>
        <div className="page-head__tools">
          <span className={`live${live ? ' is-on' : ''}`} role="status">
            {live ? 'Live' : 'Reconnecting'}
            <PatternTag name="Observer" />
          </span>
          <button className="btn btn--secondary" onClick={() => run('undo', undoKitchenCommand)} disabled={busy !== null}>
            {lastCommand ? `Undo ${lastCommand}` : 'Undo last action'}
          </button>
          <PatternTag name="Command" note="undoable" />
        </div>
      </div>

      {error && (
        <p className="alert" role="alert">
          {error}
        </p>
      )}

      <div className="kitchen__floor">
        <section className="rail" aria-label="Tickets being cooked">
          <h2 className="visually-hidden">On the rail</h2>
          {onRail.length === 0 ? (
            <p className="empty">Nothing to cook. Tickets appear here as soon as a waiter sends them.</p>
          ) : (
            <ol className="rail__tickets">
              {onRail.map((ticket) => (
                <li key={ticket.orderId}>
                  <RailTicket {...ticketProps(ticket)} />
                </li>
              ))}
            </ol>
          )}
        </section>

        <section className="pass" aria-labelledby="pass-title">
          <h2 id="pass-title" className="pass__title">
            The pass
          </h2>
          {atPass.length === 0 ? (
            <p className="empty empty--pass">Ready plates wait here for the waiter.</p>
          ) : (
            <ol className="pass__tickets">
              {atPass.map((ticket) => (
                <li key={ticket.orderId}>
                  <RailTicket {...ticketProps(ticket)} />
                </li>
              ))}
            </ol>
          )}
        </section>
      </div>

      <section className="ticker" aria-label="Latest kitchen updates">
        <h2 className="ticker__title">Latest</h2>
        {updates.length === 0 ? (
          <p className="ticker__empty">Changes from any screen show up here as they happen.</p>
        ) : (
          <ol className="ticker__list">
            {updates.map((update) => (
              <li key={update.key}>
                <time className="ticker__time">
                  {update.at.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                </time>{' '}
                {update.text}
              </li>
            ))}
          </ol>
        )}
      </section>
    </div>
  )
}
