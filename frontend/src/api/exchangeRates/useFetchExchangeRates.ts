import { useQuery } from '@tanstack/react-query';
import { request } from '../client';

export interface ExchangeRates {
  baseCurrency: string;
  lastUpdatedUtc: string | null;
  nextUpdatedUtc: string | null;
  rates: Record<string, number>;
}

export function useFetchExchangeRates(base = 'EUR') {
  return useQuery({
    queryKey: ['exchange-rates', base],
    queryFn: () => request<ExchangeRates>('/exchange-rates', { params: { base } }),
    staleTime: 30 * 60 * 1000,
  });
}
