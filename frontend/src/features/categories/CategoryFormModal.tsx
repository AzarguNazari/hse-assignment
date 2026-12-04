import { useEffect, useMemo } from 'react';
import { App as AntApp, Form, Input, Modal, TreeSelect } from 'antd';
import type { TreeSelectProps } from 'antd';
import { ApiError, useCreateCategory, useUpdateCategory } from '../../api';
import type { Category, CategoryInput } from '../../api';

interface CategoryFormValues {
  name: string;
  description?: string;
  parentId?: number | null;
}

interface CategoryFormModalProps {
  open: boolean;
  category: Category | null;
  categories: Category[];
  defaultParentId: number | null;
  onCancel: () => void;
  onSaved: (category: Category) => void;
}

type TreeSelectNode = NonNullable<TreeSelectProps['treeData']>[number];

function buildParentOptions(categories: Category[], excludeId?: number): TreeSelectNode[] {
  return categories
    .filter((category) => category.id !== excludeId)
    .map((category) => ({
      value: category.id,
      title: category.name,
      children: buildParentOptions(category.children, excludeId),
    }));
}

export function CategoryFormModal({
  open,
  category,
  categories,
  defaultParentId,
  onCancel,
  onSaved,
}: CategoryFormModalProps) {
  const [form] = Form.useForm<CategoryFormValues>();
  const { message } = AntApp.useApp();
  const createCategory = useCreateCategory();
  const updateCategory = useUpdateCategory();
  const saving = createCategory.isPending || updateCategory.isPending;

  const parentOptions = useMemo(
    () => buildParentOptions(categories, category?.id),
    [categories, category?.id],
  );

  useEffect(() => {
    if (!open) {
      return;
    }
    form.setFieldsValue(
      category
        ? {
            name: category.name,
            description: category.description ?? undefined,
            parentId: category.parentId,
          }
        : {
            name: '',
            description: '',
            parentId: defaultParentId,
          },
    );
  }, [category, defaultParentId, form, open]);

  const handleFinish = async (values: CategoryFormValues) => {
    const payload: CategoryInput = {
      name: values.name,
      description: values.description,
      parentId: values.parentId ?? null,
    };
    try {
      const saved = category
        ? await updateCategory.mutateAsync({ id: category.id, input: payload })
        : await createCategory.mutateAsync(payload);
      onSaved(saved);
    } catch (error) {
      if (error instanceof ApiError && Object.keys(error.fieldErrors).length > 0) {
        form.setFields(
          Object.entries(error.fieldErrors).map(([name, errorMessage]) => ({
            name: name as keyof CategoryFormValues,
            errors: [errorMessage],
          })),
        );
      }
      message.error(error instanceof Error ? error.message : 'Could not save the category.');
    }
  };

  return (
    <Modal
      open={open}
      title={category ? `Edit ${category.name}` : 'New category'}
      okText={category ? 'Save changes' : 'Create category'}
      onOk={() => form.submit()}
      onCancel={onCancel}
      confirmLoading={saving}
      width={560}
      forceRender
    >
      <Form
        form={form}
        layout="vertical"
        onFinish={handleFinish}
        requiredMark="optional"
        className="entity-form"
      >
        <Form.Item
          name="name"
          label="Category name"
          rules={[{ required: true, message: 'Please enter a category name' }]}
        >
          <Input placeholder="e.g. Laptops" maxLength={120} />
        </Form.Item>

        <Form.Item name="parentId" label="Parent category">
          <TreeSelect
            treeData={parentOptions}
            placeholder="Leave empty to create a root category"
            treeDefaultExpandAll
            showSearch
            treeNodeFilterProp="title"
            allowClear
          />
        </Form.Item>

        <Form.Item name="description" label="Description">
          <Input.TextArea
            rows={3}
            maxLength={1000}
            showCount
            placeholder="What belongs in this category?"
          />
        </Form.Item>
      </Form>
    </Modal>
  );
}
