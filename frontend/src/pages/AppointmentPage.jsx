import { useEffect, useRef, useState } from 'react'
import DepartmentSuggest from '../components/DepartmentSuggest'
import DoctorProfilePanel from '../components/DoctorProfilePanel'
import DoctorWeek from '../components/DoctorWeek'
import { createAppointment, getAvailability, getDepartments, getDoctors } from '../api'
import { fullDateWithDay, rangeLabel, toIsoDate, workWeek } from '../utils/date'

const MAX_WEEK_OFFSET = 4 // 5 hafta ≈ 30 gün ileriye kadar randevu
const STEPS = ['Hekim ve saat', 'Şikâyet', 'Önizleme ve onay']

// Bölüm bu hastaya randevu verebilir mi? (Kadın Hastalıkları ve Doğum sadece kadın hastalara)
function canBook(department, me) {
  return !department.onlyGender || department.onlyGender === me.gender
}

function onlyGenderNote(department) {
  return department.onlyGender === 'FEMALE'
    ? 'Yalnızca kadın hastalara hizmet verir'
    : 'Yalnızca erkek hastalara hizmet verir'
}

// Adresteki sayı parametresini okur: "?doctorId=2" → 2. Yoksa ya da geçersizse null
function readIdParam(name) {
  const value = Number(new URLSearchParams(window.location.search).get(name))
  return Number.isInteger(value) && value > 0 ? value : null
}

