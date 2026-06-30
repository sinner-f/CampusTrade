import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import * as productApi from '@/api/productApi';
import { ProductForm } from '@/components/product/ProductForm';
import type { Category, ProductCreateRequest } from '@/types/product';
import { DEFAULT_CATEGORIES } from '@/utils/constants';

export default function Publish() {
  const navigate = useNavigate();
  const [categories, setCategories] = useState<Category[]>(DEFAULT_CATEGORIES);

  useEffect(() => {
    productApi.getCategories()
      .then((response) => setCategories(response.data.data.length ? response.data.data : DEFAULT_CATEGORIES))
      .catch(() => setCategories(DEFAULT_CATEGORIES));
  }, []);

  async function submit(value: ProductCreateRequest) {
    const response = await productApi.createProduct(value);
    navigate(`/products/${response.data.data.productId}`);
  }

  return (
    <div className="max-w-3xl mx-auto w-full">
      <div className="mb-8">
        <h1 className="font-display-lg text-[24px] text-on-surface mb-2">发布商品</h1>
        <p className="font-body-md text-[16px] text-on-surface-variant">填写商品信息，让更多同学看到你的闲置好物。</p>
      </div>
      <ProductForm categories={categories} submitLabel="发布商品" onSubmit={submit} />
    </div>
  );
}
