// All backend calls go through here. Vite proxies /api to http://localhost:8080.
// Calls that move an order mark it as this screen's own move first (see lib/myMoves.js).

import { markMine } from '../lib/myMoves.js'

async function request(path, options = {}) {
  const response = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  if (!response.ok) {
    // Some endpoints explain a refusal in an { "error": "..." } body (e.g. 409 on an order move).
    let message = `Request to ${path} failed with status ${response.status}`
    try {
      const body = await response.json()
      if (body && body.error) message = body.error
    } catch {
      // No JSON body: keep the generic message.
    }
    const error = new Error(message)
    error.status = response.status
    throw error
  }
  // 204 No Content (e.g. logout) has no body to read.
  if (response.status === 204) return null
  return response.json()
}

export function getMenu() {
  return request('/api/menu')
}

export function getMenuItem(itemId) {
  return request(`/api/menu/items/${encodeURIComponent(itemId)}`)
}

export function getAddOns() {
  return request('/api/orders/add-ons')
}

export function placeOrder(order) {
  return request('/api/orders', { method: 'POST', body: JSON.stringify(order) })
}

export function getOrder(orderId) {
  return request(`/api/orders/${encodeURIComponent(orderId)}`)
}

export function advanceOrder(orderId) {
  markMine(orderId)
  return request(`/api/orders/${encodeURIComponent(orderId)}/advance`, { method: 'POST' })
}

export function sendToKitchen(orderId) {
  markMine(orderId)
  return request(`/api/kitchen/orders/${encodeURIComponent(orderId)}/send`, { method: 'POST' })
}

export function cancelKitchenOrder(orderId) {
  markMine(orderId)
  return request(`/api/kitchen/orders/${encodeURIComponent(orderId)}/cancel`, { method: 'POST' })
}

export function undoKitchenCommand() {
  markMine('undo')
  return request('/api/kitchen/undo', { method: 'POST' })
}

// Live kitchen updates over Server-Sent Events. The browser keeps one connection open,
// gets a "kitchen" message for every change, and reconnects on its own if it drops.
// Returns a function that closes the connection.
export function watchKitchen({ onUpdate, onConnectionChange }) {
  const source = new EventSource('/api/kitchen/stream')
  source.addEventListener('kitchen', (message) => onUpdate(JSON.parse(message.data)))
  source.onopen = () => onConnectionChange(true)
  source.onerror = () => onConnectionChange(false)
  return () => source.close()
}

// Every order still in progress (not paid or cancelled), oldest first.
export function getOpenOrders() {
  return request('/api/orders')
}

export function getKitchenQueue() {
  return request('/api/kitchen/queue')
}

// Sign-in: the session cookie set by login signs every later request.

export function login(username, password) {
  return request('/api/auth/login', { method: 'POST', body: JSON.stringify({ username, password }) })
}

export function logout() {
  return request('/api/auth/logout', { method: 'POST' })
}

// The signed-in staff member ({ username, role }), or null if nobody is signed in.
export async function getCurrentStaff() {
  try {
    return await request('/api/auth/me')
  } catch (e) {
    if (e.status === 401) return null
    throw e
  }
}

// Checkout

export function getPricingStrategies() {
  return request('/api/pricing/strategies')
}

export function getOrderTypes() {
  return request('/api/checkout/order-types')
}

// What a served order will cost with these options, without paying.
export function getQuote(orderId, orderType, pricingStrategy) {
  return request('/api/checkout/quote', {
    method: 'POST',
    body: JSON.stringify({ orderId, orderType, pricingStrategy }),
  })
}

// Whether checkout can take cards: { cardEnabled, publishableKey }.
export function getPaymentOptions() {
  return request('/api/checkout/payment-options')
}

// payment is optional: { paymentMethod: 'CARD', cardPaymentMethodId: 'pm_...' } to pay by card;
// left out, the order is paid at the POS terminal.
export function checkout(orderId, orderType, pricingStrategy, payment = {}) {
  markMine(orderId)
  return request('/api/checkout', {
    method: 'POST',
    body: JSON.stringify({ orderId, orderType, pricingStrategy, ...payment }),
  })
}
