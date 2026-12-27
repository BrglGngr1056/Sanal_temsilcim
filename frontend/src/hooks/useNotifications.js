import { useEffect, useState } from 'react'
import { Client } from '@stomp/stompjs'
import { bearer, request } from '../services/api'

export function useNotifications(version, refresh) {
  const [count, setCount] = useState(null)
  useEffect(() => {
    let live = true
    function update() {
      request('/notifications/unread-count')
        .then((result) => {
          if (live) setCount(result.unreadCount)
        })
        .catch(() => {
          if (live) setCount(null)
        })
    }
    update()
    const id = setInterval(update, 45000)
    return () => {
      live = false
      clearInterval(id)
    }
  }, [version])
  useEffect(() => {
    const client = new Client({
      brokerURL: location.origin.replace(/^http/, 'ws') + '/ws-notifications',
      connectHeaders: { Authorization: bearer() },
      reconnectDelay: 12000,
      onConnect() {
        client.subscribe('/user/queue/notifications', refresh)
      },
    })
    client.activate()
    return () => {
      client.deactivate()
    }
  }, [refresh])
  return count
}
