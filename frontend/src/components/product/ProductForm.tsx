import { FormEvent, useMemo, useState } from 'react';
import { WandSparkles } from 'lucide-react';
import * as aiApi from '@/api/aiApi';
import { ProductImageUpload } from '@/components/product/ProductImageUpload';
import type { Category, ProductCondition, ProductCreateRequest, ProductFormValue } from '@/types/product';
import { CONDITION_LABELS } from '@/utils/constants';

interface ProductFormProps {
  categories: Category[];
  initialValue?: ProductFormValue;
  submitLabel: string;
  onSubmit: (value: ProductCreateRequest) => Promise<void>;
}

const DEFAULT_VALUE: ProductFormValue = {
  title: '',
  description: '',
  price: '',
  categoryCode: '',
  condition: '',
  imageUrls: [],
};

export function ProductForm({ categories, initialValue, submitLabel, onSubmit }: ProductFormProps) {
  const [value, setValue] = useState<ProductFormValue>(initialValue ?? DEFAULT_VALUE);
  const [submitting, setSubmitting] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState('');

  const canSubmit = useMemo(() => (
    value.title.trim().length >= 2
    && value.description.trim().length >= 5
    && Number(value.price) >= 0.01
    && Boolean(value.categoryCode)
    && Boolean(value.condition)
    && value.imageUrls.length > 0
  ), [value]);

  const canGenerate = useMemo(() => (
    value.title.trim().length >= 2
    && Boolean(value.categoryCode)
    && value.condition !== ''
    && value.price !== ''
    && Number(value.price) >= 0.01
  ), [value]);

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (!canSubmit || value.condition === '' || value.price === '') return;
    setSubmitting(true);
    setError('');
    try {
      await onSubmit({
        title: value.title.trim(),
        description: value.description.trim(),
        price: Number(value.price),
        categoryCode: value.categoryCode,
        condition: value.condition,
        imageUrls: value.imageUrls,
      });
    } catch (err) {
      setError(err instanceof Error ? err.message : '提交失败');
    } finally {
      setSubmitting(false);
    }
  }

  async function generateDraft() {
    if (!canGenerate || value.condition === '' || value.price === '') return;
    setGenerating(true);
    setError('');
    try {
      const response = await aiApi.generateDescription({
        keywords: value.title.trim(),
        categoryCode: value.categoryCode,
        condition: value.condition,
        price: Number(value.price),
      });
      const draft = response.data.data;
      setValue((current) => ({
        ...current,
        title: draft.title || current.title,
        description: draft.description || current.description,
      }));
    } catch (err) {
      setError(err instanceof Error ? err.message : 'AI 生成失败，请稍后重试');
    } finally {
      setGenerating(false);
    }
  }

  return (
    <form onSubmit={submit} className="bg-surface-container-lowest rounded-xl p-6 md:p-8 border border-hairline shadow-soft flex flex-col gap-8">
      <div>
        <label className="block font-label-md text-[14px] text-on-surface mb-3">
          商品图片 <span className="text-muted font-body-sm font-normal ml-2">最多 6 张，第一张作为封面</span>
        </label>
        <ProductImageUpload value={value.imageUrls} onChange={(imageUrls) => setValue({ ...value, imageUrls })} />
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <label className="md:col-span-2 block">
          <span className="flex items-center justify-between gap-3 font-label-md text-[14px] text-on-surface mb-2">
            商品标题
            <button
              type="button"
              onClick={generateDraft}
              disabled={!canGenerate || generating}
              title="根据标题、分类、成色和价格生成标题与描述草稿"
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-primary text-primary bg-surface-container-lowest hover:bg-surface-soft disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <WandSparkles className="w-4 h-4" />
              <span>{generating ? '生成中...' : 'AI 生成'}</span>
            </button>
          </span>
          <input
            value={value.title}
            onChange={(event) => setValue({ ...value, title: event.target.value })}
            maxLength={80}
            className="w-full bg-surface rounded-lg border border-hairline p-3 font-body-md focus:border-primary outline-none"
            placeholder="例如：几乎全新的苹果妙控鼠标 2 代"
          />
        </label>
        <label className="block">
          <span className="block font-label-md text-[14px] text-on-surface mb-2">商品分类</span>
          <select
            value={value.categoryCode}
            onChange={(event) => setValue({ ...value, categoryCode: event.target.value })}
            className="w-full bg-surface rounded-lg border border-hairline p-3 font-body-md outline-none"
          >
            <option value="">选择分类</option>
            {categories.map((category) => (
              <option key={category.code} value={category.code}>{category.name}</option>
            ))}
          </select>
        </label>
        <label className="block">
          <span className="block font-label-md text-[14px] text-on-surface mb-2">新旧程度</span>
          <select
            value={value.condition}
            onChange={(event) => setValue({ ...value, condition: event.target.value as ProductCondition })}
            className="w-full bg-surface rounded-lg border border-hairline p-3 font-body-md outline-none"
          >
            <option value="">选择成色</option>
            {Object.entries(CONDITION_LABELS).map(([key, label]) => (
              <option key={key} value={key}>{label}</option>
            ))}
          </select>
        </label>
        <label className="block">
          <span className="block font-label-md text-[14px] text-on-surface mb-2">价格</span>
          <input
            type="number"
            min="0.01"
            step="0.01"
            value={value.price}
            onChange={(event) => setValue({ ...value, price: event.target.value === '' ? '' : Number(event.target.value) })}
            className="w-full bg-surface rounded-lg border border-hairline p-3 font-body-md outline-none"
            placeholder="0.00"
          />
        </label>
      </div>

      <label className="block">
        <span className="block font-label-md text-[14px] text-on-surface mb-2">详细描述</span>
        <textarea
          value={value.description}
          onChange={(event) => setValue({ ...value, description: event.target.value })}
          maxLength={2000}
          rows={7}
          className="w-full bg-surface rounded-lg border border-hairline p-3 font-body-md outline-none resize-y"
          placeholder="描述购买时间、使用情况、转手原因、交易方式等"
        />
      </label>

      {error && <p className="text-sm text-error">{error}</p>}
      <div className="flex justify-end border-t border-hairline pt-4">
        <button
          type="submit"
          disabled={!canSubmit || submitting || generating}
          className="px-8 py-2 bg-primary text-on-primary rounded-full font-label-md text-[14px] hover:opacity-90 disabled:opacity-50"
        >
          {submitting ? '提交中...' : submitLabel}
        </button>
      </div>
    </form>
  );
}
