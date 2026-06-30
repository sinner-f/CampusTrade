import { Search, MonitorSmartphone, Book, ShoppingBag, Shirt, Dribbble, Smile, MoreHorizontal, ArrowRight, Sparkles, ShieldCheck, MessageCircle, Handshake } from "lucide-react";
import { Link } from "react-router-dom";
import { ProductCard } from "@/components/ui/ProductCard";

export default function Home() {
  const categories = [
    { name: "数码产品", icon: <MonitorSmartphone className="w-[20px] h-[20px]" /> },
    { name: "图书教材", icon: <Book className="w-[20px] h-[20px]" /> },
    { name: "生活百货", icon: <ShoppingBag className="w-[20px] h-[20px]" /> },
    { name: "服饰鞋包", icon: <Shirt className="w-[20px] h-[20px]" /> },
    { name: "运动器材", icon: <Dribbble className="w-[20px] h-[20px]" /> },
    { name: "美妆个护", icon: <Smile className="w-[20px] h-[20px]" /> },
    { name: "其他", icon: <MoreHorizontal className="w-[20px] h-[20px]" /> },
  ];

  const features = [
    { title: "AI 智能发布", desc: "一键识别商品信息，自动生成亮眼描述，让发布更轻松。", icon: <Sparkles /> },
    { title: "专属校园认证", desc: "严格的学生身份认证，打造真实、安全的本校交易环境。", icon: <ShieldCheck /> },
    { title: "便捷私信沟通", desc: "内置即时通讯，保护隐私，轻松与买家/卖家详谈细节。", icon: <MessageCircle /> },
    { title: "面交更安心", desc: "鼓励校园内当面交易，验货满意后再付款，免去快递烦恼。", icon: <Handshake /> },
  ];

  const latestProducts = [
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
      title: "24考研政治肖秀荣全套真题及预测卷",
      price: 35,
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuBdVmIE6W6b8ImRSIG3MYz2N0LSZlFSsLQO-NjWp5FfFOY8f3I-REYzQvhMfEDaAtR64to9mcHEZg6hT_9vqyRHU5_HUv86eoJ_VeTmg3RcpxOJ-_kptqgdonPx5Sdq0zsPXTcq7XwJCQ6vSY8ihSY_BDZTbWR8C3z88JIFwAIo74TVhABabzkwlkKacicU89H7emuxkA2sb81ppFUQIBMVehKtHmzwkYYzPi_IgibSGPmksIhy2J6QA8Wqs6NSU-uctJ8m5Am8Bog",
      condition: "全新含笔记",
      timeAgo: "5小时前",
      sellerName: "上岸学姐",
      sellerAvatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuDfLbP_e3Hv5i0dv1qd1TmTRlQRG7cxwwGuNp0vRVHO8maUeqi1F8-fMStDy7BtDBAyqHezVQ5Tri5UMKXdWyrZzvoCoPYq9rFwsfgF5BPI7TWROs9ugJb9SikXfPNwM8a-sLbOIUW5UZlLnyw4PWouv0fhCe2r0rQs66SOJSG6z_A5VeXiEVWBBpnpwSkiR1AXYYU3KqXFB6LwvDnGO14aFF_mdIxjGVmLx281ivt4uSHASAHnAcHaDPywRLMH4Prg9u0r3_-yCW8"
    },
    {
      id: "3",
      title: "九号平衡车校园代步神器",
      price: 850,
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuB4K0JPV_F7u9jH-fl7kmi_p4yGoaAL-WSa9b2-WLRcprXXfDSECDx2nz0jJxRFt3SGJFNg-xQkkc6s0CDEQiKUQpvGWEZdmN-ccxmAn4kLkGtFnEDsnKTjZfb6iI6x91rRdnXguyOC0ZwIl4yB7zZN0ctUsx8mljHOIuG8GFiLtVEZ7Ptj7nx0V6Kfss_WPcDvLEksQv4CNRjX_0KUmO4p2BpurPyQhwIJi1YSAplF4mmWhQk490rJZjT72CRbGwXsglNjCiJlUl0",
      condition: "八成新",
      timeAgo: "昨天",
      sellerName: "风之子",
      sellerAvatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuAPlS7TfS4b7wd_7inadWgoshzlH2faQxgE4lR964hLqhUdNXlMrNA05cTnZnDuJKfDuYzPSoLZoEEJBtSBlxSt3lASG88k2AtEiy6RFfMV7_HxKS-ruZjFqkw8C9Z1fyzWdk_fMS4Fcw1KilP9F1SX-bOklVI99w4BoRzX4P47qGEk5j9GnebUBmRxWTAMYqxc6i7v9DPqHZd9he8uDlVy5VG8UFxNpNKErARhYn5lz5z97Pan4zzO8snT7-3zn2FJwrKLF-QMhSU"
    },
    {
      id: "4",
      title: "索尼 WH-1000XM5 降噪耳机",
      price: 1699,
      image: "https://lh3.googleusercontent.com/aida-public/AB6AXuDno5LFpm6wyTOIWHPLzqxLtcO9wmU1EI0Od8ELx0MwzVA9bE4ettmEAEutmQSnUQbSZ3Sg2BuW4ITARwOWwR6IQKECc9I0WR6bZgW-EtOjY0rqTdLOQm7RPbAFVerZ-1mxaSMp8tUhWDUoJ1HD8lmaAewS2oShjEgiSR4x8R1QGctPG1gZNFa7HLNpEoZZUEla1ZAcwOHnBH19dG9GsCtseqjoz6UvS20UieoT67DcLKlPsDm3cAE5mUT9RZTIcafRNrA2cEQ4urg",
      condition: "仅拆封",
      timeAgo: "昨天",
      sellerName: "音乐人阿杰",
      sellerAvatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuCMxJ0u_9ZYbWcZChOp1AiPrlPu4sUWyG-8frA7cKsFmZM9YkCaQ_sM2vFF2FZw_ghXxhbg2eEM6ZDKgptk7kCaKT3wR8BcYBCmYiDcJjvuH54frfgapzmvDjzXh8jgSbUFcCosuh-uLZVLpIgdIh0KQm48MV-bxXy-ZmvEEzYl-U3pYJrPDbe--Exzr7BRpQlunigV8C-TCTGQ06Nq2PfeI0bq0iDh1J5SxWmY-HeOeT2XaynB-pL9Ex0mQaYHxhAU0H5TbGOBWLo"
    }
  ];

  return (
    <div className="flex flex-col w-full h-full">
      {/* Hero Section */}
      <section className="flex flex-col items-center text-center py-12 md:py-20 max-w-3xl mx-auto space-y-6 relative overflow-hidden rounded-2xl bg-primary/5 p-8 mb-16">
        <h1 className="font-display-xl text-[30px] font-bold text-on-surface relative z-10">让闲置物品在校园里重新流动</h1>
        <p className="font-body-lg text-[18px] text-on-surface-variant max-w-xl relative z-10">发布闲置、发现好物、联系同学，线下安全交易</p>
        <div className="flex flex-col sm:flex-row items-center gap-4 pt-4 w-full sm:w-auto relative z-10">
          <Link to="/publish" className="w-full sm:w-auto bg-primary text-on-primary font-label-md text-[14px] rounded-full px-8 py-3.5 hover:bg-surface-tint transition-colors shadow-soft text-center">
            立即发布
          </Link>
          <Link to="/category" className="w-full sm:w-auto bg-surface-container-lowest border border-primary text-primary font-label-md text-[14px] rounded-full px-8 py-3.5 hover:bg-surface-soft transition-colors text-center">
            浏览商品
          </Link>
        </div>
        <div className="absolute -top-10 -left-10 w-40 h-40 bg-primary/10 rounded-full blur-3xl"></div>
        <div className="absolute -bottom-10 -right-10 w-40 h-40 bg-secondary/10 rounded-full blur-3xl"></div>
      </section>

      {/* Search Area */}
      <section className="mb-16 max-w-3xl mx-auto relative z-10 w-full">
        <div className="bg-surface-container-lowest rounded-full p-2 flex items-center shadow-soft border border-hairline focus-within:border-primary transition-colors duration-300">
          <div className="bg-primary rounded-full w-12 h-12 flex items-center justify-center text-on-primary ml-1 shrink-0">
            <Search className="w-6 h-6" />
          </div>
          <input 
            type="text" 
            placeholder="搜索 '教材', '耳机', '自行车'..." 
            className="bg-transparent border-none outline-none w-full px-4 font-body-lg text-[18px] text-on-surface placeholder:text-muted focus:ring-0" 
          />
          <Link to="/category" className="bg-surface-container-low text-on-surface-variant px-4 py-2 rounded-full mr-2 hover:bg-surface-container-high transition-colors text-sm whitespace-nowrap">
            高级搜索
          </Link>
        </div>
      </section>

      {/* Categories */}
      <section className="mb-16">
        <div className="flex flex-wrap gap-4 justify-center">
          {categories.map((cat, idx) => (
            <Link 
              key={idx} 
              to="/category" 
              className="flex items-center gap-2 px-6 py-3 rounded-full bg-surface-container-lowest border border-hairline hover:border-primary hover:bg-primary/5 hover:text-primary text-on-surface-variant transition-all duration-300 shadow-sm"
            >
              {cat.icon}
              <span className="font-label-md text-[14px]">{cat.name}</span>
            </Link>
          ))}
        </div>
      </section>

      {/* Latest Products */}
      <section className="mb-20">
        <div className="flex items-center justify-between mb-8">
          <h2 className="font-display-lg text-[24px] font-semibold text-on-surface">最新发布</h2>
          <Link to="/category" className="font-label-md text-[14px] text-primary hover:underline flex items-center gap-1">
            查看全部 <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4 md:gap-card-gap">
          {latestProducts.map(product => (
            <ProductCard key={product.id} {...product} />
          ))}
        </div>
      </section>

      {/* Features */}
      <section className="bg-surface-container-lowest rounded-2xl p-8 border border-hairline shadow-sm mb-8">
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-8 divide-y md:divide-y-0 md:divide-x divide-hairline">
          {features.map((feature, idx) => (
            <div key={idx} className="flex flex-col items-center text-center px-4 pt-4 md:pt-0">
              <div className="w-12 h-12 bg-primary/10 rounded-full flex items-center justify-center text-primary mb-4">
                {feature.icon}
              </div>
              <h4 className="font-display-md text-[20px] font-semibold text-on-surface mb-2">{feature.title}</h4>
              <p className="font-body-sm text-[14px] text-on-surface-variant">{feature.desc}</p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
