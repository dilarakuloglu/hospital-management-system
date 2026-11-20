import AppointmentPage from './pages/AppointmentPage'

// Uygulamanın ana bileşeni: üst menü + aktif sayfa.
// Şimdilik tek sayfa var; "Randevularım" ve "Profilim" sonra eklenecek.
function App() {
  return (
    <div className="app">
      <header className="app-header">
        <h1>Poliklinik Randevu Sistemi</h1>
        <nav className="app-nav">
          <a className="active">Randevu al</a>
          <a>Randevularım</a>
          <a>Profilim</a>
          {/* Giriş sistemi gelene kadar hasta adı sabit */}
          <span className="user">Deniz A.</span>
        </nav>
      </header>

      <main className="app-main">
        <AppointmentPage />
      </main>
    </div>
  )
}

export default App
