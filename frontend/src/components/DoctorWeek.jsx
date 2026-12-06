import { useState } from 'react'
import { dayName, monthName } from '../utils/date'
import { initials, splitTitle } from '../utils/text'

const SHORT_LIST = 4 // kapalıyken her günde gösterilen boş saat sayısı
const QUIET_REASONS = ['Geçmiş', 'Çalışmıyor', 'Randevuya kapalı'] // gri yazılır; izin ve tatil vurgulanır

// Bir hekimin kartı: solda bilgiler, sağda haftanın 5 günü ve saatleri.
// days: backend'in gün listesi [{ date: "2026-12-10", open, closedReason, slots: [{ time, available }] }]
function DoctorWeek({ doctor, departmentName, days, selection, onSelect, onNextWeek }) {
  const [expanded, setExpanded] = useState(false)
  const { title, name } = splitTitle(doctor.displayName)

  // Haftanın ilk boş saati
  const firstDay = days.find((d) => d.slots.some((s) => s.available))
  const firstSlot = firstDay?.slots.find((s) => s.available)

  // Kapalıyken boş saatlerin ilk 4'ü, açıkken dolu olanlar dahil hepsi
  const visibleSlots = (day) => (expanded ? day.slots : day.slots.filter((s) => s.available).slice(0, SHORT_LIST))
  const hasMore = days.some((d) => d.slots.length > visibleSlots(d).length)

  return (
    <article className="doctor-week">
      <div className="doctor-week-info">
        <div className="doctor-week-head">
          <span className="avatar">{initials(doctor.displayName)}</span>
          <div>
            <div className="doctor-title">{title}</div>
            <div className="doctor-name">{name}</div>
          </div>
        </div>
        <p className="doctor-meta">
          {departmentName} · Oda {doctor.roomNumber}
        </p>
        {firstSlot && (
          <p className="doctor-first">
            İlk boş saat:{' '}
            <strong>
              {shortDay(firstDay.date)}, {firstSlot.time}
            </strong>
          </p>
        )}
      </div>

      {!firstSlot ? (
        <div className="doctor-week-empty">
          <span>Bu hafta boş saat yok.</span>
          {onNextWeek && (
            <button type="button" className="secondary" onClick={onNextWeek}>
              Sonraki hafta
            </button>
          )}
        </div>
      ) : (
        <div className="doctor-week-slots">
          <div className="week-grid">
            {days.map((day) => (
              <div key={day.date} className="week-day">
                {!day.open && (
                  <div className={QUIET_REASONS.includes(day.closedReason) ? 'day-closed' : 'day-closed notice'}>
                    {day.closedReason}
                  </div>
                )}
                {day.open && visibleSlots(day).length === 0 && <div className="day-closed">Dolu</div>}
                {day.open &&
                  visibleSlots(day).map(({ time, available }) => {
                    const selected =
                      selection?.doctorId === doctor.id && selection.date === day.date && selection.time === time
                    return (
                      <button
                        key={time}
                        type="button"
                        className={selected ? 'slot selected' : 'slot'}
                        disabled={!available}
                        onClick={() => onSelect(day.date, time)}
                      >
                        {time}
                      </button>
                    )
                  })}
              </div>
            ))}
          </div>
          {(hasMore || expanded) && (
            <button type="button" className="link-button" onClick={() => setExpanded(!expanded)}>
              {expanded ? 'Daha az göster' : 'Tüm saatleri göster'}
            </button>
          )}
        </div>
      )}
    </article>
  )
}

// "2026-12-10" → "Per 10 Ara"
function shortDay(iso) {
  const date = new Date(iso + 'T00:00')
  return `${dayName(date)} ${date.getDate()} ${monthName(date)}`
}

export default DoctorWeek
