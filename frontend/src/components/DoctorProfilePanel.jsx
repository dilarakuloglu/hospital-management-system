import { useEffect, useState } from 'react'
import { getDoctorProfile } from '../api'

// Sağdan açılan özgeçmiş paneli. Randevu ekranı arkada kalır, seçilen saat kaybolmaz
function DoctorProfilePanel({ doctorId, onClose }) {
  const [profile, setProfile] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    let ignore = false
    getDoctorProfile(doctorId)
      .then((data) => {
        if (!ignore) setProfile(data)
      })
      .catch(() => {
        if (!ignore) setError('Özgeçmiş yüklenemedi. Lütfen daha sonra tekrar deneyin.')
      })
    return () => {
      ignore = true
    }
  }, [doctorId])

  // Esc tuşu da paneli kapatır
  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && onClose()
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [onClose])

  return (
    <div className="drawer-backdrop" onClick={onClose}>
      {/* Panelin içine tıklayınca arka plana tıklanmış sayılmasın */}
      <aside className="drawer" role="dialog" aria-label="Hekim özgeçmişi" onClick={(e) => e.stopPropagation()}>
        <button type="button" className="drawer-close" onClick={onClose} aria-label="Kapat">
          ×
        </button>

        {error && <p className="error">{error}</p>}
        {!profile && !error && <p className="muted">Yükleniyor...</p>}

        {profile && (
          <>
            <div className="drawer-head">
              <span className="avatar avatar-large">{profile.initials}</span>
              <div>
                <h2>{profile.displayName}</h2>
                <p className="muted">{profile.departmentName}</p>
              </div>
            </div>

            {profile.biography && (
              <section className="drawer-section">
                <h3>Hakkında</h3>
                <p>{profile.biography}</p>
              </section>
            )}

            {profile.expertiseAreas.length > 0 && (
              <section className="drawer-section">
                <h3>Uzmanlık alanları</h3>
                <ul>
                  {profile.expertiseAreas.map((area) => (
                    <li key={area}>{area}</li>
                  ))}
                </ul>
              </section>
            )}

            <PeriodList title="Eğitim" items={profile.educations} />
            <PeriodList title="Deneyim" items={profile.experiences} />

            {profile.publications.length > 0 && (
              <section className="drawer-section">
                <h3>Yayınlar ({profile.publications.length})</h3>
                <ol className="drawer-list">
                  {profile.publications.map((p) => (
                    <li key={p.title}>
                      <strong>{p.title}</strong>
                      <span className="muted">
                        {p.authors} · {p.journal} · {p.year}
                      </span>
                    </li>
                  ))}
                </ol>
              </section>
            )}

            {profile.languages.length > 0 && (
              <section className="drawer-section">
                <h3>Diller</h3>
                <p>{profile.languages.join(', ')}</p>
              </section>
            )}
          </>
        )}
      </aside>
    </div>
  )
}

// Eğitim ve deneyim aynı biçimde: yıl aralığı, başlık, kurum
function PeriodList({ title, items }) {
  if (items.length === 0) return null
  return (
    <section className="drawer-section">
      <h3>{title}</h3>
      <ol className="drawer-list">
        {items.map((item) => (
          <li key={item.years + item.title}>
            <span className="drawer-years">{item.years}</span>
            <strong>{item.title}</strong>
            <span className="muted">{item.institution}</span>
          </li>
        ))}
      </ol>
    </section>
  )
}

export default DoctorProfilePanel
