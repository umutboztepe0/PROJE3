import { useEffect, useState } from 'react'
import api, { errorMessage } from '../api'
import { useAuth } from '../AuthContext.jsx'

export default function Dashboard() {
  const { user } = useAuth()
  const [data, setData] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/dashboard').then((r) => setData(r.data)).catch((e) => setError(errorMessage(e)))
  }, [])

  if (error) return <div className="alert">{error}</div>
  if (!data) return <p className="muted">Yükleniyor…</p>

  const max = Math.max(1, ...data.headcount.map((h) => h.count))

  return (
    <>
      <h2>Hoş geldiniz, {user.fullName}</h2>
      <div className="stats">
        <Stat label="Aktif personel" value={data.totalEmployees} />
        <Stat label="Departman" value={data.departments} />
        <Stat label="Bekleyen izin talebi" value={data.pendingLeaves} />
        <Stat label="Bugün izinli" value={data.onLeaveToday} />
      </div>

      <div className="card">
        <h3>Departmanlara göre personel</h3>
        {data.headcount.length === 0 && <p className="muted">Veri yok</p>}
        {data.headcount.map((h) => (
          <div className="bar-row" key={h.department}>
            <span className="bar-label">{h.department}</span>
            <div className="bar-track">
              <div className="bar-fill" style={{ width: `${(h.count / max) * 100}%` }} />
            </div>
            <span className="bar-value">{h.count}</span>
          </div>
        ))}
      </div>
    </>
  )
}

function Stat({ label, value }) {
  return (
    <div className="card stat">
      <div className="stat-value">{value}</div>
      <div className="muted">{label}</div>
    </div>
  )
}
