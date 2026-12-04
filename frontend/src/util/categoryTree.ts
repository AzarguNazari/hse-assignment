import type { Category } from '../api';

export function flattenCategories(categories: Category[]): Category[] {
  return categories.flatMap((category) => [category, ...flattenCategories(category.children)]);
}

export function findCategory(categories: Category[], id: number | null): Category | undefined {
  if (id == null) {
    return undefined;
  }
  return flattenCategories(categories).find((category) => category.id === id);
}
