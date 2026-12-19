import { useCallback, useEffect, useState } from 'react'
import api, { errorMessage } from '../api'
import { useAuth } from '../AuthContext.jsx'

const MONTHS = ['Ocak', 'Şubat', 'Mart', 'Nisan', 'Mayıs', 'Haziran', 'Temmuz', 'Ağustos', 'Eylül', 'Ekim', 'Kasım', 'Aralık']
const money = (n) => Number(n).toLocaleString('tr-TR', { style: 'currency', currency: 'TRY' })

export default function Payroll() {
  const { hasRole } = useAuth()
  const isHr = hasRole('ADMIN', 'HR')
  const now = new Date()

  const [year, setYear] = useState(now.getFullYear())
  const [month, setMonth] = useState(now.getMonth() + 1)
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const load = useCallback(async () => {
    setError('')
    try {
      const { data } = isHr
        ? await api.get('/payrolls', { params: { year, month } })
        : await api.get('/payrolls/my')
      setRows(data)
    } catch (e) {
      setError(errorMessage(e))
    }
  }, [isHr, year, month])

  useEffect(() => {
    load()
  }, [load])

  const generate = async () => {
    setBusy(true)
    setError('')
    try {
      const { data } = await api.post('/payrolls/generate', { year, month })
      setRows(data)
    } catch (e) {
      setError(errorMessage(e))
    } finally {
      setBusy(false)
    }
  }

  const totalNet = rows.reduce((s, r) => s + Number(r.netSalary), 0)
  const totalGross = rows.reduce((s, r) => s + Number(r.grossSalary), 0)

  return (
    <>
      <div className="page-head">
        <h2>{isHr ? 'Bordro' : 'Bordrolarım'}</h2>
        {isHr && (
          <div className="inline">
            <select value={month} onChange={(e) => setMonth(Number(e.target.value))}>
              {MONTHS.map((m, i) => <option key={m} value={i + 1}>{m}</option>)}
            </select>
            <input type="number" value={year} onChange={(e) => setYear(Number(e.target.value))} style={{ width: 90 }} />
            <button className="btn" onClick={generate} disabled={busy}>
              {busy ? 'Hesaplanıyor…' : 'Bordro üret'}
            </button>
          </div>
        )}
      </div>

      {error && <div className="alert">{error}</div>}

      {isHr && rows.length > 0 && (
        <div className="stats">
          <div className="card stat"><div className="stat-value">{rows.length}</div><div className="muted">Bordro sayısı</div></div>
          <div className="card stat"><div className="stat-value">{money(totalGross)}</div><div className="muted">Toplam brüt</div></div>
          <div className="card stat"><div className="stat-value">{money(totalNet)}</div><div className="muted">Toplam net</div></div>
        </div>
      )}

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              {isHr ? <th>Personel</th> : <th>Dönem</th>}
              <th>Brüt</th>
              <th>SGK işçi</th>
              <th>İşsizlik</th>
              <th>Gelir vergisi</th>
              <th>Damga</th>
              <th>Net</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.id}>
                <td>{isHr ? r.employeeName : `${MONTHS[r.month - 1]} ${r.year}`}</td>
                <td>{money(r.grossSalary)}</td>
                <td>{money(r.sgkEmployee)}</td>
                <td>{money(r.unemploymentEmployee)}</td>
                <td>{money(r.incomeTax)}</td>
                <td>{money(r.stampTax)}</td>
                <td><strong>{money(r.netSalary)}</strong></td>
              </tr>
            ))}
            {rows.length === 0 && (
              <tr><td colSpan="7" className="muted">
                {isHr ? 'Bu dönem için bordro yok. "Bordro üret" ile oluşturabilirsiniz.' : 'Henüz bordronuz yok.'}
              </td></tr>
            )}
          </tbody>
        </table>
      </div>
      <p className="muted small">
        Hesaplama sadeleştirilmiş bir modeldir (SGK, işsizlik, kümülatif gelir vergisi, damga vergisi); resmi bordro yerine geçmez.
      </p>
    </>
  )
}
