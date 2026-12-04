import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import type { Category } from '../../api';
import { CategoryTreePanel } from './CategoryTreePanel';

const category = (overrides: Partial<Category> & Pick<Category, 'id' | 'name'>): Category => ({
  description: null,
  parentId: null,
  productCount: 0,
  children: [],
  ...overrides,
});

const laptops = category({
  id: 1,
  name: 'Laptops',
  productCount: 3,
  children: [category({ id: 2, name: 'Ultrabooks', parentId: 1, productCount: 2 })],
});
const audio = category({ id: 3, name: 'Audio', productCount: 4 });

function renderPanel(categories: Category[] = [laptops, audio]) {
  const props = {
    selectedId: null,
    onSelect: vi.fn(),
    onAddCategory: vi.fn(),
    onEditCategory: vi.fn(),
    onDeleteCategory: vi.fn(),
  };

  render(<CategoryTreePanel categories={categories} {...props} />);
  return props;
}

describe('CategoryTreePanel', () => {
  it('sums product counts across the whole category tree', () => {
    renderPanel();

    const allProducts = screen.getByText('All products').closest('.tree-node');
    expect(allProducts).not.toBeNull();
    expect(within(allProducts as HTMLElement).getByText('9')).toBeInTheDocument();
    expect(screen.getByText('9 products')).toBeInTheDocument();
    expect(screen.getByText('2 top-level')).toBeInTheDocument();
  });

  it('selects a category by id and clears the filter from "All products"', async () => {
    const user = userEvent.setup();
    const { onSelect } = renderPanel();

    await user.click(screen.getByText('Ultrabooks'));
    expect(onSelect).toHaveBeenLastCalledWith(2);

    await user.click(screen.getByText('All products'));
    expect(onSelect).toHaveBeenLastCalledWith(null);
  });

  it('triggers edit and delete actions from the category menu', async () => {
    const user = userEvent.setup();
    const { onEditCategory, onDeleteCategory } = renderPanel();

    await user.click(screen.getByRole('button', { name: 'Actions for Audio' }));
    await user.click(await screen.findByText('Edit category'));
    expect(onEditCategory).toHaveBeenCalledWith(audio);

    await user.click(screen.getByRole('button', { name: 'Actions for Audio' }));
    await user.click(await screen.findByText('Delete category'));
    expect(onDeleteCategory).toHaveBeenCalledWith(audio);
  });

  it('shows an empty state that creates the first category', async () => {
    const user = userEvent.setup();
    const { onAddCategory } = renderPanel([]);

    expect(screen.getByText('No categories yet')).toBeInTheDocument();
    expect(screen.getByText('0 products')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Create the first category' }));
    expect(onAddCategory).toHaveBeenCalled();
  });
});
