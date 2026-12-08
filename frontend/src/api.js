import { LOGIN_URL } from './config'

// Backend'e atılan tüm istekler bu dosyada

// Spring Security'nin XSRF-TOKEN çerezindeki CSRF token'ı
export function csrfToken() {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='))
  return cookie ? decodeURIComponent(cookie.split('=')[1]) : ''
}

async function request(path, options = {}) {
  const method = options.method ?? 'GET'
  const headers = { ...options.headers }
  // Veri değiştiren isteklerde (POST, PUT, PATCH) CSRF token'ı başlıkla gönderilir
  if (method !== 'GET') {
    headers['X-XSRF-TOKEN'] = csrfToken()
  }

  const response = await fetch(path, { ...options, headers })

  // 401: giriş yapılmamış veya oturum süresi dolmuş → giriş sayfasına
  if (response.status === 401) {
    window.location.href = LOGIN_URL
    return new Promise(() => {}) // sayfa değişene kadar hata mesajı gösterilmesin
  }

  const body = await response.json().catch(() => null) // gövdesi boş cevaplar için
  if (!response.ok) {
    throw new Error(errorMessage(body, response.status))
  }
  return body
}

// Backend'in ApiError JSON'undan kullanıcıya gösterilecek mesaj
function errorMessage(body, status) {
  if (body?.errors) return Object.values(body.errors).join(', ')
  return body?.message ?? `İstek başarısız oldu (${status})`
}

// Giriş yapan kullanıcı: { id, displayName, role }
export function getMe() {
  return request('/api/me')
}

export function getDepartments() {
  return request('/api/departments')
}

export function getDoctors(departmentId) {
  return request(`/api/departments/${departmentId}/doctors`)
}

// Şikâyete göre bölüm önerisi: { emergency, suggestions: [{ departmentId, departmentName, matchedWords }] }
export function suggestDepartment(text) {
  return request('/api/departments/suggest', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ text }),
  })
}

// from ve to "2026-12-07" biçiminde
export function getAvailability(doctorId, from, to) {
  return request(`/api/doctors/${doctorId}/availability?from=${from}&to=${to}`)
}

// Özgeçmiş paneli: hakkında, uzmanlık alanları, eğitim, deneyim, yayınlar
export function getDoctorProfile(doctorId) {
  return request(`/api/doctors/${doctorId}/profile`)
}

export function createAppointment(appointment) {
  return request('/api/appointments', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(appointment),
  })
}

export function getMyAppointments() {
  return request('/api/appointments')
}

export function cancelAppointment(id) {
  return request(`/api/appointments/${id}/cancel`, { method: 'PATCH' })
}

export function getProfile() {
  return request('/api/profile')
}

export function updateProfile(profile) {
  return request('/api/profile', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(profile),
  })
}

// Giriş yapan kullanıcının şifresi: { currentPassword, newPassword, newPasswordRepeat }
export function changePassword(passwords) {
  return request('/api/me/password', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(passwords),
  })
}

// Hekim ekranları

// date "2026-12-08" biçiminde
export function getDoctorDay(date) {
  return request(`/api/doctor/appointments?date=${date}`)
}

export function markNoShow(id) {
  return request(`/api/doctor/appointments/${id}/no-show`, { method: 'PATCH' })
}

export function getExamination(id) {
  return request(`/api/doctor/appointments/${id}/record`)
}

// record: { diagnosis, findings, treatment }
export function saveExamination(id, record) {
  return request(`/api/doctor/appointments/${id}/record`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(record),
  })
}

// Hastanın kendi muayene sonucu
export function getMyRecord(appointmentId) {
  return request(`/api/appointments/${appointmentId}/record`)
}
