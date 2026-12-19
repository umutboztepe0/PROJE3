import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext.jsx'

const ROLE_LABELS = {
  ADMIN: 'Yönetici',
  HR: 'İnsan Kaynakları',
  MANAGER: 'Takım Yöneticisi',
  EMPLOYEE: 'Çalışan',
}

export default function Layout() {
  const { user, logout, hasRole } = useAuth()
  const navigate = useNavigate()

  const onLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <div className="shell">
      <aside className="sidebar">
        <div className="brand">İK Yönetim</div>
        <nav>
          <NavLink to="/" end>Panel</NavLink>
          {hasRole('ADMIN', 'HR', 'MANAGER') && <NavLink to="/employees">Personel</NavLink>}
          <NavLink to="/leaves">İzinler</NavLink>
          <NavLink to="/payroll">Bordro</NavLink>
        </nav>
        <div className="user-box">
          <div className="user-name">{user.fullName}</div>
          <div className="user-role">{ROLE_LABELS[user.role]}</div>
          <button className="btn btn-ghost" onClick={onLogout}>Çıkış</button>
        </div>
      </aside>
      <main className="content">
        <Outlet />
      </main>
    </div>
  )
}
