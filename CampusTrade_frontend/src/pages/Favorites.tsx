import { Heart, Search, Filter, Trash2 } from "lucide-react";
import { ProductCard } from "@/components/ui/ProductCard";
import { Link } from "react-router-dom";

export default function Favorites() {
  const favorites = [
    {
      id: "1",
      title: "MacBook Pro 14寸 M2芯片",
      price: 7800,
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuCA8BDtFmZ9sMW1vZzR2UrDWkpdTI5Z-I3jJyycUbJVegGBaGq_e5kOyJXIJxpTgsRFqV0QC48MHbQdBVPXTh5bkOHUB2feh_2breYqkQgBsR3XjGoKvrNyAd8CnlcOVEP_RCtq-q_LYA1-6bUgML1mhEJqxSgpvan6TVHmkTh6b88wf2lhF3RRgy_EoTro0hDAySrfE1Ts2-ant-y-mGoNsdp-FRETTZWzhu0463bvH16j4TVOJj4pote5vwA3NdSqjMzPz0AkA4w",
      condition: "九成新",
      timeAgo: "2小时前",
      sellerName: "计科小李",
      sellerAvatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuDdA12pBbiulqkPm2IuGqCWExNSbWRbPH_3vO0QakkyQBMlt1M9aplFaIYmkJAMMAUFE4CPiQFSnwtZttupqZljGa889pduhIUQdRyZNEFSamY1dJ-0OjR_sxHzCN7jNhDPpSggS1bzeLoOfo3a0XSco2Nhy4KjZWoO7ZCEwANPSufbFJm3PpW6QZmMZEu6_59RkzwbjQNRMxUbZSddbVXAHHQmcbmG1PU_9eXJ9BAdu4EkxOgTe66dWkAnety3avnbAkgZW5dUUW4"
    },
    {
      id: "2",
      title: "iPad Pro 2021 11英寸 128G 银色",
      price: 4200,
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuBM7kkVLtk4Smaml9mzbvMUD-KTKjws7zv-cUxlIG6ngpmMS3IbovIVRQV8C9Ofq8Ob69sd08uRqRWgpKJlhIEBysPgk07O-LvPEECt8uwrU4d9MxTXsy9_lrAEpdmX_jA7ND_1Tl-6WcPfRNTBrp44wutS6qrZDKkiMpi0WZYVf3BKqb-9cVW3pPr9qauPVKjLWeoV-EMFd_4JUAIBY4eCVKks73It9JwqCP__gZw5LK1AON4RDE1VCgcmJJ-2AOiKY2nOkaT88q4",
      condition: "9成新",
      timeAgo: "1天前",
      sellerName: "Alex",
      sellerAvatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuAvKXxsWupnlPI8cDEoIyX_-eNpQAqycrDptogE8PoyQHbvM74bwzg_wB7s3yHTKw_E6nz7NlabyB2et7n2KioTzhC3o9XYzKs0OhREP3XoflvzNxAc4VNU43RSZCJoZZl-4V9g3hXkAf3Biz_pzuqOIqdneCPw0269aDO0Wj4PiEmCNe42jwLYw77puXUVIv2fhrlQO9l5lKhkscUp-JPLH-EzI2CMYGf6G9_Ot2E3sWh2dJ_RJ3a2aT6SGyK1WbMkO_12RGs849Q",
    }
  ];

  return (
    <div className="w-full h-full min-h-[calc(100vh-200px)]">
      <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-8">
        <div>
          <h1 className="font-display-lg text-[24px] text-on-surface font-semibold flex items-center gap-2">
            <Heart className="w-6 h-6 text-error fill-error" /> 我的收藏
          </h1>
          <p className="font-body-sm text-[14px] text-on-surface-variant mt-1">
            你一共收藏了 {favorites.length} 件商品
          </p>
        </div>

        <div className="flex items-center gap-3 w-full sm:w-auto">
          <div className="relative flex-1 sm:flex-none sm:w-64">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-muted w-4 h-4" />
            <input 
              type="text" 
              placeholder="搜索收藏商品..." 
              className="w-full pl-10 pr-4 py-2 bg-surface-container-lowest border border-hairline rounded-full font-body-sm text-[14px] focus:outline-none focus:border-primary transition-all shadow-sm"
            />
          </div>
          <button className="p-2 border border-hairline rounded-full bg-surface-container-lowest text-on-surface-variant hover:text-primary hover:border-primary transition-colors shadow-sm">
            <Filter className="w-5 h-5" />
          </button>
        </div>
      </div>

      {favorites.length > 0 ? (
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4 md:gap-card-gap">
          {favorites.map((product) => (
            <div key={product.id} className="relative group">
              <ProductCard {...product} />
              <button 
                className="absolute top-3 left-3 z-10 w-8 h-8 bg-surface-container-lowest/90 backdrop-blur-sm rounded-full flex items-center justify-center text-on-surface-variant hover:text-error hover:bg-surface-container-lowest transition-colors shadow-sm opacity-0 group-hover:opacity-100"
                title="取消收藏"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
          ))}
        </div>
      ) : (
        <div className="flex flex-col items-center justify-center py-20 bg-surface-container-lowest rounded-2xl border border-hairline border-dashed">
          <div className="w-16 h-16 bg-surface-container rounded-full flex items-center justify-center text-muted mb-4">
            <Heart className="w-8 h-8" />
          </div>
          <h3 className="font-display-md text-[18px] text-on-surface font-semibold mb-2">暂无收藏</h3>
          <p className="font-body-sm text-[14px] text-on-surface-variant mb-6 text-center max-w-sm">
            你还没有收藏任何商品。去逛逛发现喜欢的好物吧！
          </p>
          <Link 
            to="/category" 
            className="px-6 py-2 bg-primary text-on-primary rounded-full font-label-md text-[14px] hover:bg-surface-tint transition-colors shadow-sm"
          >
            去逛逛
          </Link>
        </div>
      )}
    </div>
  );
}
