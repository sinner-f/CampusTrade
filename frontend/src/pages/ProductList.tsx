import { useEffect, useMemo, useState } from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import { useSearchParams } from 'react-router-dom';
import * as productApi from '@/api/productApi';
import { ProductCard } from '@/components/product/ProductCard';
import { ProductSearchBar } from '@/components/product/ProductSearchBar';
import type { Category, ProductListItem, ProductQuery } from '@/types/product';
import type { PageResult } from '@/types/common';
import { DEFAULT_CATEGORIES, PAGE_SIZE } from '@/utils/constants';

export default function ProductList() {
  const [searchParams, setSearchParams] = useSearchParams();
  const initialQuery = useMemo<ProductQuery>(() => ({
    keyword: searchParams.get('keyword') ?? undefined,
    categoryCode: searchParams.get('categoryCode') ?? undefined,
    sort: 'NEWEST',
  }), [searchParams]);
  const [query, setQuery] = useState<ProductQuery>(initialQuery);
  const [page, setPage] = useState(1);
  const [categories, setCategories] = useState<Category[]>(DEFAULT_CATEGORIES);
  const [result, setResult] = useState<PageResult<ProductListItem>>({ records: [], page: 1, size: PAGE_SIZE, total: 0, pages: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    productApi.getCategories()
      .then((response) => setCategories(response.data.data.length ? response.data.data : DEFAULT_CATEGORIES))
      .catch(() => setCategories(DEFAULT_CATEGORIES));
  }, []);

  useEffect(() => {
    setLoading(true);
    productApi.listProducts({ ...query, page, size: PAGE_SIZE })
      .then((response) => setResult(response.data.data))
      .finally(() => setLoading(false));
  }, [query, page]);

  function handleSearch(next: ProductQuery) {
    setQuery(next);
    setPage(1);
    const params = new URLSearchParams();
    Object.entries(next).forEach(([key, value]) => {
      if (value !== undefined && value !== '') params.set(key, String(value));
    });
    setSearchParams(params);
  }

  return (
    <div className="flex flex-col gap-6 w-full">
      <ProductSearchBar categories={categories} value={query} onSearch={handleSearch} />

      <div className="flex justify-between items-center bg-surface-container-lowest p-4 rounded-xl shadow-soft border border-hairline">
        <div className="font-body-sm text-[14px] text-on-surface-variant">
          找到 <span className="font-bold text-primary">{result.total}</span> 件商品
        </div>
        <div className="font-body-sm text-[14px] text-on-surface-variant">第 {result.page || page} / {Math.max(1, result.pages)} 页</div>
      </div>

      {loading ? (
        <div className="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
          {Array.from({ length: 8 }).map((_, index) => <div key={index} className="h-72 rounded-xl bg-surface-container animate-pulse" />)}
        </div>
      ) : result.records.length === 0 ? (
        <div className="py-20 text-center text-on-surface-variant bg-surface-container-lowest rounded-xl border border-hairline">没有找到符合条件的商品</div>
      ) : (
        <div className="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 md:gap-card-gap">
          {result.records.map((product) => <ProductCard key={product.id} product={product} />)}
        </div>
      )}

      <div className="flex justify-center mt-4 gap-2">
        <button
          type="button"
          disabled={page <= 1}
          onClick={() => setPage((current) => Math.max(1, current - 1))}
          className="w-10 h-10 rounded-lg border border-hairline bg-surface-container-lowest flex items-center justify-center text-on-surface-variant hover:border-primary disabled:opacity-50"
          aria-label="上一页"
          title="上一页"
        >
          <ChevronLeft className="w-5 h-5" />
        </button>
        <button
          type="button"
          disabled={page >= Math.max(1, result.pages)}
          onClick={() => setPage((current) => current + 1)}
          className="w-10 h-10 rounded-lg border border-hairline bg-surface-container-lowest flex items-center justify-center text-on-surface-variant hover:border-primary disabled:opacity-50"
          aria-label="下一页"
          title="下一页"
        >
          <ChevronRight className="w-5 h-5" />
        </button>
      </div>
    </div>
  );
}
