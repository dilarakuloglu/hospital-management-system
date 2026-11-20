// GEÇİCİ örnek veri. Bölümler ve hekimler artık API'den geliyor; burada sadece takvim kaldı.
// Takvimler backend'deki DataInitializer ile aynı tutuldu.

// Anahtar: hekim id'si. workDays: 1 = Pazartesi ... 5 = Cuma (JavaScript'te 0 = Pazar, 6 = Cumartesi)
export const doctorSchedules = {
  1: { workDays: [1, 2, 3, 4, 5], start: '09:00', end: '12:00', slotMinutes: 20 },
  2: { workDays: [2, 4], start: '13:00', end: '17:00', slotMinutes: 30 },
  3: { workDays: [1, 2, 3, 4, 5], start: '09:00', end: '16:00', slotMinutes: 15 },
  4: { workDays: [1, 3, 5], start: '10:00', end: '14:00', slotMinutes: 20 },
  5: { workDays: [1, 2, 3, 4, 5], start: '08:30', end: '12:30', slotMinutes: 15 },
  6: { workDays: [1, 2, 3, 4, 5], start: '13:00', end: '17:00', slotMinutes: 20 },
}

// Hekim izni taklidi (gerçekte doctor_leaves tablosundan gelecek):
// Ayşe Yılmaz bugünden 5 gün sonra izinli.
export function isMockOnLeave(doctorId, date) {
  const leaveDay = new Date()
  leaveDay.setHours(0, 0, 0, 0)
  leaveDay.setDate(leaveDay.getDate() + 5)
  return doctorId === 1 && date.getTime() === leaveDay.getTime()
}

// Bir saatin dolu olup olmadığını taklit eder (gerçekte appointments tablosundan gelecek).
// Saat ve günden basit bir hesapla saatlerin yaklaşık üçte birini "dolu" sayıyoruz.
// (5 dakikalık birim sayısını 7'ye bölüyoruz; 7, randevu sürelerinin hiçbirine tam bölünmediği
//  için dolu saatler güne dağılıyor.)
export function isMockBooked(doctorId, date, time) {
  const minutes = Number(time.slice(0, 2)) * 60 + Number(time.slice(3, 5))
  return (minutes / 5 + date.getDate() + doctorId) % 7 < 2
}
