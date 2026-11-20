// GEÇİCİ örnek veri. Backend uçları yazılınca bu dosyanın yerini API çağrıları alacak.
// Veriler backend'deki DataInitializer ile aynı tutuldu.

export const departments = [
  { id: 1, name: 'Kardiyoloji', description: 'Kalp ve damar hastalıkları' },
  { id: 2, name: 'Dahiliye', description: 'İç hastalıkları' },
  { id: 3, name: 'Göz Hastalıkları', description: 'Görme ve göz sağlığı' },
  { id: 4, name: 'Kulak Burun Boğaz', description: 'KBB hastalıkları' },
]

// workDays: 1 = Pazartesi ... 5 = Cuma (JavaScript'te 0 = Pazar, 6 = Cumartesi)
export const doctors = [
  { id: 1, departmentId: 1, displayName: 'Uzm. Dr. Ayşe Yılmaz', roomNumber: '204', averageRating: 4.6, reviewCount: 12,
    workDays: [1, 2, 3, 4, 5], start: '09:00', end: '12:00', slotMinutes: 20 },
  { id: 2, departmentId: 1, displayName: 'Doç. Dr. Mehmet Kaya', roomNumber: '210', averageRating: 4.2, reviewCount: 8,
    workDays: [2, 4], start: '13:00', end: '17:00', slotMinutes: 30 },
  { id: 3, departmentId: 2, displayName: 'Uzm. Dr. Zeynep Demir', roomNumber: '101', averageRating: 4.8, reviewCount: 21,
    workDays: [1, 2, 3, 4, 5], start: '09:00', end: '16:00', slotMinutes: 15 },
  { id: 4, departmentId: 2, displayName: 'Prof. Dr. Ali Çelik', roomNumber: '105', averageRating: null, reviewCount: 0,
    workDays: [1, 3, 5], start: '10:00', end: '14:00', slotMinutes: 20 },
  { id: 5, departmentId: 3, displayName: 'Uzm. Dr. Elif Şahin', roomNumber: '305', averageRating: 4.4, reviewCount: 5,
    workDays: [1, 2, 3, 4, 5], start: '08:30', end: '12:30', slotMinutes: 15 },
  { id: 6, departmentId: 4, displayName: 'Op. Dr. Burak Aydın', roomNumber: '312', averageRating: 3.9, reviewCount: 7,
    workDays: [1, 2, 3, 4, 5], start: '13:00', end: '17:00', slotMinutes: 20 },
]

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
