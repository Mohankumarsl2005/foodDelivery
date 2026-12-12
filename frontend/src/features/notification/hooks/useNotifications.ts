import { useCallback, useEffect, useState } from 'react'

import { useAuth } from '../../auth/hooks/useAuth'
import { getMyNotifications, markAsRead } from '../services/notificationService'
import type { Notification } from '../types'

type NotificationsState = {
  notifications: Notification[]
  unreadCount: number
  markRead: (id: number) => Promise<void>
  reload: () => void
}

/** Loads notifications for signed-in customers and tracks unread count. */
export function useNotifications(): NotificationsState {
  const { isAuthenticated, isCustomer } = useAuth()
  const [notifications, setNotifications] = useState<Notification[]>([])
  const [nonce, setNonce] = useState(0)

  useEffect(() => {
    if (!isAuthenticated || !isCustomer) {
      setNotifications([])
      return
    }

    let cancelled = false
    getMyNotifications()
      .then((items) => {
        if (!cancelled) setNotifications(items)
      })
      .catch(() => {
        if (!cancelled) setNotifications([])
      })

    return () => {
      cancelled = true
    }
  }, [isAuthenticated, isCustomer, nonce])

  const markRead = useCallback(async (id: number) => {
    try {
      const updated = await markAsRead(id)
      setNotifications((current) =>
        current.map((item) => (item.id === updated.id ? updated : item)),
      )
    } catch {
      // optimistic UI: leave the notification unread on failure
    }
  }, [])

  return {
    notifications,
    unreadCount: notifications.filter((item) => !item.read).length,
    markRead,
    reload: () => setNonce((n) => n + 1),
  }
}
