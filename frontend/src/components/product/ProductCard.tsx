import { Heart } from 'lucide-react';
import type { MouseEvent } from 'react';
import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import * as favoriteApi from '@/api/favoriteApi';
import { useAuthStore } from '@/store/authStore';
import type { ProductListItem } from '@/types/product';
import { CONDITION_LABELS, STATUS_LABELS } from '@/utils/constants';

interface ProductCardProps {
  key?: string | number;
  product: ProductListItem;
  initialFavorited?: boolean;
  onFavoriteChange?: (favorited: boolean) => void;
}

export function ProductCard({ product, initialFavorited = false, onFavoriteChange }: ProductCardProps) {
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [favoriteLoading, setFavoriteLoading] = useState(false);
  const [favorited, setFavorited] = useState(initialFavorited);

  useEffect(() => {
    setFavorited(initialFavorited);
  }, [initialFavorited, product.id]);

  async function handleFavorite(event: MouseEvent<HTMLButtonElement>) {
    event.preventDefault();
    event.stopPropagation();
    if (!user) {
      navigate('/login');
      return;
    }
    setFavoriteLoading(true);
    try {
      if (favorited) {
        await favoriteApi.removeFavorite(product.id);
        setFavorited(false);
        onFavoriteChange?.(false);
      } else {
        await favoriteApi.addFavorite(product.id);
        setFavorited(true);
        onFavoriteChange?.(true);
      }
    } finally {
      setFavoriteLoading(false);
    }
  }

  return (
    <Link to={`/products/${product.id}`} className="block h-full">
      <article className="bg-surface-container-lowest rounded-xl overflow-hidden border border-hairline hover:shadow-soft transition-shadow duration-300 group cursor-pointer flex flex-col h-[340px] relative">
        <button
          type="button"
          disabled={favoriteLoading}
          className="absolute top-3 right-3 z-10 w-8 h-8 bg-surface-container-lowest/80 backdrop-blur-sm rounded-full hidden group-hover:flex items-center justify-center text-on-surface-variant hover:text-error transition-colors shadow-sm disabled:opacity-60"
          onClick={handleFavorite}
          aria-label={favorited ? '取消收藏' : '收藏商品'}
          title={favorited ? '取消收藏' : '收藏商品'}
        >
          <Heart className={`w-[18px] h-[18px] ${favorited ? 'fill-error text-error' : ''}`} />
        </button>
        <div className="relative w-full h-[180px] shrink-0 bg-surface-container overflow-hidden">
          {product.coverImage ? (
            <img
              src={product.coverImage}
              alt={product.title}
              className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
            />
          ) : (
            <div className="w-full h-full flex items-center justify-center text-muted text-sm">暂无图片</div>
          )}
          <span className="absolute top-2 left-2 px-2 py-1 rounded-md text-[12px] bg-surface-container-lowest/90 text-on-surface-variant">
            {STATUS_LABELS[product.status] ?? product.status}
          </span>
        </div>
        <div className="p-4 flex flex-col flex-grow">
          <div className="flex items-center justify-between gap-2 mb-2">
            <span className="bg-primary/10 text-primary px-2 py-0.5 rounded text-[11px] font-semibold leading-tight">
              {CONDITION_LABELS[product.condition] ?? product.condition}
            </span>
            <span className="text-xs text-muted truncate">{product.categoryName}</span>
          </div>
          <h3 className="font-body-md text-[16px] font-semibold text-on-surface line-clamp-2 mb-2 group-hover:text-primary transition-colors">
            {product.title}
          </h3>
          <div className="mt-auto flex items-end justify-between gap-3 pt-2">
            <span className="font-price-display text-[22px] text-primary font-bold">
              ¥{Number(product.price).toLocaleString()}
            </span>
            <div className="flex items-center gap-1.5 min-w-0">
              {product.seller?.avatar ? (
                <img src={product.seller.avatar} alt={product.seller.nickname} className="w-5 h-5 rounded-full object-cover" />
              ) : (
                <div className="w-5 h-5 rounded-full bg-primary/10" />
              )}
              <span className="font-label-sm text-[11px] text-on-surface-variant truncate max-w-20">
                {product.seller?.nickname ?? '校园卖家'}
              </span>
            </div>
          </div>
        </div>
      </article>
    </Link>
  );
}
