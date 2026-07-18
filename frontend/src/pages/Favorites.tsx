import { useEffect, useMemo, useState } from 'react';
import { ChevronLeft, ChevronRight, Heart, Search, Trash2 } from 'lucide-react';
import { Link } from 'react-router-dom';
import * as favoriteApi from '@/api/favoriteApi';
import { ProductCard } from '@/components/product/ProductCard';
import type { PageResult } from '@/types/common';
import type { Favorite } from '@/types/favorite';
import type { ProductListItem } from '@/types/product';
import { PAGE_SIZE } from '@/utils/constants';

export default function Favorites() {
  const [page, setPage] = useState(1);
  const [keyword, setKeyword] = useState('');
  const [result, setResult] = useState<PageResult<Favorite>>({ records: [], page: 1, size: PAGE_SIZE, total: 0, pages: 0 });
  const [loading, setLoading] = useState(true);
  const [removingId, setRemovingId] = useState<number | null>(null);

  useEffect(() => {
    loadFavorites();
  }, [page]);

  async function loadFavorites() {
    setLoading(true);
    try {
      const response = await favoriteApi.getFavorites({ page, size: PAGE_SIZE });
      setResult(response.data.data);
    } finally {
      setLoading(false);
    }
  }

  async function remove(productId: number) {
    setRemovingId(productId);
    try {
      await favoriteApi.removeFavorite(productId);
      await loadFavorites();
    } finally {
      setRemovingId(null);
    }
  }

  const products = useMemo(() => {
    return result.records
      .filter((favorite) => favorite.product)
      .filter((favorite) => !keyword.trim() || favorite.product?.title.includes(keyword.trim()))
      .map((favorite) => ({
        favorite,
        product: {
          id: favorite.productId,
          sellerId: 0,
          title: favorite.product?.title ?? '商品',
          price: favorite.product?.price ?? 0,
          categoryCode: '',
          categoryName: '收藏',
          condition: 'GOOD',
          status: (favorite.product?.status ?? 'ON_SALE') as ProductListItem['status'],
          coverImage: favorite.product?.imageUrl,
        } satisfies ProductListItem,
      }));
  }, [keyword, result.records]);

  return (
    <div className="w-full min-h-[calc(100vh-200px)]">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-8">
        <div>
          <h1 className="font-display-lg text-[24px] text-on-surface font-semibold flex items-center gap-2">
            <Heart className="w-6 h-6 text-error fill-error" /> 我的收藏
          </h1>
          <p className="font-body-sm text-[14px] text-on-surface-variant mt-1">
            你一共收藏了 {result.total} 件商品
          </p>
        </div>

        <div className="relative w-full sm:w-72">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-4 h-4" />
          <input
            value={keyword}
            onChange={(event) => setKeyword(event.target.value)}
            placeholder="搜索收藏商品..."
            className="w-full pl-10 pr-4 py-2 bg-surface-container-lowest border border-hairline rounded-full font-body-sm text-[14px] focus:outline-none focus:border-primary transition-all shadow-sm"
          />
        </div>
      </div>

      {loading ? (
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
          {Array.from({ length: 8 }).map((_, index) => <div key={index} className="h-72 rounded-xl bg-surface-container animate-pulse" />)}
        </div>
      ) : products.length > 0 ? (
        <>
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4 md:gap-card-gap">
            {products.map(({ favorite, product }) => (
              <div key={favorite.id} className="relative group">
                <ProductCard product={product} initialFavorited onFavoriteChange={(favorited) => !favorited && loadFavorites()} />
                <button
                  type="button"
                  disabled={removingId === favorite.productId}
                  onClick={() => remove(favorite.productId)}
                  className="absolute top-3 left-3 z-10 w-8 h-8 bg-surface-container-lowest/90 backdrop-blur-sm rounded-full flex items-center justify-center text-on-surface-variant hover:text-error hover:bg-surface-container-lowest transition-colors shadow-sm opacity-0 group-hover:opacity-100 disabled:opacity-60"
                  title="取消收藏"
                  aria-label="取消收藏"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            ))}
          </div>
          <div className="flex justify-center mt-8 gap-2">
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
        </>
      ) : (
        <div className="flex flex-col items-center justify-center py-20 bg-surface-container-lowest rounded-xl border border-hairline border-dashed">
          <div className="w-16 h-16 bg-surface-container rounded-full flex items-center justify-center text-muted mb-4">
            <Heart className="w-8 h-8" />
          </div>
          <h3 className="font-display-md text-[18px] text-on-surface font-semibold mb-2">暂无收藏</h3>
          <p className="font-body-sm text-[14px] text-on-surface-variant mb-6 text-center max-w-sm">
            去逛逛，把喜欢的校园好物先放进收藏夹。
          </p>
          <Link to="/category" className="px-6 py-2 bg-primary text-on-primary rounded-full font-label-md text-[14px] hover:bg-surface-tint transition-colors shadow-sm">
            浏览商品
          </Link>
        </div>
      )}
    </div>
  );
}
