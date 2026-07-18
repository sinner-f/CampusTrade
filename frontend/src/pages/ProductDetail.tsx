import { useEffect, useMemo, useState } from 'react';
import { Check, ChevronRight, Eye, Flag, Heart, MessageCircle, Pencil, ShoppingCart, Tag, Trash2 } from 'lucide-react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import * as favoriteApi from '@/api/favoriteApi';
import * as messageApi from '@/api/messageApi';
import * as orderApi from '@/api/orderApi';
import * as productApi from '@/api/productApi';
import * as reportApi from '@/api/reportApi';
import { useAuthStore } from '@/store/authStore';
import type { Product } from '@/types/product';
import { CONDITION_LABELS, STATUS_LABELS } from '@/utils/constants';

export default function ProductDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [product, setProduct] = useState<Product | null>(null);
  const [activeImage, setActiveImage] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [isFavorite, setIsFavorite] = useState(false);
  const [favoriteLoading, setFavoriteLoading] = useState(false);
  const [contactLoading, setContactLoading] = useState(false);
  const [reportOpen, setReportOpen] = useState(false);
  const [reportReason, setReportReason] = useState('');
  const [reportSubmitting, setReportSubmitting] = useState(false);
  const [reportStatus, setReportStatus] = useState('');
  const [orderModalOpen, setOrderModalOpen] = useState(false);
  const [orderRemark, setOrderRemark] = useState('');
  const [orderLoading, setOrderLoading] = useState(false);
  const [orderSuccess, setOrderSuccess] = useState(false);

  const productId = Number(id);
  const isOwner = Boolean(user && product && user.id === product.sellerId);

  useEffect(() => {
    if (!productId) return;
    setLoading(true);
    productApi.getProduct(productId)
      .then((response) => {
        const data = response.data.data;
        setProduct(data);
        setActiveImage(data.images[0] ?? '');
      })
      .catch((err) => setError(err instanceof Error ? err.message : '商品不存在'))
      .finally(() => setLoading(false));
  }, [productId]);

  useEffect(() => {
    if (!productId || !user) {
      setIsFavorite(false);
      return;
    }
    favoriteApi.checkIsFavorite(productId)
      .then((response) => setIsFavorite(response.data.data.isFavorite))
      .catch(() => setIsFavorite(false));
  }, [productId, user]);

  useEffect(() => {
    if (!reportOpen) return;
    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') {
        closeReportModal();
      }
    }
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [reportOpen]);

  const images = useMemo(() => product?.images ?? [], [product]);

  async function handleOffShelf() {
    if (!product || !window.confirm('确认下架该商品？')) return;
    await productApi.offShelfProduct(product.id);
    navigate('/profile');
  }

  async function handleMarkSold() {
    if (!product || !window.confirm('确认标记为已售？')) return;
    await productApi.markSold(product.id);
    const response = await productApi.getProduct(product.id);
    setProduct(response.data.data);
  }

  async function handleFavorite() {
    if (!product) return;
    if (!user) {
      navigate('/login');
      return;
    }
    setFavoriteLoading(true);
    try {
      if (isFavorite) {
        await favoriteApi.removeFavorite(product.id);
        setIsFavorite(false);
      } else {
        await favoriteApi.addFavorite(product.id);
        setIsFavorite(true);
      }
    } finally {
      setFavoriteLoading(false);
    }
  }

  async function handleContactSeller() {
    if (!product) return;
    if (!user) {
      navigate('/login');
      return;
    }
    setContactLoading(true);
    try {
      const response = await messageApi.createConversation(product.id, product.sellerId);
      navigate(`/messages?conversationId=${response.data.data.id}`);
    } finally {
      setContactLoading(false);
    }
  }

  async function handleReportSubmit() {
    if (!product) return;
    if (!user) {
      navigate('/login');
      return;
    }
    setReportSubmitting(true);
    try {
      await reportApi.createReport({
        targetType: 'PRODUCT',
        targetId: product.id,
        reason: reportReason,
      });
      setReportStatus('success');
    } catch (err) {
      setReportStatus(err instanceof Error ? err.message : '举报提交失败');
    } finally {
      setReportSubmitting(false);
    }
  }

  function closeReportModal() {
    setReportOpen(false);
    setReportReason('');
    setReportStatus('');
  }

  function closeOrderModal() {
    setOrderModalOpen(false);
    setOrderRemark('');
    setOrderSuccess(false);
  }

  async function handleBuy() {
    if (!product) return;
    if (!user) {
      navigate('/login');
      return;
    }
    setOrderLoading(true);
    try {
      await orderApi.createOrder({ productId: product.id, remark: orderRemark.trim() || undefined });
      setOrderSuccess(true);
    } catch (err) {
      alert(err instanceof Error ? err.message : '下单失败');
    } finally {
      setOrderLoading(false);
    }
  }

  if (loading) {
    return <div className="h-96 rounded-xl bg-surface-container animate-pulse" />;
  }
  if (error || !product) {
    return <div className="py-20 text-center text-on-surface-variant">{error || '商品不存在'}</div>;
  }

  return (
    <div className="w-full">
      <nav className="flex items-center gap-2 text-on-surface-variant font-body-sm text-[14px] mb-6">
        <Link to="/" className="hover:text-primary">首页</Link>
        <ChevronRight className="w-4 h-4" />
        <Link to={`/category?categoryCode=${product.categoryCode}`} className="hover:text-primary">{product.categoryName}</Link>
        <ChevronRight className="w-4 h-4" />
        <span className="text-on-surface font-semibold truncate">{product.title}</span>
      </nav>

      <div className="grid grid-cols-1 md:grid-cols-12 gap-gutter-desktop mb-16">
        <div className="md:col-span-7 flex flex-col gap-4">
          <div className="w-full aspect-[4/3] rounded-xl overflow-hidden bg-surface-container">
            {activeImage ? <img src={activeImage} alt={product.title} className="w-full h-full object-cover" /> : <div className="w-full h-full flex items-center justify-center text-muted">暂无图片</div>}
          </div>
          <div className="grid grid-cols-6 gap-3">
            {images.map((image) => (
              <button key={image} type="button" onClick={() => setActiveImage(image)} className="aspect-square rounded-lg overflow-hidden bg-surface-container border border-hairline hover:border-primary">
                <img src={image} alt="商品图片" className="w-full h-full object-cover" />
              </button>
            ))}
          </div>
        </div>

        <div className="md:col-span-5 flex flex-col">
          <div className="bg-surface-container-lowest rounded-xl p-8 shadow-soft h-full flex flex-col">
            <div className="flex flex-wrap items-center gap-2 mb-4">
              <span className="bg-primary/10 text-primary px-3 py-1 rounded-full font-label-sm text-[12px]">{product.categoryName}</span>
              <span className="bg-surface-container-high text-on-surface-variant px-3 py-1 rounded-full font-label-sm text-[12px]">{CONDITION_LABELS[product.condition]}</span>
              <span className="bg-success-green/10 text-success-green px-3 py-1 rounded-full font-label-sm text-[12px] flex items-center gap-1">
                <Tag className="w-3.5 h-3.5" /> {STATUS_LABELS[product.status]}
              </span>
            </div>

            <h1 className="font-display-lg text-[24px] text-on-surface mb-3 leading-tight">{product.title}</h1>
            <div className="flex items-baseline gap-2 mb-6">
              <span className="font-price-display text-[24px] text-primary">¥{Number(product.price).toLocaleString()}</span>
            </div>

            <div className="flex items-center gap-2 mb-8 text-on-surface-variant font-body-sm text-[14px] pb-6 border-b border-hairline">
              <Eye className="w-4 h-4" /> <span>浏览 {product.viewCount ?? 0} 次</span>
            </div>

            <div className="flex items-center justify-between p-4 bg-surface-soft rounded-lg mb-8 border border-hairline">
              <div className="flex items-center gap-3">
                {product.seller?.avatar ? (
                  <img src={product.seller.avatar} alt={product.seller.nickname} className="w-12 h-12 rounded-full object-cover" />
                ) : (
                  <div className="w-12 h-12 rounded-full bg-primary/10 flex items-center justify-center text-primary">
                    <Check className="w-5 h-5" />
                  </div>
                )}
                <div>
                  <div className="font-label-md text-[14px] text-on-surface">{product.seller?.nickname ?? '校园卖家'}</div>
                  <div className="text-on-surface-variant font-label-sm text-[12px] mt-0.5">卖家 ID：{product.sellerId}</div>
                </div>
              </div>
            </div>

            {isOwner ? (
              <div className="mt-auto grid grid-cols-1 sm:grid-cols-3 gap-3">
                <Link to={`/products/${product.id}/edit`} className="bg-primary text-on-primary font-label-md text-[14px] py-3 rounded-full flex items-center justify-center gap-2">
                  <Pencil className="w-4 h-4" /> 编辑
                </Link>
                <button type="button" onClick={handleOffShelf} className="border border-hairline text-on-surface-variant font-label-md text-[14px] py-3 rounded-full flex items-center justify-center gap-2">
                  <Trash2 className="w-4 h-4" /> 下架
                </button>
                <button type="button" onClick={handleMarkSold} className="border border-primary text-primary font-label-md text-[14px] py-3 rounded-full">
                  标记已售
                </button>
              </div>
            ) : (
              <div className="mt-auto grid grid-cols-1 sm:grid-cols-3 gap-3">
                <button
                  type="button"
                  disabled={product.status !== 'ON_SALE'}
                  onClick={() => {
                    if (!user) { navigate('/login'); return; }
                    setOrderModalOpen(true);
                  }}
                  className="bg-primary text-on-primary font-label-md text-[14px] py-3 rounded-full flex items-center justify-center gap-2 hover:bg-surface-tint shadow-md disabled:opacity-50"
                >
                  <ShoppingCart className="w-5 h-5" /> 立即购买
                </button>
                <button
                  type="button"
                  disabled={favoriteLoading}
                  onClick={handleFavorite}
                  className="border border-hairline text-on-surface-variant font-label-md text-[14px] py-3 rounded-full flex items-center justify-center gap-2 hover:border-error hover:text-error disabled:opacity-60"
                >
                  <Heart className={`w-5 h-5 ${isFavorite ? 'fill-error text-error' : ''}`} /> {isFavorite ? '已收藏' : '收藏'}
                </button>
                <button
                  type="button"
                  disabled={contactLoading}
                  onClick={handleContactSeller}
                  className="border border-primary text-primary font-label-md text-[14px] py-3 rounded-full flex items-center justify-center gap-2 disabled:opacity-60"
                >
                  <MessageCircle className="w-5 h-5" /> {contactLoading ? '进入中...' : '联系卖家'}
                </button>
                <button
                  type="button"
                  onClick={() => {
                    if (!user) {
                      navigate('/login');
                      return;
                    }
                    setReportOpen(true);
                  }}
                  className="sm:col-span-3 border border-error/30 text-error font-label-md text-[14px] py-3 rounded-full flex items-center justify-center gap-2 hover:bg-error/10"
                >
                  <Flag className="w-4 h-4" /> 举报商品
                </button>
              </div>
            )}
          </div>
        </div>
      </div>

      <section className="mb-16">
        <h2 className="font-display-md text-[20px] text-on-surface mb-6 border-b border-hairline pb-4">商品详情</h2>
        <div className="bg-surface-container-lowest p-8 rounded-xl border border-hairline text-on-surface-variant font-body-md text-[16px] leading-relaxed whitespace-pre-wrap">
          {product.description}
        </div>
      </section>

      {reportOpen && (
        <div
          className="fixed inset-0 z-50 bg-black/30 flex items-center justify-center px-4"
          role="presentation"
          onMouseDown={closeReportModal}
        >
          <div
            className="w-full max-w-md rounded-lg bg-surface-container-lowest border border-hairline shadow-soft p-6"
            role="dialog"
            aria-modal="true"
            aria-labelledby="report-product-title"
            onMouseDown={(event) => event.stopPropagation()}
          >
            {reportStatus === 'success' ? (
              <div className="text-center py-4">
                <div className="w-12 h-12 mx-auto mb-3 rounded-full bg-green-100 flex items-center justify-center">
                  <svg className="w-6 h-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                  </svg>
                </div>
                <h2 className="font-display-md text-[18px] text-on-surface mb-1">举报已提交</h2>
                <p className="text-[13px] text-on-surface-variant mb-4">当前状态：待处理，管理员会尽快审核</p>
                <button
                  type="button"
                  onClick={closeReportModal}
                  className="px-6 py-2 rounded-full bg-primary text-on-primary text-[14px]"
                >
                  知道了
                </button>
              </div>
            ) : (
              <>
                <div className="flex items-center gap-2 mb-4">
                  <Flag className="w-5 h-5 text-error" />
                  <h2 id="report-product-title" className="font-display-md text-[20px] text-on-surface">举报商品</h2>
                </div>
                {reportStatus && reportStatus !== 'success' && (
                  <p className="mb-3 text-[13px] text-error">{reportStatus}</p>
                )}
                <textarea
                  value={reportReason}
                  onChange={(event) => setReportReason(event.target.value)}
                  rows={5}
                  maxLength={255}
                  placeholder="请说明举报原因，5-255 个字符"
                  className="w-full rounded-lg border border-hairline bg-surface-soft px-4 py-3 text-[14px] outline-none focus:border-primary"
                />
                <div className="mt-4 flex justify-end gap-3">
                  <button
                    type="button"
                    onClick={closeReportModal}
                    className="px-4 py-2 rounded-full border border-hairline text-on-surface-variant text-[14px]"
                  >
                    取消
                  </button>
                  <button
                    type="button"
                    disabled={reportSubmitting || reportReason.trim().length < 5}
                    onClick={handleReportSubmit}
                    className="px-5 py-2 rounded-full bg-error text-white text-[14px] disabled:opacity-50"
                  >
                    {reportSubmitting ? '提交中...' : '提交举报'}
                  </button>
                </div>
              </>
            )}
          </div>
        </div>
      )}

      {orderModalOpen && (
        <div className="fixed inset-0 z-50 bg-black/30 flex items-center justify-center px-4" role="presentation" onMouseDown={closeOrderModal}>
          <div className="w-full max-w-md rounded-lg bg-surface-container-lowest border border-hairline shadow-soft p-6" role="dialog" aria-modal="true" onMouseDown={(e) => e.stopPropagation()}>
            {orderSuccess ? (
              <div className="text-center py-4">
                <div className="w-12 h-12 mx-auto mb-3 rounded-full bg-green-100 flex items-center justify-center">
                  <Check className="w-6 h-6 text-green-600" />
                </div>
                <h2 className="font-display-md text-[18px] text-on-surface mb-1">下单成功</h2>
                <p className="text-[13px] text-on-surface-variant mb-4">订单已创建，等待卖家确认</p>
                <div className="flex gap-3 justify-center">
                  <button type="button" onClick={closeOrderModal} className="px-6 py-2 rounded-full border border-hairline text-on-surface-variant text-[14px]">继续浏览</button>
                  <Link to="/orders" className="px-6 py-2 rounded-full bg-primary text-on-primary text-[14px]">查看订单</Link>
                </div>
              </div>
            ) : (
              <>
                <h2 className="font-display-md text-[20px] text-on-surface mb-4">确认购买</h2>
                <div className="flex items-center gap-3 mb-4 p-3 bg-surface-soft rounded-lg">
                  {product.images?.[0] && <img src={product.images[0]} alt="" className="w-12 h-12 rounded-lg object-cover" />}
                  <div>
                    <p className="font-label-md text-[14px] text-on-surface truncate">{product.title}</p>
                    <p className="font-price-display text-[18px] text-primary">¥{Number(product.price).toLocaleString()}</p>
                  </div>
                </div>
                <textarea
                  value={orderRemark}
                  onChange={(e) => setOrderRemark(e.target.value)}
                  rows={3}
                  maxLength={200}
                  placeholder="给卖家留言（可选）"
                  className="w-full rounded-lg border border-hairline bg-surface-soft px-4 py-3 text-[14px] outline-none focus:border-primary"
                />
                <div className="mt-4 flex justify-end gap-3">
                  <button type="button" onClick={closeOrderModal} className="px-4 py-2 rounded-full border border-hairline text-on-surface-variant text-[14px]">取消</button>
                  <button type="button" disabled={orderLoading} onClick={handleBuy} className="px-5 py-2 rounded-full bg-primary text-on-primary text-[14px] disabled:opacity-50">
                    {orderLoading ? '提交中...' : '确认下单'}
                  </button>
                </div>
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
