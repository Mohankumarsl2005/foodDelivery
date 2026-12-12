export function Spinner({ label = 'Loading…' }: { label?: string }) {
  return (
    <p className="page-message" role="status">
      <span className="spinner" aria-hidden="true" /> {label}
    </p>
  )
}
