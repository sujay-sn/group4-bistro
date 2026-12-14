import { createContext, useContext, useEffect, useState } from 'react'

// The pattern lens: off by default, so the app reads as a working restaurant tool. Turned on
// (the Patterns button, or the P key), small tags name the design pattern behind each part of
// the screen, for presenting the project.

const LensContext = createContext({ on: false, toggle: () => {} })

export function PatternLensProvider({ children }) {
  const [on, setOn] = useState(() => localStorage.getItem('patternLens') === 'on')

  useEffect(() => {
    localStorage.setItem('patternLens', on ? 'on' : 'off')
  }, [on])

  useEffect(() => {
    function onKey(e) {
      const typing = e.target.closest('input, textarea, select, [contenteditable]')
      if (!typing && !e.ctrlKey && !e.metaKey && !e.altKey && e.key.toLowerCase() === 'p') {
        setOn((value) => !value)
      }
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [])

  return <LensContext.Provider value={{ on, toggle: () => setOn((value) => !value) }}>{children}</LensContext.Provider>
}

export function usePatternLens() {
  return useContext(LensContext)
}

// A small tag naming a pattern, shown only while the lens is on. note adds what it does there.
export function PatternTag({ name, note }) {
  const { on } = usePatternLens()
  if (!on) return null
  return (
    <span className="pattern-tag">
      {name}
      {note && <span className="pattern-tag__note"> · {note}</span>}
    </span>
  )
}
