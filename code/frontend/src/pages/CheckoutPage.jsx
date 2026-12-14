import { useEffect, useRef, useState } from 'react'
import {
  checkout,
  getOpenOrders,
  getOrder,
  getOrderTypes,
  getPaymentOptions,
  getPricingStrategies,
  getQuote,
} from '../api/client.js'
import { loadStripe } from '../api/stripe.js'
import Segmented from '../components/Segmented.jsx'
import { Ticket, TicketLines, TicketRow } from '../components/Ticket.jsx'
import { href, navigate } from '../router.js'
import { amount, money } from '../lib/format.js'
import { useKitchenFeed } from '../lib/kitchenFeed.jsx'
import { PatternTag } from '../lib/patternLens.jsx'

// The bill's lines in the order the checkout template works them out: subtotal, pricing
// strategy, order-type charge, amount due. Works for a quote (before paying) and a receipt.
function BillRows({ bill }) {
  const discount = bill.subtotal - bill.afterPricing
  return (
    <div className="bill">
      <TicketRow label="Subtotal" value={amount(bill.subtotal)} />
      <TicketRow label={bill.pricingStrategy} value={discount > 0 ? `−${amount(discount)}` : amount(0)} />
      <TicketRow label={bill.chargeDescription} value={`+${amount(bill.orderTypeCharge)}`} />
      <TicketRow label="Amount due" value={money(bill.amountDue)} strong />
      <PatternTag name="Template Method" note="same steps, every checkout" />
    </div>
  )
}

// The card field is drawn by Stripe inside its own frame, so it takes the page's colours from here.
function cardFieldStyle() {
  const root = getComputedStyle(document.documentElement)
  const token = (name, fallback) => root.getPropertyValue(name).trim() || fallback
  return {
    base: {
      color: token('--fg', '#1e2230'),
      fontFamily: getComputedStyle(document.body).fontFamily,
      fontSize: '16px',
      '::placeholder': { color: token('--fg-muted', '#4f5666') },
    },
    invalid: { color: token('--void-fg', '#c41e3a') },
  }
}

