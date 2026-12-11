import { useState } from 'react'
import { login } from '../api/client.js'

const DEMO_ACCOUNTS = [
  { username: 'waiter', password: 'waiter123', can: 'take orders and check them out' },
  { username: 'chef', password: 'chef123', can: 'cancel and undo kitchen orders' },
  { username: 'manager', password: 'manager123', can: 'do everything' },
]

export default function LoginPage({ onSignedIn }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  async function submit(e) {
    e.preventDefault()
    if (!username || !password) {
      setError('Enter a username and password.')
      return
    }
    setBusy(true)
    setError(null)
    try {
      onSignedIn(await login(username, password))
    } catch (err) {
      setError(err.status === 401 ? 'Wrong username or password.' : err.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="auth-page">
      <form className="card auth-card" onSubmit={submit}>
        <h1>Staff sign-in</h1>
        <p className="muted">Sign in to take orders, run the kitchen, or check out.</p>
        <label className="form-field">
          Username
          <input value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" autoFocus />
        </label>
        <label className="form-field">
          Password
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            autoComplete="current-password"
          />
        </label>
        {error && <p className="error">{error}</p>}
        <button className="primary-btn" type="submit" disabled={busy}>
          {busy ? 'Signing in...' : 'Sign in'}
        </button>
      </form>

      <div className="card demo-accounts">
        <h2>Demo accounts</h2>
        <ul>
          {DEMO_ACCOUNTS.map((account) => (
            <li key={account.username}>
              <button
                type="button"
                className="chip"
                onClick={() => {
                  setUsername(account.username)
                  setPassword(account.password)
                }}
              >
                {account.username} / {account.password}
              </button>
              <span className="muted small"> can {account.can}</span>
            </li>
          ))}
        </ul>
      </div>
    </section>
  )
}
