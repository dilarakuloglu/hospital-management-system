// Tarih yardımcı fonksiyonları

const DAY_NAMES = ['Paz', 'Pzt', 'Sal', 'Çar', 'Per', 'Cum', 'Cmt']
const MONTH_NAMES = ['Oca', 'Şub', 'Mar', 'Nis', 'May', 'Haz', 'Tem', 'Ağu', 'Eyl', 'Eki', 'Kas', 'Ara']

// Bugünden başlayarak `count` günlük bir dizi döndürür (saat kısmı sıfırlanmış).
export function nextDays(count, startOffset = 0) {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return Array.from({ length: count }, (_, i) => {
    const d = new Date(today)
    d.setDate(today.getDate() + startOffset + i)
    return d
  })
}

// Date → "2026-12-07" (backend'e gönderilecek biçim). toISOString kullanmıyoruz çünkü UTC'ye çevirip günü kaydırabilir.
export function toIsoDate(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

export const dayName = (date) => DAY_NAMES[date.getDay()]
export const monthName = (date) => MONTH_NAMES[date.getMonth()]

// "7 Aralık Pazartesi" gibi uzun biçim
export function longDate(date) {
  return date.toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', weekday: 'long' })
}

// "12 Nisan 1995" gibi
export function fullDate(date) {
  return date.toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' })
}

// "8 Aralık 2026 Salı" gibi
export function fullDateWithDay(date) {
  return date.toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric', weekday: 'long' })
}

// Verilen günden `days` gün sonrası (eksi değer: önce)
export function addDays(date, days) {
  const d = new Date(date)
  d.setDate(d.getDate() + days)
  return d
}

// Bu haftanın pazartesisinden `weekOffset` hafta sonrası, pazartesi–cuma 5 gün
export function workWeek(weekOffset) {
  const monday = new Date()
  monday.setHours(0, 0, 0, 0)
  const fromMonday = (monday.getDay() + 6) % 7 // pazar 0 olduğu için kaydırıyoruz
  monday.setDate(monday.getDate() - fromMonday + weekOffset * 7)
  return Array.from({ length: 5 }, (_, i) => addDays(monday, i))
}

// "7 – 11 Aralık 2026" gibi; ay değişiyorsa "29 Aralık – 2 Ocak 2027"
export function rangeLabel(first, last) {
  const end = last.toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' })
  if (first.getMonth() === last.getMonth()) {
    return `${first.getDate()} – ${end}`
  }
  return `${first.toLocaleDateString('tr-TR', { day: 'numeric', month: 'long' })} – ${end}`
}