export default function CheckoutPage({ orderId }) {
  const [orderTypes, setOrderTypes] = useState([])
  const [strategies, setStrategies] = useState([])
  const [paymentOptions, setPaymentOptions] = useState({ cardEnabled: false, publishableKey: null })
  const [served, setServed] = useState([])
  const [loadError, setLoadError] = useState(null)

  const [order, setOrder] = useState(null)
  const [orderType, setOrderType] = useState('DINE_IN')
  const [strategy, setStrategy] = useState('REGULAR')
  const [paymentMethod, setPaymentMethod] = useState('POS')
  const [quote, setQuote] = useState(null)
  const [receipt, setReceipt] = useState(null)
  const [paidWith, setPaidWith] = useState('POS')
  const [error, setError] = useState(null)
  const [paying, setPaying] = useState(false)
  const [lookup, setLookup] = useState('')

  // Stripe's card field, shown only while paying a served order by card.
  const cardMountRef = useRef(null)
  const stripeRef = useRef(null)
  const cardRef = useRef(null)
  const [cardReady, setCardReady] = useState(false)
  const [cardComplete, setCardComplete] = useState(false)
  const [cardError, setCardError] = useState(null)

  const servedNow = Boolean(order && order.status === 'SERVED' && !receipt)
  const payingByCard = servedNow && paymentMethod === 'CARD'

  useEffect(() => {
    Promise.all([getOrderTypes(), getPricingStrategies(), getPaymentOptions()])
      .then(([types, pricing, payment]) => {
        setOrderTypes(types)
        setStrategies(pricing)
        setPaymentOptions(payment)
      })
      .catch((e) => setLoadError(e.message))
  }, [])

  function refreshServed() {
    return getOpenOrders()
      .then((open) => setServed(open.filter((o) => o.status === 'SERVED')))
      .catch(() => {})
  }

  // Served orders are the ones ready to pay; the kitchen stream says when one is served or paid.
  useEffect(() => {
    refreshServed()
  }, [])
  useKitchenFeed(refreshServed)

  // The order in the address is the one being checked out.
  useEffect(() => {
    setReceipt(null)
    setQuote(null)
    setError(null)
    if (!orderId) {
      setOrder(null)
      return
    }
    getOrder(orderId)
      .then(setOrder)
      .catch((e) => {
        setOrder(null)
        setError(e.status === 404 ? `There's no order ${orderId}. Check the number on the ticket.` : e.message)
      })
  }, [orderId])

  // Re-price whenever the order type or pricing changes, so the bill shows what each choice does.
  useEffect(() => {
    if (!order || order.status !== 'SERVED' || receipt) return
    let current = true
    getQuote(order.orderId, orderType, strategy)
      .then((q) => current && setQuote(q))
      .catch((e) => current && setError(e.message))
    return () => {
      current = false
    }
  }, [order, orderType, strategy, receipt])

  // Mount Stripe's card field while paying by card; take it down otherwise.
  useEffect(() => {
    if (!payingByCard || !paymentOptions.publishableKey) return undefined
    let cancelled = false
    let card = null
    const darkMode = window.matchMedia('(prefers-color-scheme: dark)')
    const restyle = () => card && card.update({ style: cardFieldStyle() })
    loadStripe(paymentOptions.publishableKey)
      .then((stripe) => {
        if (cancelled || !cardMountRef.current) return
        card = stripe.elements().create('card', { hidePostalCode: true, style: cardFieldStyle() })
        card.on('change', (event) => {
          setCardComplete(event.complete)
          setCardError(event.error ? event.error.message : null)
        })
        card.mount(cardMountRef.current)
        // The field's colours were read once; read them again when light/dark mode changes.
        darkMode.addEventListener('change', restyle)
        stripeRef.current = stripe
        cardRef.current = card
        setCardReady(true)
      })
      .catch((e) => {
        if (!cancelled) setCardError(e.message)
      })
    return () => {
      cancelled = true
      darkMode.removeEventListener('change', restyle)
      if (card) card.destroy()
      stripeRef.current = null
      cardRef.current = null
      setCardReady(false)
      setCardComplete(false)
      setCardError(null)
    }
  }, [payingByCard, paymentOptions.publishableKey])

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
    setPaying(true)
    setError(null)
    try {
      const byCard = paymentMethod === 'CARD'
      const payment = byCard ? await cardPayment() : {}
      const result = await checkout(order.orderId, orderType, strategy, payment)
      setPaidWith(byCard ? 'CARD' : 'POS')
      setReceipt(result)
      setOrder(await getOrder(order.orderId))
      refreshServed()
    } catch (e) {
      setError(e.message)
    } finally {
      setPaying(false)
    }
  }

  function findOrder(e) {
    e.preventDefault()
    const id = lookup.trim().toUpperCase()
    if (id) navigate('checkout', id)
  }

  if (loadError) return <p className="page-status alert">{loadError}</p>

  const bill = receipt ?? quote
  const cardMissing = payingByCard && !cardComplete
  const paymentChoices = [
    { key: 'POS', name: 'POS terminal', detail: 'Card terminal at the counter' },
    ...(paymentOptions.cardEnabled ? [{ key: 'CARD', name: 'Card', detail: 'Online through Stripe, test mode' }] : []),
  ]

  return (
    <div className="checkout">
      <div className="page-head">
        <div>
          <h1 className="page-title">Checkout</h1>
          <p className="page-lede">Pick a served table, choose how they're paying, and the bill updates before you charge it.</p>
        </div>
      </div>

      <div className="checkout__grid">
        <div className="checkout__controls">
          <section className="panel" aria-labelledby="served-title">
            <h2 id="served-title" className="panel__title">
              Ready to pay
            </h2>
            {served.length === 0 ? (
              <p className="empty">No served tables yet. Orders appear here once they're marked served.</p>
            ) : (
              <ul className="pick-list">
                {served.map((o) => (
                  <li key={o.orderId}>
                    <a className="pick-list__item" href={href('checkout', o.orderId)} aria-current={o.orderId === orderId ? 'true' : undefined}>
                      <span className="pick-list__table">Table {o.tableNumber}</span>
                      <span className="pick-list__id">{o.orderId}</span>
                      <span className="num">{money(o.subtotal)}</span>
                    </a>
                  </li>
                ))}
              </ul>
            )}
            <form className="lookup" onSubmit={findOrder}>
              <label className="field">
                <span className="field__label">Or find an order by number</span>
                <span className="lookup__row">
                  <input className="field__input" value={lookup} onChange={(e) => setLookup(e.target.value)} placeholder="ORD-1001" />
                  <button className="btn btn--secondary" type="submit">
                    Find
                  </button>
                </span>
              </label>
            </form>
          </section>

          {servedNow && (
            <section className="panel" aria-label="Payment options">
              <Segmented
                name="orderType"
                legend="Order type"
                tag={<PatternTag name="Template Method" note="subclass per type" />}
                options={orderTypes.map((t) => ({ key: t.key, name: t.name, detail: t.chargeDescription }))}
                value={orderType}
                onChange={setOrderType}
              />
              <Segmented
                name="pricing"
                legend="Pricing"
                tag={<PatternTag name="Strategy" />}
                options={strategies.map((s) => ({ key: s.key, name: s.name }))}
                value={strategy}
                onChange={setStrategy}
              />
              {paymentOptions.cardEnabled && (
                <Segmented
                  name="payment"
                  legend="Payment"
                  tag={<PatternTag name="Adapter" note="one interface, two payment systems" />}
                  options={paymentChoices}
                  value={paymentMethod}
                  onChange={setPaymentMethod}
                />
              )}
              {payingByCard && (
                <div className="card-payment">
                  <div className="card-field" ref={cardMountRef} />
                  {!cardReady && !cardError && <p className="card-payment__note">Loading the secure card field…</p>}
                  {cardError && <p className="card-payment__error">{cardError}</p>}
                  <p className="card-payment__note">
                    Test mode, no real money moves: card 4242 4242 4242 4242, any future date, any CVC.
                  </p>
                </div>
              )}
              <button className="btn btn--primary btn--block btn--large" onClick={pay} disabled={paying || !quote || cardMissing}>
                {paying
                  ? 'Charging…'
                  : quote
                    ? `Charge ${money(quote.amountDue)}${payingByCard ? ' by card' : ''}`
                    : 'Working out the bill…'}
              </button>
            </section>
          )}

          {error && (
            <p className="alert" role="alert">
              {error}
            </p>
          )}
        </div>

        <div className="checkout__receipt">
          {order ? (
            <Ticket
              variant="receipt"
              table={order.tableNumber}
              orderId={order.orderId}
              status={receipt || order.status === 'PAID' ? order.status : null}
              corner={order.customerName && <span className="ticket__guest">{order.customerName}</span>}
            >
              <TicketLines lines={order.items} prices />
              <hr className="ticket__rule" />
              {bill ? (
                <BillRows bill={bill} />
              ) : (
                <TicketRow label="Subtotal" value={amount(order.subtotal)} />
              )}
              {receipt && (
                <p className={receipt.payment.success ? 'ticket__approval' : 'ticket__error'}>
                  {paidWith === 'CARD' ? 'Card (Stripe)' : 'POS terminal'}: {receipt.payment.message}
                  {receipt.payment.transactionId && ` · ${receipt.payment.transactionId}`}
                  <PatternTag name="Adapter" note={paidWith === 'CARD' ? 'Stripe API' : 'legacy terminal'} />
                </p>
              )}
              {!servedNow && !receipt && order.status !== 'PAID' && (
                <p className="ticket__waiting">
                  This order is {order.status.toLowerCase()}. It can be checked out once it's served.
                </p>
              )}
              {!receipt && order.status === 'PAID' && <p className="ticket__waiting">Already paid.</p>}
            </Ticket>
          ) : (
            <p className="empty empty--receipt">Pick a table on the left to see its bill.</p>
          )}
          {receipt && receipt.payment.success && (
            <a className="btn btn--secondary btn--block" href={href('checkout')}>
              Next table
            </a>
          )}
        </div>
      </div>
    </div>
  )
}
