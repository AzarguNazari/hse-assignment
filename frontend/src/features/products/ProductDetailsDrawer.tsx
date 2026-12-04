import { Button, Drawer, Space, Typography } from 'antd';
import { DeleteOutlined, EditOutlined, ProfileOutlined } from '@ant-design/icons';
import type { Product } from '../../api';
import { DEFAULT_CURRENCY, categoryRoot, formatCurrency, formatDateTime } from '../../util';
import { CategoryChip, StockChip } from '../shared/Chips';
import { ProductGlyph } from './ProductGlyph';

interface ProductDetailsDrawerProps {
  product: Product | null;
  currency?: string;
  exchangeRate?: number;
  onClose: () => void;
  onEdit: (product: Product) => void;
  onDelete: (product: Product) => void;
}

export function ProductDetailsDrawer({
  product,
  currency = DEFAULT_CURRENCY,
  exchangeRate = 1,
  onClose,
  onEdit,
  onDelete,
}: ProductDetailsDrawerProps) {
  return (
    <Drawer
      open={product != null}
      onClose={onClose}
      width="min(520px, 100vw)"
      className="product-drawer"
      title={
        <span className="drawer-heading">
          <ProfileOutlined />
          <span>Product details</span>
        </span>
      }
      extra={
        product && (
          <Space size={8}>
            <Button icon={<EditOutlined />} onClick={() => onEdit(product)}>
              Edit
            </Button>
            <Button danger icon={<DeleteOutlined />} onClick={() => onDelete(product)}>
              Delete
            </Button>
          </Space>
        )
      }
    >
      {product && (
        <div className="product-details">
          <div className="detail-hero">
            <ProductGlyph product={product} size="xl" />
            <div className="detail-hero-body">
              <span className="section-label">{categoryRoot(product.categoryPath)}</span>
              <Typography.Title level={3} className="detail-title">
                {product.name}
              </Typography.Title>
              <span className="mono subtle">{product.sku}</span>
            </div>
          </div>

          <div className="detail-tags">
            <CategoryChip name={product.categoryName} path={product.categoryPath} />
            <StockChip stock={product.stock} />
          </div>

          <div className="detail-price">
            {formatCurrency(product.price, currency, exchangeRate)}
          </div>

          <section className="detail-section">
            <h4 className="detail-section-title">Details</h4>
            <dl className="detail-list">
              <div className="detail-row">
                <dt>Category</dt>
                <dd>{product.categoryPath}</dd>
              </div>
              <div className="detail-row">
                <dt>Inventory</dt>
                <dd>
                  {product.stock} unit{product.stock === 1 ? '' : 's'}
                </dd>
              </div>
              <div className="detail-row">
                <dt>Last updated</dt>
                <dd>{formatDateTime(product.updatedAt)}</dd>
              </div>
              <div className="detail-row">
                <dt>Created</dt>
                <dd>{formatDateTime(product.createdAt)}</dd>
              </div>
              <div className="detail-row">
                <dt>Product ID</dt>
                <dd className="mono">#{product.id}</dd>
              </div>
            </dl>
          </section>

          <section className="detail-section">
            <h4 className="detail-section-title">Description</h4>
            <Typography.Paragraph
              className={product.description ? 'detail-description' : 'detail-description subtle'}
            >
              {product.description ?? 'No description has been added for this product yet.'}
            </Typography.Paragraph>
          </section>
        </div>
      )}
    </Drawer>
  );
}
