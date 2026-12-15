import { useEffect, useState } from 'react'
import { getAddOns, getMenu, getOpenOrders, placeOrder, sendToKitchen } from '../api/client.js'
import { Ticket, TicketLines, TicketNote, TicketRow } from '../components/Ticket.jsx'
import { href } from '../router.js'
import { money } from '../lib/format.js'
import { useKitchenFeed } from '../lib/kitchenFeed.jsx'
import { PatternTag } from '../lib/patternLens.jsx'

// The dining room's tables. A table with an open order beyond these still shows up.
const TABLES = Array.from({ length: 12 }, (_, index) => index + 1)

function itemsOf(node) {
  return node.children.filter((child) => child.kind === 'ITEM')
}

function groupsOf(node) {
  return node.children.filter((child) => child.kind !== 'ITEM')
}

// One category's dishes, then each sub-category beneath it: the menu is a tree, and the POS keeps it.
function DishGroup({ node, depth, onAdd }) {
  return (
    <div className={depth > 0 ? 'dish-group dish-group--nested' : 'dish-group'}>
      {depth > 0 && <h3 className="dish-group__title">{node.name}</h3>}
      {itemsOf(node).length > 0 && (
        <div className="dish-grid">
          {itemsOf(node).map((item) => (
            <button key={item.id} type="button" className="dish" onClick={() => onAdd(item)}>
              <span className="dish__name">{item.name}</span>
              <span className="dish__meta">
                <span className="dish__price">{money(item.price)}</span>
                {item.vegetarian && <span className="veg">Veg</span>}
              </span>
            </button>
          ))}
        </div>
      )}
      {groupsOf(node).map((group) => (
        <DishGroup key={group.id} node={group} depth={depth + 1} onAdd={onAdd} />
      ))}
    </div>
  )
}

