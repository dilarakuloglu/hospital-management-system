import { useEffect, useState } from 'react'
import AppointmentCard from '../components/AppointmentCard'
import PageHeader from '../components/PageHeader'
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

  const header = <PageHeader title="Randevularım" subtitle="Yaklaşan randevularınızı görün, gerekirse iptal edin." />

  if (error) {
    return (
      <div className="page-narrow">
        {header}
        <p className="error">{error}</p>
      </div>
    )
  }

  if (appointments === null) {
    return (
      <div className="page-narrow">
        {header}
        <p className="muted">Randevular yükleniyor...</p>
      </div>
    )
  }

  const { upcoming, past } = appointments

  return (
    <div className="page-narrow">
      {header}
      {cancelError && <p className="error">{cancelError}</p>}

      <section className="card panel">
        <h3 className="panel-title">Yaklaşan randevular ({upcoming.length})</h3>
        {upcoming.length === 0 ? (
          <div className="panel-body empty">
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
      </section>

      {past.length > 0 && (
        <section className="card panel">
          <h3 className="panel-title">Geçmiş ve iptal edilen randevular ({past.length})</h3>
          {past.map((a) => (
            <AppointmentCard key={a.id} appointment={a} />
          ))}
        </section>
      )}
    </div>
  )
}

export default MyAppointmentsPage
