const LOCALE = 'sr-RS'
export const SHOP_CURRENCY = 'EUR'

export function formatPrice(amount, currency = SHOP_CURRENCY) {
  return new Intl.NumberFormat(LOCALE, { style: 'currency', currency }).format(amount)
}

export function formatDate(isoString) {
  return new Intl.DateTimeFormat(LOCALE, { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(isoString))
}
