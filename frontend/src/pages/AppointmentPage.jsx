import { useEffect, useState } from 'react'
import DepartmentPicker from '../components/DepartmentPicker'
import DoctorPicker from '../components/DoctorPicker'
import DateStrip from '../components/DateStrip'
import TimeSlots from '../components/TimeSlots'
import { createAppointment, getAvailability, getDepartments, getDoctors } from '../api'
import { longDate, nextDays, toIsoDate } from '../utils/date'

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
  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState(null)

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

  // Seçilen hekimin şeritteki 7 günü ve saatleri (backend'den)
  const [availability, setAvailability] = useState([])
  const [availabilityLoading, setAvailabilityLoading] = useState(false)
  const [availabilityError, setAvailabilityError] = useState(null)
  const [refreshKey, setRefreshKey] = useState(0) // artırınca takvim yeniden istenir

  // Hekim, hafta veya refreshKey değişince yeniden çalışır
  useEffect(() => {
    if (doctorId === null) return

    const week = nextDays(7, weekOffset * 7)
    const from = toIsoDate(week[0])
    const to = toIsoDate(week[6])

    let ignore = false
    getAvailability(doctorId, from, to)
      .then((data) => {
        if (!ignore) setAvailability(data)
      })
      .catch(() => {
        if (!ignore) setAvailabilityError('Takvim yüklenemedi. Lütfen daha sonra tekrar deneyin.')
      })
      .finally(() => {
        if (!ignore) setAvailabilityLoading(false)
      })

    return () => {
      ignore = true
    }
  }, [doctorId, weekOffset, refreshKey])

  // Seçimlerden türetilen veriler
  // (State'te saklamıyoruz; her çizimde seçimlerden yeniden hesaplanıyor.)
  const department = departments.find((d) => d.id === departmentId)
  const doctor = doctors.find((d) => d.id === doctorId)

  // Backend'in gün listesini DateStrip'in beklediği biçime çeviriyoruz
  const days = availability.map((d) => ({
    date: new Date(d.date + 'T00:00'),
    closed: !d.open,
    closedLabel: d.closedReason,
  }))

  // Seçilen günün saatleri backend'den hazır geliyor
  const slots = availability.find((d) => d.date === date)?.slots ?? []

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
    if (id === doctorId) return
    setDoctorId(id)
    setWeekOffset(0)
    resetAvailability()
    setMessage(null)
  }

  function selectDate(iso) {
    setDate(iso)
    setTime(null)
    setMessage(null)
    setSubmitError(null)
  }

  function selectTime(value) {
    setTime(value)
    setMessage(null)
    setSubmitError(null)
  }

  function changeWeek(delta) {
    setWeekOffset(weekOffset + delta)
    resetAvailability()
  }

  // Yeni takvim yüklenirken eski haftanın günleri ve seçimleri temizlenir
  function resetAvailability() {
    setAvailability([])
    setAvailabilityLoading(true)
    setAvailabilityError(null)
    setDate(null)
    setTime(null)
  }

  async function confirm() {
    setSubmitting(true)
    setSubmitError(null)
    try {
      const result = await createAppointment({ doctorId, date, time, complaint })
      setMessage(
        `Randevunuz oluşturuldu: ${result.doctorName}, ${result.departmentName}, ` +
          `${longDate(new Date(result.date + 'T00:00'))} ${result.time}, Oda ${result.roomNumber}`,
      )
      setTime(null)
      setComplaint('')
    } catch (e) {
      setSubmitError(e.message)
    } finally {
      setSubmitting(false)
      setRefreshKey((k) => k + 1) // alınan saat takvimde dolu görünsün
    }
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

      {doctor && (
        <Step number={3} title="Tarih seçin">
          {availabilityLoading && <p className="muted">Takvim yükleniyor...</p>}
          {availabilityError && <p className="error">{availabilityError}</p>}
          {!availabilityLoading && !availabilityError && (
            <DateStrip
              days={days}
              selectedDate={date}
              onSelect={selectDate}
              onPrev={() => changeWeek(-1)}
              onNext={() => changeWeek(1)}
              canGoPrev={weekOffset > 0}
              canGoNext={weekOffset < MAX_WEEK_OFFSET}
            />
          )}
        </Step>
      )}

      {date && (
        <Step number={4} title="Saat seçin">
          <TimeSlots slots={slots} selectedTime={time} onSelect={selectTime} />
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
            <button type="button" className="primary" onClick={confirm} disabled={submitting}>
              {submitting ? 'Kaydediliyor...' : 'Randevuyu onayla'}
            </button>
          </div>
          {submitError && <p className="error">{submitError}</p>}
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
