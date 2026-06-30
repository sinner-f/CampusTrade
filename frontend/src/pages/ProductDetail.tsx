import { ChevronRight, Tag, MapPin, Clock, Eye, Check, Heart, MessageCircle } from "lucide-react";
import { Link, useParams } from "react-router-dom";

export default function ProductDetail() {
  const { id } = useParams();

  // Placeholder data for the requested UI
  const product = {
    title: "闲置 MacBook Pro 2021 14寸 M1 Pro 16G 512G",
    price: 7200,
    originalPrice: 14999,
    category: "数码产品",
    condition: "9成新",
    status: "在售",
    location: "计算机学院A楼 / 快递",
    timeAgo: "2小时前",
    views: 128,
    mainImage: "https://lh3.googleusercontent.com/aida-public/AB6AXuB1-LQlgxMQ4PvVRKO_rDNMrMGxk2hub8qb5gGSWnQomrGI_RJvjXdHSkDq2tt0QXtRZv1KPib8HGh1TRWORsN_w3-tHnBEii5lL0YibFOQFJ38ejkqVsFRL_KcR3REONXowsuwVVxISQ1bC1Eiz4tAmvWQ2sT4w7IqIkN8C1203xPFDQQWEUWBIgmx5SkitjJ1mm2zd9losSVJ398EFpS23BF5Ye4obNN6QOOzoXlfl9m0fk_5WRJorVi-8NaKzsDQOpVjt4UE6yc",
    gallery: [
      "https://lh3.googleusercontent.com/aida-public/AB6AXuBOR_OEFRk_UYiYH8TpoVkLtAPhTnIcoNUzbiU-SWWNgxdW61ZULDWL7xwuZr1wbEDJ0OSwLoetiQgZH8gQQ5_hO99pTLYOIKRFcnArUSQYjh6R0q6iWSe56nfdr5PMwBtYd_NsyaDnBl87okgM9wGyVGa_ezSKrz6uRCct1P4aI57ZzBr2qVOtiNU4QsjKh8QyC78UN1V7Mm-R8Jn0gJsnlBN_0dOITPK0hzd0H0tI6PpJzJ0DETC0gs3cL_wzohMiyYjr97k9mw8",
      "https://lh3.googleusercontent.com/aida-public/AB6AXuCgXbSFzYNq8njdeWu7VOOEMpjdEXYkM8MvjSqDQKwchp-x1wLiki8WybVPvwp_np9geA6eTsoorZ61QBVqjjV4_MTCwM59nthanNj_iE4UiOwjjxMgRgyT9FCulkMwitxe-x0wPG1HbtHnIBfk80ejMXxwd_mmvCQOTGdY6RicPndvbVXtbfIqj12cJhQU_qvYBxZcTpMKmA3ELkqFp8hrRWwaDXTK5z2ozSuzGo4XLsz2JRDgRHqR5ylachCGLNp92MoeWjAKYj8",
      "https://lh3.googleusercontent.com/aida-public/AB6AXuBME3UAXWWmSVtNvaglvM0aoBfZEidx1CeLqvB4f3BG8_A4n4mgkrOwmPPRARqyTvGKAUCpTuTABQ_sR_XpxmCtJaj3XcH7EAMz_d_Syr63eWleCKyyUi7A3tow9xW48c2l86QNAe1TwOK2ClRBiMtF60oTbRuW9X0EugE-URR2RjMUuRlQMhCTKDzrgqhl1YxQ450F_47o28YGS8kHWs7bXdvv2CwRBeH-gphNGXw8TV8ZHAv_pZzyCB2xG0HTp16RAVkO46zTDDU"
    ],
    seller: {
      name: "AlexChen_CS",
      avatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuAvKXxsWupnlPI8cDEoIyX_-eNpQAqycrDptogE8PoyQHbvM74bwzg_wB7s3yHTKw_E6nz7NlabyB2et7n2KioTzhC3o9XYzKs0OhREP3XoflvzNxAc4VNU43RSZCJoZZl-4V9g3hXkAf3Biz_pzuqOIqdneCPw0269aDO0Wj4PiEmCNe42jwLYw77puXUVIv2fhrlQO9l5lKhkscUp-JPLH-EzI2CMYGf6G9_Ot2E3sWh2dJ_RJ3a2aT6SGyK1WbMkO_12RGs849Q",
      isVerified: true
    },
    description: `马上毕业了，出一台自用的 MacBook Pro 14寸 2021款。\n配置：M1 Pro 芯片，16GB 统一内存，512GB 固态硬盘，深空灰色。\n成色极佳，平时一直贴膜戴壳使用，屏幕完美无划痕无涂层脱落，机身无磕碰无暗病。电池健康度 92%，续航依然坚挺。\n配件齐全，带原装充电器和线，包装盒还在（如果需要的话可以一并给你）。\n优先同校面交（当面验机），也可以走闲鱼发顺丰到付。大件物品售出非质量问题不退不换，唐突记者勿扰，诚心要的同学可以小刀。`,
    descImage: "https://lh3.googleusercontent.com/aida-public/AB6AXuBrz8HV3KROc-EV_xwKSccPj-V2grjpbc06Av4_QXv16rCHQqQEUrHfRUUdFhVW22BVPcBLfpgPtyaq-bFccRMt7cSojz6r8eDt5J_80YYpwD2EeX3cZ81djUJgm5VukKLGMcUlWvvpjqT9qA1q7JAYdHPm_KENPuAi3kdxhu_fFvOINtP0V5Jo2VmR5UMEHUShOALeJhtuLUUVotuHMzD1sSD6lGtmCjpoC4MZDLkdTpFGDZRqKlWx7B0MFhqWSkYVX39gj4psqQA"
  };

  return (
    <div className="w-full">
      {/* Breadcrumb */}
      <nav className="flex items-center gap-2 text-on-surface-variant font-body-sm text-[14px] mb-6">
        <Link to="/" className="hover:text-primary transition-colors">首页</Link>
        <ChevronRight className="w-4 h-4" />
        <Link to="/category" className="hover:text-primary transition-colors">{product.category}</Link>
        <ChevronRight className="w-4 h-4" />
        <span className="text-on-surface font-semibold truncate">{product.title}</span>
      </nav>

      {/* Product Grid Layout */}
      <div className="grid grid-cols-1 md:grid-cols-12 gap-gutter-desktop mb-16">
        {/* Left: Image Gallery */}
        <div className="md:col-span-7 flex flex-col gap-4">
          <div className="w-full aspect-[4/3] rounded-xl overflow-hidden bg-surface-container relative">
            <img src={product.mainImage} alt={product.title} className="w-full h-full object-cover" />
          </div>
          <div className="grid grid-cols-3 gap-4">
            {product.gallery.map((img, idx) => (
              <div key={idx} className="aspect-square rounded-lg overflow-hidden bg-surface-container border border-hairline hover:border-primary transition-colors cursor-pointer relative">
                <img src={img} alt="" className="w-full h-full object-cover" />
                {idx === 2 && (
                   <div className="absolute inset-0 bg-black/40 flex items-center justify-center">
                     <span className="text-white font-label-md text-[14px]">+2 更多</span>
                   </div>
                )}
              </div>
            ))}
          </div>
        </div>

        {/* Right: Info Panel */}
        <div className="md:col-span-5 flex flex-col">
          <div className="bg-surface-container-lowest rounded-xl p-8 shadow-soft h-full flex flex-col">
            <div className="flex flex-wrap items-center gap-2 mb-4">
              <span className="bg-primary/10 text-primary px-3 py-1 rounded-full font-label-sm text-[12px]">{product.category}</span>
              <span className="bg-surface-container-high text-on-surface-variant px-3 py-1 rounded-full font-label-sm text-[12px]">{product.condition}</span>
              <span className="bg-success-green/10 text-success-green px-3 py-1 rounded-full font-label-sm text-[12px] flex items-center gap-1">
                <Tag className="w-3.5 h-3.5" /> 在售
              </span>
            </div>
            
            <h1 className="font-display-lg text-[24px] text-on-surface mb-2 leading-tight">{product.title}</h1>
            
            <div className="flex items-baseline gap-2 mb-6">
              <span className="font-price-display text-[22px] text-primary">¥{product.price.toLocaleString()}</span>
              <span className="text-on-surface-variant line-through font-body-sm text-[14px]">原价 ¥{product.originalPrice.toLocaleString()}</span>
            </div>
            
            <div className="flex flex-col gap-3 mb-8 text-on-surface-variant font-body-sm text-[14px] pb-6 border-b border-hairline">
              <div className="flex items-center gap-2"><MapPin className="w-4 h-4" /> <span>交易地点: {product.location}</span></div>
              <div className="flex items-center gap-2"><Clock className="w-4 h-4" /> <span>发布时间: {product.timeAgo}</span></div>
              <div className="flex items-center gap-2"><Eye className="w-4 h-4" /> <span>浏览次数: {product.views}次</span></div>
            </div>

            {/* Seller Card */}
            <div className="flex items-center justify-between p-4 bg-surface-soft rounded-lg mb-8 border border-hairline cursor-pointer hover:bg-surface-container-low transition-colors">
              <div className="flex items-center gap-3">
                <div className="relative w-12 h-12">
                  <img src={product.seller.avatar} alt={product.seller.name} className="w-full h-full rounded-full object-cover" />
                  {product.seller.isVerified && (
                    <div className="absolute -bottom-1 -right-1 bg-success-green rounded-full p-0.5 border-2 border-surface-container-lowest text-white">
                      <Check className="w-3 h-3" />
                    </div>
                  )}
                </div>
                <div>
                  <div className="font-label-md text-[14px] text-on-surface">{product.seller.name}</div>
                  <div className="flex items-center gap-1 text-tertiary-container font-label-sm text-[12px] mt-0.5">
                    {/* Simplified icon for super seller */}
                    <span className="font-medium">Super Seller (信誉极好)</span>
                  </div>
                </div>
              </div>
              <ChevronRight className="w-5 h-5 text-primary" />
            </div>

            {/* Actions */}
            <div className="mt-auto flex flex-col xl:flex-row gap-4">
              <button className="flex-1 bg-surface-container-lowest border border-hairline text-on-surface-variant hover:text-primary hover:border-primary font-label-md text-[14px] py-3 rounded-full flex items-center justify-center gap-2 transition-all">
                <Heart className="w-5 h-5" /> 收藏商品
              </button>
              <Link to="/messages" className="flex-[2] bg-primary text-on-primary font-label-md text-[14px] py-3 rounded-full flex items-center justify-center gap-2 hover:bg-surface-tint transition-all shadow-md">
                <MessageCircle className="w-5 h-5" /> 联系卖家
              </Link>
            </div>
          </div>
        </div>
      </div>

      {/* Description Section */}
      <div className="mb-16">
        <h2 className="font-display-md text-[20px] text-on-surface mb-6 border-b border-hairline pb-4">商品详情</h2>
        <div className="bg-surface-container-lowest p-8 rounded-xl border border-hairline prose max-w-none text-on-surface-variant font-body-md text-[16px] leading-relaxed">
          {product.description.split('\n').map((para, idx) => (
            <p key={idx} className="mb-2">{para}</p>
          ))}
          <div className="mt-6">
            <img src={product.descImage} alt="Details" className="rounded-lg w-full max-w-2xl" />
          </div>
        </div>
      </div>
    </div>
  );
}
