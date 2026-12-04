import { useMutation, useQueryClient } from '@tanstack/react-query';
import { request } from '../client';
import type { Category, CategoryInput } from './useFetchCategories';

export function useUpdateCategory() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, input }: { id: number; input: CategoryInput }) =>
      request<Category>(`/categories/${id}`, { method: 'PUT', data: input }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['categories'] });
      void queryClient.invalidateQueries({ queryKey: ['products'] });
    },
  });
}
