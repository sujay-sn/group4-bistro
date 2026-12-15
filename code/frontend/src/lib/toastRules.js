// What each kitchen event says as a toast. A toast confirms a move once the server has done it:
// OrderToasts shows it only on the screen that made the move, whatever the role.

// Who may open each screen a toast links to (kept in step with STAFF_PAGES in App.jsx).
const LINK_ROLES = {
  kitchen: ['WAITER', 'CHEF', 'MANAGER'],
  floor: ['WAITER', 'MANAGER'],
  checkout: ['WAITER', 'MANAGER'],
}

function itemCount(update) {
  const ticket = update.orders?.find((t) => t.orderId === update.orderId)
  if (!ticket) return null
  const count = ticket.lines?.length ?? ticket.items?.length ?? 0
  return `${count} ${count === 1 ? 'item' : 'items'}`
}

// One entry per kind of move: the confirmation, the state colour, and where a tap goes next.
function ruleFor(update) {
  switch (update.event) {
    case 'SENT_TO_KITCHEN':
      return { tone: 'PLACED', text: 'Sent to the kitchen', detail: itemCount(update), link: 'kitchen' }
    case 'CANCELLED':
      return { tone: 'CANCELLED', text: 'Order cancelled', link: 'floor' }
    case 'SEND_UNDONE':
      return { tone: 'PLACED', text: 'Send undone, pulled back off the rail', link: 'kitchen' }
    case 'CANCEL_UNDONE':
      return { tone: 'PREPARING', text: 'Cancel undone, cooking again', link: 'kitchen' }
    case 'PAID':
      return { tone: 'PAID', text: 'Payment complete' }
    case 'STATUS_CHANGED':
      switch (update.status) {
        case 'PREPARING':
          return { tone: 'PREPARING', text: 'Started cooking', link: 'kitchen' }
        case 'READY':
          return { tone: 'READY', text: 'Marked ready at the pass', link: 'floor' }
        case 'SERVED':
          return { tone: 'SERVED', text: 'Marked served, ready to pay', link: 'checkout' }
        default:
          return null
      }
    default:
      return null
  }
}

const LINK_LABELS = { kitchen: 'Open kitchen', floor: 'Open floor', checkout: 'Check out' }

// The toast for this event as seen by this staff member on this page, or null for none.
export function toastFor(update, staff, page) {
  if (!staff || !update.orderId) return null
  const rule = ruleFor(update)
  if (!rule) return null
  const link =
    rule.link && rule.link !== page && LINK_ROLES[rule.link].includes(staff.role)
      ? {
          page: rule.link,
          params: rule.link === 'checkout' ? [update.orderId] : [],
          label: LINK_LABELS[rule.link],
        }
      : null
  return {
    tone: rule.tone,
    table: update.tableNumber,
    orderId: update.orderId,
    text: rule.text,
    detail: rule.detail ?? null,
    link,
    urgent: Boolean(rule.urgent),
  }
}
