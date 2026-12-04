import { useEffect, useMemo } from 'react';
import { App as AntApp, Form, Input, InputNumber, Modal, TreeSelect } from 'antd';
import type { TreeSelectProps } from 'antd';
import { ApiError, useCreateProduct, useUpdateProduct } from '../../api';
import type { Category, Product, ProductInput } from '../../api';

interface ProductFormValues {
  name: string;
  sku: string;
  categoryId: number;
  price: number;
  stock: number;
  description?: string;
}

interface ProductFormModalProps {
  open: boolean;
  product: Product | null;
  categories: Category[];
  defaultCategoryId: number | null;
  onCancel: () => void;
  onSaved: (product: Product) => void;
}

type TreeSelectNode = NonNullable<TreeSelectProps['treeData']>[number];

function buildCategoryOptions(categories: Category[]): TreeSelectNode[] {
  return categories.map((category) => ({
    value: category.id,
    title: category.name,
    children: buildCategoryOptions(category.children),
  }));
}

export function ProductFormModal({
  open,
  product,
  categories,
  defaultCategoryId,
  onCancel,
  onSaved,
}: ProductFormModalProps) {
  const [form] = Form.useForm<ProductFormValues>();
  const { message } = AntApp.useApp();
  const createProduct = useCreateProduct();
  const updateProduct = useUpdateProduct();
  const saving = createProduct.isPending || updateProduct.isPending;

  const categoryOptions = useMemo(() => buildCategoryOptions(categories), [categories]);

  useEffect(() => {
    if (!open) {
      return;
    }
    form.setFieldsValue(
      product
        ? {
            name: product.name,
            sku: product.sku,
            categoryId: product.categoryId,
            price: product.price,
            stock: product.stock,
            description: product.description ?? undefined,
          }
        : {
            name: '',
            sku: '',
            categoryId: defaultCategoryId ?? undefined,
            price: 0,
            stock: 0,
            description: '',
          },
    );
  }, [defaultCategoryId, form, open, product]);

  const handleFinish = async (values: ProductFormValues) => {
    const payload: ProductInput = {
      name: values.name,
      sku: values.sku,
      categoryId: values.categoryId,
      price: values.price,
      stock: values.stock,
      description: values.description,
    };
    try {
      const saved = product
        ? await updateProduct.mutateAsync({ id: product.id, input: payload })
        : await createProduct.mutateAsync(payload);
      onSaved(saved);
    } catch (error) {
      if (error instanceof ApiError && Object.keys(error.fieldErrors).length > 0) {
        form.setFields(
          Object.entries(error.fieldErrors).map(([name, errorMessage]) => ({
            name: name as keyof ProductFormValues,
            errors: [errorMessage],
          })),
        );
      }
      message.error(error instanceof Error ? error.message : 'Could not save the product.');
    }
  };

  return (
    <Modal
      open={open}
      title={product ? `Edit ${product.name}` : 'New product'}
      okText={product ? 'Save changes' : 'Create product'}
      onOk={() => form.submit()}
      onCancel={onCancel}
      confirmLoading={saving}
      width={680}
      forceRender
    >
      <Form
        form={form}
        layout="vertical"
        onFinish={handleFinish}
        requiredMark="optional"
        className="entity-form"
      >
        <div className="form-grid">
          <Form.Item
            name="name"
            label="Product name"
            rules={[{ required: true, message: 'Please enter a product name' }]}
          >
            <Input placeholder="e.g. Atlas Pro 14 Laptop" maxLength={160} />
          </Form.Item>

          <Form.Item
            name="sku"
            label="SKU"
            rules={[{ required: true, message: 'Please enter a SKU' }]}
          >
            <Input placeholder="LAP-ATLAS-14" maxLength={64} className="mono" />
          </Form.Item>

          <Form.Item
            name="categoryId"
            label="Category"
            className="form-span-2"
            rules={[{ required: true, message: 'Please choose a category' }]}
          >
            <TreeSelect
              treeData={categoryOptions}
              placeholder="Select a category"
              treeDefaultExpandAll
              showSearch
              treeNodeFilterProp="title"
              allowClear
            />
          </Form.Item>

          <Form.Item
            name="price"
            label="Price"
            rules={[{ required: true, message: 'Please enter a price' }]}
          >
            <InputNumber
              min={0}
              precision={2}
              step={1}
              addonBefore="€"
              style={{ width: '100%' }}
            />
          </Form.Item>

          <Form.Item
            name="stock"
            label="Stock on hand"
            rules={[{ required: true, message: 'Please enter the available stock' }]}
          >
            <InputNumber min={0} precision={0} step={1} style={{ width: '100%' }} />
          </Form.Item>
        </div>

        <Form.Item name="description" label="Description">
          <Input.TextArea
            rows={4}
            maxLength={4000}
            showCount
            placeholder="Describe the product, its key features and what makes it useful."
          />
        </Form.Item>
      </Form>
    </Modal>
  );
}
