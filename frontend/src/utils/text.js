// "Doç. Dr. Mehmet Kaya" → "MK": noktayla biten unvanlar atlanır
export function initials(name) {
  return name
    .split(' ')
    .filter((word) => word && !word.endsWith('.'))
    .map((word) => word[0])
    .join('')
    .toLocaleUpperCase('tr') // "try try" → "TT"
}

// "Doç. Dr. Mehmet Kaya" → { title: "Doç. Dr.", name: "Mehmet Kaya" }
export function splitTitle(displayName) {
  const words = displayName.split(' ')
  const title = words.filter((w) => w.endsWith('.')).join(' ')
  const name = words.filter((w) => !w.endsWith('.')).join(' ')
  return { title, name }
}
