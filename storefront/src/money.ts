export function moneyFormat(currency: string | undefined): (minorUnits: number) => string {
  const format = new Intl.NumberFormat(document.documentElement.lang, { style: 'currency', currency })
  const units = 10 ** (format.resolvedOptions().maximumFractionDigits ?? 2)
  return (minorUnits) => format.format(minorUnits / units)
}

const AMOUNT = /^(\d{1,3}(?:[.,]\d{3})+|\d{1,9})(?:[.,](\d{1,2}))?$/

/** Reads an amount as people write it, such as `100`, `100,5` or `R$ 1.000,00`. */
export function parseMoney(text: string, currency: string | undefined): number | undefined {
  const [, whole, fraction = ''] = AMOUNT.exec(text.replace(/^[^\d-]+/, '').trim()) ?? []
  const digits = new Intl.NumberFormat('en', { style: 'currency', currency }).resolvedOptions().maximumFractionDigits ?? 2
  if (whole === undefined || fraction.length > digits) return undefined
  return Number(whole.replace(/\D/g, '') + fraction.padEnd(digits, '0'))
}
