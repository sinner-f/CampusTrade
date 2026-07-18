import { Package, ShoppingCart } from 'lucide-react';
import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import * as orderApi from '@/api/orderApi';
import type { OrderItem } from '@/api/orderApi';
import { useAuthStore } from '@/store/authStore';

const ORDER_STATUS_LABELS: Record<string, { label: string; color: string }> = {
  PENDING: { label: '待接单', color: 'bg-yellow-100 text-yellow-700' },
  ACCEPTED: { label: '待交易', color: 'bg-blue-100 text-blue-700' },
  COMPLETED: { label: '已完成', color: 'bg-green-100 text-green-700' },
  REJECTED: { label: '已拒绝', color: 'bg-red-100 text-red-700' },
  CANCELLED: { label: '已取消', color: 'bg-gray-100 text-gray-600' },
};

export default function Orders() {
  const { user } = useAuthStore();
  const [searchParams, setSearchParams] = useSearchParams();
  const [role, setRole] = useState<'buyer' | 'seller'>(searchParams.get('role') === 'seller' ? 'seller' : 'buyer');
  const [orders, setOrders] = useState<OrderItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState<number | null>(null);

  useEffect(() => {
    if (!user) return;
    setLoading(true);
    orderApi.listOrders({ role, page: 1, size: 50 })
      .then((res) => setOrders(res.data.data.records))
      .catch(() => setOrders([]))
      .finally(() => setLoading(false));
  }, [role, user]);

  function switchRole(next: 'buyer' | 'seller') {
    setRole(next);
    setSearchParams({ role: next });
  }

  async function handleAction(orderId: number, action: 'accept' | 'reject' | 'complete' | 'cancel') {
    if (!window.confirm(action === 'accept' ? '确认接受该订单？' :
      action === 'reject' ? '确认拒绝该订单？' :
      action === 'complete' ? '确认交易完成？商品将标记为已售' :
      '确认取消该订单？')) return;
    setActionLoading(orderId);
    try {
      if (action === 'accept') await orderApi.acceptOrder(orderId);
      else if (action === 'reject') await orderApi.rejectOrder(orderId);
      else if (action === 'complete') await orderApi.completeOrder(orderId);
      else if (action === 'cancel') await orderApi.cancelOrder(orderId);
      const res = await orderApi.listOrders({ role, page: 1, size: 50 });
      setOrders(res.data.data.records);
    } catch (err) {
      alert(err instanceof Error ? err.message : '操作失败');
    } finally {
      setActionLoading(null);
    }
  }

  return (
    <div className="w-full max-w-[900px] mx-auto">
      <h1 className="font-display-lg text-[24px] text-on-surface mb-6">我的订单</h1>

      <div className="flex gap-2 mb-6">
        {(['buyer', 'seller'] as const).map((r) => (
          <button
            key={r}
            type="button"
            onClick={() => switchRole(r)}
            className={`px-6 py-2.5 rounded-full font-label-md text-[14px] transition-colors ${
              role === r ? 'bg-primary text-on-primary' : 'bg-surface-container-lowest border border-hairline text-on-surface-variant hover:border-primary'
            }`}
          >
            {r === 'buyer' ? '我买到的' : '我卖出的'}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="space-y-4">
          {[1, 2, 3].map((i) => <div key={i} className="h-32 rounded-xl bg-surface-container animate-pulse" />)}
        </div>
      ) : orders.length === 0 ? (
        <div className="py-20 text-center text-on-surface-variant bg-surface-container-lowest rounded-xl border border-hairline">
          <ShoppingCart className="w-10 h-10 mx-auto mb-3 text-muted" />
          暂无订单
        </div>
      ) : (
        <div className="space-y-3">
          {orders.map((order) => {
            const status = ORDER_STATUS_LABELS[order.status] ?? { label: order.status, color: 'bg-gray-100 text-gray-600' };
            const isBuyer = user?.id === order.buyerId;
            const isSeller = user?.id === order.sellerId;
            return (
              <div key={order.id} className="bg-surface-container-lowest rounded-xl border border-hairline p-5 flex flex-col sm:flex-row gap-4">
                <div className="flex items-center gap-3 flex-1 min-w-0">
                  {order.productCover ? (
                    <img src={order.productCover} alt={order.productTitle} className="w-16 h-16 rounded-lg object-cover shrink-0" />
                  ) : (
                    <div className="w-16 h-16 rounded-lg bg-surface-container flex items-center justify-center text-muted shrink-0">
                      <Package className="w-6 h-6" />
                    </div>
                  )}
                  <div className="min-w-0">
                    <p className="font-label-md text-[14px] text-on-surface truncate">{order.productTitle ?? '商品'}</p>
                    <p className="font-price-display text-[18px] text-primary mt-1">¥{Number(order.price).toLocaleString()}</p>
                    <p className="font-body-sm text-[12px] text-muted mt-1">
                      订单号：{order.id} · {new Date(order.createdAt).toLocaleString()}
                    </p>
                    {order.remark && <p className="font-body-sm text-[12px] text-on-surface-variant mt-1">留言：{order.remark}</p>}
                    {order.rejectReason && <p className="font-body-sm text-[12px] text-error mt-1">拒绝原因：{order.rejectReason}</p>}
                  </div>
                </div>
                <div className="flex flex-col items-end gap-2 shrink-0">
                  <span className={`px-3 py-1 rounded-full text-[12px] font-label-sm ${status.color}`}>{status.label}</span>
                  <div className="flex gap-2">
                    {isSeller && order.status === 'PENDING' && (
                      <>
                        <button
                          type="button"
                          disabled={actionLoading === order.id}
                          onClick={() => handleAction(order.id, 'accept')}
                          className="px-4 py-1.5 rounded-full bg-primary text-on-primary font-label-sm text-[12px] disabled:opacity-50"
                        >
                          接受
                        </button>
                        <button
                          type="button"
                          disabled={actionLoading === order.id}
                          onClick={() => handleAction(order.id, 'reject')}
                          className="px-4 py-1.5 rounded-full border border-error text-error font-label-sm text-[12px] disabled:opacity-50"
                        >
                          拒绝
                        </button>
                      </>
                    )}
                    {isSeller && order.status === 'ACCEPTED' && (
                      <button
                        type="button"
                        disabled={actionLoading === order.id}
                        onClick={() => handleAction(order.id, 'complete')}
                        className="px-4 py-1.5 rounded-full bg-green-600 text-white font-label-sm text-[12px] disabled:opacity-50"
                      >
                        确认完成
                      </button>
                    )}
                    {isBuyer && order.status === 'PENDING' && (
                      <button
                        type="button"
                        disabled={actionLoading === order.id}
                        onClick={() => handleAction(order.id, 'cancel')}
                        className="px-4 py-1.5 rounded-full border border-hairline text-on-surface-variant font-label-sm text-[12px] disabled:opacity-50"
                      >
                        取消订单
                      </button>
                    )}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
