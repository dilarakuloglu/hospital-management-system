import { useEffect, useState } from 'react'
import { getExamination, saveExamination } from '../api'
import { fullDateWithDay } from '../utils/date'

const GENDER_LABELS = { FEMALE: 'kadın', MALE: 'erkek' }

// Muayene kaydı: üstte hasta bilgisi, altta tanı / bulgular / tedavi.
// Kayıt varsa form dolu açılır ve hekim düzeltebilir.
function ExaminationForm({ appointmentId, onClose, onSaved }) {
  const [exam, setExam] = useState(null)
  const [loadError, setLoadError] = useState(null)

  const [diagnosis, setDiagnosis] = useState('')
  const [findings, setFindings] = useState('')
  const [treatment, setTreatment] = useState('')
  const [diagnosisError, setDiagnosisError] = useState(null)
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState(null)

  useEffect(() => {
    let ignore = false
    getExamination(appointmentId)
      .then((data) => {
        if (ignore) return
        setExam(data)
        setDiagnosis(data.diagnosis ?? '')
        setFindings(data.findings ?? '')
        setTreatment(data.treatment ?? '')
      })
      .catch((e) => {
        if (!ignore) setLoadError(e.message)
      })
    return () => {
      ignore = true
    }
  }, [appointmentId])

  async function save(event) {
    event.preventDefault()
    // Zorunlu alan önce tarayıcıda kontrol edilir; backend yine de aynı kuralı uygular
    if (!diagnosis.trim()) {
      setDiagnosisError('Tanı boş olamaz')
      return
    }
    setSaving(true)
    setSaveError(null)
    try {
      await saveExamination(appointmentId, { diagnosis, findings, treatment })
      onSaved(exam.patientName)
    } catch (e) {
      setSaveError(e.message)
      setSaving(false)
    }
  }

  if (loadError) {
    return (
      <div className="card">
        <p className="error">{loadError}</p>
        <button type="button" className="secondary" onClick={onClose}>
          Listeye dön
        </button>
      </div>
    )
  }

  if (exam === null) {
    return <p className="muted">Muayene bilgileri yükleniyor...</p>
  }

  const isEdit = exam.status === 'COMPLETED'
  const details = [
    exam.patientAge != null && `${exam.patientAge} yaş`,
    GENDER_LABELS[exam.patientGender],
    exam.bloodType && `Kan grubu ${exam.bloodType}`,
  ]
    .filter(Boolean)
    .join(' · ')

  return (
    <form className="card panel exam-form" onSubmit={save} noValidate>
      <div className="exam-patient">
        <div>
          <h3>{exam.patientName}</h3>
          <div className="muted small">{details}</div>
        </div>
        <div className="muted small exam-when">
          {fullDateWithDay(new Date(exam.date + 'T00:00'))} · {exam.time}
        </div>
      </div>
      <p className="exam-complaint">
        <span className="muted">Şikâyet:</span> {exam.complaint ?? 'Belirtilmedi'}
      </p>

      <div className="panel-body">
        <label htmlFor="diagnosis">Tanı</label>
        <input
          id="diagnosis"
          value={diagnosis}
          maxLength={300}
          onChange={(e) => {
            setDiagnosis(e.target.value)
            setDiagnosisError(null)
          }}
          aria-invalid={diagnosisError !== null}
        />
        {diagnosisError && <div className="field-error">{diagnosisError}</div>}

        <label htmlFor="findings">Bulgular</label>
        <textarea
          id="findings"
          rows={3}
          maxLength={1000}
          value={findings}
          onChange={(e) => setFindings(e.target.value)}
        />

        <label htmlFor="treatment">Tedavi</label>
        <textarea
          id="treatment"
          rows={3}
          maxLength={1000}
          value={treatment}
          onChange={(e) => setTreatment(e.target.value)}
        />

        {saveError && <p className="error">{saveError}</p>}

        <div className="actions">
          <button type="button" className="secondary" onClick={onClose} disabled={saving}>
            Vazgeç
          </button>
          <button type="submit" className="primary" disabled={saving}>
            {saving ? 'Kaydediliyor...' : isEdit ? 'Kaydı güncelle' : 'Kaydet ve tamamla'}
          </button>
        </div>
      </div>
    </form>
  )
}

export default ExaminationForm
