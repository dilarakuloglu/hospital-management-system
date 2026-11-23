import { useState } from 'react'
import AppointmentPage from './pages/AppointmentPage'
import MyAppointmentsPage from './pages/MyAppointmentsPage'
import ProfilePage from './pages/ProfilePage'

// Uygulamanın ana bileşeni: üst menü + aktif sayfa
function App() {
  const [page, setPage] = useState('book') // 'book' | 'mine' | 'profile'

  return (
    <div className="app">
      <header className="app-header">
        <h1>Poliklinik Randevu Sistemi</h1>
        <nav className="app-nav">
          <NavButton active={page === 'book'} onClick={() => setPage('book')}>
            Randevu al
          </NavButton>
          <NavButton active={page === 'mine'} onClick={() => setPage('mine')}>
            Randevularım
          </NavButton>
          <NavButton active={page === 'profile'} onClick={() => setPage('profile')}>
            Profilim
          </NavButton>
          {/* Giriş sistemi gelene kadar hasta adı sabit */}
          <span className="user">Deniz A.</span>
        </nav>
      </header>

      <main className="app-main">
        {page === 'book' && <AppointmentPage />}
        {page === 'mine' && <MyAppointmentsPage onBookClick={() => setPage('book')} />}
        {page === 'profile' && <ProfilePage />}
      </main>
    </div>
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
