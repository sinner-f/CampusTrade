import { LayoutDashboard, Inbox, Users, AlertTriangle, Download, TrendingUp, Search, ChevronLeft, ChevronRight, LogOut } from "lucide-react";
import { Link } from "react-router-dom";

export default function Admin() {
  const stats = [
    {
      title: "商品总数",
      value: "12,450",
      icon: <Inbox className="w-5 h-5" />,
      change: "+12%",
      color: "text-primary",
      bg: "bg-primary/10",
    },
    {
      title: "待审核商品",
      value: "342",
      icon: <LayoutDashboard className="w-5 h-5" />,
      change: null,
      color: "text-tertiary-container",
      bg: "bg-tertiary-container/10",
    },
    {
      title: "用户总数",
      value: "8,920",
      icon: <Users className="w-5 h-5" />,
      change: "+5%",
      color: "text-secondary",
      bg: "bg-secondary/10",
    },
    {
      title: "举报待处理",
      value: "56",
      icon: <AlertTriangle className="w-5 h-5" />,
      change: null,
      color: "text-error",
      bg: "bg-error/10",
      border: "border-error/20",
    },
  ];

  const products = [
    {
      id: "#P-8924",
      title: "全新微积分(下) 同济版",
      publisher: "李同学",
      publisherInitial: "L",
      price: 25.0,
      status: "待审核",
      statusColor: "text-tertiary-container",
      statusBg: "bg-tertiary-container/10",
      statusDot: "bg-tertiary-container",
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuBd38SQhci0iM_TooEXodzjePezqhzZafsiC6flv49USm8-4rOISKsSWK0aEIVQHcSJUn_0TlomWTnSfO0CWJg4qtblZ3UP3v4Ctca9wlScLGVNdLGzc_lCN2VQaEsJjepc4K5U969OoK6F164LlYqxpio7_v0p-mIw_0g-kyvzAWL_cFXS2J0NzH6ibBI8-2KY9uSyeR3X-v-LVpJ7ltNRU0cvPUKvuZZliY5oAtrhbJVgzFxIHXYpIvzeYxrPBvDqK4vMgroc1EA",
    },
    {
      id: "#P-8923",
      title: "罗技K845机械键盘 青轴",
      publisher: "张三",
      publisherInitial: "Z",
      price: 120.0,
      status: "已上架",
      statusColor: "text-success-green",
      statusBg: "bg-success-green/10",
      statusDot: "bg-success-green",
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuBNh-hFw0PlO0wv0EoJiEY6GOLsQaQuc6C0khr3ypwZuwVe0kE27tQlGuUXIXTlsxemLPBXPUaHXPPABU1I5bnEUZnfqxKWluyh1ffBPvrj3_tu_9rmrvh62fkDfmfWdx1DzG-UQj9m5ykgsLM7cj4s_Sp_ZRwtY7gwPw9FROwY3Klfw2o4bUMbPI0mB8hnSRyWxun-RYD8N50FOuofZBYVJiUvvVN-8-dw2vhPNNwWE6cbEQO1oelZrSdTclOGR8prH-1B3moTrAw",
    },
    {
      id: "#P-8922",
      title: "小米恒温电水壶 几乎全新",
      publisher: "王五",
      publisherInitial: "W",
      price: 45.0,
      status: "已上架",
      statusColor: "text-success-green",
      statusBg: "bg-success-green/10",
      statusDot: "bg-success-green",
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuDPQKwL3GaVENSJLwjKXKvKWgdOJGfX5jOpO-JHrMpzwJ3-10rFbC_0zqcbrcBT0uf-LPsJzgXQm5DLWnVjXiaj1U3q3GU5ylyoZqVUwanCtJy18_xIpEyyP1MT2R5E4LCCsymkYKLMJE50F7F4DdswzYmydcdLBacmcVft031-aS1FLcrIkJ5TJKI-yrUwiG78ILD4rjk0eqjZDIvUDq2yF-Wps4uE4RYNK-ttRHtZBfLZpGEyMxfGeoegZkotF2E9WUodS4xz748",
    },
  ];

  return (
    <div className="flex w-[100vw] -mx-4 md:-mx-margin-page -mt-24 h-screen pt-16">
      {/* Sidebar Overlay (to simulate full layout replacing standard app layout for this page) */}
      <div className="hidden md:flex w-64 bg-surface-container border-r border-hairline flex-col py-6 px-4 shrink-0 h-full">
        <div className="flex items-center gap-4 mb-8 px-2">
          <div className="w-12 h-12 rounded-full overflow-hidden bg-surface-container-high border border-hairline shrink-0">
            <img src="https://lh3.googleusercontent.com/aida-public/AB6AXuDvXqMns7X67Pdg4KV8j6b6LnQ_L4NQBbG5tFInziiFhMO-KOgneGhUQPdPYwJ8Ij6ncw0tX9Z0u9jfMl10cqnEnO0HwrQCnDdiiDmTFvpXmUsAseeWTDjSjHkmyXBFa6mtfRm0E001yEhZAJRFHaHoUAuAmpZGlLikkLAEfKNq6CX3pOOrbA8a1vQ73boL0bGj09AA0Q9F4Sz8x6_6baO8pDHm0dX1mdomtOshgpUTL3WpXkNgNrGJsbpAcrZT1amrZdpZa0aZrl4" alt="Admin" className="w-full h-full object-cover" />
          </div>
          <div className="min-w-0">
            <h1 className="font-display-md text-[20px] text-primary truncate">管理后台</h1>
            <p className="font-body-sm text-[14px] text-on-surface-variant truncate">校园交易系统</p>
          </div>
        </div>

        <nav className="flex-1 flex flex-col gap-2">
          <a href="#" className="flex items-center gap-3 px-4 py-3 bg-primary-container text-on-primary-container rounded-lg font-bold font-label-md text-[14px]">
            <LayoutDashboard className="w-5 h-5" />
            <span>控制台</span>
          </a>
          <a href="#" className="flex items-center gap-3 px-4 py-3 text-on-surface-variant hover:bg-surface-container-high rounded-lg font-label-md text-[14px] transition-all">
            <Inbox className="w-5 h-5" />
            <span>商品审核</span>
          </a>
          <a href="#" className="flex items-center gap-3 px-4 py-3 text-on-surface-variant hover:bg-surface-container-high rounded-lg font-label-md text-[14px] transition-all">
            <Users className="w-5 h-5" />
            <span>用户管理</span>
          </a>
          <a href="#" className="flex items-center gap-3 px-4 py-3 text-on-surface-variant hover:bg-surface-container-high rounded-lg font-label-md text-[14px] transition-all">
            <AlertTriangle className="w-5 h-5" />
            <span>举报处理</span>
          </a>
        </nav>

        <div className="mt-auto pt-6 border-t border-hairline">
          <Link to="/" className="flex items-center gap-3 px-4 py-3 text-on-surface-variant hover:text-error transition-colors rounded-lg font-label-md text-[14px]">
            <LogOut className="w-5 h-5" />
            <span>退出登录</span>
          </Link>
        </div>
      </div>

      {/* Main Content Area */}
      <div className="flex-1 overflow-y-auto bg-surface-soft p-6 md:p-8">
        <div className="max-w-6xl mx-auto">
          {/* Header */}
          <header className="mb-8 flex flex-col md:flex-row md:items-center justify-between gap-4">
            <div>
              <h2 className="font-display-xl text-[30px] text-on-surface font-bold">控制台概览</h2>
              <p className="font-body-sm text-[14px] text-on-surface-variant mt-1">欢迎回来，今日平台运营数据一览。</p>
            </div>
            <div className="flex items-center gap-3">
              <button className="bg-surface-container-lowest border border-hairline text-on-surface font-label-md text-[14px] px-4 py-2 rounded-full hover:border-primary transition-colors flex items-center gap-2 shadow-sm">
                <Download className="w-4 h-4" />
                导出报表
              </button>
              <button className="bg-primary text-on-primary font-label-md text-[14px] px-6 py-2 rounded-full hover:opacity-90 transition-opacity shadow-sm">
                刷新数据
              </button>
            </div>
          </header>

          {/* Stats Grid */}
          <section className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-5 mb-8">
            {stats.map((stat, idx) => (
              <div key={idx} className={`bg-surface-container-lowest rounded-xl p-6 border ${stat.border || 'border-hairline'} shadow-soft flex flex-col gap-4 relative overflow-hidden group`}>
                <div className={`absolute inset-0 opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none ${stat.bg.replace('/10', '/5')}`}></div>
                <div className="flex items-center justify-between">
                  <div className={`w-10 h-10 rounded-lg ${stat.bg} flex items-center justify-center ${stat.color}`}>
                    {stat.icon}
                  </div>
                  {stat.change && (
                    <span className="text-success-green font-label-sm text-[12px] flex items-center gap-1 bg-success-green/10 px-2 py-1 rounded-full">
                      <TrendingUp className="w-3.5 h-3.5" /> {stat.change}
                    </span>
                  )}
                </div>
                <div>
                  <p className="font-body-sm text-[14px] text-on-surface-variant">{stat.title}</p>
                  <p className={`font-display-lg text-[24px] mt-1 font-semibold ${stat.color === 'text-error' ? 'text-error' : stat.color === 'text-tertiary-container' ? 'text-tertiary-container' : 'text-on-surface'}`}>
                    {stat.value}
                  </p>
                </div>
              </div>
            ))}
          </section>

          {/* Table Area */}
          <section className="bg-surface-container-lowest rounded-xl border border-hairline shadow-soft overflow-hidden">
            <div className="p-6 border-b border-hairline flex flex-col lg:flex-row lg:items-center justify-between gap-4">
              <h3 className="font-display-md text-[20px] font-semibold text-on-surface">最新商品管理</h3>
              <div className="flex flex-wrap items-center gap-3">
                <div className="relative max-w-xs w-full">
                  <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-4 h-4" />
                  <input type="text" placeholder="搜索商品名称、ID..." className="w-full pl-10 pr-4 py-2 bg-surface-soft border border-hairline rounded-full font-body-sm text-[14px] focus:outline-none focus:border-primary transition-all" />
                </div>
                <div className="flex p-1 bg-surface-soft border border-hairline rounded-full">
                  <button className="px-4 py-1.5 rounded-full bg-surface-container-lowest text-on-surface font-label-md text-[14px] shadow-sm">全部</button>
                  <button className="px-4 py-1.5 rounded-full text-on-surface-variant font-label-md text-[14px] hover:bg-surface-container-high transition-colors">待审核</button>
                  <button className="px-4 py-1.5 rounded-full text-on-surface-variant font-label-md text-[14px] hover:bg-surface-container-high transition-colors">已上架</button>
                </div>
              </div>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse min-w-[800px]">
                <thead>
                  <tr className="bg-surface-soft border-b border-hairline text-on-surface-variant font-label-sm text-[12px] uppercase tracking-wider">
                    <th className="px-6 py-4 font-semibold">商品信息</th>
                    <th className="px-6 py-4 font-semibold">发布者</th>
                    <th className="px-6 py-4 font-semibold">价格</th>
                    <th className="px-6 py-4 font-semibold">状态</th>
                    <th className="px-6 py-4 font-semibold text-right">操作</th>
                  </tr>
                </thead>
                <tbody className="font-body-sm text-[14px] text-on-surface divide-y divide-hairline">
                  {products.map((p, idx) => (
                    <tr key={idx} className="hover:bg-surface-soft transition-colors group">
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-4">
                          <div className="w-12 h-12 rounded-lg bg-surface-dim overflow-hidden shrink-0">
                            <img src={p.image} alt={p.title} className="w-full h-full object-cover" />
                          </div>
                          <div>
                            <p className="font-label-md text-[14px] font-semibold text-on-surface line-clamp-1">{p.title}</p>
                            <p className="text-on-surface-variant text-[12px] mt-1">ID: {p.id}</p>
                          </div>
                        </div>
                      </td>
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-2">
                          <div className={`w-6 h-6 rounded-full flex items-center justify-center text-[11px] font-bold ${idx === 0 ? 'bg-surface-container-high text-on-surface-variant' : idx === 1 ? 'bg-primary/20 text-primary' : 'bg-tertiary-container/20 text-tertiary-container'}`}>
                            {p.publisherInitial}
                          </div>
                          <span>{p.publisher}</span>
                        </div>
                      </td>
                      <td className="px-6 py-4 font-price-display text-[18px] font-semibold">¥ {p.price.toFixed(2)}</td>
                      <td className="px-6 py-4">
                        <span className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full ${p.statusBg} ${p.statusColor} font-label-sm text-[12px]`}>
                          <span className={`w-1.5 h-1.5 rounded-full ${p.statusDot}`}></span>
                          {p.status}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-right">
                        <div className="flex items-center justify-end gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
                          {p.status === "待审核" ? (
                            <>
                              <button className="px-3 py-1.5 bg-success-green/10 text-success-green hover:bg-success-green/20 rounded-md font-label-sm text-[12px] transition-colors">审核通过</button>
                              <button className="px-3 py-1.5 bg-error/10 text-error hover:bg-error/20 rounded-md font-label-sm text-[12px] transition-colors">拒绝</button>
                            </>
                          ) : (
                            <button className="px-3 py-1.5 bg-surface-container border border-hairline hover:border-outline text-on-surface rounded-md font-label-sm text-[12px] transition-colors">下架</button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="p-4 border-t border-hairline bg-surface-soft flex items-center justify-between">
              <span className="font-body-sm text-[14px] text-on-surface-variant">显示 1 至 3 条，共 12,450 条</span>
              <div className="flex gap-2">
                <button className="w-8 h-8 flex items-center justify-center rounded border border-hairline bg-surface-container-lowest text-muted cursor-not-allowed">
                  <ChevronLeft className="w-4 h-4" />
                </button>
                <button className="w-8 h-8 flex items-center justify-center rounded border border-primary bg-primary text-on-primary font-label-sm text-[12px]">1</button>
                <button className="w-8 h-8 flex items-center justify-center rounded border border-hairline bg-surface-container-lowest text-on-surface hover:border-outline transition-colors font-label-sm text-[12px]">2</button>
                <button className="w-8 h-8 flex items-center justify-center rounded border border-hairline bg-surface-container-lowest text-on-surface hover:border-outline transition-colors font-label-sm text-[12px]">3</button>
                <button className="w-8 h-8 flex items-center justify-center rounded border border-hairline bg-surface-container-lowest text-on-surface hover:border-outline transition-colors">
                  <ChevronRight className="w-4 h-4" />
                </button>
              </div>
            </div>
          </section>
        </div>
      </div>
    </div>
  );
}
