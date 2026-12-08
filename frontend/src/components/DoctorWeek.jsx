import { useState } from 'react'
import { dayName, monthName } from '../utils/date'
import { initials, splitTitle } from '../utils/text'

const QUIET_REASONS = ['Geçmiş', 'Çalışmıyor', 'Randevuya kapalı'] // gri yazılır; izin ve tatil vurgulanır

// Bir hekimin kartı: solda bilgiler, sağda haftanın 5 günü yan yana; seçilen günün saatleri altta tek satırda.
// days: backend'in gün listesi [{ date: "2026-12-10", open, closedReason, slots: [{ time, available }], myAppointments }]
function DoctorWeek({ doctor, departmentName, days, selection, onSelect, onNextWeek, onShowProfile }) {
  const { title, name } = splitTitle(doctor.displayName)

  // Haftanın ilk boş saati
  const firstDay = days.find((d) => freeCount(d) > 0)
  const firstSlot = firstDay?.slots.find((s) => s.available)

  // Açık gün: kullanıcı seçtiyse o, yoksa (bu hekimde seçim varsa) seçimin günü, o da yoksa ilk boş gün
  const [pickedDay, setPickedDay] = useState(null)
  const selectionDay = selection?.doctorId === doctor.id ? selection.date : null
  const picked = days.some((d) => d.date === pickedDay) ? pickedDay : null // hafta değişince eski seçim geçersiz
  const activeDate = picked ?? selectionDay ?? firstDay?.date
  const activeDay = days.find((d) => d.date === activeDate)

  return (
    <article className="doctor-week">
      <div className="doctor-week-info">
        <button type="button" className="doctor-week-head" onClick={onShowProfile}>
          <span className="avatar">{initials(doctor.displayName)}</span>
          <span>
            <span className="doctor-title">{title}</span>
            <span className="doctor-name">{name}</span>
          </span>
        </button>
        <p className="doctor-meta">{departmentName}</p>
        <button type="button" className="link-button doctor-cv" onClick={onShowProfile}>
          Özgeçmişi gör
        </button>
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
          <div className="day-tabs">
            {days.map((day) => {
              const free = freeCount(day)
              const classes = ['day-tab']
              if (day.date === activeDate) classes.push('active')
              if (!day.open && !QUIET_REASONS.includes(day.closedReason)) classes.push('notice')
              return (
                <button
                  key={day.date}
                  type="button"
                  className={classes.join(' ')}
                  disabled={free === 0}
                  onClick={() => setPickedDay(day.date)}
                >
                  <strong>{shortDay(day.date, false)}</strong>
                  {/* Boş gün sadece tarihi gösterir; dolu veya kapalıysa nedeni yazar */}
                  {(free === 0 || !day.open) && <span>{day.open ? 'Dolu' : day.closedReason}</span>}
                </button>
              )
            })}
          </div>

          {activeDay && (
            <div className="slot-row">
              {activeDay.slots.map(({ time, available }) => {
                const selected =
                  selection?.doctorId === doctor.id && selection.date === activeDay.date && selection.time === time
                return (
                  <button
                    key={time}
                    type="button"
                    className={selected ? 'slot selected' : 'slot'}
                    disabled={!available}
                    onClick={() => onSelect(activeDay.date, time)}
                  >
                    {time}
                  </button>
                )
              })}
            </div>
          )}

          {/* Hastanın o gün başka hekimde randevusu varsa: çakışan saatler yukarıda kapalı gelir */}
          {activeDay?.myAppointments?.length > 0 && (
            <div className="my-appointments-note">
              <p>Bu gün başka randevunuz var, çakışan saatler kapalı:</p>
              <ul>
                {activeDay.myAppointments.map((a) => (
                  <li key={a.time}>
                    {a.time} · {a.departmentName} · {a.doctorName}
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      )}
    </article>
  )
}

function freeCount(day) {
  return day.slots.filter((s) => s.available).length
}

// "2026-12-10" → "Per 10 Ara" (withMonth false ise "Per 10")
function shortDay(iso, withMonth = true) {
  const date = new Date(iso + 'T00:00')
  return `${dayName(date)} ${date.getDate()}${withMonth ? ' ' + monthName(date) : ''}`
}

export default DoctorWeek
