import { useMutation, useQueryClient } from '@tanstack/react-query';
import { request } from '../client';
import type { Product, ProductInput } from './useFetchProducts';

export function useUpdateProduct() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, input }: { id: number; input: ProductInput }) =>
      request<Product>(`/products/${id}`, { method: 'PUT', data: input }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['products'] });
      void queryClient.invalidateQueries({ queryKey: ['categories'] });
    },
  });
}
