import { amount } from '../lib/format.js'
import { PatternTag } from '../lib/patternLens.jsx'
import StateStamp from './StateStamp.jsx'

// The order ticket: the one paper object in the app. The same ticket is built on the
// Take order screen, hangs on the kitchen rail, sits in a lane on the Floor, and becomes
// the receipt at checkout. variant picks its size: "draft", "rail", "lane" or "receipt".
export function Ticket({ variant = 'rail', table, orderId, status, corner, footer, className = '', children, ...rest }) {
  return (
    <article className={`ticket ticket--${variant} ${className}`} {...rest}>
      <div className="ticket__paper">
        <header className="ticket__head">
          <div className="ticket__table">
            <span className="ticket__table-label">Table</span>
            <span className="ticket__table-no">{table || '–'}</span>
          </div>
          <div className="ticket__corner">
            <span className="ticket__corner-row">
              {orderId && <span className="ticket__id">{orderId}</span>}
              {corner}
            </span>
            {status && <StateStamp status={status} className="ticket__stamp" />}
          </div>
        </header>
        <div className="ticket__body">{children}</div>
        {footer && <footer className="ticket__foot">{footer}</footer>}
      </div>
    </article>
  )
}

// Item lines as a kitchen ticket prints them: the dish, then each add-on on its own indented
// line. Lines come from the backend's { name, basePrice, addOns: [{ label, price }] } shape.
// With onSelect, each line is a button (the Take order screen picks a line to add extras to).
export function TicketLines({ lines, prices = false, selectedKey, onSelect }) {
  return (
    <ul className="ticket__lines">
      {lines.map((line, index) => {
        const key = line.key ?? index
        const content = (
          <>
            <span className="ticket__line">
              <span className="ticket__dish">{line.name}</span>
              {prices && <span className="ticket__price">{amount(line.basePrice)}</span>}
            </span>
            {line.addOns.map((addOn, addOnIndex) => (
              <span key={addOnIndex} className="ticket__line ticket__line--mod">
                <span className="ticket__dish">+ {addOn.label}</span>
                {prices && <span className="ticket__price">{amount(addOn.price)}</span>}
              </span>
            ))}
            {line.addOns.length > 0 && <PatternTag name="Decorator" note={`${line.addOns.length} wrapped`} />}
          </>
        )
        return (
          <li key={key} className={selectedKey === key ? 'is-selected' : undefined}>
            {onSelect ? (
              <button type="button" className="ticket__line-btn" aria-pressed={selectedKey === key} onClick={() => onSelect(key)}>
                {content}
              </button>
            ) : (
              content
            )}
          </li>
        )
      })}
    </ul>
  )
}

// The kitchen note, printed as its own boxed line so a cook can't miss it.
export function TicketNote({ children }) {
  if (!children) return null
  return (
    <p className="ticket__note">
      <span className="ticket__note-label">Note</span> {children}
    </p>
  )
}

// A label and amount on the receipt or total line.
export function TicketRow({ label, value, strong = false, muted = false }) {
  return (
    <div className={`ticket__row${strong ? ' ticket__row--strong' : ''}${muted ? ' ticket__row--muted' : ''}`}>
      <span>{label}</span>
      <span className="ticket__price">{value}</span>
    </div>
  )
}
