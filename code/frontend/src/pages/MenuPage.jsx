import { useEffect, useState } from 'react'
import { getMenu } from '../api/client.js'
import MenuTree from '../components/MenuTree.jsx'

export default function MenuPage() {
  const [menu, setMenu] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMenu()
      .then(setMenu)
      .catch(() => setError('Could not load the menu. Is the backend running on port 8080?'))
  }, [])

  if (error) return <p className="error">{error}</p>
  if (!menu) return <p className="muted">Loading menu...</p>

  return (
    <section>
      <h1>{menu.name}</h1>
      <p className="muted">{menu.itemCount} dishes across {menu.children.length} categories</p>
      {menu.children.map((child) => (
        <MenuTree key={child.id} node={child} depth={1} />
      ))}
    </section>
  )
}