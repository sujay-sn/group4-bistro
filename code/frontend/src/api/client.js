// All backend calls go through here. Vite proxies /api to http://localhost:8080.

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
  return request(`/api/orders/${encodeURIComponent(orderId)}/advance`, { method: 'POST' })
}

export function sendToKitchen(orderId) {
  return request(`/api/kitchen/orders/${encodeURIComponent(orderId)}/send`, { method: 'POST' })
}

export function getKitchenQueue() {
  return request('/api/kitchen/queue')
}
