import { Button, Empty, Table, Tooltip } from 'antd';
import type { TableProps } from 'antd';
import { DeleteOutlined, EditOutlined, EyeOutlined } from '@ant-design/icons';
import type { Product } from '../../api';
import { DEFAULT_CURRENCY, categoryRoot, formatCurrency, formatDate } from '../../util';
import { CategoryChip, StockChip } from '../shared/Chips';
import { ProductGlyph } from './ProductGlyph';

interface ProductTableProps {
  products: Product[];
  loading: boolean;
  currency?: string;
  exchangeRate?: number;
  onView: (product: Product) => void;
  onEdit: (product: Product) => void;
  onDelete: (product: Product) => void;
}

export function ProductTable({
  products,
  loading,
  currency = DEFAULT_CURRENCY,
  exchangeRate = 1,
  onView,
  onEdit,
  onDelete,
}: ProductTableProps) {
  const columns: TableProps<Product>['columns'] = [
    {
      title: 'Product',
      key: 'product',
      render: (_, product) => (
        <div className="product-cell">
          <ProductGlyph product={product} />
          <div className="product-copy">
            <span className="product-name">{product.name}</span>
            <span className="mono subtle">{product.sku}</span>
          </div>
        </div>
      ),
      sorter: (a, b) => a.name.localeCompare(b.name),
    },
    {
      title: 'Category',
      dataIndex: 'categoryPath',
      key: 'categoryPath',
      responsive: ['md'],
      render: (value: string, product) => (
        <div className="category-cell">
          <CategoryChip name={product.categoryName} path={value} />
          <span className="category-root">{categoryRoot(value)}</span>
        </div>
      ),
      sorter: (a, b) => a.categoryPath.localeCompare(b.categoryPath),
    },
    {
      title: 'Price',
      dataIndex: 'price',
      key: 'price',
      width: 118,
      align: 'right',
      sorter: (a, b) => a.price - b.price,
      render: (value: number) => (
        <span className="price">{formatCurrency(value, currency, exchangeRate)}</span>
      ),
    },
    {
      title: 'Stock',
      dataIndex: 'stock',
      key: 'stock',
      width: 148,
      sorter: (a, b) => a.stock - b.stock,
      render: (value: number) => <StockChip stock={value} />,
    },
    {
      title: 'Updated',
      dataIndex: 'updatedAt',
      key: 'updatedAt',
      width: 138,
      responsive: ['lg'],
      sorter: (a, b) => a.updatedAt.localeCompare(b.updatedAt),
      render: (value: string) => <span className="table-meta">{formatDate(value)}</span>,
    },
    {
      title: 'Actions',
      key: 'actions',
      width: 118,
      align: 'right',
      render: (_, product) => (
        <div className="row-actions" onClick={(event) => event.stopPropagation()}>
          <Tooltip title="View details">
            <Button
              type="text"
              size="small"
              className="row-action"
              icon={<EyeOutlined />}
              aria-label={`View ${product.name}`}
              onClick={() => onView(product)}
            />
          </Tooltip>
          <Tooltip title="Edit product">
            <Button
              type="text"
              size="small"
              className="row-action"
              icon={<EditOutlined />}
              aria-label={`Edit ${product.name}`}
              onClick={() => onEdit(product)}
            />
          </Tooltip>
          <Tooltip title="Delete product">
            <Button
              type="text"
              size="small"
              danger
              className="row-action row-action--danger"
              icon={<DeleteOutlined />}
              aria-label={`Delete ${product.name}`}
              onClick={() => onDelete(product)}
            />
          </Tooltip>
        </div>
      ),
    },
  ];

  return (
    <Table<Product>
      rowKey="id"
      className="product-table"
      columns={columns}
      dataSource={products}
      loading={loading}
      pagination={{
        pageSize: 10,
        hideOnSinglePage: true,
        showSizeChanger: false,
        showTotal: (total) => `${total} product${total === 1 ? '' : 's'}`,
      }}
      locale={{
        emptyText: (
          <Empty
            image={Empty.PRESENTED_IMAGE_SIMPLE}
            description="No products match the current filters"
          />
        ),
      }}
      onRow={(product) => ({
        onClick: () => onView(product),
        className: 'product-row',
      })}
      scroll={{ x: 760 }}
    />
  );
}
