import { useEffect, useState } from 'react'
import { checkout, getOrder, getOrderTypes, getPricingStrategies } from '../api/client.js'

function money(amount) {
  return `$${amount.toFixed(2)}`
}

export default function CheckoutPage() {
  const [orderTypes, setOrderTypes] = useState([])
  const [strategies, setStrategies] = useState([])
  const [loadError, setLoadError] = useState(null)

  const [orderIdInput, setOrderIdInput] = useState('')
  const [order, setOrder] = useState(null)
  const [orderType, setOrderType] = useState('DINE_IN')
  const [strategy, setStrategy] = useState('REGULAR')
  const [receipt, setReceipt] = useState(null)
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    Promise.all([getOrderTypes(), getPricingStrategies()])
      .then(([types, pricing]) => {
        setOrderTypes(types)
        setStrategies(pricing)
      })
      .catch((e) => setLoadError(e.message))
  }, [])

  async function findOrder(e) {
    e.preventDefault()
    const orderId = orderIdInput.trim().toUpperCase()
    if (!orderId) return
    setBusy(true)
    setError(null)
    setReceipt(null)
    try {
      setOrder(await getOrder(orderId))
    } catch (err) {
      setOrder(null)
      setError(err.status === 404 ? `No order with id ${orderId}.` : err.message)
    } finally {
      setBusy(false)
    }
  }

  async function pay() {
    setBusy(true)
    setError(null)
    try {
      const result = await checkout(order.orderId, orderType, strategy)
      setReceipt(result)
      setOrder(await getOrder(order.orderId))
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  if (loadError) return <p className="error">{loadError}</p>

  const served = order && order.status === 'SERVED'

  return (
    <section className="checkout">
      <h1>Checkout</h1>
      <p className="muted">Look up a served order, pick dine-in or takeout and a pricing option, then pay through the POS.</p>

      <form className="checkout-lookup" onSubmit={findOrder}>
        <input
          value={orderIdInput}
          onChange={(e) => setOrderIdInput(e.target.value)}
          placeholder="Order id, e.g. ORD-1001"
          aria-label="Order id"
        />
        <button className="nav-btn active" type="submit" disabled={busy}>
          Find order
        </button>
      </form>
      {error && <p className="error">{error}</p>}

      {order && (
        <div className="card">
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
          <div className="ticket-total">
            <span>Subtotal</span>
            <span>{money(order.subtotal)}</span>
          </div>

          {!served && order.status !== 'PAID' && (
            <p className="muted">This order is {order.status}. It can be checked out once it has been served.</p>
          )}

          {served && (
            <>
              <h2>Order type</h2>
              <div className="option-grid">
                {orderTypes.map((type) => (
                  <button
                    key={type.key}
                    type="button"
                    className={orderType === type.key ? 'option on' : 'option'}
                    onClick={() => setOrderType(type.key)}
                  >
                    <span className="item-name">{type.name}</span>
                    <span className="muted small">{type.chargeDescription}</span>
                  </button>
                ))}
              </div>

              <h2>Pricing</h2>
              <div className="option-grid">
                {strategies.map((option) => (
                  <button
                    key={option.key}
                    type="button"
                    className={strategy === option.key ? 'option on' : 'option'}
                    onClick={() => setStrategy(option.key)}
                  >
                    <span className="item-name">{option.name}</span>
                  </button>
                ))}
              </div>

              <button className="primary-btn" onClick={pay} disabled={busy}>
                {busy ? 'Paying...' : 'Pay'}
              </button>
            </>
          )}
        </div>
      )}

      {receipt && (
        <div className="card receipt">
          <h2>
            Receipt · {receipt.orderType} · {receipt.orderId}
          </h2>
          <ul className="receipt-lines">
            <li>
              <span>Subtotal</span>
              <span>{money(receipt.subtotal)}</span>
            </li>
            <li>
              <span>{receipt.pricingStrategy}</span>
              <span>{money(receipt.afterPricing)}</span>
            </li>
            <li>
              <span>{receipt.chargeDescription}</span>
              <span>+{money(receipt.orderTypeCharge)}</span>
            </li>
            <li className="receipt-total">
              <span>Amount due</span>
              <span>{money(receipt.amountDue)}</span>
            </li>
          </ul>
          <p className={receipt.payment.success ? 'receipt-paid' : 'error'}>
            {receipt.payment.success
              ? `Paid: ${receipt.payment.message} (${receipt.payment.transactionId}). The order is now ${receipt.status}.`
              : `${receipt.payment.message}. The order is still ${receipt.status}.`}
          </p>
        </div>
      )}
    </section>
  )
}
