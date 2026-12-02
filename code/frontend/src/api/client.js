// All backend calls go through here. Vite proxies /api to http://localhost:8080.

async function request(path, options = {}) {
  const response = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  if (!response.ok) {
    throw new Error(`Request to ${path} failed with status ${response.status}`)
  }
  return response.json()
}

export function getMenu() {
  return request('/api/menu')
}

export function getMenuItem(itemId) {
  return request(`/api/menu/items/${encodeURIComponent(itemId)}`)
}