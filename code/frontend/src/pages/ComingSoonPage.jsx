export default function ComingSoonPage({ page }) {
  return (
    <section className="coming-soon">
      <h1>{page.label}</h1>
      <p>{page.summary}</p>
      <p className="muted">Planned for Milestone 2. Owner: {page.owner}.</p>
    </section>
  )
}