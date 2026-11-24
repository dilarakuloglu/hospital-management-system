import { initials } from '../utils/text'

// 2) Seçilen bölümün hekim kartları.
function DoctorPicker({ doctors, selectedId, onSelect }) {
  if (doctors.length === 0) {
    return <p className="muted">Bu bölümde şu an hekim bulunmuyor.</p>
  }

  return (
    <div className="doctor-grid">
      {doctors.map((doc) => (
        <button
          key={doc.id}
          type="button"
          className={doc.id === selectedId ? 'doctor-card selected' : 'doctor-card'}
          onClick={() => onSelect(doc.id)}
        >
          <span className="avatar">{initials(doc.displayName)}</span>
          <span className="doctor-info">
            <span className="doctor-name">{doc.displayName}</span>
            <span className="muted small">
              {doc.averageRating != null
                ? `★ ${doc.averageRating.toFixed(1)} (${doc.reviewCount} değerlendirme)`
                : 'Henüz değerlendirme yok'}
              {' · '}Oda {doc.roomNumber}
            </span>
          </span>
        </button>
      ))}
    </div>
  )
}

export default DoctorPicker
