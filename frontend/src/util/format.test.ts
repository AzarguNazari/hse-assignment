import { describe, expect, it } from 'vitest';
import { categoryRoot, formatDate, formatDateTime } from './format';

describe('formatDateTime', () => {
  it('formats a timestamp with a medium date and short time', () => {
    expect(formatDateTime('2026-12-02T12:00:00')).toBe('Dec 2, 2026, 12:00 PM');
  });
});

describe('formatDate', () => {
  it('formats a timestamp with a medium date only', () => {
    expect(formatDate('2026-12-02T12:00:00')).toBe('Dec 2, 2026');
  });
});

describe('categoryRoot', () => {
  it('returns the first segment of a category path', () => {
    expect(categoryRoot('Electronics / Computers / Laptops')).toBe('Electronics');
  });

  it('returns the path unchanged when it has no separator', () => {
    expect(categoryRoot('Audio')).toBe('Audio');
  });
});
