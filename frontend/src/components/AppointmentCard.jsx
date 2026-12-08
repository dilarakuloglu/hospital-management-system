import { useState } from 'react'
import { dayName, fullDateWithDay, monthName } from '../utils/date'
import ConfirmDialog from './ConfirmDialog'
import RecordPanel from './RecordPanel'

const STATUS_LABELS = {
  ACTIVE: 'Aktif',
  COMPLETED: 'Tamamlandı',
  CANCELLED: 'İptal edildi',
  NO_SHOW: 'Gelmedi',
}

// Randevularım panelindeki tek bir satır. İptal onay kutusunda sorulur, muayene sonucu kartın içinde açılır.
function AppointmentCard({ appointment, onCancel, cancelling }) {
  const [confirming, setConfirming] = useState(false)
  const [showRecord, setShowRecord] = useState(false)
  const date = new Date(appointment.date + 'T00:00')
  const upcoming = onCancel !== undefined // sadece yaklaşan randevularda iptal fonksiyonu gelir

  const classes = ['appointment-row']
  if (appointment.status === 'CANCELLED') classes.push('cancelled')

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
          {appointment.departmentName}
        </div>
        {appointment.complaint && <div className="muted small">Şikâyet: {appointment.complaint}</div>}
      </div>

      <div className="appointment-actions">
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
      </div>

      {confirming && (
        <ConfirmDialog
          title="Randevu iptal edilsin mi?"
          confirmLabel="Randevuyu iptal et"
          busyLabel="İptal ediliyor..."
          busy={cancelling}
          onConfirm={async () => {
            await onCancel(appointment.id)
            setConfirming(false)
          }}
          onClose={() => setConfirming(false)}
        >
          <p>
            <strong>
              {fullDateWithDay(date)}, {appointment.time}
            </strong>
            <br />
            {appointment.doctorName} · {appointment.departmentName}
          </p>
          <p className="muted small">İptal edilen randevu geri alınamaz; saat başka hastalara açılır.</p>
        </ConfirmDialog>
      )}

      {showRecord && <RecordPanel appointmentId={appointment.id} />}
    </div>
  )
}

export default AppointmentCard
