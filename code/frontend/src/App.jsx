import { useState } from 'react'
import MenuPage from './pages/MenuPage.jsx'
import ComingSoonPage from './pages/ComingSoonPage.jsx'

const PAGES = [
  { key: 'menu', label: 'Menu' },
  {
    key: 'waiter',
    label: 'Waiter POS',
    owner: 'Sakshi',
    summary: 'Build an order for a table, add extras like cheese or a combo, and send it to the kitchen.',
  },
  {
    key: 'kitchen',
    label: 'Kitchen',
    owner: 'Ganesh',
    summary: 'A live queue of orders that updates on its own as orders move through the kitchen.',
  },
  {
    key: 'checkout',
    label: 'Checkout',
    owner: 'Thejashvi',
    summary: 'Pick a pricing option such as happy hour or student discount, then pay through the POS.',
  },
]

export default function App() {
  const [active, setActive] = useState('menu')
  const page = PAGES.find((p) => p.key === active)

  return (
    <div className="app">
      <header className="app-header">
        <span className="brand">Group 4 Bistro</span>
        <nav>
          {PAGES.map((p) => (
            <button
              key={p.key}
              className={p.key === active ? 'nav-btn active' : 'nav-btn'}
              onClick={() => setActive(p.key)}
            >
              {p.label}
            </button>
          ))}
        </nav>
      </header>
      <main className="app-main">
        {active === 'menu' ? <MenuPage /> : <ComingSoonPage page={page} />}
      </main>
    </div>
  )
}