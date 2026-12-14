// Formatting shared by every screen.

// "$16.75", for totals and buttons.
export function money(amount) {
  return `$${amount.toFixed(2)}`
}

// "16.75", for the price column printed on a ticket.
export function amount(value) {
  return value.toFixed(2)
}

// Minutes and seconds since an ISO time, e.g. "4:07". Null when the time is unknown.
export function elapsed(sinceIso, now) {
  if (!sinceIso) return null
  const seconds = Math.max(0, Math.floor((now - Date.parse(sinceIso)) / 1000))
  const minutes = Math.floor(seconds / 60)
  return `${minutes}:${String(seconds % 60).padStart(2, '0')}`
}

export function minutesSince(sinceIso, now) {
  return sinceIso ? (now - Date.parse(sinceIso)) / 60000 : 0
}

// "WAITER" becomes "Waiter".
export function roleName(role) {
  return role.charAt(0) + role.slice(1).toLowerCase()
}
