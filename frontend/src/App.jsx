import { useState } from 'react'
import StethoscopeIcon from './components/StethoscopeIcon'
import AppointmentPage from './pages/AppointmentPage'
import MyAppointmentsPage from './pages/MyAppointmentsPage'
import ProfilePage from './pages/ProfilePage'

// Logoya tıklayınca dönülen ana sayfa. Geliştirmede .env.development'tan gelir;
// yayında React ve ana sayfa aynı sunucuda olacağı için "/" yeterli
const HOME_URL = import.meta.env.VITE_HOME_URL ?? '/'

// Uygulamanın ana bileşeni: üst menü + aktif sayfa
function App() {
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
