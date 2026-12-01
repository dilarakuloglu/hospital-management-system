// Backend'e atılan tüm istekler bu dosyada

async function request(path, options) {
  const response = await fetch(path, options)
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

export function getDepartments() {
  return request('/api/departments')
}

export function getDoctors(departmentId) {
  return request(`/api/departments/${departmentId}/doctors`)
}

// from ve to "2026-12-07" biçiminde
export function getAvailability(doctorId, from, to) {
  return request(`/api/doctors/${doctorId}/availability?from=${from}&to=${to}`)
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
