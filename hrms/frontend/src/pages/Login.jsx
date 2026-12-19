import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext.jsx'
import { errorMessage } from '../api'

const DEMO = [
  ['admin', 'Admin123!'],
  ['ik', 'Hr123456!'],
  ['mudur', 'Manager123!'],
  ['calisan', 'Employee123!'],
]

export default function Login() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  if (user) return <Navigate to="/" replace />

  const onSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await login(username, password)
      navigate('/')
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-wrap">
      <form className="card login-card" onSubmit={onSubmit}>
        <h1>İK Yönetim Sistemi</h1>
        <p className="muted">Devam etmek için giriş yapın</p>
        {error && <div className="alert">{error}</div>}
        <label>
          Kullanıcı adı
          <input value={username} onChange={(e) => setUsername(e.target.value)} autoFocus required />
        </label>
        <label>
          Parola
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        </label>
        <button className="btn" disabled={loading}>{loading ? 'Giriş yapılıyor…' : 'Giriş yap'}</button>

        <div className="demo">
          <div className="muted">Demo hesapları (tıklayın):</div>
          {DEMO.map(([u, p]) => (
            <button
              type="button"
              key={u}
              className="chip"
              onClick={() => {
                setUsername(u)
                setPassword(p)
              }}
            >
              {u}
            </button>
          ))}
        </div>
      </form>
    </div>
  )
}
