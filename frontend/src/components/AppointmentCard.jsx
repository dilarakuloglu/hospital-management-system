import { useState } from 'react'
import { dayName, monthName } from '../utils/date'
import RecordPanel from './RecordPanel'

const STATUS_LABELS = {
  ACTIVE: 'Aktif',
  COMPLETED: 'Tamamlandı',
  CANCELLED: 'İptal edildi',
  NO_SHOW: 'Gelmedi',
}

// Randevularım panelindeki tek bir satır. İptal sorusu ve muayene sonucu kartın içinde açılır.
function AppointmentCard({ appointment, onCancel, cancelling }) {
  const [confirming, setConfirming] = useState(false)
  const [showRecord, setShowRecord] = useState(false)
  const date = new Date(appointment.date + 'T00:00')
  const upcoming = onCancel !== undefined // sadece yaklaşan randevularda iptal fonksiyonu gelir

  const classes = ['appointment-row']
  if (appointment.status === 'CANCELLED') classes.push('cancelled')
  if (confirming) classes.push('confirming')

  return (
    <div className={classes.join(' ')}>
      <div className="appointment-date">
        <strong>{date.getDate()}</strong>
        <span>
          {monthName(date)} · {dayName(date)}
        </span>
      </div>

      <div className="appointment-info">
        <div className="doctor-name">
          {appointment.time} · {appointment.doctorName}
        </div>
        <div className="muted small">
          {appointment.departmentName} · Oda {appointment.roomNumber}
        </div>
        {appointment.complaint && <div className="muted small">Şikâyet: {appointment.complaint}</div>}
        {confirming && <div className="confirm-question">Bu randevu iptal edilsin mi?</div>}
      </div>

      <div className="appointment-actions">
        {confirming ? (
          <div className="button-row">
            <button type="button" className="secondary" onClick={() => setConfirming(false)} disabled={cancelling}>
              Vazgeç
            </button>
            <button type="button" className="danger" onClick={() => onCancel(appointment.id)} disabled={cancelling}>
              {cancelling ? 'İptal ediliyor...' : 'Evet, iptal et'}
            </button>
          </div>
        ) : (
          <>
            {upcoming || appointment.status !== 'ACTIVE' ? (
              <span className={`status-text status-${appointment.status.toLowerCase()}`}>
                {STATUS_LABELS[appointment.status]}
              </span>
            ) : (
              <span className="status-text status-cancelled">Sonuç girilmedi</span>
            )}
            {appointment.cancellable && (
              <button type="button" className="secondary" onClick={() => setConfirming(true)}>
                İptal et
              </button>
            )}
            {appointment.hasRecord && (
              <button type="button" className="secondary" onClick={() => setShowRecord((open) => !open)}>
                {showRecord ? 'Sonucu gizle' : 'Muayene sonucu'}
              </button>
            )}
            {upcoming && appointment.status === 'ACTIVE' && !appointment.cancellable && (
              <>
                <button type="button" className="secondary" disabled>
                  İptal et
                </button>
                <span className="muted small">24 saatten az kaldı</span>
              </>
            )}
          </>
        )}
      </div>

      {showRecord && <RecordPanel appointmentId={appointment.id} />}
    </div>
  )
}

export default AppointmentCard
