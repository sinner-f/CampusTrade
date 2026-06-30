import { FormEvent, useState } from 'react';
import { Search } from 'lucide-react';
import type { Category, ProductQuery, ProductSort } from '@/types/product';

interface ProductSearchBarProps {
  categories: Category[];
  value: ProductQuery;
  onSearch: (query: ProductQuery) => void;
}

export function ProductSearchBar({ categories, value, onSearch }: ProductSearchBarProps) {
  const [draft, setDraft] = useState<ProductQuery>(value);

  function submit(event: FormEvent) {
    event.preventDefault();
    onSearch(draft);
  }

  return (
    <form onSubmit={submit} className="bg-surface-container-lowest p-4 rounded-xl shadow-soft border border-hairline grid grid-cols-1 md:grid-cols-[1fr_180px_120px_120px_140px_auto] gap-3">
      <div className="relative">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-5 h-5" />
        <input
          value={draft.keyword ?? ''}
          onChange={(event) => setDraft({ ...draft, keyword: event.target.value })}
          placeholder="搜索商品名称或描述"
          className="w-full pl-10 pr-3 py-2 border border-hairline rounded-lg font-body-sm text-[14px] focus:outline-none focus:border-primary bg-surface-soft"
        />
      </div>
      <select
        value={draft.categoryCode ?? ''}
        onChange={(event) => setDraft({ ...draft, categoryCode: event.target.value || undefined })}
        className="px-3 py-2 border border-hairline rounded-lg bg-surface-soft text-sm"
      >
        <option value="">全部分类</option>
        {categories.map((category) => (
          <option key={category.code} value={category.code}>{category.name}</option>
        ))}
      </select>
      <input
        type="number"
        min="0"
        placeholder="最低价"
        value={draft.minPrice ?? ''}
        onChange={(event) => setDraft({ ...draft, minPrice: event.target.value ? Number(event.target.value) : undefined })}
        className="px-3 py-2 border border-hairline rounded-lg bg-surface-soft text-sm"
      />
      <input
        type="number"
        min="0"
        placeholder="最高价"
        value={draft.maxPrice ?? ''}
        onChange={(event) => setDraft({ ...draft, maxPrice: event.target.value ? Number(event.target.value) : undefined })}
        className="px-3 py-2 border border-hairline rounded-lg bg-surface-soft text-sm"
      />
      <select
        value={draft.sort ?? 'NEWEST'}
        onChange={(event) => setDraft({ ...draft, sort: event.target.value as ProductSort })}
        className="px-3 py-2 border border-hairline rounded-lg bg-surface-soft text-sm"
      >
        <option value="NEWEST">最新发布</option>
        <option value="PRICE_ASC">价格升序</option>
        <option value="PRICE_DESC">价格降序</option>
      </select>
      <button type="submit" className="px-5 py-2 bg-primary text-on-primary rounded-lg font-label-md text-[14px] hover:bg-surface-tint">
        搜索
      </button>
    </form>
  );
}
