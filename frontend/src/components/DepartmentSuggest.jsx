import { useState } from 'react'
import { suggestDepartment } from '../api'

// "Hangi bölüm?" kutusu: hasta şikâyetini yazar, backend anahtar kelimelere bakıp bölüm önerir.
// onPick(departmentId, text): bölüm seçilir, yazılan metin de şikâyet adımına taşınır
function DepartmentSuggest({ onPick }) {
  const [text, setText] = useState('')
  const [result, setResult] = useState(null) // { emergency, suggestions }
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  async function submit(e) {
    e.preventDefault()
    if (text.trim() === '') {
      setError('Önce şikâyetinizi yazın.')
      return
    }
    setLoading(true)
    setError(null)
    try {
      setResult(await suggestDepartment(text))
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <section className="card suggest-box">
      <h3 className="panel-title">Hangi bölüme gideceğinizi bilmiyor musunuz?</h3>
      <form className="panel-body" onSubmit={submit}>
        <label className="suggest-label" htmlFor="suggest-text">
          Şikâyetinizi kendi cümlelerinizle yazın, size uygun bölümü önerelim.
        </label>
        <div className="suggest-input">
          <textarea
            id="suggest-text"
            rows={2}
            maxLength={500}
            value={text}
            onChange={(e) => {
              setText(e.target.value)
              setError(null)
            }}
            placeholder="İki gündür başım dönüyor, kulağımda çınlama var"
          />
          <button type="submit" className="primary" disabled={loading}>
            {loading ? 'Bakılıyor...' : 'Bölüm öner'}
          </button>
        </div>
        {error && <p className="error">{error}</p>}

        {result?.emergency && (
          <div className="suggest-emergency" role="alert">
            <strong>Acil bir durum olabilir.</strong> Beklemeden <a href="tel:112">112</a>'yi arayın ya da en yakın
            acil servise gidin. Online randevu bu durum için uygun değil.
          </div>
        )}

        {result && !result.emergency && result.suggestions.length === 0 && (
          <p className="suggest-empty">
            Yazdıklarınızdan bir bölüm çıkaramadık. Biraz daha ayrıntı yazın ya da aşağıdaki listeden seçin.
          </p>
        )}

        {result && result.suggestions.length > 0 && (
          <>
            <ol className="suggest-list">
              {result.suggestions.map((s, i) => (
                <li key={s.departmentId}>
                  <div>
                    <span className="suggest-rank">{i === 0 ? 'En uygun' : 'Diğer seçenek'}</span>
                    <strong>{s.departmentName}</strong>
                    <span className="muted small">Yazdıklarınızdan: {s.matchedWords.join(', ')}</span>
                  </div>
                  <button
                    type="button"
                    className={i === 0 ? 'primary' : 'secondary'}
                    onClick={() => onPick(s.departmentId, text.trim())}
                  >
                    Bu bölümü seç
                  </button>
                </li>
              ))}
            </ol>
            <p className="muted small">Bu bir yönlendirmedir, tanı değildir. Kararı muayenede hekiminiz verir.</p>
          </>
        )}
      </form>
    </section>
  )
}

export default DepartmentSuggest
