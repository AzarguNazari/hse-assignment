import { Tag } from 'antd';

interface CategoryChipProps {
  name: string;
  path: string;
}

export function CategoryChip({ name, path }: CategoryChipProps) {
  return (
    <Tag bordered={false} className="chip chip--gray" title={path}>
      {name}
    </Tag>
  );
}

export function StockChip({ stock }: { stock: number }) {
  if (stock === 0) {
    return (
      <Tag bordered={false} className="chip chip--red">
        Out of stock
      </Tag>
    );
  }

  if (stock < 10) {
    return (
      <Tag bordered={false} className="chip chip--gold">
        Low stock · {stock}
      </Tag>
    );
  }

  return (
    <Tag bordered={false} className="chip chip--mint">
      {stock} in stock
    </Tag>
  );
}
