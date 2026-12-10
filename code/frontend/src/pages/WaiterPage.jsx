import { useEffect, useState } from 'react'
import {
  advanceOrder,
  getAddOns,
  getKitchenQueue,
  getMenu,
  getOpenOrders,
  watchKitchen,
  placeOrder,
  sendToKitchen,
} from '../api/client.js'

// What the waiter's button says for each status: the move POST /advance makes next.
// A served order has no button here: it becomes PAID only through checkout.
const NEXT_STEP = {
  PLACED: 'Kitchen accepted',
  PREPARING: 'Mark ready',
  READY: 'Mark served',
}

function money(amount) {
  return `$${amount.toFixed(2)}`
}

// The menu is a tree; the POS lists each top-level category with every dish beneath it.
function collectItems(node) {
  if (node.kind === 'ITEM') return [node]
  return node.children.flatMap(collectItems)
}

function linePrice(line, addOnsByCode) {
  return line.addOns.reduce((sum, code) => sum + addOnsByCode[code].price, line.item.price)
}

function lineDescription(line, addOnsByCode) {
  return [line.item.name, ...line.addOns.map((code) => addOnsByCode[code].label)].join(' + ')
}

export default function WaiterPage() {
  const [menu, setMenu] = useState(null)
  const [addOns, setAddOns] = useState([])
  const [loadError, setLoadError] = useState(null)

  const [table, setTable] = useState('')
  const [customer, setCustomer] = useState('')
  const [notes, setNotes] = useState('')
  const [lines, setLines] = useState([])
  const [nextLineKey, setNextLineKey] = useState(1)
  const [ticketError, setTicketError] = useState(null)
  const [placing, setPlacing] = useState(false)

  const [orders, setOrders] = useState([])
  const [inKitchen, setInKitchen] = useState(new Set())
  const [orderErrors, setOrderErrors] = useState({})
  const [busyOrderId, setBusyOrderId] = useState(null)

  useEffect(() => {
    Promise.all([getMenu(), getAddOns()])
      .then(([menuTree, addOnList]) => {
        setMenu(menuTree)
        setAddOns(addOnList)
      })
      .catch(() => setLoadError('Could not load the menu. Is the backend running on port 8080?'))
  }, [])

  // Every open order comes from the server, so nothing is lost when the page is left or reloaded,
  // and the list refreshes on its own whenever the kitchen changes something (e.g. marks an order ready).
  useEffect(() => {
    refreshOrders().catch(() => {})
    return watchKitchen({
      onUpdate: () => refreshOrders().catch(() => {}),
      onConnectionChange: () => {},
    })
  }, [])

  if (loadError) return <p className="error">{loadError}</p>
  if (!menu) return <p className="muted">Loading the POS...</p>

  const addOnsByCode = Object.fromEntries(addOns.map((a) => [a.code, a]))
  const total = lines.reduce((sum, line) => sum + linePrice(line, addOnsByCode), 0)

  function addDish(item) {
    setLines([...lines, { key: nextLineKey, item, addOns: [] }])
    setNextLineKey(nextLineKey + 1)
    setTicketError(null)
  }

  function toggleAddOn(lineKey, code) {
    setLines(
      lines.map((line) => {
        if (line.key !== lineKey) return line
        const has = line.addOns.includes(code)
        return { ...line, addOns: has ? line.addOns.filter((c) => c !== code) : [...line.addOns, code] }
      }),
    )
  }

  function removeLine(lineKey) {
    setLines(lines.filter((line) => line.key !== lineKey))
  }

  async function refreshOrders() {
    const [open, queue] = await Promise.all([getOpenOrders(), getKitchenQueue()])
    setOrders([...open].reverse())
    setInKitchen(new Set(queue.orders.map((ticket) => ticket.orderId)))
  }

  async function submitOrder() {
    const tableNumber = Number(table)
    if (!Number.isInteger(tableNumber) || tableNumber < 1) {
      setTicketError('Enter a table number of 1 or more.')
      return
    }
    if (lines.length === 0) {
      setTicketError('Add at least one dish.')
      return
    }
    setPlacing(true)
    setTicketError(null)
    try {
      const placed = await placeOrder({
        tableNumber,
        customerName: customer,
        notes,
        items: lines.map((line) => ({ menuItemId: line.item.id, addOns: line.addOns })),
      })
      setOrders([placed, ...orders])
      setLines([])
      setCustomer('')
      setNotes('')
    } catch (e) {
      setTicketError(e.message)
    } finally {
      setPlacing(false)
    }
  }

  // Runs one order action, shows a refusal next to that order, then reloads every order.
  async function runOrderAction(orderId, action) {
    setBusyOrderId(orderId)
    setOrderErrors({ ...orderErrors, [orderId]: null })
    try {
      await action(orderId)
    } catch (e) {
      setOrderErrors((errors) => ({ ...errors, [orderId]: e.message }))
    }
    try {
      await refreshOrders()
    } finally {
      setBusyOrderId(null)
    }
  }

  return (
    <section className="pos">
      <h1>Waiter POS</h1>
      <p className="muted">Build an order for a table, send it to the kitchen, and move it along as it is cooked and served.</p>

      <div className="pos-grid">
        <div className="pos-menu">
          {menu.children.map((category) => (
            <div key={category.id} className="pos-category">
              <h2>{category.name}</h2>
              <div className="pos-dishes">
                {collectItems(category).map((item) => (
                  <button key={item.id} className="dish-btn" onClick={() => addDish(item)}>
                    <span className="item-name">{item.name}</span>
                    <span className="price">{money(item.price)}</span>
                  </button>
                ))}
              </div>
            </div>
          ))}
        </div>

        <aside className="pos-ticket">
          <h2>New order</h2>
          <div className="field-row">
            <label>
              Table
              <input type="number" min="1" value={table} onChange={(e) => setTable(e.target.value)} />
            </label>
            <label>
              Customer
              <input value={customer} onChange={(e) => setCustomer(e.target.value)} placeholder="Optional" />
            </label>
          </div>

          {lines.length === 0 ? (
            <p className="muted">Tap a dish to add it.</p>
          ) : (
            <ul className="ticket-lines">
              {lines.map((line) => (
                <li key={line.key}>
                  <div className="ticket-line-top">
                    <span>{lineDescription(line, addOnsByCode)}</span>
                    <span className="price">{money(linePrice(line, addOnsByCode))}</span>
                  </div>
                  <div className="chips">
                    {addOns.map((addOn) => (
                      <button
                        key={addOn.code}
                        className={line.addOns.includes(addOn.code) ? 'chip on' : 'chip'}
                        onClick={() => toggleAddOn(line.key, addOn.code)}
                      >
                        {addOn.label} +{money(addOn.price)}
                      </button>
                    ))}
                    <button className="chip remove" onClick={() => removeLine(line.key)}>
                      Remove
                    </button>
                  </div>
                </li>
              ))}
            </ul>
          )}

          <label className="notes">
            Notes for the kitchen
            <input value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="e.g. No onions" />
          </label>

          <div className="ticket-total">
            <span>Total</span>
            <span>{money(total)}</span>
          </div>
          {ticketError && <p className="error">{ticketError}</p>}
          <button className="primary-btn" onClick={submitOrder} disabled={placing}>
            {placing ? 'Placing...' : 'Place order'}
          </button>
        </aside>
      </div>

      <div className="pos-orders">
        <div className="pos-orders-head">
          <h2>Orders this shift</h2>
          {orders.length > 0 && (
            <button className="nav-btn" onClick={() => refreshOrders()}>
              Refresh
            </button>
          )}
        </div>
        {orders.length === 0 && <p className="muted">Placed orders show up here.</p>}
        {orders.map((order) => {
          const busy = busyOrderId === order.orderId
          const sent = inKitchen.has(order.orderId)
          const nextStep = NEXT_STEP[order.status]
          return (
            <div key={order.orderId} className="order-card">
              <div className="order-card-top">
                <span className="item-name">
                  {order.orderId} · Table {order.tableNumber}
                  {order.customerName && ` · ${order.customerName}`}
                </span>
                <span className={`status status-${order.status.toLowerCase()}`}>{order.status}</span>
              </div>
              <ul className="order-items">
                {order.items.map((item, index) => (
                  <li key={index}>
                    <span>{item.description}</span>
                    <span>{money(item.price)}</span>
                  </li>
                ))}
              </ul>
              {order.notes && <p className="muted small">Notes: {order.notes}</p>}
              <div className="order-card-bottom">
                <span className="price">Subtotal {money(order.subtotal)}</span>
                <div className="order-actions">
                  {order.status === 'PLACED' && (
                    <button
                      className="nav-btn"
                      disabled={busy || sent}
                      onClick={() => runOrderAction(order.orderId, sendToKitchen)}
                    >
                      {sent ? 'In the kitchen' : 'Send to kitchen'}
                    </button>
                  )}
                  {nextStep && (
                    <button
                      className="nav-btn active"
                      disabled={busy || (order.status === 'PLACED' && !sent)}
                      title={order.status === 'PLACED' && !sent ? 'Send it to the kitchen first' : undefined}
                      onClick={() => runOrderAction(order.orderId, advanceOrder)}
                    >
                      {nextStep}
                    </button>
                  )}
                  {order.status === 'SERVED' && (
                    <span className="muted small">Ready for checkout</span>
                  )}
                </div>
              </div>
              {orderErrors[order.orderId] && <p className="error small">{orderErrors[order.orderId]}</p>}
            </div>
          )
        })}
      </div>
    </section>
  )
}
