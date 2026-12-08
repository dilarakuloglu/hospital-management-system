import { useEffect, useRef } from 'react'

// Ekranın ortasında açılan onay kutusu. Esc veya arka plana tıklama "Vazgeç" gibi çalışır.
// busy: işlem sürerken butonlar kilitlenir, kutu kapatılamaz
function ConfirmDialog({ title, children, confirmLabel, busyLabel, busy, onConfirm, onClose }) {
  const cancelRef = useRef(null)

  // Açılınca odak "Vazgeç"te: Enter'a yanlışlıkla basan kişi iptal etmiş olmasın
  useEffect(() => {
    cancelRef.current?.focus()
  }, [])

  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && !busy && onClose()
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [busy, onClose])

  return (
    <div className="dialog-backdrop" onClick={() => !busy && onClose()}>
      <div
        className="dialog"
        role="alertdialog"
        aria-modal="true"
        aria-labelledby="dialog-title"
        onClick={(e) => e.stopPropagation()}
      >
        <h2 id="dialog-title">{title}</h2>
        <div className="dialog-body">{children}</div>
        <div className="dialog-actions">
          <button type="button" className="secondary" ref={cancelRef} onClick={onClose} disabled={busy}>
            Vazgeç
          </button>
          <button type="button" className="danger-solid" onClick={onConfirm} disabled={busy}>
            {busy ? busyLabel : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  )
}

export default ConfirmDialog
