import { Button, Dropdown, Empty, Tag, Tree } from 'antd';
import type { TreeProps } from 'antd';
import {
  AppstoreOutlined,
  DeleteOutlined,
  EditOutlined,
  EllipsisOutlined,
  FolderOutlined,
  PlusOutlined,
} from '@ant-design/icons';
import { useMemo } from 'react';
import type { Category } from '../../api';

type TreeNode = NonNullable<TreeProps['treeData']>[number];

interface CategoryTreePanelProps {
  categories: Category[];
  selectedId: number | null;
  onSelect: (id: number | null) => void;
  onAddCategory: () => void;
  onEditCategory: (category: Category) => void;
  onDeleteCategory: (category: Category) => void;
}

function totalProducts(categories: Category[]): number {
  return categories.reduce(
    (sum, category) => sum + category.productCount + totalProducts(category.children),
    0,
  );
}

export function CategoryTreePanel({
  categories,
  selectedId,
  onSelect,
  onAddCategory,
  onEditCategory,
  onDeleteCategory,
}: CategoryTreePanelProps) {
  const treeData = useMemo<TreeNode[]>(() => {
    const toNode = (category: Category): TreeNode => ({
      key: category.id,
      title: (
        <span className="tree-node">
          <span className="tree-node-label">
            <FolderOutlined />
            <span>{category.name}</span>
          </span>
          <span className="tree-node-meta">
            <Tag bordered={false} className="count-tag">
              {category.productCount}
            </Tag>
            <Dropdown
              trigger={['click']}
              menu={{
                items: [
                  { key: 'edit', icon: <EditOutlined />, label: 'Edit category' },
                  {
                    key: 'delete',
                    icon: <DeleteOutlined />,
                    label: 'Delete category',
                    danger: true,
                  },
                ],
                onClick: ({ key, domEvent }) => {
                  domEvent.stopPropagation();
                  if (key === 'edit') {
                    onEditCategory(category);
                  } else {
                    onDeleteCategory(category);
                  }
                },
              }}
            >
              <Button
                type="text"
                size="small"
                className="tree-node-menu"
                icon={<EllipsisOutlined />}
                aria-label={`Actions for ${category.name}`}
                onClick={(event) => event.stopPropagation()}
              />
            </Dropdown>
          </span>
        </span>
      ),
      children: category.children.map(toNode),
    });

    return [
      {
        key: 'all',
        title: (
          <span className="tree-node tree-node-root">
            <span className="tree-node-label">
              <AppstoreOutlined />
              <span>All products</span>
            </span>
            <Tag bordered={false} className="count-tag">
              {totalProducts(categories)}
            </Tag>
          </span>
        ),
      },
      ...categories.map(toNode),
    ];
  }, [categories, onDeleteCategory, onEditCategory]);

  return (
    <div className="category-panel">
      <div className="sider-heading">
        <span className="section-label">Categories</span>
        <Button
          type="text"
          size="small"
          className="sider-add"
          icon={<PlusOutlined />}
          onClick={onAddCategory}
        >
          Add
        </Button>
      </div>

      {categories.length === 0 ? (
        <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="No categories yet">
          <Button type="link" size="small" onClick={onAddCategory}>
            Create the first category
          </Button>
        </Empty>
      ) : (
        <Tree
          blockNode
          defaultExpandAll
          className="category-tree"
          selectedKeys={[selectedId ?? 'all']}
          treeData={treeData}
          onSelect={(keys) => {
            const key = keys[0];
            if (key == null || key === 'all') {
              onSelect(null);
              return;
            }
            onSelect(Number(key));
          }}
        />
      )}

      <div className="sider-footer">
        <span>{categories.length} top-level</span>
        <span>{totalProducts(categories)} products</span>
      </div>
    </div>
  );
}
