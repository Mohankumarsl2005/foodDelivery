import { useEffect, useRef, useState } from 'react'

import { useNotifications } from '../hooks/useNotifications'
import { formatDateTime } from '../../../utils/format'

export function NotificationBell() {
  const { notifications, unreadCount, markRead, reload } = useNotifications()
  const [open, setOpen] = useState(false)
  const containerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    const onClickOutside = (event: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(event.target as Node)) {
        setOpen(false)
      }
    }
    document.addEventListener('mousedown', onClickOutside)
    return () => document.removeEventListener('mousedown', onClickOutside)
  }, [])

  const toggle = () => {
    setOpen((value) => {
      if (!value) reload()
      return !value
    })
  }

  return (
    <div className="notification-bell" ref={containerRef}>
      <button type="button" className="bell-button" onClick={toggle} aria-label="Notifications">
        🔔
        {unreadCount > 0 && <span className="bell-badge">{unreadCount}</span>}
      </button>

      {open && (
        <div className="notification-panel" role="dialog" aria-label="Your notifications">
          <h3>Notifications</h3>
          {notifications.length === 0 ? (
            <p className="notification-empty">Nothing here yet.</p>
          ) : (
            <ul>
              {notifications.slice(0, 10).map((item) => (
                <li key={item.id} className={item.read ? 'read' : 'unread'}>
                  <p>{item.message}</p>
                  <small>{formatDateTime(item.createdAt)}</small>
                  {!item.read && (
                    <button type="button" onClick={() => void markRead(item.id)}>
                      Mark as read
                    </button>
                  )}
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </div>
  )
}
