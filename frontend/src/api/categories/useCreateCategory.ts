import { useMutation, useQueryClient } from '@tanstack/react-query';
import { request } from '../client';
import type { Category, CategoryInput } from './useFetchCategories';

export function useCreateCategory() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (input: CategoryInput) =>
      request<Category>('/categories', { method: 'POST', data: input }),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['categories'] });
      void queryClient.invalidateQueries({ queryKey: ['products'] });
    },
  });
}
