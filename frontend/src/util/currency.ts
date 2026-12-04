export const DEFAULT_CURRENCY = 'EUR';

const currencyFormatters = new Map<string, Intl.NumberFormat>();

function getCurrencyFormatter(currency: string): Intl.NumberFormat {
  let formatter = currencyFormatters.get(currency);
  if (!formatter) {
    formatter = new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency,
      maximumFractionDigits: 2,
    });
    currencyFormatters.set(currency, formatter);
  }
  return formatter;
}

export const currencyFormatter = getCurrencyFormatter(DEFAULT_CURRENCY);

export function formatCurrency(
  value: number,
  currency: string = DEFAULT_CURRENCY,
  rate = 1,
): string {
  return getCurrencyFormatter(currency).format(value * rate);
}
