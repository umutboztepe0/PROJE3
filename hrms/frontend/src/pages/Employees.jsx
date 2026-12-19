import { useCallback, useEffect, useState } from 'react'
import api, { errorMessage } from '../api'
import { useAuth } from '../AuthContext.jsx'

const EMPTY = {
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  title: '',
  hireDate: '',
  grossSalary: '',
  annualLeaveDays: 14,
  departmentId: '',
  managerId: '',
  username: '',
  password: '',
  role: 'EMPLOYEE',
}

const fmt = (n) =>
  n == null ? '—' : Number(n).toLocaleString('tr-TR', { style: 'currency', currency: 'TRY' })

export default function Employees() {
  const { hasRole } = useAuth()
  const canEdit = hasRole('ADMIN', 'HR')

  const [page, setPage] = useState({ content: [], totalPages: 0, number: 0 })
  const [q, setQ] = useState('')
  const [pageNo, setPageNo] = useState(0)
  const [departments, setDepartments] = useState([])
  const [managers, setManagers] = useState([])
  const [form, setForm] = useState(null)
  const [error, setError] = useState('')

  const load = useCallback(async () => {
    try {
      const { data } = await api.get('/employees', { params: { q, page: pageNo, size: 8 } })
      setPage(data)
    } catch (e) {
      setError(errorMessage(e))
    }
  }, [q, pageNo])

  useEffect(() => {
    load()
  }, [load])

  useEffect(() => {
    api.get('/departments').then((r) => setDepartments(r.data))
    api.get('/employees', { params: { size: 100 } }).then((r) => setManagers(r.data.content))
  }, [])

  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    const body = {
      ...form,
      grossSalary: Number(form.grossSalary),
      annualLeaveDays: Number(form.annualLeaveDays),
      departmentId: form.departmentId ? Number(form.departmentId) : null,
      managerId: form.managerId ? Number(form.managerId) : null,
      username: form.username || null,
      password: form.password || null,
      role: form.username ? form.role : null,
    }
    try {
      if (form.id) await api.put(`/employees/${form.id}`, body)
      else await api.post('/employees', body)
      setForm(null)
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  const edit = (emp) =>
    setForm({
      ...EMPTY,
      ...emp,
      grossSalary: emp.grossSalary ?? '',
      phone: emp.phone ?? '',
      title: emp.title ?? '',
      departmentId: emp.departmentId ?? '',
      managerId: emp.managerId ?? '',
    })

  const remove = async (emp) => {
    if (!window.confirm(`${emp.firstName} ${emp.lastName} pasif yapılsın mı?`)) return
    try {
      await api.delete(`/employees/${emp.id}`)
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <>
      <div className="page-head">
        <h2>Personel</h2>
        {canEdit && (
          <button className="btn" onClick={() => setForm({ ...EMPTY })}>
            + Yeni personel
          </button>
        )}
      </div>

      {error && <div className="alert">{error}</div>}

      <input
        className="search"
        placeholder="Ad, soyad veya e-posta ara…"
        value={q}
        onChange={(e) => {
          setQ(e.target.value)
          setPageNo(0)
        }}
      />

      {form && (
        <form className="card form-grid" onSubmit={submit}>
          <h3 className="span-2">{form.id ? 'Personeli düzenle' : 'Yeni personel'}</h3>
          <label>Ad<input value={form.firstName} onChange={set('firstName')} required /></label>
          <label>Soyad<input value={form.lastName} onChange={set('lastName')} required /></label>
          <label>E-posta<input type="email" value={form.email} onChange={set('email')} required /></label>
          <label>Telefon<input value={form.phone} onChange={set('phone')} /></label>
          <label>Unvan<input value={form.title} onChange={set('title')} /></label>
          <label>İşe giriş<input type="date" value={form.hireDate} onChange={set('hireDate')} required /></label>
          <label>Brüt maaş (₺)<input type="number" min="1" step="0.01" value={form.grossSalary} onChange={set('grossSalary')} required /></label>
          <label>Yıllık izin hakkı<input type="number" min="0" max="60" value={form.annualLeaveDays} onChange={set('annualLeaveDays')} /></label>
          <label>
            Departman
            <select value={form.departmentId} onChange={set('departmentId')}>
              <option value="">Seçiniz</option>
              {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
            </select>
          </label>
          <label>
            Yönetici
            <select value={form.managerId} onChange={set('managerId')}>
              <option value="">Yok</option>
              {managers.filter((m) => m.id !== form.id).map((m) => (
                <option key={m.id} value={m.id}>{m.firstName} {m.lastName}</option>
              ))}
            </select>
          </label>

          {!form.id && (
            <>
              <div className="span-2 muted">İsteğe bağlı: giriş hesabı oluştur</div>
              <label>Kullanıcı adı<input value={form.username} onChange={set('username')} /></label>
              <label>Parola (min 8)<input type="password" value={form.password} onChange={set('password')} /></label>
              <label>
                Rol
                <select value={form.role} onChange={set('role')}>
                  <option value="EMPLOYEE">Çalışan</option>
                  <option value="MANAGER">Takım Yöneticisi</option>
                  <option value="HR">İnsan Kaynakları</option>
                  <option value="ADMIN">Yönetici</option>
                </select>
              </label>
            </>
          )}

          <div className="span-2 actions">
            <button className="btn">Kaydet</button>
            <button type="button" className="btn btn-ghost" onClick={() => setForm(null)}>Vazgeç</button>
          </div>
        </form>
      )}

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Ad Soyad</th>
              <th>Unvan</th>
              <th>Departman</th>
              <th>Yönetici</th>
              <th>İşe giriş</th>
              {canEdit && <th>Brüt maaş</th>}
              {canEdit && <th></th>}
            </tr>
          </thead>
          <tbody>
            {page.content.map((e) => (
              <tr key={e.id}>
                <td>
                  <strong>{e.firstName} {e.lastName}</strong>
                  <div className="muted">{e.email}</div>
                </td>
                <td>{e.title || '—'}</td>
                <td>{e.departmentName || '—'}</td>
                <td>{e.managerName || '—'}</td>
                <td>{e.hireDate}</td>
                {canEdit && <td>{fmt(e.grossSalary)}</td>}
                {canEdit && (
                  <td className="row-actions">
                    <button className="link" onClick={() => edit(e)}>Düzenle</button>
                    <button className="link danger" onClick={() => remove(e)}>Pasif yap</button>
                  </td>
                )}
              </tr>
            ))}
            {page.content.length === 0 && (
              <tr><td colSpan="7" className="muted">Kayıt bulunamadı</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {page.totalPages > 1 && (
        <div className="pager">
          <button className="btn btn-ghost" disabled={pageNo === 0} onClick={() => setPageNo(pageNo - 1)}>‹ Önceki</button>
          <span>{pageNo + 1} / {page.totalPages}</span>
          <button className="btn btn-ghost" disabled={pageNo + 1 >= page.totalPages} onClick={() => setPageNo(pageNo + 1)}>Sonraki ›</button>
        </div>
      )}
    </>
  )
}
