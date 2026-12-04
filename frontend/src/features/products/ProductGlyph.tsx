import type { ComponentType } from 'react';
import {
  AppstoreOutlined,
  BookOutlined,
  CameraOutlined,
  ClockCircleOutlined,
  CoffeeOutlined,
  CompassOutlined,
  ControlOutlined,
  CustomerServiceOutlined,
  DesktopOutlined,
  FireOutlined,
  HomeOutlined,
  InboxOutlined,
  LaptopOutlined,
  MobileOutlined,
  TabletOutlined,
  ThunderboltOutlined,
} from '@ant-design/icons';
import type { Product } from '../../api';

type ProductVisual = Pick<Product, 'name' | 'sku' | 'categoryName' | 'categoryPath'>;

const ICON_RULES: Array<[RegExp, ComponentType]> = [
  [/(laptop|notebook|macbook|ultrabook)/, LaptopOutlined],
  [/(desktop|workstation|tower|imac|monitor)/, DesktopOutlined],
  [/(keyboard|mouse|accessor|charger|cable|hub|dock)/, ControlOutlined],
  [/(tablet|ipad)/, TabletOutlined],
  [/(earbud|buds|headphone|headset|speaker|microphone|audio|sound)/, CustomerServiceOutlined],
  [/(smartphone|\bphones?\b|handset|mobile)/, MobileOutlined],
  [/(camera|lens|drone|gimbal)/, CameraOutlined],
  [/(coffee|espresso|brew|kettle|tea maker)/, CoffeeOutlined],
  [/(cookware|pan|pot|ceramic|oven|stove|kitchen)/, FireOutlined],
  [/(desk|table|chair|shelf|storage|furniture)/, HomeOutlined],
  [/(watch|tracker|wearable|fitness|pulse)/, ClockCircleOutlined],
  [/(backpack|hiking|camping|tent|outdoor|trail|summit|sport)/, CompassOutlined],
  [/(book|journal|reading)/, BookOutlined],
  [/audio/, CustomerServiceOutlined],
  [/camera/, CameraOutlined],
  [/kitchen/, FireOutlined],
  [/furniture/, HomeOutlined],
  [/fitness/, ThunderboltOutlined],
  [/\bphones?\b/, MobileOutlined],
  [/computer|laptop/, LaptopOutlined],
  [/electronics/, AppstoreOutlined],
];

export function resolveProductIcon(product: ProductVisual): ComponentType {
  const haystack = [
    product.name,
    product.sku,
    product.categoryName,
    product.categoryPath,
  ]
    .join(' ')
    .toLowerCase();

  return ICON_RULES.find(([pattern]) => pattern.test(haystack))?.[1] ?? InboxOutlined;
}

type ProductGlyphSize = 'sm' | 'md' | 'lg' | 'xl';

interface ProductGlyphProps {
  product: ProductVisual;
  size?: ProductGlyphSize;
}

export function ProductGlyph({ product, size = 'md' }: ProductGlyphProps) {
  const Icon = resolveProductIcon(product);

  return (
    <span className={`product-glyph product-glyph--${size}`} aria-hidden="true">
      <Icon />
    </span>
  );
}
