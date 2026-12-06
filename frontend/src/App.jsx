import { useEffect, useState } from 'react'
import { csrfToken, getMe } from './api'
import { HOME_URL, LOGOUT_URL } from './config'
import AppointmentPage from './pages/AppointmentPage'
import DoctorDayPage from './pages/DoctorDayPage'
import MyAppointmentsPage from './pages/MyAppointmentsPage'
import ProfilePage from './pages/ProfilePage'
import { initials } from './utils/text'

// Önce kimin giriş yaptığını sorar, rolüne göre hasta veya hekim ekranlarını açar.
// Giriş yoksa api.js 401'i görüp giriş sayfasına yönlendirir
function App() {
  const [me, setMe] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    getMe().then(setMe).catch((e) => setError(e.message))
  }, [])

  if (error) {
    return <p className="container app-main error">{error}</p>
  }
  if (!me) {
    return null // birkaç milisaniyelik bekleme, boş sayfa yeterli
  }
  if (me.role === 'PATIENT') {
    return <PatientApp me={me} />
  }
  if (me.role === 'DOCTOR') {
    return <DoctorApp me={me} />
  }
  // Yöneticinin React'te ekranı yok
  window.location.href = HOME_URL
  return null
}

function PatientApp({ me }) {
  const [page, setPage] = useState('book') // 'book' | 'mine' | 'profile'

  return (
    <div className="app">
      <AppHeader me={me}>
        <NavButton active={page === 'book'} onClick={() => setPage('book')}>
          Randevu al
        </NavButton>
        <NavButton active={page === 'mine'} onClick={() => setPage('mine')}>
          Randevularım
        </NavButton>
        <NavButton active={page === 'profile'} onClick={() => setPage('profile')}>
          Profilim
        </NavButton>
      </AppHeader>

      <main className="container app-main">
        {page === 'book' && <AppointmentPage />}
        {page === 'mine' && <MyAppointmentsPage onBookClick={() => setPage('book')} />}
        {page === 'profile' && <ProfilePage />}
      </main>
    </div>
  )
}

function DoctorApp({ me }) {
  const [page, setPage] = useState('day') // 'day'

  return (
    <div className="app">
      <AppHeader me={me}>
        <NavButton active={page === 'day'} onClick={() => setPage('day')}>
          Randevularım
        </NavButton>
      </AppHeader>

      <main className="container app-main">
        {page === 'day' && <DoctorDayPage />}
      </main>
    </div>
  )
}

// Üst çubuk: yazı logo, menü (children), kullanıcı ve çıkış
function AppHeader({ me, children }) {
  return (
    <header className="app-header">
      <div className="container app-header-inner">
        <a className="logo" href={HOME_URL}>
          <span className="logo-name">DEFNE</span>
          <span className="logo-sub">POLİKLİNİĞİ</span>
        </a>
        <nav className="app-nav">{children}</nav>
        <div className="user-box">
          <span className="avatar avatar-small">{initials(me.displayName)}</span>
          <span className="user-name">{me.displayName}</span>
          {/* Çıkış Spring Security'nin /logout adresine POST; CSRF token'ı gizli alanla gider */}
          <form className="logout-form" method="post" action={LOGOUT_URL}>
            <input type="hidden" name="_csrf" value={csrfToken()} />
            <button type="submit" className="link-button">
              Çıkış
            </button>
          </form>
        </div>
      </div>
    </header>
  )
}

function NavButton({ active, children, ...rest }) {
  return (
    <button type="button" className={active ? 'nav-link active' : 'nav-link'} {...rest}>
      {children}
    </button>
  )
}

export default App
