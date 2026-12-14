import { money } from '../lib/format.js'
import { PatternTag } from '../lib/patternLens.jsx'

// Renders the menu the same way the backend models it: a category can hold dishes or more
// categories, so this component calls itself for each sub-category. Nested categories sit
// under a guide line, so the tree reads as structure. Staff also see item counts and dish codes.

function Dish({ item, staff }) {
  return (
    <li className="menu-dish">
      <div className="menu-dish__line">
        <span className="menu-dish__name">
          {item.name}
          {item.vegetarian && (
            <abbr className="veg" title="Vegetarian">
              Veg
            </abbr>
          )}
        </span>
        <span className="menu-dish__leader" aria-hidden="true" />
        <span className="menu-dish__price">{money(item.price)}</span>
      </div>
      {item.description && <p className="menu-dish__desc">{item.description}</p>}
      {staff && <span className="menu-dish__code">{item.id}</span>}
    </li>
  )
}

export default function MenuTree({ node, depth, staff }) {
  const dishes = node.children.filter((child) => child.kind === 'ITEM')
  const groups = node.children.filter((child) => child.kind !== 'ITEM')
  const Heading = depth <= 1 ? 'h2' : 'h3'

  return (
    <section className={depth <= 1 ? 'menu-section' : 'menu-section menu-section--nested'}>
      <header className="menu-section__head">
        <Heading className="menu-section__title">{node.name}</Heading>
        {node.description && <p className="menu-section__desc">{node.description}</p>}
        {staff && (
          <span className="menu-section__count">
            {node.itemCount} {node.itemCount === 1 ? 'dish' : 'dishes'}
            <PatternTag name="Composite" note="counted through the tree" />
          </span>
        )}
      </header>
      {dishes.length > 0 && (
        <ul className="menu-dishes">
          {dishes.map((item) => (
            <Dish key={item.id} item={item} staff={staff} />
          ))}
        </ul>
      )}
      {groups.map((group) => (
        <MenuTree key={group.id} node={group} depth={depth + 1} staff={staff} />
      ))}
    </section>
  )
}
