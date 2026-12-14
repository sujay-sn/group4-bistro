import { useState } from 'react'
import { PatternTag } from '../lib/patternLens.jsx'
import { useScreenSettled } from '../lib/settled.js'

// The ink itself. It decides once, when it appears, whether to land with a press.
function Ink({ status }) {
  const settled = useScreenSettled()
  const [press] = useState(settled)
  return <span className={`stamp stamp--${status.toLowerCase()}${press ? ' stamp--press' : ''}`}>{status}</span>
}

// An order's status as a rubber stamp, using the state names from the backend (PLACED,
// PREPARING, READY, SERVED, PAID, CANCELLED). key={status} gives every new state fresh ink,
// so a state change presses a new stamp.
export default function StateStamp({ status, className = '' }) {
  return (
    <span className={`stamp-slot ${className}`}>
      <Ink key={status} status={status} />
      <PatternTag name="State" />
    </span>
  )
}
