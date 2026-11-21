// Backend'e atılan tüm istekler bu dosyada

async function request(path) {
  const response = await fetch(path)
  if (!response.ok) {
    throw new Error(`İstek başarısız oldu (${response.status})`)
  }
  return response.json()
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
