import { useState } from 'react'
import StethoscopeIcon from './components/StethoscopeIcon'
import AppointmentPage from './pages/AppointmentPage'
import DoctorDayPage from './pages/DoctorDayPage'
import MyAppointmentsPage from './pages/MyAppointmentsPage'
import ProfilePage from './pages/ProfilePage'

// Logoya tıklayınca dönülen ana sayfa. Geliştirmede .env.development'tan gelir;
// yayında React ve ana sayfa aynı sunucuda olacağı için "/" yeterli
const HOME_URL = import.meta.env.VITE_HOME_URL ?? '/'

// Giriş sistemi gelene kadar hangi ekranların açılacağı adresten anlaşılır:
// localhost:5173 → hasta, localhost:5173/?rol=hekim → hekim
const IS_DOCTOR = new URLSearchParams(window.location.search).get('rol') === 'hekim'

function App() {
  return IS_DOCTOR ? <DoctorApp /> : <PatientApp />
}

// Hasta ekranları (giriş gelene kadar Deniz Arslan adına)
function PatientApp() {
  const [page, setPage] = useState('book') // 'book' | 'mine' | 'profile'

  return (
    <div className="app">
      <AppHeader avatar="DA" userName="Deniz Arslan">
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

// Hekim ekranları (giriş gelene kadar Mehmet Kaya adına)
function DoctorApp() {
  const [page, setPage] = useState('day') // 'day'

  return (
    <div className="app">
      <AppHeader avatar="MK" userName="Doç. Dr. Mehmet Kaya">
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

// Üst çubuk: logo, menü (children) ve kullanıcının baş harfleri
function AppHeader({ avatar, userName, children }) {
  return (
    <header className="app-header">
      <div className="container app-header-inner">
        <h1 className="logo">
          <a className="logo-link" href={HOME_URL}>
            <span className="logo-icon">
              <StethoscopeIcon />
            </span>
            <span className="logo-text">Defne Poliklinik</span>
          </a>
        </h1>
        <nav className="app-nav">{children}</nav>
        <span className="avatar avatar-small" title={userName}>
          {avatar}
        </span>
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
