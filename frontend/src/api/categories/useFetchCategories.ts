import { useQuery } from '@tanstack/react-query';
import { request } from '../client';

export interface Category {
  id: number;
  name: string;
  description: string | null;
  parentId: number | null;
  productCount: number;
  children: Category[];
}

export interface CategoryInput {
  name: string;
  description?: string | null;
  parentId?: number | null;
}

export function useFetchCategories() {
  return useQuery({
    queryKey: ['categories', 'tree'],
    queryFn: () => request<Category[]>('/categories/tree'),
  });
}
