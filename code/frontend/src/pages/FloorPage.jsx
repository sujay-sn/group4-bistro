import { useEffect, useState } from 'react'
import { advanceOrder, getKitchenQueue, getOpenOrders, sendToKitchen, watchKitchen } from '../api/client.js'
import { Ticket, TicketLines, TicketNote, TicketRow } from '../components/Ticket.jsx'
import { href } from '../router.js'
import { money } from '../lib/format.js'
import { canMakeNextStep, nextStepLabel, waitingFor } from '../lib/orders.js'
import { PatternTag } from '../lib/patternLens.jsx'

// One lane per order state, in lifecycle order: a ticket moves right as its state changes.
const LANES = [
  { status: 'PLACED', title: 'Placed', empty: 'Orders waiting to be sent or accepted.' },
  { status: 'PREPARING', title: 'Preparing', empty: 'Nothing on the stove.' },
  { status: 'READY', title: 'Ready', empty: 'No plates at the pass.' },
  { status: 'SERVED', title: 'Served', empty: 'No tables waiting to pay.' },
]

export default function FloorPage({ staff }) {
  const [orders, setOrders] = useState(null)
  const [inKitchen, setInKitchen] = useState(new Set())
  const [errors, setErrors] = useState({})
  const [busyId, setBusyId] = useState(null)

  async function refresh() {
    const [open, queue] = await Promise.all([getOpenOrders(), getKitchenQueue()])
    setOrders(open)
    setInKitchen(new Set(queue.orders.map((ticket) => ticket.orderId)))
  }

  // Every open order comes from the server and refreshes whenever the kitchen changes something.
  useEffect(() => {
    refresh().catch(() => setOrders([]))
    return watchKitchen({ onUpdate: () => refresh().catch(() => {}), onConnectionChange: () => {} })
  }, [])

  // Runs one move, prints a refusal on that ticket, then reloads every order.
  async function run(orderId, action) {
    setBusyId(orderId)
    setErrors((all) => ({ ...all, [orderId]: null }))
    try {
      await action(orderId)
    } catch (e) {
      setErrors((all) => ({ ...all, [orderId]: e.message }))
    }
    try {
      await refresh()
    } finally {
      setBusyId(null)
    }
  }

  if (orders === null) return <p className="page-status">Loading open orders…</p>

  // The floor offers floor moves only (sending, serving, checking out); cooking moves live on the Kitchen screen.
  function actionFor(order) {
    const busy = busyId === order.orderId
    const sent = inKitchen.has(order.orderId)
    if (order.status === 'PLACED' && !sent) {
      return (
        <button className="btn btn--primary btn--block" disabled={busy} onClick={() => run(order.orderId, sendToKitchen)}>
          Send to the kitchen
        </button>
      )
    }
    if (order.nextStepRoles?.includes('WAITER') && canMakeNextStep(order, staff)) {
      return (
        <button className="btn btn--primary btn--block" disabled={busy} onClick={() => run(order.orderId, advanceOrder)}>
          {nextStepLabel(order)}
        </button>
      )
    }
    if (order.status === 'SERVED') {
      return (
        <a className="btn btn--primary btn--block" href={href('checkout', order.orderId)}>
          Check out {money(order.subtotal)}
        </a>
      )
    }
    return order.nextStep ? <p className="ticket__waiting">{waitingFor(order)}</p> : null
  }

  return (
    <div className="floor">
      <div className="page-head">
        <div>
          <h1 className="page-title">Floor</h1>
          <p className="page-lede">Every open order, in the state it's in. Tickets move right on their own.</p>
        </div>
        <a className="btn btn--secondary" href={href('order')}>
          New order
        </a>
      </div>

      <div className="lanes">
        {LANES.map((lane) => {
          const here = orders.filter((o) => o.status === lane.status)
          return (
            <section key={lane.status} className={`lane lane--${lane.status.toLowerCase()}`} aria-labelledby={`lane-${lane.status}`}>
              <h2 id={`lane-${lane.status}`} className="lane__title">
                <span className={`dot dot--${lane.status.toLowerCase()}`} aria-hidden="true" />
                {lane.title}
                <span className="lane__count">{here.length}</span>
              </h2>
              {here.length === 0 ? (
                <p className="empty">{lane.empty}</p>
              ) : (
                <ol className="lane__tickets">
                  {here.map((order) => (
                    <li key={order.orderId}>
                      <Ticket
                        variant="lane"
                        table={order.tableNumber}
                        orderId={order.orderId}
                        status={order.status}
                        corner={order.customerName && <span className="ticket__guest">{order.customerName}</span>}
                        footer={
                          <>
                            {actionFor(order)}
                            {errors[order.orderId] && <p className="ticket__error">{errors[order.orderId]}</p>}
                          </>
                        }
                      >
                        <TicketLines lines={order.items} />
                        <TicketNote>{order.notes}</TicketNote>
                        <TicketRow label="Subtotal" value={money(order.subtotal)} muted />
                      </Ticket>
                    </li>
                  ))}
                </ol>
              )}
            </section>
          )
        })}
      </div>
      <p className="floor__foot">
        Paid and cancelled orders leave the floor. <PatternTag name="State" note="one lane per state class" />
      </p>
    </div>
  )
}
