import { useEffect, useState } from 'react'
import MenuPage from './pages/MenuPage.jsx'
import KitchenPage from './pages/KitchenPage.jsx'
import WaiterPage from './pages/WaiterPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import CheckoutPage from './pages/CheckoutPage.jsx'
import { getCurrentStaff, logout } from './api/client.js'

// publicPage: shown without signing in. roles: who sees the page once signed in (any role if left out).
const PAGES = [
  { key: 'menu', label: 'Menu', publicPage: true },
  {
    key: 'waiter',
    label: 'Waiter POS',
    roles: ['WAITER', 'MANAGER'],
    summary: 'Build an order for a table, add extras like cheese or a combo, and send it to the kitchen.',
  },
  {
    key: 'kitchen',
    label: 'Kitchen',
    summary: 'A live queue of orders that updates on its own as orders move through the kitchen.',
  },
  { key: 'checkout', label: 'Checkout', roles: ['WAITER', 'MANAGER'] },
]

// Where each role lands after signing in.
const HOME_PAGE = { WAITER: 'waiter', CHEF: 'kitchen', MANAGER: 'waiter' }

function canSee(page, staff) {
  if (page.publicPage) return true
  if (!staff) return false
  return !page.roles || page.roles.includes(staff.role)
}

export default function App() {
  const [active, setActive] = useState('menu')
  const [staff, setStaff] = useState(null)
  const [checkingSignIn, setCheckingSignIn] = useState(true)

  useEffect(() => {
    getCurrentStaff()
      .then(setStaff)
      .catch(() => setStaff(null))
      .finally(() => setCheckingSignIn(false))
  }, [])

  function signedIn(who) {
    setStaff(who)
    setActive(HOME_PAGE[who.role] || 'menu')
  }

  async function signOut() {
    try {
      await logout()
    } finally {
      setStaff(null)
      setActive('menu')
    }
  }

  const visiblePages = PAGES.filter((p) => canSee(p, staff))
  const page = PAGES.find((p) => p.key === active)
  const showLogin = active === 'login' || (page && !canSee(page, staff))

  return (
    <div className="app">
      <header className="app-header">
        <span className="brand">Group 4 Bistro</span>
        <nav>
          {visiblePages.map((p) => (
            <button
              key={p.key}
              className={p.key === active ? 'nav-btn active' : 'nav-btn'}
              onClick={() => setActive(p.key)}
            >
              {p.label}
            </button>
          ))}
        </nav>
        <div className="staff-bar">
          {staff ? (
            <>
              <span className="muted small">
                {staff.username} · {staff.role.toLowerCase()}
              </span>
              <button className="nav-btn" onClick={signOut}>
                Sign out
              </button>
            </>
          ) : (
            !checkingSignIn && (
              <button className={showLogin ? 'nav-btn active' : 'nav-btn'} onClick={() => setActive('login')}>
                Sign in
              </button>
            )
          )}
        </div>
      </header>
      <main className={(active === 'waiter' || active === 'kitchen') && !showLogin ? 'app-main wide' : 'app-main'}>
        {checkingSignIn && <p className="muted">Loading...</p>}
        {!checkingSignIn && showLogin && <LoginPage onSignedIn={signedIn} />}
        {!checkingSignIn && !showLogin && active === 'menu' && <MenuPage />}
        {!checkingSignIn && !showLogin && active === 'waiter' && <WaiterPage />}
        {!checkingSignIn && !showLogin && active === 'checkout' && <CheckoutPage />}
        {!checkingSignIn && !showLogin && active === 'kitchen' && <KitchenPage staff={staff} />}
      </main>
    </div>
  )
}
