import { useEffect, useState } from 'react'
import MenuPage from './pages/MenuPage.jsx'
import TakeOrderPage from './pages/TakeOrderPage.jsx'
import FloorPage from './pages/FloorPage.jsx'
import KitchenPage from './pages/KitchenPage.jsx'
import CheckoutPage from './pages/CheckoutPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import OrderToasts from './components/OrderToasts.jsx'
import { getCurrentStaff, logout } from './api/client.js'
import { href, navigate, useRoute } from './router.js'
import { roleName } from './lib/format.js'
import { KitchenFeedProvider } from './lib/kitchenFeed.jsx'
import { PatternLensProvider, usePatternLens } from './lib/patternLens.jsx'
import { ScreenSettledContext } from './lib/settled.js'

// The staff screens, in the order an order travels through them. roles: who may open the
// screen (any signed-in role if left out).
const STAFF_PAGES = [
  { key: 'order', label: 'Take order', roles: ['WAITER', 'MANAGER'] },
  { key: 'floor', label: 'Floor', roles: ['WAITER', 'MANAGER'] },
  { key: 'kitchen', label: 'Kitchen' },
  { key: 'checkout', label: 'Checkout', roles: ['WAITER', 'MANAGER'] },
]

// Where each role lands after signing in.
const HOME_PAGE = { WAITER: 'order', CHEF: 'kitchen', MANAGER: 'floor' }

function canOpen(page, staff) {
  return Boolean(staff) && (!page.roles || page.roles.includes(staff.role))
}

function PatternsToggle() {
  const { on, toggle } = usePatternLens()
  return (
    <button type="button" className="lens-toggle" aria-pressed={on} onClick={toggle} title="Show design patterns (P)">
      <span className="lens-toggle__box" aria-hidden="true" />
      <span className="lens-toggle__label">Patterns</span>
    </button>
  )
}

function Shell() {
  const { page, params } = useRoute()
  const [staff, setStaff] = useState(null)
  const [checkingSignIn, setCheckingSignIn] = useState(true)
  const [settled, setSettled] = useState(false)

  // A screen counts as settled shortly after it opens. Stamps that appear after that (a state
  // change) land with a press; opening a screen full of tickets doesn't set them all off.
  useEffect(() => {
    setSettled(false)
    const timer = setTimeout(() => setSettled(true), 900)
    return () => clearTimeout(timer)
  }, [page])

  useEffect(() => {
    getCurrentStaff()
      .then(setStaff)
      .catch(() => setStaff(null))
      .finally(() => setCheckingSignIn(false))
  }, [])

  const staffPage = STAFF_PAGES.find((p) => p.key === page)
  const visiblePages = STAFF_PAGES.filter((p) => canOpen(p, staff))

  // An empty address goes to the signed-in staff member's home screen, or the menu for guests.
  useEffect(() => {
    if (!checkingSignIn && page === '') {
      navigate(staff ? HOME_PAGE[staff.role] : 'menu')
    }
  }, [checkingSignIn, page, staff])

  function signedIn(who) {
    setStaff(who)
    // Back to the screen that asked for sign-in, if this role may open it.
    const wanted = STAFF_PAGES.find((p) => p.key === page)
    navigate(wanted && canOpen(wanted, who) ? page : HOME_PAGE[who.role], ...(wanted ? params : []))
  }

  async function signOut() {
    try {
      await logout()
    } finally {
      setStaff(null)
      navigate('menu')
    }
  }

  let content
  if (checkingSignIn) {
    content = <p className="page-status">Checking who is signed in…</p>
  } else if (page === 'menu') {
    content = <MenuPage staff={staff} />
  } else if (page === 'login' || (staffPage && !staff)) {
    content = <LoginPage onSignedIn={signedIn} reason={staffPage && !staff ? staffPage.label : null} />
  } else if (staffPage && !canOpen(staffPage, staff)) {
    content = (
      <div className="page-status">
        <p>
          {staffPage.label} is for {staffPage.roles.map((r) => roleName(r).toLowerCase() + 's').join(' and ')}.
          You're signed in as {roleName(staff.role).toLowerCase()}.
        </p>
        <a className="btn btn--secondary" href={href(HOME_PAGE[staff.role])}>
          Go to {STAFF_PAGES.find((p) => p.key === HOME_PAGE[staff.role]).label}
        </a>
      </div>
    )
  } else if (page === 'order') {
    content = <TakeOrderPage staff={staff} />
  } else if (page === 'floor') {
    content = <FloorPage staff={staff} />
  } else if (page === 'kitchen') {
    content = <KitchenPage staff={staff} />
  } else if (page === 'checkout') {
    content = <CheckoutPage orderId={params[0]} />
  } else {
    content = null
  }

  const surface = page === 'menu' ? 'paper' : 'steel'

  // One live kitchen connection while someone is signed in, shared by the screens and the toasts.
  return (
    <KitchenFeedProvider active={Boolean(staff)}>
      <div className={`app surface-${surface}`}>
        <a className="skip-link" href="#main">
          Skip to content
        </a>
        <header className="topbar">
          <a className="wordmark" href={href(staff ? HOME_PAGE[staff.role] : 'menu')}>
            Group 4 Bistro
          </a>
          {staff && (
            <nav className="mainnav" aria-label="Staff screens">
              {visiblePages.map((p) => (
                <a key={p.key} href={href(p.key)} className="mainnav__link" aria-current={p.key === page ? 'page' : undefined}>
                  {p.label}
                </a>
              ))}
            </nav>
          )}
          <div className="topbar__end">
            <a className="topbar__link" href={href('menu')} aria-current={page === 'menu' ? 'page' : undefined}>
              Menu
            </a>
            <PatternsToggle />
            {staff ? (
              <span className="staff-chip">
                <span className="staff-chip__role" title={`Signed in as ${staff.username}`}>
                  {roleName(staff.role)}
                </span>
                <button type="button" className="staff-chip__out" onClick={signOut}>
                  Sign out
                </button>
              </span>
            ) : (
              !checkingSignIn &&
              page !== 'login' && (
                <a className="btn btn--secondary btn--small" href={href('login')}>
                  Staff sign in
                </a>
              )
            )}
          </div>
        </header>
        <main id="main" className={`main main--${page || 'home'}`} tabIndex={-1}>
          <ScreenSettledContext.Provider value={settled}>{content}</ScreenSettledContext.Provider>
        </main>
        <OrderToasts staff={staff} page={page} />
      </div>
    </KitchenFeedProvider>
  )
}

export default function App() {
  return (
    <PatternLensProvider>
      <Shell />
    </PatternLensProvider>
  )
}
