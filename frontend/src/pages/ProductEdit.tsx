import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import * as productApi from '@/api/productApi';
import { ProductForm } from '@/components/product/ProductForm';
import type { Category, Product, ProductCreateRequest, ProductFormValue } from '@/types/product';
import { DEFAULT_CATEGORIES } from '@/utils/constants';

export default function ProductEdit() {
  const { id } = useParams();
  const navigate = useNavigate();
  const productId = Number(id);
  const [categories, setCategories] = useState<Category[]>(DEFAULT_CATEGORIES);
  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    productApi.getCategories()
      .then((response) => setCategories(response.data.data.length ? response.data.data : DEFAULT_CATEGORIES))
      .catch(() => setCategories(DEFAULT_CATEGORIES));
    productApi.getProduct(productId)
      .then((response) => setProduct(response.data.data))
      .finally(() => setLoading(false));
  }, [productId]);

  const initialValue = useMemo<ProductFormValue | undefined>(() => {
    if (!product) return undefined;
    return {
      title: product.title,
      description: product.description,
      price: product.price,
      categoryCode: product.categoryCode,
      condition: product.condition,
      imageUrls: product.images,
    };
  }, [product]);

  async function submit(value: ProductCreateRequest) {
    await productApi.updateProduct(productId, value);
    navigate(`/products/${productId}`);
  }

  if (loading || !initialValue) {
    return <div className="max-w-3xl mx-auto h-96 rounded-xl bg-surface-container animate-pulse" />;
  }

  return (
    <div className="max-w-3xl mx-auto w-full">
      <div className="mb-8">
        <h1 className="font-display-lg text-[24px] text-on-surface mb-2">编辑商品</h1>
        <p className="font-body-md text-[16px] text-on-surface-variant">编辑后会重新进入 AI 审核流程。</p>
      </div>
      <ProductForm categories={categories} initialValue={initialValue} submitLabel="保存修改" onSubmit={submit} />
    </div>
  );
}
