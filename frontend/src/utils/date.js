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

// "09:00" → "09:20" gibi dakika ekler
export function addMinutes(time, minutes) {
  const total = Number(time.slice(0, 2)) * 60 + Number(time.slice(3, 5)) + minutes
  return `${String(Math.floor(total / 60)).padStart(2, '0')}:${String(total % 60).padStart(2, '0')}`
}
