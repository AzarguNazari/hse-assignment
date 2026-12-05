import { describe, expect, it } from 'vitest';
import { DEFAULT_CURRENCY, currencyFormatter, formatCurrency } from './currency';

describe('formatCurrency', () => {
  it('formats an amount using the default currency', () => {
    expect(DEFAULT_CURRENCY).toBe('EUR');
    expect(formatCurrency(10)).toBe('€10.00');
  });

  it('converts the amount using the supplied exchange rate', () => {
    expect(formatCurrency(100, 'USD', 1.2)).toBe('$120.00');
  });

  it('reuses the cached formatter for the default currency', () => {
    expect(formatCurrency(5)).toBe(currencyFormatter.format(5));
  });
});
