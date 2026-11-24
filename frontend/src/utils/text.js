// "Doç. Dr. Mehmet Kaya" → "MK": noktayla biten unvanlar atlanır
export function initials(name) {
  return name
    .split(' ')
    .filter((word) => word && !word.endsWith('.'))
    .map((word) => word[0])
    .join('')
}
