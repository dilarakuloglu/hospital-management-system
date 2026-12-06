import { useEffect, useState } from 'react'
import ExaminationForm from '../components/ExaminationForm'
import PageHeader from '../components/PageHeader'
import { getDoctorDay, markNoShow } from '../api'
import { addDays, fullDateWithDay, toIsoDate } from '../utils/date'

const STATUS_LABELS = {
  ACTIVE: 'Bekliyor',
  COMPLETED: 'Tamamlandı',
  NO_SHOW: 'Gelmedi',
}

const GENDER_LABELS = { FEMALE: 'kadın', MALE: 'erkek' }

function startOfToday() {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return today
}

// Hekimin "Randevularım" ekranı: seçilen günün hasta listesi
function DoctorDayPage() {
  const [date, setDate] = useState(startOfToday)
  const [appointments, setAppointments] = useState(null)
  const [error, setError] = useState(null)
  const [refreshKey, setRefreshKey] = useState(0)
  const [confirmingId, setConfirmingId] = useState(null)
  const [savingId, setSavingId] = useState(null)
  const [actionError, setActionError] = useState(null)
  const [examiningId, setExaminingId] = useState(null) // muayene formu açık olan randevu
  const [savedMessage, setSavedMessage] = useState(null)

  useEffect(() => {
    // Gün hızlı değiştirilirse eski günün geç gelen cevabı ekrana yazılmasın
    let ignore = false
    getDoctorDay(toIsoDate(date))
      .then((data) => {
        if (!ignore) setAppointments(data)
      })
      .catch(() => {
        if (!ignore) setError('Randevular yüklenemedi. Lütfen daha sonra tekrar deneyin.')
      })
    return () => {
      ignore = true
    }
  }, [date, refreshKey])

  function changeDay(newDate) {
    setDate(newDate)
    setAppointments(null)
    setError(null)
    setConfirmingId(null)
    setActionError(null)
    setSavedMessage(null)
  }

  function openExamination(id) {
    setExaminingId(id)
    setSavedMessage(null)
    setActionError(null)
  }

  // Form kapanınca liste yeniden çekilir: durum "Tamamlandı" olur
  function examinationSaved(patientName) {
    setExaminingId(null)
    setSavedMessage(`${patientName} için muayene kaydedildi.`)
    setRefreshKey((k) => k + 1)
  }

  async function confirmNoShow(id) {
    setSavingId(id)
    setActionError(null)
    try {
      await markNoShow(id)
    } catch (e) {
      setActionError(e.message)
    } finally {
      setSavingId(null)
      setConfirmingId(null)
      setRefreshKey((k) => k + 1)
    }
  }

  const isToday = date.getTime() === startOfToday().getTime()

  // Form açıkken liste gizlenir; seçili gün state'te kaldığı için dönünce aynı gün görünür
  if (examiningId !== null) {
    return (
      <div className="page-narrow">
        <PageHeader title="Muayene kaydı" subtitle="Tanı, bulgular ve tedaviyi girin." />
        <ExaminationForm
          appointmentId={examiningId}
          onClose={() => setExaminingId(null)}
          onSaved={examinationSaved}
        />
      </div>
    )
  }

  return (
    <div className="page-narrow">
      <PageHeader title="Randevularım" subtitle="Günlük hasta listeniz." />

      <section className="card panel">
        <div className="day-nav">
          <button
            type="button"
            className="secondary"
            onClick={() => changeDay(addDays(date, -1))}
            aria-label="Önceki gün"
          >
            ‹
          </button>
          <div className="day-nav-title">
            <strong>{fullDateWithDay(date)}</strong>
            {appointments && <span className="muted small">{summary(appointments)}</span>}
          </div>
          {!isToday && (
            <button type="button" className="secondary" onClick={() => changeDay(startOfToday())}>
              Bugün
            </button>
          )}
          <button
            type="button"
            className="secondary"
            onClick={() => changeDay(addDays(date, 1))}
            aria-label="Sonraki gün"
          >
            ›
          </button>
        </div>

        {(error || actionError || savedMessage || appointments === null || appointments.length === 0) && (
          <div className="panel-body">
            {error && <p className="error">{error}</p>}
            {actionError && <p className="error">{actionError}</p>}
            {savedMessage && <p className="success">{savedMessage}</p>}
            {!error && appointments === null && <p className="muted">Randevular yükleniyor...</p>}
            {appointments?.length === 0 && <p className="muted">Bu gün için randevunuz yok.</p>}
          </div>
        )}

        {appointments?.map((a) => (
          <PatientRow
            key={a.id}
            appointment={a}
            date={date}
            canExamine={date <= startOfToday()}
            confirming={confirmingId === a.id}
            saving={savingId === a.id}
            onExamine={() => openExamination(a.id)}
            onNoShow={() => setConfirmingId(a.id)}
            onCancelConfirm={() => setConfirmingId(null)}
            onConfirm={() => confirmNoShow(a.id)}
          />
        ))}
      </section>
    </div>
  )
}

