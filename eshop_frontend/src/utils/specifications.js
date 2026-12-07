export function formatSpecLabel(key) {
  const words = key.replace(/([A-Z])/g, ' $1').toLowerCase()   
  return words.charAt(0).toUpperCase() + words.slice(1)
}

export function formatSpecValue(value) {
  if (typeof value === 'boolean') return value ? 'Yes' : 'No'
  return String(value)
}