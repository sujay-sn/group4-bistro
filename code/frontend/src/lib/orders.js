// Helpers for an order's next move. Every order and kitchen ticket from the backend carries
// nextStep (e.g. "start cooking", or null when no plain advance is allowed) and nextStepRoles,
// the staff roles the backend lets make that move. The screens read these instead of keeping
// their own copy of the rules.

// True if the signed-in staff member may make the order's next move.
export function canMakeNextStep(order, staff) {
  return Boolean(order.nextStep && staff && order.nextStepRoles.includes(staff.role))
}

// Button text for the next move: "start cooking" becomes "Start cooking".
export function nextStepLabel(order) {
  return order.nextStep.charAt(0).toUpperCase() + order.nextStep.slice(1)
}

// Who the order is waiting on, e.g. "Waiting for the chef to start cooking".
// The manager is left out when someone else can do it, since the manager can do everything.
export function waitingFor(order) {
  const roles = order.nextStepRoles.filter((role) => role !== 'MANAGER')
  const who = (roles.length ? roles : order.nextStepRoles).map((role) => `the ${role.toLowerCase()}`)
  return `Waiting for ${who.join(' or ')} to ${order.nextStep}`
}
