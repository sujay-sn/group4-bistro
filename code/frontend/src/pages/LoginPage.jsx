import { useState } from 'react'
import { login } from '../api/client.js'

// The demo accounts: one per role. Signing in as one is a single click.
const ROLES = [
  { username: 'waiter', password: 'waiter123', name: 'Waiter', does: 'Takes orders, serves them and checks tables out.' },
  { username: 'chef', password: 'chef123', name: 'Chef', does: 'Cooks from the rail, marks plates ready, cancels and undoes.' },
  { username: 'manager', password: 'manager123', name: 'Manager', does: 'Can do everything on every screen.' },
]

export default function LoginPage({ onSignedIn, reason }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(null)

  async function signIn(name, secret, key) {
    setBusy(key)
    setError(null)
    try {
      onSignedIn(await login(name, secret))
    } catch (err) {
      setError(err.status === 401 ? 'That username and password don’t match. Try again or use a role above.' : err.message)
    } finally {
      setBusy(null)
    }
  }

  function submit(e) {
    e.preventDefault()
    if (!username || !password) {
      setError('Enter a username and a password.')
      return
    }
    signIn(username, password, 'form')
  }

  return (
    <div className="auth">
      <div className="page-head">
        <div>
          <h1 className="page-title">Staff sign in</h1>
          <p className="page-lede">{reason ? `Sign in to open ${reason}.` : 'Pick your role for this shift.'}</p>
        </div>
      </div>

      <ul className="roles">
        {ROLES.map((role) => (
          <li key={role.username} className="role-card">
            <h2 className="role-card__name">{role.name}</h2>
            <p className="role-card__does">{role.does}</p>
            <button
              type="button"
              className="btn btn--primary btn--block"
              disabled={busy !== null}
              onClick={() => signIn(role.username, role.password, role.username)}
            >
              {busy === role.username ? 'Signing in…' : `Sign in as ${role.name.toLowerCase()}`}
            </button>
          </li>
        ))}
      </ul>

      <form className="panel auth__form" onSubmit={submit}>
        <h2 className="panel__title">Use a username and password</h2>
        <div className="auth__fields">
          <label className="field">
            <span className="field__label">Username</span>
            <input className="field__input" value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" />
          </label>
          <label className="field">
            <span className="field__label">Password</span>
            <input
              className="field__input"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
            />
          </label>
          <button className="btn btn--secondary" type="submit" disabled={busy !== null}>
            {busy === 'form' ? 'Signing in…' : 'Sign in'}
          </button>
        </div>
        {error && (
          <p className="alert" role="alert">
            {error}
          </p>
        )}
      </form>
    </div>
  )
}
