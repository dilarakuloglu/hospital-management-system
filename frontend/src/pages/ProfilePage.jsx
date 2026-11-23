import { useEffect, useState } from 'react'
import { getProfile, updateProfile } from '../api'
import { fullDate } from '../utils/date'

const BLOOD_TYPES = ['A Rh+', 'A Rh-', 'B Rh+', 'B Rh-', 'AB Rh+', 'AB Rh-', '0 Rh+', '0 Rh-']
const GENDER_LABELS = { FEMALE: 'Kadın', MALE: 'Erkek' }

// "05551112233" → "0555 111 22 33"
function formatPhone(phone) {
  if (!phone) return ''
  return `${phone.slice(0, 4)} ${phone.slice(4, 7)} ${phone.slice(7, 9)} ${phone.slice(9)}`
}

// "Deniz Arslan" → "DA"
function initials(fullName) {
  return fullName
    .split(' ')
    .map((part) => part[0])
    .join('')
}

// "Profilim" ekranı: kimlik bilgileri, düzenlenebilir iletişim bilgileri ve randevu özeti
function ProfilePage() {
  const [profile, setProfile] = useState(null)
  const [error, setError] = useState(null)

  // Form alanları
  const [phone, setPhone] = useState('')
  const [bloodType, setBloodType] = useState('') // '' = bilmiyorum
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState(null)
  const [saved, setSaved] = useState(false)

  // Backend'den gelen profili hem ekrana hem forma yerleştirir
  function showProfile(data) {
    setProfile(data)
    setPhone(formatPhone(data.phone))
    setBloodType(data.bloodType ?? '')
  }

  useEffect(() => {
    let ignore = false
    getProfile()
      .then((data) => {
        if (!ignore) showProfile(data)
      })
      .catch(() => {
        if (!ignore) setError('Profil yüklenemedi. Lütfen daha sonra tekrar deneyin.')
      })
    return () => {
      ignore = true
    }
  }, [])

  async function save(event) {
    event.preventDefault() // formun sayfayı yeniden yüklemesini engeller
    setSaving(true)
    setSaveError(null)
    setSaved(false)
    try {
      const updated = await updateProfile({
        phone: phone.replace(/\s/g, ''), // boşluklar silinir: "0555 111 22 33" → "05551112233"
        bloodType: bloodType || null,
      })
      showProfile(updated)
      setSaved(true)
    } catch (e) {
      setSaveError(e.message)
    } finally {
      setSaving(false)
    }
  }

  if (error) {
    return (
      <section className="card">
        <h2>Profilim</h2>
        <p className="error">{error}</p>
      </section>
    )
  }

  if (profile === null) {
    return (
      <section className="card">
        <h2>Profilim</h2>
        <p className="muted">Profil yükleniyor...</p>
      </section>
    )
  }

  return (
    <section className="card">
      <div className="profile-header">
        <div className="avatar">{initials(profile.fullName)}</div>
        <div>
          <h2>{profile.fullName}</h2>
          <div className="muted small">{profile.email}</div>
        </div>
      </div>

      <div className="info-block">
        <div className="block-title">
          <span>Kimlik bilgileri</span>
          <span className="muted small">Değiştirilemez</span>
        </div>
        <dl className="info-grid">
          <dt>TC kimlik no</dt>
          <dd>{profile.maskedTcNo}</dd>
          <dt>Doğum tarihi</dt>
          <dd>
            {profile.birthDate ? `${fullDate(new Date(profile.birthDate + 'T00:00'))} (${profile.age} yaş)` : '-'}
          </dd>
          <dt>Cinsiyet</dt>
          <dd>{GENDER_LABELS[profile.gender] ?? '-'}</dd>
        </dl>
      </div>

      <form className="info-block" onSubmit={save}>
        <div className="block-title">
          <span>İletişim ve sağlık bilgileri</span>
        </div>
        <div className="info-grid">
          <label htmlFor="phone">Telefon</label>
          <input
            id="phone"
            type="tel"
            value={phone}
            onChange={(e) => {
              setPhone(e.target.value)
              setSaved(false)
            }}
            placeholder="0555 111 22 33"
          />
          <label htmlFor="bloodType">Kan grubu</label>
          <select
            id="bloodType"
            value={bloodType}
            onChange={(e) => {
              setBloodType(e.target.value)
              setSaved(false)
            }}
          >
            <option value="">Bilmiyorum</option>
            {BLOOD_TYPES.map((type) => (
              <option key={type} value={type}>
                {type}
              </option>
            ))}
          </select>
        </div>

        {saveError && <p className="error">{saveError}</p>}
        {saved && <p className="success">Bilgileriniz kaydedildi.</p>}

        <div className="actions">
          <button type="submit" className="primary" disabled={saving}>
            {saving ? 'Kaydediliyor...' : 'Kaydet'}
          </button>
        </div>
      </form>

      <div className="info-block stats">
        <div>
          <strong>{profile.stats.upcoming}</strong>
          <span>Yaklaşan randevu</span>
        </div>
        <div>
          <strong>{profile.stats.completed}</strong>
          <span>Tamamlanan muayene</span>
        </div>
        <div>
          <strong>{profile.stats.cancelled}</strong>
          <span>İptal edilen</span>
        </div>
      </div>
    </section>
  )
}

export default ProfilePage
