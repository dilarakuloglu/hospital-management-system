import { useEffect, useState } from 'react'
import DoctorWeek from '../components/DoctorWeek'
import { createAppointment, getAvailability, getDepartments, getDoctors } from '../api'
import { dayName, longDate, rangeLabel, toIsoDate, workWeek } from '../utils/date'

const MAX_WEEK_OFFSET = 4 // 5 hafta ≈ 30 gün ileriye kadar randevu
const STEPS = ['Hekim ve saat', 'Şikâyet', 'Onay']

// Adresteki sayı parametresini okur: "?doctorId=2" → 2. Yoksa ya da geçersizse null
function readIdParam(name) {
  const value = Number(new URLSearchParams(window.location.search).get(name))
  return Number.isInteger(value) && value > 0 ? value : null
}

// "Randevu al" ekranı: üstte bölüm/hekim seçimi, altta hekimlerin haftalık saatleri, sağda özet
function AppointmentPage() {
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    getDepartments()
      .then((data) => setDepartments(data))
      .catch(() => setError('Bölümler yüklenemedi. Lütfen daha sonra tekrar deneyin.'))
      .finally(() => setLoading(false))
  }, [])

  // Hekim sayfasından gelindiyse (?departmentId=1&doctorId=2) bölüm ve hekim seçili başlar
  const [departmentId, setDepartmentId] = useState(() => readIdParam('departmentId'))
  const [doctorFilter, setDoctorFilter] = useState(() => readIdParam('doctorId')) // null: tüm hekimler
  const [weekOffset, setWeekOffset] = useState(0)
  const [selection, setSelection] = useState(null) // { doctorId, date, time }
  const [complaint, setComplaint] = useState('')
  const [message, setMessage] = useState(null)
  const [submitting, setSubmitting] = useState(false)
  const [submitError, setSubmitError] = useState(null)

  // Seçilen bölümün hekimleri
  const [doctors, setDoctors] = useState([])
  const [doctorsLoading, setDoctorsLoading] = useState(departmentId !== null)
  const [doctorsError, setDoctorsError] = useState(null)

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

  // Bölümdeki her hekimin bu haftası: { [doctorId]: gün listesi }
  const week = workWeek(weekOffset)
  const from = toIsoDate(week[0])
  const to = toIsoDate(week[4])
  const [availability, setAvailability] = useState({})
  const [availabilityLoading, setAvailabilityLoading] = useState(true)
  const [availabilityError, setAvailabilityError] = useState(null)
  const [refreshKey, setRefreshKey] = useState(0) // artırınca takvim yeniden istenir

  // Hekimler, hafta veya refreshKey değişince her hekim için ayrı istek atılır, hepsi bitince çizilir
  useEffect(() => {
    if (doctors.length === 0) return

    let ignore = false
    Promise.all(doctors.map((d) => getAvailability(d.id, from, to).then((days) => [d.id, days])))
      .then((entries) => {
        if (!ignore) setAvailability(Object.fromEntries(entries))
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
  }, [doctors, from, to, refreshKey])

  // Seçimlerden türetilen veriler
  const department = departments.find((d) => d.id === departmentId)
  const visibleDoctors = doctorFilter === null ? doctors : doctors.filter((d) => d.id === doctorFilter)
  const selectedDoctor = doctors.find((d) => d.id === selection?.doctorId)
  const currentStep = message ? 3 : selection ? 2 : 1

  // Bir üst seçim değişince alttaki seçimler geçersiz olur, onları sıfırlıyoruz
  function selectDepartment(id) {
    if (id === departmentId) return
    setDepartmentId(id)
    setDoctorFilter(null)
    setDoctors([])
    setDoctorsLoading(true)
    setDoctorsError(null)
    setWeekOffset(0)
    resetAvailability()
    setMessage(null)
  }

  function selectDoctorFilter(id) {
    setDoctorFilter(id)
    if (selection && id !== null && selection.doctorId !== id) setSelection(null)
  }

  function selectSlot(doctorId, date, time) {
    setSelection({ doctorId, date, time })
    setMessage(null)
    setSubmitError(null)
  }

  function changeWeek(delta) {
    setWeekOffset(weekOffset + delta)
    resetAvailability()
  }

  // Yeni takvim yüklenirken eski haftanın saatleri ve seçim temizlenir
  function resetAvailability() {
    setAvailability({})
    setAvailabilityLoading(true)
    setAvailabilityError(null)
    setSelection(null)
  }

  async function confirm() {
    setSubmitting(true)
    setSubmitError(null)
    try {
      const result = await createAppointment({ ...selection, complaint })
      setMessage(
        `Randevunuz oluşturuldu: ${result.doctorName}, ${result.departmentName}, ` +
          `${longDate(new Date(result.date + 'T00:00'))} ${result.time}, Oda ${result.roomNumber}`,
      )
      setSelection(null)
      setComplaint('')
    } catch (e) {
      setSubmitError(e.message)
    } finally {
      setSubmitting(false)
      setRefreshKey((k) => k + 1) // alınan saat takvimde dolu görünsün
    }
  }

  return (
    <>
      <section className="search-band">
        <ol className="steps">
          {STEPS.map((label, i) => (
            <li key={label} className={i + 1 <= currentStep ? 'current' : undefined}>
              <span className="step-number">{i + 1}</span>
              {label}
            </li>
          ))}
        </ol>

        {error && <p className="error">{error}</p>}
        <div className="search-fields">
          <label className="search-field">
            <span>Bölüm</span>
            <select
              value={departmentId ?? ''}
              disabled={loading}
              onChange={(e) => selectDepartment(Number(e.target.value))}
            >
              <option value="" disabled>
                {loading ? 'Yükleniyor...' : 'Bölüm seçin'}
              </option>
              {departments.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.name}
                </option>
              ))}
            </select>
          </label>
          <label className="search-field">
            <span>Hekim</span>
            <select
              value={doctorFilter ?? ''}
              disabled={doctors.length === 0}
              onChange={(e) => selectDoctorFilter(e.target.value === '' ? null : Number(e.target.value))}
            >
              <option value="">Tüm hekimler</option>
              {doctors.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.displayName}
                </option>
              ))}
            </select>
          </label>
        </div>
      </section>

      <div className="booking-layout">
        <div>
          {departmentId === null && !loading && (
            <DepartmentList departments={departments} onSelect={selectDepartment} />
          )}

          {departmentId !== null && (
            <>
              {doctorsLoading && <p className="muted">Hekimler yükleniyor...</p>}
              {doctorsError && <p className="error">{doctorsError}</p>}
              {!doctorsLoading && !doctorsError && doctors.length === 0 && (
                <p className="muted">Bu bölümde şu an hekim bulunmuyor.</p>
              )}

              {doctors.length > 0 && (
                <>
                  <div className="week-bar">
                    <p className="muted">
                      <strong>{visibleDoctors.length} hekim</strong> listeleniyor
                    </p>
                    <div>
                      <div className="week-nav">
                        <button
                          type="button"
                          className="secondary"
                          onClick={() => changeWeek(-1)}
                          disabled={weekOffset === 0}
                          aria-label="Önceki hafta"
                        >
                          ‹
                        </button>
                        <span>{rangeLabel(week[0], week[4])}</span>
                        <button
                          type="button"
                          className="secondary"
                          onClick={() => changeWeek(1)}
                          disabled={weekOffset >= MAX_WEEK_OFFSET}
                          aria-label="Sonraki hafta"
                        >
                          ›
                        </button>
                      </div>
                      <div className="week-grid week-days">
                        {week.map((d) => (
                          <span key={d.getTime()}>
                            <strong>{dayName(d)}</strong> {d.getDate()}
                          </span>
                        ))}
                      </div>
                    </div>
                  </div>

                  {availabilityLoading && <p className="muted">Takvim yükleniyor...</p>}
                  {availabilityError && <p className="error">{availabilityError}</p>}
                  {!availabilityLoading &&
                    !availabilityError &&
                    visibleDoctors.map((doc) => (
                      <DoctorWeek
                        key={doc.id}
                        doctor={doc}
                        departmentName={department?.name}
                        days={availability[doc.id] ?? []}
                        selection={selection}
                        onSelect={(date, time) => selectSlot(doc.id, date, time)}
                        onNextWeek={weekOffset < MAX_WEEK_OFFSET ? () => changeWeek(1) : null}
                      />
                    ))}
                </>
              )}
            </>
          )}
        </div>

        <aside className="card booking-summary">
          <h3 className="panel-title">Randevu özeti</h3>
          <div className="panel-body">
            {message && <p className="success">{message}</p>}

            {!selection && !message && <p className="muted small">Soldaki listeden bir saat seçin.</p>}

            {selection && (
              <>
                <dl className="summary-list">
                  <dt>Hekim</dt>
                  <dd>{selectedDoctor?.displayName}</dd>
                  <dt>Tarih ve saat</dt>
                  <dd>
                    {longDate(new Date(selection.date + 'T00:00'))}
                    <span className="summary-time">{selection.time}</span>
                  </dd>
                  <dt>Yer</dt>
                  <dd>
                    {department?.name} · Oda {selectedDoctor?.roomNumber}
                  </dd>
                </dl>

                <label className="summary-label" htmlFor="complaint">
                  Şikâyetiniz <span className="muted">(isteğe bağlı)</span>
                </label>
                <textarea
                  id="complaint"
                  rows={3}
                  maxLength={500}
                  value={complaint}
                  onChange={(e) => setComplaint(e.target.value)}
                  placeholder="Göğüs ağrısı, çarpıntı"
                />

                {submitError && <p className="error">{submitError}</p>}

                <button type="button" className="primary block" onClick={confirm} disabled={submitting}>
                  {submitting ? 'Kaydediliyor...' : 'Randevuyu onayla'}
                </button>
              </>
            )}
          </div>
        </aside>
      </div>
    </>
  )
}

// Bölüm seçilmeden önce gösterilen liste
function DepartmentList({ departments, onSelect }) {
  return (
    <div className="card department-list">
      <h3 className="panel-title">Bölümlerimiz</h3>
      {departments.map((d) => (
        <button key={d.id} type="button" className="department-row" onClick={() => onSelect(d.id)}>
          <strong>{d.name}</strong>
          <span className="muted small">{d.description}</span>
        </button>
      ))}
    </div>
  )
}

export default AppointmentPage
