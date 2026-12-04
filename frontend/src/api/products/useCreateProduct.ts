import { useMutation, useQueryClient } from '@tanstack/react-query';
import { request } from '../client';
import type { Product, ProductInput } from './useFetchProducts';

export function useCreateProduct() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (input: ProductInput) =>
      request<Product>('/products', { method: 'POST', data: input }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['products'] });
      void queryClient.invalidateQueries({ queryKey: ['categories'] });
    },
  });
}
