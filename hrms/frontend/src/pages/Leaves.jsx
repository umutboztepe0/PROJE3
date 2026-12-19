import { useCallback, useEffect, useState } from 'react'
import api, { errorMessage } from '../api'
import { useAuth } from '../AuthContext.jsx'

const TYPES = { ANNUAL: 'Yıllık', SICK: 'Hastalık', UNPAID: 'Ücretsiz', EXCUSE: 'Mazeret' }
const STATUS = { PENDING: 'Bekliyor', APPROVED: 'Onaylandı', REJECTED: 'Reddedildi', CANCELLED: 'İptal' }

export default function Leaves() {
  const { hasRole } = useAuth()
  const canReview = hasRole('ADMIN', 'HR', 'MANAGER')

  const [mine, setMine] = useState([])
  const [pending, setPending] = useState([])
  const [balance, setBalance] = useState(null)
  const [form, setForm] = useState({ type: 'ANNUAL', startDate: '', endDate: '', reason: '' })
  const [error, setError] = useState('')

  const load = useCallback(async () => {
    try {
      const [m, b] = await Promise.all([api.get('/leaves/my'), api.get('/leaves/balance')])
      setMine(m.data)
      setBalance(b.data)
      if (canReview) setPending((await api.get('/leaves/pending')).data)
    } catch (e) {
      setError(errorMessage(e))
    }
  }, [canReview])

  useEffect(() => {
    load()
  }, [load])

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      await api.post('/leaves', form)
      setForm({ type: 'ANNUAL', startDate: '', endDate: '', reason: '' })
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  const act = async (fn) => {
    setError('')
    try {
      await fn()
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  const review = (id, approve) => {
    const note = approve ? null : window.prompt('Red gerekçesi (isteğe bağlı):')
    if (!approve && note === null) return
    act(() => api.post(`/leaves/${id}/review`, { approve, note }))
  }

  return (
    <>
      <h2>İzinler</h2>
      {error && <div className="alert">{error}</div>}

      {balance && (
        <div className="stats">
          <Stat label={`${balance.year} yıllık izin hakkı`} value={balance.entitlement} />
          <Stat label="Kullanılan" value={balance.used} />
          <Stat label="Onay bekleyen" value={balance.pending} />
          <Stat label="Kalan" value={balance.remaining} />
        </div>
      )}

      <form className="card form-grid" onSubmit={submit}>
        <h3 className="span-2">Yeni izin talebi</h3>
        <label>
          Tür
          <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
            {Object.entries(TYPES).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
          </select>
        </label>
        <span />
        <label>Başlangıç<input type="date" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} required /></label>
        <label>Bitiş<input type="date" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} required /></label>
        <label className="span-2">Açıklama<input value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} /></label>
        <div className="span-2 actions"><button className="btn">Talep oluştur</button></div>
      </form>

      {canReview && (
        <div className="card table-wrap">
          <h3>Onay bekleyen talepler</h3>
          <table>
            <thead>
              <tr><th>Personel</th><th>Tür</th><th>Tarih</th><th>Gün</th><th>Açıklama</th><th></th></tr>
            </thead>
            <tbody>
              {pending.map((l) => (
                <tr key={l.id}>
                  <td>{l.employeeName}</td>
                  <td>{TYPES[l.type]}</td>
                  <td>{l.startDate} → {l.endDate}</td>
                  <td>{l.days}</td>
                  <td>{l.reason || '—'}</td>
                  <td className="row-actions">
                    <button className="link" onClick={() => review(l.id, true)}>Onayla</button>
                    <button className="link danger" onClick={() => review(l.id, false)}>Reddet</button>
                  </td>
                </tr>
              ))}
              {pending.length === 0 && <tr><td colSpan="6" className="muted">Bekleyen talep yok</td></tr>}
            </tbody>
          </table>
        </div>
      )}

      <div className="card table-wrap">
        <h3>Taleplerim</h3>
        <table>
          <thead>
            <tr><th>Tür</th><th>Tarih</th><th>Gün</th><th>Durum</th><th>Not</th><th></th></tr>
          </thead>
          <tbody>
            {mine.map((l) => (
              <tr key={l.id}>
                <td>{TYPES[l.type]}</td>
                <td>{l.startDate} → {l.endDate}</td>
                <td>{l.days}</td>
                <td><span className={`badge ${l.status.toLowerCase()}`}>{STATUS[l.status]}</span></td>
                <td>{l.reviewNote || '—'}</td>
                <td className="row-actions">
                  {(l.status === 'PENDING' || l.status === 'APPROVED') && (
                    <button className="link danger" onClick={() => act(() => api.post(`/leaves/${l.id}/cancel`))}>İptal et</button>
                  )}
                </td>
              </tr>
            ))}
            {mine.length === 0 && <tr><td colSpan="6" className="muted">Henüz talep yok</td></tr>}
          </tbody>
        </table>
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