export default function TakeOrderPage() {
  const [menu, setMenu] = useState(null)
  const [addOns, setAddOns] = useState([])
  const [loadError, setLoadError] = useState(null)
  const [openOrders, setOpenOrders] = useState([])
  const [categoryId, setCategoryId] = useState(null)

  const [table, setTable] = useState(null)
  const [customer, setCustomer] = useState('')
  const [notes, setNotes] = useState('')
  const [lines, setLines] = useState([])
  const [nextLineKey, setNextLineKey] = useState(1)
  const [selectedKey, setSelectedKey] = useState(null)
  const [ticketOpen, setTicketOpen] = useState(false)
  const [error, setError] = useState(null)
  const [sending, setSending] = useState(false)
  const [sent, setSent] = useState(null)

  useEffect(() => {
    Promise.all([getMenu(), getAddOns()])
      .then(([menuTree, addOnList]) => {
        setMenu(menuTree)
        setAddOns(addOnList)
        setCategoryId(menuTree.children[0]?.id ?? null)
      })
      .catch(() => setLoadError("Couldn't load the menu. Start the backend on port 8080, then reload."))
  }, [])

  // Open orders mark which tables are busy; the kitchen stream keeps them current.
  const refreshTables = () => getOpenOrders().then(setOpenOrders).catch(() => {})
  useEffect(() => {
    refreshTables()
  }, [])
  useKitchenFeed(refreshTables)

  if (loadError) return <p className="page-status alert">{loadError}</p>
  if (!menu) return <p className="page-status">Loading the menu…</p>

  const addOnsByCode = Object.fromEntries(addOns.map((a) => [a.code, a]))
  const ticketLines = lines.map((line) => ({
    key: line.key,
    name: line.item.name,
    basePrice: line.item.price,
    addOns: line.addOns.map((code) => ({ label: addOnsByCode[code].label, price: addOnsByCode[code].price })),
  }))
  const total = ticketLines.reduce((sum, line) => line.addOns.reduce((s, a) => s + a.price, sum + line.basePrice), 0)
  const selected = lines.find((line) => line.key === selectedKey)
  const category = menu.children.find((c) => c.id === categoryId) ?? menu.children[0]
  const tables = [...new Set([...TABLES, ...openOrders.map((o) => o.tableNumber)])].sort((a, b) => a - b)

  function addDish(item) {
    const key = nextLineKey
    setLines((current) => [...current, { key, item, addOns: [] }])
    setSelectedKey(key)
    setNextLineKey(key + 1)
    setError(null)
    setSent(null)
  }

  function toggleAddOn(code) {
    setLines((current) =>
      current.map((line) => {
        if (line.key !== selectedKey) return line
        const has = line.addOns.includes(code)
        return { ...line, addOns: has ? line.addOns.filter((c) => c !== code) : [...line.addOns, code] }
      }),
    )
  }

  function removeSelected() {
    const remaining = lines.filter((line) => line.key !== selectedKey)
    setLines(remaining)
    setSelectedKey(remaining.length ? remaining[remaining.length - 1].key : null)
  }

  // Places the order, then sends it to the kitchen as a command, in one go.
  async function sendOrder() {
    if (!table) {
      setError('Pick a table first.')
      return
    }
    if (lines.length === 0) {
      setError('Add at least one dish.')
      return
    }
    setSending(true)
    setError(null)
    try {
      const placed = await placeOrder({
        tableNumber: table,
        customerName: customer,
        notes,
        items: lines.map((line) => ({ menuItemId: line.item.id, addOns: line.addOns })),
      })
      try {
        await sendToKitchen(placed.orderId)
        setSent({ orderId: placed.orderId, table, toKitchen: true })
      } catch (e) {
        setSent({ orderId: placed.orderId, table, toKitchen: false, reason: e.message })
      }
      setLines([])
      setSelectedKey(null)
      setCustomer('')
      setNotes('')
      setTable(null)
      setTicketOpen(false)
    } catch (e) {
      setError(e.message)
    } finally {
      setSending(false)
    }
  }

  return (
    <div className="pos">
      <div className="page-head">
        <div>
          <h1 className="page-title">Take order</h1>
          <p className="page-lede">Pick a table, tap dishes onto the ticket, then send it to the kitchen.</p>
        </div>
      </div>

      <fieldset className="tables">
        <legend className="tables__legend">Table</legend>
        <div className="tables__grid">
          {tables.map((number) => {
            const here = openOrders.filter((o) => o.tableNumber === number)
            return (
              <button
                key={number}
                type="button"
                className="table-btn"
                aria-pressed={table === number}
                aria-label={`Table ${number}${here.length ? `, ${here.length} open order${here.length > 1 ? 's' : ''}` : ''}`}
                onClick={() => {
                  setTable(number)
                  setError(null)
                }}
              >
                <span className="table-btn__no">{number}</span>
                <span className="table-btn__dots" aria-hidden="true">
                  {here.slice(0, 3).map((o) => (
                    <span key={o.orderId} className={`dot dot--${o.status.toLowerCase()}`} />
                  ))}
                </span>
              </button>
            )
          })}
        </div>
      </fieldset>

      <div className="pos__grid">
        <section className="pos__menu" aria-label="Dishes">
          <div className="tabs" role="group" aria-label="Menu sections">
            {menu.children.map((c) => (
              <button
                key={c.id}
                type="button"
                className="tabs__tab"
                aria-pressed={c.id === category.id}
                onClick={() => setCategoryId(c.id)}
              >
                {c.name}
              </button>
            ))}
          </div>
          <DishGroup node={category} depth={0} onAdd={addDish} />
        </section>

        <aside className={`pos__ticket${ticketOpen ? ' is-open' : ''}`} aria-label="Order ticket">
          <button type="button" className="pos__ticket-toggle" aria-expanded={ticketOpen} onClick={() => setTicketOpen(!ticketOpen)}>
            <span>
              {table ? `Table ${table}` : 'No table'} · {lines.length} {lines.length === 1 ? 'dish' : 'dishes'}
            </span>
            <span className="num">{money(total)}</span>
          </button>

          <div className="pos__ticket-body">
            <Ticket
              variant="draft"
              table={table}
              corner={<PatternTag name="Builder" note="built line by line" />}
              footer={<TicketRow label="Total" value={money(total)} strong />}
            >
              {lines.length === 0 ? (
                <p className="ticket__empty">Tap a dish to add it.</p>
              ) : (
                <TicketLines lines={ticketLines} prices selectedKey={selectedKey} onSelect={setSelectedKey} />
              )}
              <TicketNote>{notes}</TicketNote>
            </Ticket>

            {selected && (
              <div className="tray" aria-label={`Extras for ${selected.item.name}`}>
                <p className="tray__title">
                  Extras for <strong>{selected.item.name}</strong>
                </p>
                <div className="tray__options">
                  {addOns.map((addOn) => (
                    <button
                      key={addOn.code}
                      type="button"
                      className="chip"
                      aria-pressed={selected.addOns.includes(addOn.code)}
                      onClick={() => toggleAddOn(addOn.code)}
                    >
                      {addOn.label} <span className="num">+{money(addOn.price)}</span>
                    </button>
                  ))}
                </div>
                <button type="button" className="btn btn--quiet btn--danger btn--small" onClick={removeSelected}>
                  Remove {selected.item.name}
                </button>
              </div>
            )}

            <div className="pos__fields">
              <label className="field">
                <span className="field__label">Customer name (optional)</span>
                <input className="field__input" value={customer} onChange={(e) => setCustomer(e.target.value)} />
              </label>
              <label className="field">
                <span className="field__label">Note for the kitchen</span>
                <input
                  className="field__input"
                  value={notes}
                  onChange={(e) => setNotes(e.target.value)}
                  placeholder="No onions"
                />
              </label>
            </div>

            {error && (
              <p className="alert" role="alert">
                {error}
              </p>
            )}
            <button className="btn btn--primary btn--block btn--large" onClick={sendOrder} disabled={sending}>
              {sending ? 'Sending…' : table ? `Send table ${table} to the kitchen` : 'Send to the kitchen'}
            </button>
          </div>

          {sent && (
            <p className={sent.toKitchen ? 'notice' : 'alert'} role="status">
              {sent.toKitchen
                ? `${sent.orderId} for table ${sent.table} is in the kitchen.`
                : `${sent.orderId} was placed but not sent: ${sent.reason}`}{' '}
              <a href={href('floor')}>See it on the floor</a>
            </p>
          )}
        </aside>
      </div>
    </div>
  )
}
