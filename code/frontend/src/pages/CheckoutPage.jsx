import { useEffect, useRef, useState } from 'react'
import { checkout, getOrder, getOrderTypes, getPaymentOptions, getPricingStrategies } from '../api/client.js'
import { loadStripe } from '../api/stripe.js'

function money(amount) {
  return `$${amount.toFixed(2)}`
}

// The card field is drawn by Stripe, so it takes its colours from the page theme here.
function cardFieldStyle() {
  const theme = getComputedStyle(document.documentElement)
  return {
    base: {
      color: theme.getPropertyValue('--text').trim() || '#1f1d1a',
      fontFamily: getComputedStyle(document.body).fontFamily,
      fontSize: '16px',
      '::placeholder': { color: theme.getPropertyValue('--muted').trim() || '#6b665e' },
    },
    invalid: { color: '#c0392b' },
  }
}

export default function CheckoutPage() {
  const [orderTypes, setOrderTypes] = useState([])
  const [strategies, setStrategies] = useState([])
  const [paymentOptions, setPaymentOptions] = useState({ cardEnabled: false, publishableKey: null })
  const [loadError, setLoadError] = useState(null)

  const [orderIdInput, setOrderIdInput] = useState('')
  const [order, setOrder] = useState(null)
  const [orderType, setOrderType] = useState('DINE_IN')
  const [strategy, setStrategy] = useState('REGULAR')
  const [paymentMethod, setPaymentMethod] = useState('POS')
  const [receipt, setReceipt] = useState(null)
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  // Stripe's card field, shown only while paying a served order by card.
  const cardMountRef = useRef(null)
  const stripeRef = useRef(null)
  const cardRef = useRef(null)
  const [cardReady, setCardReady] = useState(false)
  const [cardComplete, setCardComplete] = useState(false)
  const [cardError, setCardError] = useState(null)

  const served = Boolean(order && order.status === 'SERVED')
  const payingByCard = served && paymentMethod === 'CARD'

  useEffect(() => {
    Promise.all([getOrderTypes(), getPricingStrategies(), getPaymentOptions()])
      .then(([types, pricing, payment]) => {
        setOrderTypes(types)
        setStrategies(pricing)
        setPaymentOptions(payment)
      })
      .catch((e) => setLoadError(e.message))
  }, [])

  useEffect(() => {
    if (!payingByCard || !paymentOptions.publishableKey) return undefined
    let cancelled = false
    let card = null
    loadStripe(paymentOptions.publishableKey)
      .then((stripe) => {
        if (cancelled || !cardMountRef.current) return
        card = stripe.elements().create('card', { hidePostalCode: true, style: cardFieldStyle() })
        card.on('change', (event) => {
          setCardComplete(event.complete)
          setCardError(event.error ? event.error.message : null)
        })
        card.mount(cardMountRef.current)
        stripeRef.current = stripe
        cardRef.current = card
        setCardReady(true)
      })
      .catch((e) => {
        if (!cancelled) setCardError(e.message)
      })
    return () => {
      cancelled = true
      if (card) card.destroy()
      stripeRef.current = null
      cardRef.current = null
      setCardReady(false)
      setCardComplete(false)
      setCardError(null)
    }
  }, [payingByCard, paymentOptions.publishableKey])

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

  // For a card payment, Stripe turns the card into a payment method id ("pm_...") in the browser;
  // only that id is sent to our server, which then charges it through Stripe.
  async function cardPayment() {
    if (!stripeRef.current || !cardRef.current) {
      throw new Error('The card field is still loading.')
    }
    const { paymentMethod: card, error: cardProblem } = await stripeRef.current.createPaymentMethod({
      type: 'card',
      card: cardRef.current,
    })
    if (cardProblem) throw new Error(cardProblem.message)
    return { paymentMethod: 'CARD', cardPaymentMethodId: card.id }
  }

  async function pay() {
    setBusy(true)
    setError(null)
    try {
      const payment = paymentMethod === 'CARD' ? await cardPayment() : {}
      const result = await checkout(order.orderId, orderType, strategy, payment)
      setReceipt(result)
      setOrder(await getOrder(order.orderId))
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  if (loadError) return <p className="error">{loadError}</p>

  const paymentChoices = [
    { key: 'POS', name: 'POS terminal', detail: 'The card terminal at the counter' },
    ...(paymentOptions.cardEnabled
      ? [{ key: 'CARD', name: 'Card', detail: 'Online through Stripe (test mode)' }]
      : []),
  ]

  return (
    <section className="checkout">
      <h1>Checkout</h1>
      <p className="muted">
        Look up a served order, pick dine-in or takeout and a pricing option, then pay at the POS terminal
        {paymentOptions.cardEnabled ? ' or by card' : ''}.
      </p>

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

              <h2>Payment</h2>
              <div className="option-grid">
                {paymentChoices.map((choice) => (
                  <button
                    key={choice.key}
                    type="button"
                    className={paymentMethod === choice.key ? 'option on' : 'option'}
                    onClick={() => setPaymentMethod(choice.key)}
                  >
                    <span className="item-name">{choice.name}</span>
                    <span className="muted small">{choice.detail}</span>
                  </button>
                ))}
              </div>

              {paymentMethod === 'CARD' && (
                <div className="card-payment">
                  <div className="card-field" ref={cardMountRef} />
                  {!cardReady && !cardError && <p className="muted small">Loading the secure card field...</p>}
                  {cardError && <p className="error small">{cardError}</p>}
                  <p className="muted small">
                    Test mode, no real money moves: use card 4242 4242 4242 4242 with any future date and any CVC.
                  </p>
                </div>
              )}

              <button
                className="primary-btn"
                onClick={pay}
                disabled={busy || (paymentMethod === 'CARD' && !cardComplete)}
              >
                {busy ? 'Paying...' : paymentMethod === 'CARD' ? 'Pay by card' : 'Pay'}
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
