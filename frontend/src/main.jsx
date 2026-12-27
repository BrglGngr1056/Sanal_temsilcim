import React, { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route, Navigate, useLocation } from 'react-router-dom'
import '@fontsource-variable/inter'
import 'bootstrap/dist/css/bootstrap.min.css'
import './style.css'
import { request, endSession, academic } from './services/api'
import Login from './pages/Login'
import Shell from './layouts/Shell'
import { ErrorBox } from './components/Common'

function App() {
  const [user, setUser] = useState(null)
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(!!sessionStorage.getItem('token'))
  const location = useLocation()
  async function profile() {
    const current = sessionStorage.getItem('token')
    const result = await request(academic + 'me')
    if (current === sessionStorage.getItem('token')) setUser(result)
  }
  useEffect(() => {
    function exit(e) {
      setUser(null)
      setMessage(e.detail)
    }
    window.addEventListener('signed-out', exit)
    if (sessionStorage.getItem('token'))
      profile()
        .catch((err) => endSession(err.message))
        .finally(() => setLoading(false))
    return () => window.removeEventListener('signed-out', exit)
  }, [])
  function enter(result) {
    if (!result?.accessToken || !result.kullanici?.roller?.length)
      throw Error('Hesap bilgilerine ulaşılamadı.')
    sessionStorage.setItem('token', result.accessToken)
    setUser(result.kullanici)
    setMessage('')
  }
  if (loading) return <div className="p-5 text-center">Oturum kontrol ediliyor…</div>
  if (user) return <Shell user={user} profile={profile} />
  return (
    <Routes>
      <Route path="/giris" element={<Login enter={enter} message={message || location.state} />} />
      <Route path="/kayit" element={<Login register key="register" />} />
      <Route path="*" element={<Navigate to="/giris" replace />} />
    </Routes>
  )
}
createRoot(document.getElementById('root')).render(
  <BrowserRouter>
    <App />
  </BrowserRouter>,
)
