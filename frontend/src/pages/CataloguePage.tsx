import { useEffect, useMemo, useState } from 'react';
import { App as AntApp, Button, Drawer, Input, Layout, Select, Typography } from 'antd';
import {
  AppstoreOutlined,
  MenuOutlined,
  PlusOutlined,
  ReloadOutlined,
} from '@ant-design/icons';
import {
  useDeleteCategory,
  useDeleteProduct,
  useFetchCategories,
  useFetchExchangeRates,
  useFetchProducts,
} from '../api';
import type { Category, Product } from '../api';
import { CategoryFormModal, CategoryTreePanel } from '../features/categories';
import {
  ProductDetailsDrawer,
  ProductFormModal,
  ProductTable,
} from '../features/products';
import { DEFAULT_CURRENCY, findCategory, flattenCategories, formatCurrency } from '../util';

const PREFERRED_CURRENCIES = ['EUR', 'USD', 'GBP', 'CHF', 'JPY', 'CAD', 'AUD'];

const EMPTY_CATEGORIES: Category[] = [];
const EMPTY_PRODUCTS: Product[] = [];

const { Header, Content } = Layout;
const { Title, Text } = Typography;

export function CataloguePage() {
  const { message, modal } = AntApp.useApp();

  const [selectedCategoryId, setSelectedCategoryId] = useState<number | null>(null);
  const [search, setSearch] = useState('');

  const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);
  const [productModalOpen, setProductModalOpen] = useState(false);
  const [editingProduct, setEditingProduct] = useState<Product | null>(null);
  const [categoryModalOpen, setCategoryModalOpen] = useState(false);
  const [editingCategory, setEditingCategory] = useState<Category | null>(null);
  const [categoryNavOpen, setCategoryNavOpen] = useState(false);
  const [currency, setCurrency] = useState(DEFAULT_CURRENCY);

  const categoriesQuery = useFetchCategories();
  const productsQuery = useFetchProducts({
    categoryId: selectedCategoryId,
    includeDescendants: true,
    search: search || undefined,
  });
  const exchangeRatesQuery = useFetchExchangeRates(DEFAULT_CURRENCY);

  const deleteProduct = useDeleteProduct();
  const deleteCategory = useDeleteCategory();

  const categories = categoriesQuery.data ?? EMPTY_CATEGORIES;
  const products = productsQuery.data ?? EMPTY_PRODUCTS;
  const categoriesLoading = categoriesQuery.isPending;
  const productsLoading = productsQuery.isPending;

  useEffect(() => {
    if (categoriesQuery.error) {
      message.error(categoriesQuery.error.message);
    }
  }, [categoriesQuery.error, message]);

  useEffect(() => {
    if (productsQuery.error) {
      message.error(productsQuery.error.message);
    }
  }, [productsQuery.error, message]);

  const exchangeRates = useMemo<Record<string, number>>(() => {
    const rates = exchangeRatesQuery.data?.rates ?? {};
    return { [DEFAULT_CURRENCY]: 1, ...rates };
  }, [exchangeRatesQuery.data]);

  const activeExchangeRate = exchangeRates[currency] ?? 1;
  const currencyOptions = useMemo(() => {
    const available = PREFERRED_CURRENCIES.filter((code) => exchangeRates[code] != null);
    return (available.length > 0 ? available : [DEFAULT_CURRENCY]).map((code) => ({
      value: code,
      label: code,
    }));
  }, [exchangeRates]);

  const flatCategories = useMemo(() => flattenCategories(categories), [categories]);
  const selectedCategory = useMemo(
    () => findCategory(categories, selectedCategoryId),
    [categories, selectedCategoryId],
  );
  const totalProducts = useMemo(
    () => flatCategories.reduce((sum, category) => sum + category.productCount, 0),
    [flatCategories],
  );
  const lowStock = useMemo(
    () => products.filter((product) => product.stock < 10).length,
    [products],
  );
  const inventoryValue = useMemo(
    () => products.reduce((sum, product) => sum + product.price * product.stock, 0),
    [products],
  );
  const defaultProductCategory = useMemo(
    () => selectedCategoryId ?? flatCategories.find((category) => category.children.length === 0)?.id ?? null,
    [flatCategories, selectedCategoryId],
  );

  const refresh = async () => {
    await Promise.all([categoriesQuery.refetch(), productsQuery.refetch()]);
  };

  const handleCategorySelect = (id: number | null) => {
    setSelectedCategoryId(id);
    setSelectedProduct(null);
    setCategoryNavOpen(false);
  };

  const openNewCategory = () => {
    setCategoryNavOpen(false);
    setEditingCategory(null);
    setCategoryModalOpen(true);
  };

  const openCategoryEditor = (category: Category) => {
    setCategoryNavOpen(false);
    setEditingCategory(category);
    setCategoryModalOpen(true);
  };

  const handleCategorySaved = (saved: Category) => {
    setCategoryModalOpen(false);
    setEditingCategory(null);
    message.success(`Category "${saved.name}" saved.`);
  };

  const handleProductSaved = (saved: Product) => {
    setProductModalOpen(false);
    setEditingProduct(null);
    setSelectedProduct((current) => (current?.id === saved.id ? saved : current));
    message.success(`Product "${saved.name}" saved.`);
  };

  const confirmDeleteProduct = (product: Product) => {
    modal.confirm({
      title: 'Delete this product?',
      content: `"${product.name}" will be removed from the catalogue permanently.`,
      okText: 'Delete',
      okButtonProps: { danger: true },
      onOk: async () => {
        try {
          await deleteProduct.mutateAsync(product.id);
          if (selectedProduct?.id === product.id) {
            setSelectedProduct(null);
          }
          message.success(`Product "${product.name}" deleted.`);
        } catch (error) {
          message.error(error instanceof Error ? error.message : 'Could not delete the product.');
        }
      },
    });
  };

  const confirmDeleteCategory = (category: Category) => {
    modal.confirm({
      title: 'Delete this category?',
      content: `"${category.name}" can only be deleted when it has no products or child categories.`,
      okText: 'Delete',
      okButtonProps: { danger: true },
      onOk: async () => {
        try {
          await deleteCategory.mutateAsync(category.id);
          if (selectedCategoryId === category.id) {
            setSelectedCategoryId(null);
          }
          message.success(`Category "${category.name}" deleted.`);
        } catch (error) {
          message.error(error instanceof Error ? error.message : 'Could not delete the category.');
        }
      },
    });
  };

  const viewLabel = selectedCategory ? selectedCategory.name : 'All products';
  const productWord = products.length === 1 ? 'product' : 'products';
  const subtitle = selectedCategory
    ? `${products.length} ${productWord} across ${selectedCategory.name} and its subcategories`
    : `${products.length} ${productWord} in the catalogue`;
  const activeSearch = search ? ` · filtered by "${search}"` : '';

  return (
    <Layout className="app-shell">
      <Header className="app-header">
        <div className="header-left">
          <Button
            type="text"
            className="nav-trigger"
            icon={<MenuOutlined />}
            aria-label="Open categories"
            onClick={() => setCategoryNavOpen(true)}
          />
          <div className="brand">
            <span className="brand-mark">
              <AppstoreOutlined />
            </span>
            <span className="brand-name">HSE</span>
            <span className="brand-divider" />
            <span className="brand-context">Product catalogue</span>
          </div>
        </div>

        <div className="header-right">
          <div className="header-metrics">
            <span className="header-metric">
              <span className="header-metric-label">Categories</span>
              <span className="header-metric-value">
                {categoriesLoading ? '—' : flatCategories.length}
              </span>
            </span>
            <span className="header-metric">
              <span className="header-metric-label">Products</span>
              <span className="header-metric-value">{categoriesLoading ? '—' : totalProducts}</span>
            </span>
          </div>
          <Button
            type="text"
            className="header-action"
            icon={<ReloadOutlined />}
            onClick={() => void refresh()}
            aria-label="Refresh catalogue"
          >
            <span className="header-action-text">Refresh</span>
          </Button>
        </div>
      </Header>

      <Layout className="app-body">
        <aside className="app-sider">
          <CategoryTreePanel
            categories={categories}
            selectedId={selectedCategoryId}
            onSelect={handleCategorySelect}
            onAddCategory={openNewCategory}
            onEditCategory={openCategoryEditor}
            onDeleteCategory={confirmDeleteCategory}
          />
        </aside>

        <Content className="app-content">
          <div className="page-head">
            <div className="page-heading">
              <span className="section-label">Catalogue</span>
              <Title level={3} className="page-title">
                {viewLabel}
              </Title>
              <Text className="page-subtitle">
                {subtitle}
                {activeSearch}
              </Text>
            </div>

            <div className="page-actions">
              <Input.Search
                className="product-search"
                placeholder="Search name, SKU or description"
                allowClear
                onSearch={(value) => setSearch(value.trim())}
                onChange={(event) => {
                  if (event.target.value === '') {
                    setSearch('');
                  }
                }}
              />
              <Select
                aria-label="Display currency"
                value={currency}
                onChange={setCurrency}
                options={currencyOptions}
                style={{ width: 88 }}
              />
              <Button
                type="primary"
                icon={<PlusOutlined />}
                disabled={flatCategories.length === 0}
                onClick={() => {
                  setEditingProduct(null);
                  setProductModalOpen(true);
                }}
              >
                New product
              </Button>
            </div>
          </div>

          <div className="metric-row" aria-label="Catalogue summary">
            <div className="metric">
              <span className="metric-label">In view</span>
              <span className="metric-value">{products.length}</span>
            </div>
            <div className="metric">
              <span className="metric-label">Low stock</span>
              <span className={`metric-value${lowStock > 0 ? ' metric-value--warning' : ''}`}>
                {lowStock}
              </span>
            </div>
            <div className="metric">
              <span className="metric-label">Inventory value</span>
              <span className="metric-value">
                {formatCurrency(inventoryValue, currency, activeExchangeRate)}
              </span>
            </div>
          </div>

          <section className="table-panel" aria-label="Product list">
            <ProductTable
              products={products}
              loading={productsLoading}
              currency={currency}
              exchangeRate={activeExchangeRate}
              onView={setSelectedProduct}
              onEdit={(product) => {
                setEditingProduct(product);
                setProductModalOpen(true);
              }}
              onDelete={confirmDeleteProduct}
            />
          </section>
        </Content>
      </Layout>

      <Drawer
        open={categoryNavOpen}
        onClose={() => setCategoryNavOpen(false)}
        placement="left"
        width="min(320px, 86vw)"
        className="category-nav-drawer"
        title={
          <span className="drawer-heading">
            <AppstoreOutlined />
            <span>Categories</span>
          </span>
        }
      >
        <CategoryTreePanel
          categories={categories}
          selectedId={selectedCategoryId}
          onSelect={handleCategorySelect}
          onAddCategory={openNewCategory}
          onEditCategory={openCategoryEditor}
          onDeleteCategory={confirmDeleteCategory}
        />
      </Drawer>

      <ProductDetailsDrawer
        product={selectedProduct}
        currency={currency}
        exchangeRate={activeExchangeRate}
        onClose={() => setSelectedProduct(null)}
        onEdit={(product) => {
          setEditingProduct(product);
          setProductModalOpen(true);
        }}
        onDelete={confirmDeleteProduct}
      />

      <ProductFormModal
        open={productModalOpen}
        product={editingProduct}
        categories={categories}
        defaultCategoryId={defaultProductCategory}
        onCancel={() => {
          setProductModalOpen(false);
          setEditingProduct(null);
        }}
        onSaved={handleProductSaved}
      />

      <CategoryFormModal
        open={categoryModalOpen}
        category={editingCategory}
        categories={categories}
        defaultParentId={selectedCategoryId}
        onCancel={() => {
          setCategoryModalOpen(false);
          setEditingCategory(null);
        }}
        onSaved={handleCategorySaved}
      />
    </Layout>
  );
}
