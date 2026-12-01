import { useEffect, useState } from 'react'
import { getMyRecord } from '../api'

// Randevu kartının içinde açılan muayene sonucu (sadece okunur).
// Panel her açıldığında sonuç yeniden çekilir; hekim kaydı düzelttiyse güncel hâli görünür.
function RecordPanel({ appointmentId }) {
  const [record, setRecord] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    let ignore = false
    getMyRecord(appointmentId)
      .then((data) => {
        if (!ignore) setRecord(data)
      })
      .catch((e) => {
        if (!ignore) setError(e.message)
      })
    return () => {
      ignore = true
    }
  }, [appointmentId])

  if (error) {
    return <p className="error record-panel">{error}</p>
  }

  if (record === null) {
    return <p className="muted small record-panel">Muayene sonucu yükleniyor...</p>
  }

  // Bulgular ve tedavi boş bırakılmış olabilir; o satırlar hiç gösterilmez
  return (
    <dl className="record-panel">
      <dt>Tanı</dt>
      <dd>{record.diagnosis}</dd>
      {record.findings && (
        <>
          <dt>Bulgular</dt>
          <dd>{record.findings}</dd>
        </>
      )}
      {record.treatment && (
        <>
          <dt>Tedavi</dt>
          <dd>{record.treatment}</dd>
        </>
      )}
    </dl>
  )
}

export default RecordPanel
