import { useEffect, useState } from 'react'
import AppointmentCard from '../components/AppointmentCard'
import { cancelAppointment, getMyAppointments } from '../api'

// "Randevularım" ekranı: yaklaşan ve geçmiş randevular, iptal
function MyAppointmentsPage({ onBookClick }) {
  const [appointments, setAppointments] = useState(null) // { upcoming: [], past: [] }
  const [error, setError] = useState(null)
  const [refreshKey, setRefreshKey] = useState(0)
  const [cancellingId, setCancellingId] = useState(null)
  const [cancelError, setCancelError] = useState(null)

  useEffect(() => {
    let ignore = false
    getMyAppointments()
      .then((data) => {
        if (!ignore) setAppointments(data)
      })
      .catch(() => {
        if (!ignore) setError('Randevular yüklenemedi. Lütfen daha sonra tekrar deneyin.')
      })
    return () => {
      ignore = true
    }
  }, [refreshKey])

  async function cancel(id) {
    setCancellingId(id)
    setCancelError(null)
    try {
      await cancelAppointment(id)
    } catch (e) {
      setCancelError(e.message)
    } finally {
      setCancellingId(null)
      setRefreshKey((k) => k + 1) // iptal edilen randevu "geçmiş" bölümüne geçsin
    }
  }

  if (error) {
    return (
      <section className="card">
        <h2>Randevularım</h2>
        <p className="error">{error}</p>
      </section>
    )
  }

  if (appointments === null) {
    return (
      <section className="card">
        <h2>Randevularım</h2>
        <p className="muted">Randevular yükleniyor...</p>
      </section>
    )
  }

  const { upcoming, past } = appointments

  return (
    <section className="card">
      <h2>Randevularım</h2>
      {cancelError && <p className="error">{cancelError}</p>}

      <h3 className="section-title">Yaklaşan randevular ({upcoming.length})</h3>
      {upcoming.length === 0 ? (
        <div className="empty">
          <p className="muted">Yaklaşan randevunuz yok.</p>
          <button type="button" className="primary" onClick={onBookClick}>
            Randevu al
          </button>
        </div>
      ) : (
        upcoming.map((a) => (
          <AppointmentCard key={a.id} appointment={a} onCancel={cancel} cancelling={cancellingId === a.id} />
        ))
      )}

      {past.length > 0 && (
        <>
          <h3 className="section-title">Geçmiş ve iptal edilen randevular ({past.length})</h3>
          {past.map((a) => (
            <AppointmentCard key={a.id} appointment={a} />
          ))}
        </>
      )}
    </section>
  )
}

export default MyAppointmentsPage
