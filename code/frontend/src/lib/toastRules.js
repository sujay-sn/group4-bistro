// Which kitchen events become a toast, and for whom. Each toast goes to the people whose next
// move it creates, the same roles the backend lets make that move; managers hear everything.

const ANYONE = ['WAITER', 'CHEF', 'MANAGER']
const FLOOR = ['WAITER', 'MANAGER']
const KITCHEN = ['CHEF', 'MANAGER']

function itemCount(update) {
  const ticket = update.orders?.find((t) => t.orderId === update.orderId)
  if (!ticket) return null
  const count = ticket.lines?.length ?? ticket.items?.length ?? 0
  return `${count} ${count === 1 ? 'item' : 'items'}`
}

// One entry per kind of news: who hears it, what it says, the state colour, and where a tap goes.
function ruleFor(update) {
  switch (update.event) {
    case 'SENT_TO_KITCHEN':
      return { roles: KITCHEN, tone: 'PLACED', text: 'New ticket', detail: itemCount(update), link: 'kitchen' }
    case 'CANCELLED':
      return { roles: FLOOR, tone: 'CANCELLED', text: 'Cancelled by the kitchen', link: 'floor' }
    case 'SEND_UNDONE':
      return { roles: ANYONE, tone: 'PLACED', text: 'Pulled back off the rail', link: 'kitchen', undo: true }
    case 'CANCEL_UNDONE':
      return { roles: ANYONE, tone: 'PREPARING', text: 'Cancel undone, cooking again', link: 'kitchen', undo: true }
    case 'PAID':
      return { roles: ['MANAGER'], tone: 'PAID', text: 'Paid' }
    case 'STATUS_CHANGED':
      switch (update.status) {
        case 'PREPARING':
          return { roles: FLOOR, tone: 'PREPARING', text: 'Cooking now', link: 'floor' }
        case 'READY':
          return { roles: FLOOR, tone: 'READY', text: 'Ready at the pass', link: 'floor', urgent: true }
        case 'SERVED':
          return { roles: ['MANAGER'], tone: 'SERVED', text: 'Served, ready to pay', link: 'checkout' }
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
  if (!rule || !rule.roles.includes(staff.role)) return null
  const link =
    rule.link && rule.link !== page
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
    undo: Boolean(rule.undo),
  }
}
