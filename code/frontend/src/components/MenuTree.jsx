// Renders the menu the same way the backend models it: a category can hold
// items or more categories, so this component calls itself for each child.

function MenuItemRow({ item }) {
  return (
    <div className="item">
      <div className="item-main">
        <span className="item-name">{item.name}</span>
        {item.vegetarian && <span className="badge">Veg</span>}
        <p className="item-desc">{item.description}</p>
      </div>
      <div className="item-side">
        <span className="price">${item.price.toFixed(2)}</span>
        <span className="muted small">{item.id}</span>
      </div>
    </div>
  )
}

export default function MenuTree({ node, depth }) {
  if (node.kind === 'ITEM') {
    return <MenuItemRow item={node} />
  }

  const Heading = depth <= 1 ? 'h2' : 'h3'
  return (
    <section className={depth <= 1 ? 'category' : 'category nested'}>
      <Heading>
        {node.name} <span className="muted small">{node.itemCount} items</span>
      </Heading>
      {node.description && <p className="muted">{node.description}</p>}
      {node.children.map((child) => (
        <MenuTree key={child.id} node={child} depth={depth + 1} />
      ))}
    </section>
  )
}