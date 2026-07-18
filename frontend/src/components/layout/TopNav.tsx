import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { LogOut, Search, UserCircle } from "lucide-react";
import * as messageApi from "@/api/messageApi";
import * as orderApi from "@/api/orderApi";
import { cn } from "@/lib/utils";
import { authStore, useAuthStore } from "@/store/authStore";

export function TopNav() {
  const location = useLocation();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [hasUnread, setHasUnread] = useState(false);
  const [hasPendingOrder, setHasPendingOrder] = useState(false);

  useEffect(() => {
    if (!user) {
      setHasUnread(false);
      return;
    }
    let cancelled = false;
    function check() {
      messageApi.getConversations({ page: 1, size: 50 })
        .then((res) => {
          if (cancelled) return;
          const total = res.data.data.records.reduce((sum, c) => sum + (c.unreadCount ?? 0), 0);
          setHasUnread(total > 0);
        })
        .catch(() => undefined);
    }
    check();
    const interval = setInterval(check, 15000);
    return () => { cancelled = true; clearInterval(interval); };
  }, [user]);

  useEffect(() => {
    if (!user) {
      setHasPendingOrder(false);
      return;
    }
    let cancelled = false;
    function check() {
      Promise.all([
        orderApi.listOrders({ role: 'seller', status: 'PENDING', page: 1, size: 1 }),
        orderApi.listOrders({ role: 'buyer', status: 'PENDING', page: 1, size: 1 }),
      ])
        .then(([sellerRes, buyerRes]) => {
          if (cancelled) return;
          const sellerTotal = sellerRes.data.data.total ?? 0;
          const buyerTotal = buyerRes.data.data.total ?? 0;
          setHasPendingOrder(sellerTotal + buyerTotal > 0);
        })
        .catch(() => undefined);
    }
    check();
    const interval = setInterval(check, 15000);
    return () => { cancelled = true; clearInterval(interval); };
  }, [user]);

  const navLinks = [
    { name: "首页", path: "/" },
    { name: "分类", path: "/category" },
    { name: "收藏", path: "/favorites" },
    { name: "消息", path: "/messages" },
    { name: "个人中心", path: "/profile" },
  ];
  if (user?.role === "ADMIN") {
    navLinks.push({ name: "管理", path: "/admin" });
  }

  async function handleLogout() {
    await authStore.logout();
    navigate("/login");
  }

  return (
    <header className="fixed top-0 w-full z-50 flex items-center justify-between px-margin-page h-16 max-w-[1200px] mx-auto bg-surface-container-lowest border-b border-hairline left-0 right-0">
      <div className="flex items-center gap-8">
        <Link to="/" className="font-display-md text-[20px] font-bold text-primary active:opacity-80 transition-all">
          CampusTrade
        </Link>
        <nav className="hidden md:flex items-center gap-6">
          {navLinks.map((link) => {
            const isActive = location.pathname === link.path;
            return (
              <Link
                key={link.path}
                to={link.path}
                className={cn(
                  "font-body-md text-[16px] transition-colors cursor-pointer active:opacity-80 py-5 flex flex-col justify-center h-16 relative",
                  isActive
                    ? "text-primary font-bold border-b-2 border-primary"
                    : "text-on-surface-variant hover:text-primary"
                )}
              >
                {link.name}
                {link.path === "/messages" && hasUnread && location.pathname !== "/messages" && (
                  <span className="absolute top-3 right-[-6px] w-2.5 h-2.5 bg-error rounded-full border-2 border-surface-container-lowest" />
                )}
                {link.path === "/profile" && hasPendingOrder && location.pathname !== "/profile" && location.pathname !== "/orders" && (
                  <span className="absolute top-3 right-[-6px] w-2.5 h-2.5 bg-error rounded-full border-2 border-surface-container-lowest" />
                )}
              </Link>
            );
          })}
        </nav>
      </div>
      <div className="flex items-center gap-4">
        {/* Simplified search for TopNav if not on home */}
        {location.pathname !== '/' && (
           <div className="relative hidden sm:block">
             <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-4 h-4" />
             <input 
               type="text" 
               placeholder="搜索商品..." 
               className="pl-10 pr-4 py-2 bg-surface rounded-full border border-hairline focus:border-primary focus:ring-0 outline-none w-48 text-[14px] font-body-sm transition-colors"
             />
           </div>
        )}
        <Link 
          to="/publish" 
          className="bg-primary text-on-primary rounded-full px-6 py-2 font-label-md text-[14px] hover:bg-surface-tint transition-colors flex items-center justify-center whitespace-nowrap"
        >
          发布商品
        </Link>
        {user ? (
          <div className="hidden md:flex items-center gap-3">
            <Link
              to="/profile"
              className="flex items-center gap-2 text-on-surface-variant hover:text-primary transition-colors"
            >
              <UserCircle className="w-5 h-5" />
              <span className="font-label-md text-[14px] max-w-24 truncate">{user.nickname}</span>
            </Link>
            <button
              type="button"
              onClick={handleLogout}
              className="text-on-surface-variant hover:text-error transition-colors"
              aria-label="退出登录"
              title="退出登录"
            >
              <LogOut className="w-5 h-5" />
            </button>
          </div>
        ) : (
          <Link
            to="/login"
            className="bg-surface-container-lowest text-primary border border-primary rounded-full px-6 py-2 font-label-md text-[14px] hover:bg-surface-container transition-colors hidden md:block whitespace-nowrap"
          >
            登录/注册
          </Link>
        )}
      </div>
    </header>
  );
}
