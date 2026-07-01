import { User, Package, Heart, Settings, LogOut } from "lucide-react";
import type { FormEvent } from "react";
import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import * as favoriteApi from "@/api/favoriteApi";
import * as messageApi from "@/api/messageApi";
import * as productApi from "@/api/productApi";
import { authStore, useAuthStore } from "@/store/authStore";
import type { ProductListItem } from "@/types/product";

export default function Profile() {
  const navigate = useNavigate();
  const { user, token, loading } = useAuthStore();
  const [editing, setEditing] = useState(false);
  const [nickname, setNickname] = useState("");
  const [contact, setContact] = useState("");
  const [avatar, setAvatar] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [favoriteTotal, setFavoriteTotal] = useState(0);
  const [conversationTotal, setConversationTotal] = useState(0);
  const [onSaleTotal, setOnSaleTotal] = useState(0);
  const [myProducts, setMyProducts] = useState<ProductListItem[]>([]);

  useEffect(() => {
    if (token && !user && !loading) {
      authStore.loadMe().catch(() => undefined);
    }
  }, [loading, token, user]);

  useEffect(() => {
    if (user) {
      setNickname(user.nickname ?? "");
      setContact(user.contact ?? "");
      setAvatar(user.avatar ?? "");
    }
  }, [user]);

  useEffect(() => {
    if (!user) return;
    favoriteApi.getFavorites({ page: 1, size: 1 })
      .then((response) => setFavoriteTotal(response.data.data.total))
      .catch(() => setFavoriteTotal(0));
    messageApi.getConversations({ page: 1, size: 1 })
      .then((response) => setConversationTotal(response.data.data.total))
      .catch(() => setConversationTotal(0));
    productApi.listProducts({ page: 1, size: 4, status: 'ON_SALE', sellerId: user.id })
      .then((response) => {
        setOnSaleTotal(response.data.data.total);
        setMyProducts(response.data.data.records);
      })
      .catch(() => {
        setOnSaleTotal(0);
        setMyProducts([]);
      });
  }, [user]);

  async function handleSave(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    setMessage("");
    try {
      await authStore.updateProfile({
        nickname: nickname.trim(),
        contact: contact.trim(),
        avatar: avatar.trim(),
      });
      setEditing(false);
      setMessage("资料已更新");
    } catch (err) {
      setError(err instanceof Error ? err.message : "资料更新失败");
    }
  }

  async function handleLogout() {
    await authStore.logout();
    navigate("/login", { replace: true });
  }

  if (loading && !user) {
    return <div className="py-16 text-center text-on-surface-variant">加载中...</div>;
  }

  if (!user) {
    return <div className="py-16 text-center text-on-surface-variant">无法获取当前用户</div>;
  }

  const account = user.email || user.phone || `ID ${user.id}`;
  const registeredAt = user.createdAt ? new Date(user.createdAt).toLocaleDateString() : "--";

  return (
    <div className="w-full max-w-[1200px] mx-auto">
      {/* Profile Header */}
      <div className="bg-surface-container-lowest rounded-xl border border-hairline shadow-soft p-6 md:p-8 mb-6">
        <div className="flex flex-col sm:flex-row items-start sm:items-center gap-6">
          <div className="w-20 h-20 rounded-full bg-surface-container-high border-2 border-hairline flex items-center justify-center text-muted shrink-0">
            {user.avatar ? (
              <img src={user.avatar} alt={user.nickname} className="w-full h-full rounded-full object-cover" />
            ) : (
              <User className="w-10 h-10" />
            )}
          </div>
          <div className="flex-1 min-w-0">
            <h1 className="font-display-lg text-[24px] text-on-surface truncate">{user.nickname}</h1>
            <p className="font-body-sm text-[14px] text-on-surface-variant mt-1">账号：{account}</p>
            <p className="font-body-sm text-[12px] text-muted mt-1">注册时间：{registeredAt}</p>
            <p className="font-body-sm text-[12px] text-muted mt-1">角色：{user.role} · 状态：{user.status}</p>
          </div>
          <button
            type="button"
            onClick={() => setEditing((value) => !value)}
            className="px-5 py-2 border border-hairline bg-surface-container-lowest text-on-surface rounded-full font-label-md text-[14px] hover:border-primary transition-colors flex items-center gap-2"
          >
            <Settings className="w-4 h-4" /> {editing ? "收起编辑" : "编辑资料"}
          </button>
        </div>
      </div>

      {editing && (
        <form onSubmit={handleSave} className="bg-surface-container-lowest rounded-xl border border-hairline shadow-soft p-6 mb-6 flex flex-col gap-4">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <label className="flex flex-col gap-2 font-label-md text-[14px] text-on-surface">
              昵称
              <input
                value={nickname}
                onChange={(event) => setNickname(event.target.value)}
                required
                className="bg-surface rounded-lg border border-hairline p-3 font-body-md focus:border-primary outline-none"
              />
            </label>
            <label className="flex flex-col gap-2 font-label-md text-[14px] text-on-surface">
              联系方式
              <input
                value={contact}
                onChange={(event) => setContact(event.target.value)}
                className="bg-surface rounded-lg border border-hairline p-3 font-body-md focus:border-primary outline-none"
              />
            </label>
            <label className="flex flex-col gap-2 font-label-md text-[14px] text-on-surface">
              头像 URL
              <input
                value={avatar}
                onChange={(event) => setAvatar(event.target.value)}
                className="bg-surface rounded-lg border border-hairline p-3 font-body-md focus:border-primary outline-none"
              />
            </label>
          </div>
          {error && <p className="text-error text-[14px] font-body-sm">{error}</p>}
          <div className="flex justify-end gap-3">
            <button
              type="button"
              onClick={() => setEditing(false)}
              className="px-5 py-2 border border-hairline text-on-surface rounded-lg font-label-md text-[14px]"
            >
              取消
            </button>
            <button
              type="submit"
              className="px-5 py-2 bg-primary text-on-primary rounded-lg font-label-md text-[14px]"
            >
              保存
            </button>
          </div>
        </form>
      )}

      {message && <p className="mb-6 text-primary text-[14px] font-body-sm">{message}</p>}

      {/* Quick Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        {[
          { label: '在售商品', value: String(onSaleTotal), icon: <Package className="w-5 h-5" /> },
          { label: '已售出', value: '0', icon: <Package className="w-5 h-5" /> },
          { label: '我的收藏', value: String(favoriteTotal), icon: <Heart className="w-5 h-5" /> },
          { label: '私信会话', value: String(conversationTotal), icon: <Package className="w-5 h-5" /> },
        ].map((stat) => (
          <div key={stat.label} className="bg-surface-container-lowest rounded-xl border border-hairline p-5 flex flex-col gap-2 shadow-soft">
            <div className="text-muted">{stat.icon}</div>
            <p className="font-display-lg text-[24px] text-on-surface">{stat.value}</p>
            <p className="font-body-sm text-[14px] text-on-surface-variant">{stat.label}</p>
          </div>
        ))}
      </div>

      <div className="bg-surface-container-lowest rounded-xl border border-hairline shadow-soft p-6 mb-6">
        <div className="flex items-center justify-between mb-4">
          <h2 className="font-display-md text-[18px] text-on-surface font-semibold">我的发布</h2>
          <Link to="/publish" className="text-primary text-[14px] font-label-md hover:underline">发布新商品</Link>
        </div>
        {myProducts.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {myProducts.map((product) => (
              <Link key={product.id} to={`/products/${product.id}`} className="flex items-center gap-3 p-3 rounded-lg border border-hairline hover:bg-surface-soft transition-colors">
                {product.coverImage ? (
                  <img src={product.coverImage} alt={product.title} className="w-14 h-14 rounded-lg object-cover" />
                ) : (
                  <div className="w-14 h-14 rounded-lg bg-surface-container flex items-center justify-center text-muted">图</div>
                )}
                <div className="min-w-0">
                  <p className="font-label-md text-[14px] text-on-surface truncate">{product.title}</p>
                  <p className="font-price-display text-[16px] text-primary mt-1">¥{Number(product.price).toLocaleString()}</p>
                </div>
              </Link>
            ))}
          </div>
        ) : (
          <div className="py-8 text-center text-on-surface-variant bg-surface-soft rounded-lg">暂无在售商品</div>
        )}
      </div>

      {/* Quick Actions */}
      <div className="bg-surface-container-lowest rounded-xl border border-hairline shadow-soft divide-y divide-hairline">
        <Link to="/publish" className="flex items-center justify-between px-6 py-4 hover:bg-surface-soft transition-colors">
          <span className="font-label-md text-[14px] text-on-surface">我发布的商品</span>
          <span className="text-muted text-[14px]">→</span>
        </Link>
        <Link to="/favorites" className="flex items-center justify-between px-6 py-4 hover:bg-surface-soft transition-colors">
          <span className="font-label-md text-[14px] text-on-surface">我的收藏</span>
          <span className="text-muted text-[14px]">→</span>
        </Link>
        <Link to="/messages" className="flex items-center justify-between px-6 py-4 hover:bg-surface-soft transition-colors">
          <span className="font-label-md text-[14px] text-on-surface">我的私信</span>
          <span className="text-muted text-[14px]">→</span>
        </Link>
        <button
          type="button"
          onClick={handleLogout}
          className="w-full flex items-center justify-between px-6 py-4 hover:bg-surface-soft transition-colors text-error"
        >
          <span className="font-label-md text-[14px] flex items-center gap-2"><LogOut className="w-4 h-4" /> 退出登录</span>
        </button>
      </div>
    </div>
  );
}