// "Randevu al" ekranı, üç adım: 1) bölüm/hekim ve saat 2) şikâyet 3) önizleme ve onay
function AppointmentPage({ me, onShowAppointments }) {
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
  const [step, setStep] = useState(1) // 1 | 2 | 3
  const stepRef = useRef(step) // takvim cevabı geldiğinde hangi adımda olduğumuzu okumak için
  useEffect(() => {
    stepRef.current = step
  }, [step])
  const [created, setCreated] = useState(null) // onaydan sonra backend'in cevabı
  const [profileDoctorId, setProfileDoctorId] = useState(null) // özgeçmiş paneli açık olan hekim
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
        if (ignore) return
        const fresh = Object.fromEntries(entries)
        setAvailability(fresh)
        // Takvim ekranındayken seçilen saat kapandıysa (izin girildi, başkası aldı) seçim silinir.
        // 2. ve 3. adımda silinmez; orada saat alınmışsa onay sırasında backend hata verir
        if (stepRef.current === 1) {
          setSelection((sel) => (sel && isStillFree(fresh, sel) ? sel : null))
        }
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

  // Sekmeye geri dönülünce takvim yeniden istenir: bu arada izin girilmiş ya da saat alınmış olabilir
  useEffect(() => {
    const refresh = () => document.visibilityState === 'visible' && setRefreshKey((k) => k + 1)
    document.addEventListener('visibilitychange', refresh)
    window.addEventListener('focus', refresh)
    return () => {
      document.removeEventListener('visibilitychange', refresh)
      window.removeEventListener('focus', refresh)
    }
  }, [])

  // Seçimlerden türetilen veriler
  const department = departments.find((d) => d.id === departmentId)
  const visibleDoctors = doctorFilter === null ? doctors : doctors.filter((d) => d.id === doctorFilter)
  const selectedDoctor = doctors.find((d) => d.id === selection?.doctorId)
  const selectedDate = selection && fullDateWithDay(new Date(selection.date + 'T00:00'))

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
  }

  // Öneri kutusundan bölüm seçildi: şikâyet boşsa yazılan metin 2. adıma taşınır, hasta tekrar yazmaz
  function pickSuggested(id, text) {
    selectDepartment(id)
    if (complaint.trim() === '') setComplaint(text)
  }

  function selectDoctorFilter(id) {
    setDoctorFilter(id)
    if (selection && id !== null && selection.doctorId !== id) setSelection(null)
  }

  function selectSlot(doctorId, date, time) {
    setSelection({ doctorId, date, time })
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
      setCreated(await createAppointment({ ...selection, complaint }))
    } catch (e) {
      setSubmitError(e.message) // örneğin saat bu arada başkası tarafından alındıysa
    } finally {
      setSubmitting(false)
      setRefreshKey((k) => k + 1) // alınan saat takvimde dolu görünsün
    }
  }

  // Onaydan sonra "Yeni randevu": seçimler temizlenir, bölüm seçimi kalır
  function startOver() {
    setCreated(null)
    setSelection(null)
    setComplaint('')
    setStep(1)
  }

  // Onay hata verdiyse (saat bu arada alındıysa) takvime dönülür, eski seçim silinir
  function backFromPreview() {
    if (submitError) {
      setSelection(null)
      setSubmitError(null)
      setStep(1)
    } else {
      setStep(2)
    }
  }

  if (created) {
    return (
      <section className="card booking-step booking-done">
        <h2>Randevunuz oluşturuldu</h2>
        <dl className="preview-list">
          <dt>Hekim</dt>
          <dd>{created.doctorName}</dd>
          <dt>Bölüm</dt>
          <dd>{created.departmentName}</dd>
          <dt>Tarih ve saat</dt>
          <dd>
            {fullDateWithDay(new Date(created.date + 'T00:00'))}, {created.time}
          </dd>
        </dl>
        <div className="step-actions">
          <button type="button" className="secondary" onClick={startOver}>
            Yeni randevu
          </button>
          <button type="button" className="primary" onClick={onShowAppointments}>
            Randevularıma git
          </button>
        </div>
      </section>
    )
  }

  return (
    <>
      <section className="search-band">
        <ol className="steps">
          {STEPS.map((label, i) => (
            <li key={label} className={i + 1 <= step ? 'current' : undefined}>
              <span className="step-number">{i + 1}</span>
              {label}
            </li>
          ))}
        </ol>

        {error && <p className="error">{error}</p>}
        {step === 1 && (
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
                  <option key={d.id} value={d.id} disabled={!canBook(d, me)}>
                    {canBook(d, me) ? d.name : `${d.name} (${onlyGenderNote(d).toLocaleLowerCase('tr')})`}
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
        )}
      </section>

      {step === 1 && (
        <div>
          {departmentId === null && !loading && (
            <>
              <DepartmentSuggest onPick={pickSuggested} />
              <DepartmentList departments={departments} me={me} onSelect={selectDepartment} />
            </>
          )}

          {/* Hekim sayfasından (?departmentId=...) bu hastanın randevu alamayacağı bölüme gelindiyse */}
          {department && !canBook(department, me) && (
            <div className="card blocked-department">
              <strong>{department.name}</strong>
              <p>{onlyGenderNote(department)}.</p>
              <button type="button" className="secondary" onClick={() => setDepartmentId(null)}>
                Başka bölüm seç
              </button>
            </div>
          )}

          {departmentId !== null && (!department || canBook(department, me)) && (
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
                        onShowProfile={() => setProfileDoctorId(doc.id)}
                      />
                    ))}
                </>
              )}
            </>
          )}

          {/* Saat seçilince altta seçim çubuğu: ne seçildiği ve "Devam" */}
          {selection && (
            <div className="selection-bar">
              <span>
                <strong>{selectedDoctor?.displayName}</strong> · {selectedDate}, <strong>{selection.time}</strong>
              </span>
              <button type="button" className="primary" onClick={() => setStep(2)}>
                Devam →
              </button>
            </div>
          )}
        </div>
      )}

      {step === 2 && (
        <section className="card booking-step">
          <h2>Şikâyetiniz</h2>
          <p className="muted">Hekiminizin muayeneye hazırlanması için kısaca yazın. Boş bırakabilirsiniz.</p>
          <textarea
            rows={4}
            maxLength={500}
            value={complaint}
            onChange={(e) => setComplaint(e.target.value)}
            placeholder="Göğüs ağrısı, çarpıntı"
            aria-label="Şikâyetiniz"
          />
          <div className="step-actions">
            <button type="button" className="secondary" onClick={() => setStep(1)}>
              ← Geri
            </button>
            <button type="button" className="primary" onClick={() => setStep(3)}>
              Devam →
            </button>
          </div>
        </section>
      )}

      {step === 3 && (
        <section className="card booking-step">
          <h2>Randevu bilgilerinizi kontrol edin</h2>
          <dl className="preview-list">
            <dt>Hasta</dt>
            <dd>{me.displayName}</dd>
            <dt>Bölüm</dt>
            <dd>{department?.name}</dd>
            <dt>Hekim</dt>
            <dd>{selectedDoctor?.displayName}</dd>
            <dt>Tarih</dt>
            <dd>{selectedDate}</dd>
            <dt>Saat</dt>
            <dd>{selection.time}</dd>
            <dt>Şikâyet</dt>
            <dd>{complaint.trim() || '–'}</dd>
          </dl>
          <p className="muted small">Randevu saatinden 15 dakika önce danışmaya uğrayın.</p>
          {submitError && <p className="error">{submitError}</p>}
          <div className="step-actions">
            <button type="button" className="secondary" onClick={backFromPreview}>
              {submitError ? '← Başka saat seç' : '← Geri'}
            </button>
            {!submitError && (
              <button type="button" className="primary" onClick={confirm} disabled={submitting}>
                {submitting ? 'Kaydediliyor...' : 'Randevuyu onayla'}
              </button>
            )}
          </div>
        </section>
      )}

      {profileDoctorId !== null && (
        <DoctorProfilePanel doctorId={profileDoctorId} onClose={() => setProfileDoctorId(null)} />
      )}
    </>
  )
}

function isStillFree(availability, { doctorId, date, time }) {
  const day = availability[doctorId]?.find((d) => d.date === date)
  return day?.slots.some((s) => s.time === time && s.available) ?? false
}

// Bölüm seçilmeden önce gösterilen liste
function DepartmentList({ departments, me, onSelect }) {
  return (
    <div className="card department-list">
      <h3 className="panel-title">Bölümlerimiz</h3>
      {departments.map((d) => (
        <button
          key={d.id}
          type="button"
          className="department-row"
          disabled={!canBook(d, me)}
          onClick={() => onSelect(d.id)}
        >
          <strong>{d.name}</strong>
          <span className="muted small">{canBook(d, me) ? d.description : onlyGenderNote(d)}</span>
        </button>
      ))}
    </div>
  )
}

export default AppointmentPage
