import { useEffect, useState } from 'react'
import { getMenu } from '../api/client.js'
import MenuTree from '../components/MenuTree.jsx'

export default function MenuPage({ staff }) {
  const [menu, setMenu] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMenu()
      .then(setMenu)
      .catch(() => setError("Couldn't load the menu. Start the backend on port 8080, then reload."))
  }, [])

  if (error) return <p className="page-status alert">{error}</p>
  if (!menu) return <p className="page-status">Loading the menu…</p>

  return (
    <article className="menu">
      <header className="menu__head">
        <h1 className="menu__title">{menu.name}</h1>
        <p className="menu__sub">
          Menu
          {staff && (
            <span className="menu__count">
              {' '}
              · {menu.itemCount} dishes in {menu.children.length} sections
            </span>
          )}
        </p>
      </header>
      <div className="menu__columns">
        {menu.children.map((child) => (
          <MenuTree key={child.id} node={child} depth={1} staff={staff} />
        ))}
      </div>
      <p className="menu__foot">
        <abbr className="veg" title="Vegetarian">
          Veg
        </abbr>{' '}
        marks vegetarian dishes. Ask your server about allergens.
      </p>
    </article>
  )
}
