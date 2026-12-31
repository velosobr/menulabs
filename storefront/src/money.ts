export function moneyFormat(currency: string | undefined): (minorUnits: number) => string {
  const format = new Intl.NumberFormat(document.documentElement.lang, { style: 'currency', currency })
  const units = 10 ** (format.resolvedOptions().maximumFractionDigits ?? 2)
  return (minorUnits) => format.format(minorUnits / units)
}
