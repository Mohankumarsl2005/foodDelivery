import { Link } from 'react-router-dom'

type EmptyStateProps = {
  title: string
  message: string
  actionLabel?: string
  actionTo?: string
}

export function EmptyState({ title, message, actionLabel, actionTo }: EmptyStateProps) {
  return (
    <div className="empty-state">
      <h2>{title}</h2>
      <p>{message}</p>
      {actionLabel && actionTo && (
        <Link className="btn btn-primary" to={actionTo}>
          {actionLabel}
        </Link>
      )}
    </div>
  )
}
