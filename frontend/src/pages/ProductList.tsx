import { Search, ChevronDown, ArrowUpDown, ChevronLeft, ChevronRight } from "lucide-react";
import { ProductCard } from "@/components/ui/ProductCard";

export default function ProductList() {
  const products = [
    {
      id: "1",
      title: "iPad Pro 2021 11英寸 128G 银色 保护极好",
      price: 4200,
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuBM7kkVLtk4Smaml9mzbvMUD-KTKjws7zv-cUxlIG6ngpmMS3IbovIVRQV8C9Ofq8Ob69sd08uRqRWgpKJlhIEBysPgk07O-LvPEECt8uwrU4d9MxTXsy9_lrAEpdmX_jA7ND_1Tl-6WcPfRNTBrp44wutS6qrZDKkiMpi0WZYVf3BKqb-9cVW3pPr9qauPVKjLWeoV-EMFd_4JUAIBY4eCVKks73It9JwqCP__gZw5LK1AON4RDE1VCgcmJJ-2AOiKY2nOkaT88q4",
      condition: "9成新",
      timeAgo: "2小时前",
      sellerName: "Alex",
      sellerAvatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuAvKXxsWupnlPI8cDEoIyX_-eNpQAqycrDptogE8PoyQHbvM74bwzg_wB7s3yHTKw_E6nz7NlabyB2et7n2KioTzhC3o9XYzKs0OhREP3XoflvzNxAc4VNU43RSZCJoZZl-4V9g3hXkAf3Biz_pzuqOIqdneCPw0269aDO0Wj4PiEmCNe42jwLYw77puXUVIv2fhrlQO9l5lKhkscUp-JPLH-EzI2CMYGf6G9_Ot2E3sWh2dJ_RJ3a2aT6SGyK1WbMkO_12RGs849Q",
      status: "在售",
      category: "电子产品"
    },
    {
      id: "2",
      title: "算法导论（原书第3版）计算机科学丛书",
      price: 65,
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuAIxz2Jga08CbK0f1fpZq4FCVXKNElUOe71dg3IEfkeH90SKasC3Yyrn-Tj6jI7TyDNCXOKKJkEjOMu6RU6TQa-koTiM--2Y3fLyGkLFRKtnr5AAhzEJxrB-BzyIymltHH_SlHsCVJn4apD0v5ggz5wK5ukcSESUKks7DDScnKBDcvxBAGdlFSguNFcaCF5VOoKrhsdnNgW2qQ7csFtk-0TcHGLOPeyyExmHsWSUI7coJwxC4XkRDpA22YxIIA5QGXNPF3XJgStdzI",
      condition: "全新",
      timeAgo: "半天前",
      sellerName: "Bookworm",
      sellerAvatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuDfLbP_e3Hv5i0dv1qd1TmTRlQRG7cxwwGuNp0vRVHO8maUeqi1F8-fMStDy7BtDBAyqHezVQ5Tri5UMKXdWyrZzvoCoPYq9rFwsfgF5BPI7TWROs9ugJb9SikXfPNwM8a-sLbOIUW5UZlLnyw4PWouv0fhCe2r0rQs66SOJSG6z_A5VeXiEVWBBpnpwSkiR1AXYYU3KqXFB6LwvDnGO14aFF_mdIxjGVmLx281ivt4uSHASAHnAcHaDPywRLMH4Prg9u0r3_-yCW8",
      status: "在售",
      category: "书籍教材"
    },
    {
      id: "3",
      title: "小米米家台灯1S 护眼学习工作神器",
      price: 45,
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuAYlkoXnX8_F2ynyVClAjbrGcG4Q2xhWAEp01eEDEcZ4RknLzpYnIPMDO-p2y_o97NpD4TKBA53SwQrI1y3BGOoy1wYux7BBY1PM2DRXIl7-7cP7JnMfdC8TzrIQy9auBR0cNAbLVewgY-CfwdzU2_mqgUrTB8N4VC9hccy2eroHWvzONWms7dJpGI9xq0hKaDD0fOFH30R0dBnAwmVp5QdrrdDH2meYNpehNf15ZwYmXRHj6qaaTpsFMsiNfhKcfpdBANop8iiYSQ",
      condition: "8成新",
      timeAgo: "1天前",
      sellerName: "Tom",
      sellerAvatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuDdA12pBbiulqkPm2IuGqCWExNSbWRbPH_3vO0QakkyQBMlt1M9aplFaIYmkJAMMAUFE4CPiQFSnwtZttupqZljGa889pduhIUQdRyZNEFSamY1dJ-0OjR_sxHzCN7jNhDPpSggS1bzeLoOfo3a0XSco2Nhy4KjZWoO7ZCEwANPSufbFJm3PpW6QZmMZEu6_59RkzwbjQNRMxUbZSddbVXAHHQmcbmG1PU_9eXJ9BAdu4EkxOgTe66dWkAnety3avnbAkgZW5dUUW4",
      status: "已售出",
      category: "生活用品"
    }
  ];

  return (
    <div className="flex flex-col md:flex-row gap-8 w-full h-full">
      {/* Sidebar Filters */}
      <aside className="w-full md:w-64 flex-shrink-0 flex flex-col gap-6">
        {/* Search */}
        <div className="bg-surface-container-lowest p-4 rounded-xl shadow-soft border border-hairline">
          <h3 className="font-label-md text-[14px] text-on-surface mb-3">搜索</h3>
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-5 h-5" />
            <input 
              type="text" 
              placeholder="搜索商品名称..." 
              className="w-full pl-10 pr-3 py-2 border border-hairline rounded-lg font-body-sm text-[14px] focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all bg-surface-soft"
            />
          </div>
        </div>

        {/* Categories */}
        <div className="bg-surface-container-lowest p-4 rounded-xl shadow-soft border border-hairline">
          <h3 className="font-label-md text-[14px] text-on-surface mb-3">分类</h3>
          <div className="flex flex-col gap-2">
            {['全部商品', '电子产品', '书籍教材', '生活用品', '服饰鞋包'].map((cat, idx) => (
              <label key={cat} className="flex items-center gap-2 cursor-pointer group">
                <input 
                  type="radio" 
                  name="category" 
                  defaultChecked={idx === 0}
                  className="text-primary focus:ring-primary border-outline-variant"
                />
                <span className={`font-body-sm text-[14px] transition-colors ${idx === 0 ? 'text-on-surface' : 'text-on-surface-variant group-hover:text-primary'}`}>
                  {cat}
                </span>
              </label>
            ))}
          </div>
        </div>

        {/* Price Range */}
        <div className="bg-surface-container-lowest p-4 rounded-xl shadow-soft border border-hairline">
          <h3 className="font-label-md text-[14px] text-on-surface mb-3">价格区间</h3>
          <div className="flex items-center gap-2">
            <input type="number" placeholder="最低" className="w-full px-3 py-2 border border-hairline rounded-lg font-body-sm text-[14px] focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all bg-surface-soft" />
            <span className="text-muted">-</span>
            <input type="number" placeholder="最高" className="w-full px-3 py-2 border border-hairline rounded-lg font-body-sm text-[14px] focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all bg-surface-soft" />
          </div>
        </div>

        {/* Condition */}
        <div className="bg-surface-container-lowest p-4 rounded-xl shadow-soft border border-hairline">
          <h3 className="font-label-md text-[14px] text-on-surface mb-3">新旧程度</h3>
          <div className="flex flex-wrap gap-2">
            <button className="px-3 py-1 rounded-full border border-primary bg-primary/10 text-primary font-body-sm text-[14px] transition-colors">全部</button>
            <button className="px-3 py-1 rounded-full border border-hairline hover:border-primary hover:text-primary text-on-surface-variant font-body-sm text-[14px] transition-colors">全新</button>
            <button className="px-3 py-1 rounded-full border border-hairline hover:border-primary hover:text-primary text-on-surface-variant font-body-sm text-[14px] transition-colors">9成新</button>
            <button className="px-3 py-1 rounded-full border border-hairline hover:border-primary hover:text-primary text-on-surface-variant font-body-sm text-[14px] transition-colors">8成新及以下</button>
          </div>
        </div>
      </aside>

      {/* Product Grid Area */}
      <div className="flex-1 flex flex-col gap-6 w-full">
        {/* Top Controls */}
        <div className="flex justify-between items-center bg-surface-container-lowest p-4 rounded-xl shadow-soft border border-hairline">
          <div className="font-body-sm text-[14px] text-on-surface-variant">
            找到 <span className="font-bold text-primary">12</span> 件商品
          </div>
          <div className="flex gap-4">
            <button className="font-label-sm text-[12px] text-primary flex items-center gap-1">
              最新发布
              <ChevronDown className="w-4 h-4" />
            </button>
            <button className="font-label-sm text-[12px] text-on-surface-variant hover:text-primary transition-colors flex items-center gap-1">
              价格
              <ArrowUpDown className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Grid */}
        <div className="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 md:gap-card-gap">
          {products.map((p) => (
            <div key={p.id} className="relative">
              <ProductCard {...p} />
              <span className={`absolute top-2 right-2 px-2 py-1 rounded-md font-label-sm text-[12px] shadow-sm z-10 text-white backdrop-blur-sm ${p.status === '在售' ? 'bg-success-green/90' : 'bg-outline/90'}`}>
                {p.status}
              </span>
            </div>
          ))}
        </div>

        {/* Pagination */}
        <div className="flex justify-center mt-8">
          <div className="flex gap-1">
            <button disabled className="w-10 h-10 rounded-lg border border-hairline bg-surface-container-lowest flex items-center justify-center text-on-surface-variant hover:border-primary hover:text-primary transition-colors disabled:opacity-50">
              <ChevronLeft className="w-5 h-5" />
            </button>
            <button className="w-10 h-10 rounded-lg bg-primary text-on-primary font-label-md text-[14px] flex items-center justify-center">1</button>
            <button className="w-10 h-10 rounded-lg border border-hairline bg-surface-container-lowest flex items-center justify-center text-on-surface hover:border-primary hover:text-primary transition-colors font-label-md text-[14px]">2</button>
            <button className="w-10 h-10 rounded-lg border border-hairline bg-surface-container-lowest flex items-center justify-center text-on-surface hover:border-primary hover:text-primary transition-colors font-label-md text-[14px]">3</button>
            <span className="w-10 h-10 flex items-center justify-center text-muted">...</span>
            <button className="w-10 h-10 rounded-lg border border-hairline bg-surface-container-lowest flex items-center justify-center text-on-surface-variant hover:border-primary hover:text-primary transition-colors">
              <ChevronRight className="w-5 h-5" />
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
