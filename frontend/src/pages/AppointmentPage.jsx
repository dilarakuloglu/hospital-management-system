import { useEffect, useState } from 'react'
import DepartmentPicker from '../components/DepartmentPicker'
import DoctorPicker from '../components/DoctorPicker'
import DateStrip from '../components/DateStrip'
import TimeSlots from '../components/TimeSlots'
import { getDepartments, getDoctors } from '../api'
import { doctorSchedules, isMockBooked, isMockOnLeave } from '../mockData'
import { addMinutes, longDate, nextDays } from '../utils/date'

const MAX_WEEK_OFFSET = 4 // 5 hafta ≈ 30 gün ileriye kadar randevu

// "Randevu al" ekranı. Kullanıcının seçimlerini state'te tutar ve
// her seçime göre bir sonraki adımın verisini hesaplar.
function AppointmentPage() {
  // Backend'den gelen veriler
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  // Sayfa ilk açıldığında bir kez çalışır
  useEffect(() => {
    getDepartments()
      .then((data) => setDepartments(data))
      .catch(() => setError('Bölümler yüklenemedi. Lütfen daha sonra tekrar deneyin.'))
      .finally(() => setLoading(false))
  }, [])

  // State: kullanıcının seçimleri
  const [departmentId, setDepartmentId] = useState(null)
  const [doctorId, setDoctorId] = useState(null)
  const [weekOffset, setWeekOffset] = useState(0)
  const [date, setDate] = useState(null) // "2026-12-07"
  const [time, setTime] = useState(null) // "09:40"
  const [complaint, setComplaint] = useState('')
  const [message, setMessage] = useState(null)

  // Seçilen bölümün hekimleri (backend'den)
  const [doctors, setDoctors] = useState([])
  const [doctorsLoading, setDoctorsLoading] = useState(false)
  const [doctorsError, setDoctorsError] = useState(null)

  // departmentId her değiştiğinde yeniden çalışır
  useEffect(() => {
    if (departmentId === null) return

    let ignore = false
    getDoctors(departmentId)
      .then((data) => {
        if (!ignore) setDoctors(data)
      })
      .catch(() => {
        if (!ignore) setDoctorsError('Hekimler yüklenemedi. Lütfen daha sonra tekrar deneyin.')
      })
      .finally(() => {
        if (!ignore) setDoctorsLoading(false)
      })

    // Kullanıcı cevap gelmeden başka bölüme geçerse eski cevabı yok say
    return () => {
      ignore = true
    }
  }, [departmentId])

  // Seçimlerden türetilen veriler
  // (State'te saklamıyoruz; her çizimde seçimlerden yeniden hesaplanıyor.)
  const department = departments.find((d) => d.id === departmentId)
  const doctor = doctors.find((d) => d.id === doctorId)
  const schedule = doctorSchedules[doctorId] // takvim şimdilik sahte veriden

  // Şeritteki 7 gün ve her birinin açık/kapalı durumu (hekim seçilmediyse boş liste)
  const days = !schedule
    ? []
    : nextDays(7, weekOffset * 7).map((d) => {
        if (!schedule.workDays.includes(d.getDay())) return { date: d, closed: true, closedLabel: 'Kapalı' }
        if (isMockOnLeave(doctorId, d)) return { date: d, closed: true, closedLabel: 'İzinli' }
        return { date: d, closed: false }
      })

  // Seçilen günün saatleri: başlangıçtan bitişe slotMinutes aralıklarla
  const slots = []
  if (schedule && date) {
    const selectedDay = new Date(date + 'T00:00')
    const now = new Date()
    for (let t = schedule.start; t < schedule.end; t = addMinutes(t, schedule.slotMinutes)) {
      const slotTime = new Date(`${date}T${t}`)
      const available = slotTime > now && !isMockBooked(doctorId, selectedDay, t)
      slots.push({ time: t, available })
    }
  }

  // Olay yöneticileri
  // Bir üst seçim değişince alttaki seçimler geçersiz olur, onları sıfırlıyoruz.
  function selectDepartment(id) {
    if (id === departmentId) return
    setDepartmentId(id)
    setDoctors([])
    setDoctorsLoading(true)
    setDoctorsError(null)
    setDoctorId(null)
    setDate(null)
    setTime(null)
    setMessage(null)
  }

  function selectDoctor(id) {
    setDoctorId(id)
    setWeekOffset(0)
    setDate(null)
    setTime(null)
    setMessage(null)
  }

  function selectDate(iso) {
    setDate(iso)
    setTime(null)
    setMessage(null)
  }

  function changeWeek(delta) {
    setWeekOffset(weekOffset + delta)
    setDate(null)
    setTime(null)
  }

  function confirm() {
    // Şimdilik backend yok: sadece ekranda onay mesajı gösteriyoruz.
    setMessage(`Randevunuz oluşturuldu (örnek): ${doctor.displayName}, ${longDate(new Date(date + 'T00:00'))} ${time}`)
    setTime(null)
    setComplaint('')
  }

  // Ekran
  return (
    <section className="card">
      <h2>Randevu al</h2>

      <Step number={1} title="Bölüm seçin">
        {loading && <p className="muted">Bölümler yükleniyor...</p>}
        {error && <p className="error">{error}</p>}
        {!loading && !error && (
          <DepartmentPicker departments={departments} selectedId={departmentId} onSelect={selectDepartment} />
        )}
      </Step>

      {department && (
        <Step number={2} title="Hekim seçin">
          {doctorsLoading && <p className="muted">Hekimler yükleniyor...</p>}
          {doctorsError && <p className="error">{doctorsError}</p>}
          {!doctorsLoading && !doctorsError && (
            <DoctorPicker doctors={doctors} selectedId={doctorId} onSelect={selectDoctor} />
          )}
        </Step>
      )}

      {doctor && schedule && (
        <Step number={3} title="Tarih seçin">
          <DateStrip
            days={days}
            selectedDate={date}
            onSelect={selectDate}
            onPrev={() => changeWeek(-1)}
            onNext={() => changeWeek(1)}
            canGoPrev={weekOffset > 0}
            canGoNext={weekOffset < MAX_WEEK_OFFSET}
          />
        </Step>
      )}

      {date && (
        <Step number={4} title="Saat seçin">
          <TimeSlots slots={slots} selectedTime={time} onSelect={setTime} />
        </Step>
      )}

      {time && (
        <>
          <Step number={5} title="Şikâyetiniz (isteğe bağlı)">
            <textarea
              rows={2}
              maxLength={500}
              value={complaint}
              onChange={(e) => setComplaint(e.target.value)}
              placeholder="Göğüs ağrısı, çarpıntı"
            />
          </Step>

          <div className="summary">
            {department.name} · {doctor.displayName} · {longDate(new Date(date + 'T00:00'))}, {time} · Oda{' '}
            {doctor.roomNumber}
          </div>

          <div className="actions">
            <button type="button" className="primary" onClick={confirm}>
              Randevuyu onayla
            </button>
          </div>
        </>
      )}

      {message && <p className="success">{message}</p>}
    </section>
  )
}

// Numaralı adım başlığı + içeriği. "children", etiketlerin arasına yazılan içeriktir.
function Step({ number, title, children }) {
  return (
    <div className="step">
      <h3>
        <span className="step-number">{number}</span>
        {title}
      </h3>
      {children}
    </div>
  )
}

export default AppointmentPage
