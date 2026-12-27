import React, { useState } from 'react'
import { Mail, LockKeyhole, Eye, EyeOff, ArrowRight, ArrowLeft } from 'lucide-react'
import { Link, useNavigate } from 'react-router-dom'
import { request } from '../services/api'
import { Brand, ErrorBox } from '../components/Common'
import { Fields, field, readValues } from '../components/Form'
import campus from '../assets/kampus.webp'

export const credentials = [
  field('ad', 'Ad'),
  field('soyad', 'Soyad'),
  field('sicil', 'Okul no veya sicil'),
  field('eposta', 'Kurumsal e-posta', 'email'),
  field('parola', 'Parola (en az 10 karakter)', 'password'),
]
export const studentFields = [
  field('bolumId', 'Bölüm numarası', 'number'),
  { ...field('sinifDuzeyi', 'Sınıf düzeyi', 'number'), min: 1, max: 8 },
  { ...field('girisYili', 'Giriş yılı', 'number'), min: 2000, max: 9999 },
]
export const instructorFields = [
  studentFields[0],
  field('unvan', 'Unvan'),
  field('ofisNo', 'Ofis numarası', 'text', '', false),
]
export default function Login({ register = false, enter, message }) {
  const [visible, show] = useState(false)
  const [busy, wait] = useState(false)
  const [error, setError] = useState('')
  const navigate = useNavigate()
  async function submit(e) {
    e.preventDefault()
    const form = e.currentTarget
    wait(true)
    setError('')
    try {
      if (register) {
        await request('/auth/register', 'post', readValues([...credentials, ...studentFields], form))
        navigate('/giris', {
          state: 'Kaydınız alındı. Yönetici hesabınızı etkinleştirdiğinde giriş yapabilirsiniz.',
        })
      } else {
        const result = await request('/auth/login', 'post', Object.fromEntries(new FormData(form)))
        enter(result)
        navigate('/', { replace: true })
      }
    } catch (err) {
      setError(err.message)
    } finally {
      wait(false)
    }
  }
  return (
    <main className={'auth ' + (register ? 'registration' : '')}>
      <div className="auth-side">
        <Brand />
        <form onSubmit={submit} className="auth-form">
          <h1>{register ? 'Öğrenci kaydı' : 'Hoş geldiniz'}</h1>
          <p>
            {register
              ? 'Hesabınızı oluşturmak için bilgilerinizi girin.'
              : 'Üniversite portalına giriş yapın.'}
          </p>
          {!error && message && (
            <div role="status" className="alert alert-info">
              {message}
            </div>
          )}
          {register ? (
            <Fields fields={[...credentials, ...studentFields]} />
          ) : (
            <>
              <label className="auth-input">
                <Mail />
                <input
                  type="email"
                  name="eposta"
                  autoComplete="username"
                  required
                  aria-label="E-posta"
                  placeholder="E-posta"
                />
              </label>
              <label className="auth-input">
                <LockKeyhole />
                <input
                  type={visible ? 'text' : 'password'}
                  maxLength={72}
                  name="parola"
                  autoComplete="current-password"
                  required
                  aria-label="Parola"
                  placeholder="Parola"
                />
                <button
                  className="icon"
                  type="button"
                  aria-label={visible ? 'Parolayı gizle' : 'Parolayı göster'}
                  onClick={() => show(!visible)}
                >
                  {visible ? <EyeOff /> : <Eye />}
                </button>
              </label>
            </>
          )}
          <ErrorBox error={error} />
          <button className="btn btn-primary login-btn" disabled={busy}>
            {busy ? (
              <span className="spinner-border spinner-border-sm" />
            ) : register ? (
              'Kayıt ol'
            ) : (
              'Giriş yap'
            )}
            <ArrowRight size={20} />
          </button>
          {register ? (
            <Link to="/giris">
              <ArrowLeft size={17} /> Girişe dön
            </Link>
          ) : (
            <div className="signup">
              Hesabınız yok mu? <Link to="/kayit">Öğrenci kaydı</Link>
            </div>
          )}
        </form>
      </div>
      <div className="campus">
        <img src={campus} alt="Kampüs merdivenlerinden üniversite binasına çıkan öğrenciler" />
      </div>
    </main>
  )
}
