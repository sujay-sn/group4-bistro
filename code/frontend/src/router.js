import { useEffect, useState } from 'react'

// Hash-based routing: every page has its own address (#/kitchen, #/checkout/ORD-1012), so a page
// survives a reload and the kitchen can be opened on a second screen. No router library needed.

function readHash() {
  const [page = '', ...params] = window.location.hash.replace(/^#\/?/, '').split('/').filter(Boolean)
  return { page, params: params.map(decodeURIComponent) }
}

export function useRoute() {
  const [route, setRoute] = useState(readHash)
  useEffect(() => {
    const onChange = () => {
      setRoute(readHash())
      window.scrollTo(0, 0)
    }
    window.addEventListener('hashchange', onChange)
    return () => window.removeEventListener('hashchange', onChange)
  }, [])
  return route
}

// The href for a page, e.g. href('checkout', 'ORD-1012') is "#/checkout/ORD-1012".
export function href(page, ...params) {
  return ['#', page, ...params.map(encodeURIComponent)].join('/')
}

export function navigate(page, ...params) {
  window.location.hash = href(page, ...params)
}
