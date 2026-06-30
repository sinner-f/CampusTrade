import { useEffect, useState } from 'react';
import { ArrowRight, Book, Dribbble, MonitorSmartphone, MoreHorizontal, Search, Shirt, ShoppingBag } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import * as productApi from '@/api/productApi';
import { ProductCard } from '@/components/product/ProductCard';
import type { Category, ProductListItem } from '@/types/product';
import { DEFAULT_CATEGORIES } from '@/utils/constants';

const categoryIcons = [MonitorSmartphone, Book, ShoppingBag, Shirt, Dribbble, MoreHorizontal];

export default function Home() {
  const navigate = useNavigate();
  const [keyword, setKeyword] = useState('');
  const [categories, setCategories] = useState<Category[]>(DEFAULT_CATEGORIES);
  const [products, setProducts] = useState<ProductListItem[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    productApi.getCategories()
      .then((response) => setCategories(response.data.data.length ? response.data.data : DEFAULT_CATEGORIES))
      .catch(() => setCategories(DEFAULT_CATEGORIES));
    productApi.listProducts({ page: 1, size: 8, sort: 'NEWEST' })
      .then((response) => setProducts(response.data.data.records))
      .finally(() => setLoading(false));
  }, []);

  function search() {
    navigate(`/category${keyword.trim() ? `?keyword=${encodeURIComponent(keyword.trim())}` : ''}`);
  }

  return (
    <div className="flex flex-col w-full h-full">
      <section className="flex flex-col items-center text-center py-12 md:py-20 max-w-3xl mx-auto space-y-6 mb-12">
        <h1 className="font-display-xl text-[30px] font-bold text-on-surface">让闲置物品在校园里重新流动</h1>
        <p className="font-body-lg text-[18px] text-on-surface-variant max-w-xl">发布闲置、发现好物、联系同学，线下安全交易</p>
        <div className="flex flex-col sm:flex-row items-center gap-4 pt-4 w-full sm:w-auto">
          <Link to="/publish" className="w-full sm:w-auto bg-primary text-on-primary font-label-md text-[14px] rounded-full px-8 py-3.5 hover:bg-surface-tint transition-colors shadow-soft text-center">
            立即发布
          </Link>
          <Link to="/category" className="w-full sm:w-auto bg-surface-container-lowest border border-primary text-primary font-label-md text-[14px] rounded-full px-8 py-3.5 hover:bg-surface-soft transition-colors text-center">
            浏览商品
          </Link>
        </div>
      </section>

      <section className="mb-12 max-w-3xl mx-auto w-full">
        <div className="bg-surface-container-lowest rounded-full p-2 flex items-center shadow-soft border border-hairline focus-within:border-primary transition-colors">
          <button type="button" onClick={search} className="bg-primary rounded-full w-12 h-12 flex items-center justify-center text-on-primary ml-1 shrink-0" aria-label="搜索" title="搜索">
            <Search className="w-6 h-6" />
          </button>
          <input
            value={keyword}
            onChange={(event) => setKeyword(event.target.value)}
            onKeyDown={(event) => event.key === 'Enter' && search()}
            placeholder="搜索教材、耳机、自行车..."
            className="bg-transparent border-none outline-none w-full px-4 font-body-lg text-[18px] text-on-surface placeholder:text-muted"
          />
          <Link to="/category" className="bg-surface-container-low text-on-surface-variant px-4 py-2 rounded-full mr-2 hover:bg-surface-container-high transition-colors text-sm whitespace-nowrap">
            高级搜索
          </Link>
        </div>
      </section>

      <section className="mb-14">
        <div className="flex flex-wrap gap-4 justify-center">
          {categories.map((category, index) => {
            const Icon = categoryIcons[index % categoryIcons.length];
            return (
              <Link
                key={category.code}
                to={`/category?categoryCode=${category.code}`}
                className="flex items-center gap-2 px-6 py-3 rounded-full bg-surface-container-lowest border border-hairline hover:border-primary hover:bg-primary/5 hover:text-primary text-on-surface-variant transition-all shadow-sm"
              >
                <Icon className="w-[20px] h-[20px]" />
                <span className="font-label-md text-[14px]">{category.name}</span>
              </Link>
            );
          })}
        </div>
      </section>

      <section className="mb-20">
        <div className="flex items-center justify-between mb-8">
          <h2 className="font-display-lg text-[24px] font-semibold text-on-surface">最新发布</h2>
          <Link to="/category" className="font-label-md text-[14px] text-primary hover:underline flex items-center gap-1">
            查看全部 <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
        {loading ? (
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            {Array.from({ length: 4 }).map((_, index) => <div key={index} className="h-72 rounded-xl bg-surface-container animate-pulse" />)}
          </div>
        ) : products.length === 0 ? (
          <div className="py-16 text-center text-on-surface-variant bg-surface-container-lowest rounded-xl border border-hairline">暂无商品</div>
        ) : (
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4 md:gap-card-gap">
            {products.map((product) => <ProductCard key={product.id} product={product} />)}
          </div>
        )}
      </section>
    </div>
  );
}