// Listedeki bir hasta: saat, kişi bilgisi, durum ve işlemler
function PatientRow({
  appointment,
  date,
  canExamine,
  confirming,
  saving,
  onExamine,
  onNoShow,
  onCancelConfirm,
  onConfirm,
}) {
  const a = appointment
  const details = [
    a.patientAge != null && `${a.patientAge} yaş`,
    GENDER_LABELS[a.patientGender],
  ]
    .filter(Boolean)
    .join(', ')

  // "Gelmedi" sadece randevu saati geçtiyse anlamlı (backend de aynı kuralı uygular)
  const [hour, minute] = a.time.split(':')
  const start = new Date(date)
  start.setHours(Number(hour), Number(minute))
  const canMarkNoShow = a.status === 'ACTIVE' && start < new Date()

  return (
    <div className="patient-row">
      <strong className="patient-time">{a.time}</strong>
      <div className="patient-info">
        <div>{a.patientName}</div>
        <div className="muted small">
          {details}
          {a.complaint && ` · ${a.complaint}`}
        </div>
        {confirming && <div className="confirm-question">"Gelmedi" olarak işaretlensin mi?</div>}
      </div>
      <span className={`status-text status-${a.status.toLowerCase()}`}>{STATUS_LABELS[a.status]}</span>
      <div className="patient-actions">
        {confirming ? (
          <>
            <button type="button" className="secondary" onClick={onCancelConfirm} disabled={saving}>
              Vazgeç
            </button>
            <button type="button" className="danger" onClick={onConfirm} disabled={saving}>
              {saving ? 'Kaydediliyor...' : 'Evet'}
            </button>
          </>
        ) : (
          <>
            {/* Günü gelmemiş randevu muayene edilemez (backend kuralıyla aynı) */}
            {a.status === 'ACTIVE' && canExamine && (
              <button type="button" className="secondary" onClick={onExamine}>
                Muayene
              </button>
            )}
            {canMarkNoShow && (
              <button type="button" className="secondary" onClick={onNoShow}>
                Gelmedi
              </button>
            )}
            {a.status === 'COMPLETED' && (
              <button type="button" className="secondary" onClick={onExamine}>
                Kaydı gör
              </button>
            )}
          </>
        )}
      </div>
    </div>
  )
}

// "7 randevu · 2 tamamlandı · 1 gelmedi · 4 bekliyor" (sıfır olanlar yazılmaz)
function summary(appointments) {
  const count = (status) => appointments.filter((a) => a.status === status).length
  const parts = [
    `${appointments.length} randevu`,
    count('COMPLETED') && `${count('COMPLETED')} tamamlandı`,
    count('NO_SHOW') && `${count('NO_SHOW')} gelmedi`,
    count('ACTIVE') && `${count('ACTIVE')} bekliyor`,
  ]
  return appointments.length === 0 ? '' : parts.filter(Boolean).join(' · ')
}

export default DoctorDayPage
