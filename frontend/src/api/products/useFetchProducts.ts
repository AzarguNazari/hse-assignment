import { useQuery } from '@tanstack/react-query';
import { request } from '../client';

export interface Product {
  id: number;
  name: string;
  description: string | null;
  price: number;
  stock: number;
  sku: string;
  imageUrl: string | null;
  categoryId: number;
  categoryName: string;
  categoryPath: string;
  createdAt: string;
  updatedAt: string;
}

export interface ProductInput {
  name: string;
  description?: string | null;
  price: number;
  stock: number;
  sku: string;
  imageUrl?: string | null;
  categoryId: number;
}

export interface ProductQuery {
  categoryId?: number | null;
  includeDescendants?: boolean;
  search?: string;
}

function productQueryParams(query: ProductQuery): Record<string, string | boolean> {
  const params: Record<string, string | boolean> = {};
  if (query.categoryId != null) {
    params.categoryId = String(query.categoryId);
    params.includeDescendants = query.includeDescendants ?? true;
  }
  if (query.search) {
    params.search = query.search;
  }
  return params;
}

export function useFetchProducts(query: ProductQuery = {}) {
  return useQuery({
    queryKey: ['products', 'list', query],
    queryFn: () =>
      request<Product[]>('/products', { params: productQueryParams(query) }),
  });
}
