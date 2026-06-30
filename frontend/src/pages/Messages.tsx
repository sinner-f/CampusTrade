import { Search, MoreVertical, Image as ImageIcon, Smile, MapPin, CheckCircle2 } from "lucide-react";

export default function Messages() {
  const conversations = [
    {
      id: "1",
      name: "李明轩",
      time: "10:42 AM",
      lastMessage: "好的，下午三点在图书馆南门见。",
      productTitle: "关于: 几乎全新的微积分教材",
      avatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuA-xFcuCl6i3RtIEkrb25G8VviUigXA1cyMnZARZ82pR98Qs-O0My-cS3Xrbp7xydmECsEQ1Y_RavvWmYoPUkQaSo5EXlUjpd8s7cl7iOFOi191rZ-gYLJUtqYnNHAtuAYSU9csNXFAL1rwHGrklRSXdPC_zn53riaZUIVD062w9MSjMMALW6HoLA_hRbk6PHvSLvEQzD-sq64Mq9I4gD886vXoxyVMprjAo_d6aG3deUpft0J2hTDaoWYLn2WBLoR4YL68kUfhiYA",
      unread: 0,
      active: true,
    },
    {
      id: "2",
      name: "王语嫣",
      time: "昨天",
      lastMessage: "这辆自行车还能再便宜点吗？",
      productTitle: "关于: 九成新捷安特山地车",
      avatar: "https://lh3.googleusercontent.com/aida-public/AB6AXuBTH4nSZ_mfqQyulg-Fsjb3H5vzzx9HS5ruYOc7v5feuaeCETrL_AwwRml7HHUovG3dCBY34HSGC1MeVKR12h5qTwoQcX-J6Rm5hDrWACEYtXhxjJfnCM_wOtYL1BGHiz_Tf2XgZZnSnDl490HM-KFnVLV3svZaPSmM-RB8C_pp2s2vvGpI8tBWVN-osLbGL4c8mYDwY_vDlsKTRH6DmGBaVlaenmdAHFLQaV4BwsgqZArko4VFE-Ht__ns0lzhn-elvwjUio7Hlfo",
      unread: 2,
      active: false,
    },
    {
      id: "3",
      name: "张伟",
      time: "周二",
      lastMessage: "东西我已经收到了，谢谢！",
      productTitle: "关于: 索尼降噪耳机",
      avatar: null,
      fallback: "耳",
      unread: 0,
      active: false,
    },
  ];

  return (
    <div className="flex h-[calc(100vh-160px)] gap-6 w-full max-w-[1200px] mx-auto">
      {/* Conversation List */}
      <aside className="w-1/3 min-w-[300px] bg-surface-container-lowest rounded-xl border border-hairline flex flex-col shadow-soft overflow-hidden">
        <div className="p-4 border-b border-hairline bg-surface-soft shrink-0">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-outline w-4 h-4" />
            <input
              type="text"
              placeholder="搜索联系人或聊天记录"
              className="w-full bg-surface-container-lowest border border-outline-variant rounded-full pl-10 pr-4 py-2 text-[14px] font-body-sm focus:outline-none focus:border-primary transition-colors"
            />
          </div>
        </div>
        
        <div className="overflow-y-auto custom-scrollbar flex-1 bg-surface-container-lowest">
          {conversations.map((chat) => (
            <div
              key={chat.id}
              className={`p-4 border-b border-hairline cursor-pointer flex items-start gap-3 transition-colors ${
                chat.active ? "bg-surface-container-low" : "hover:bg-surface-soft"
              }`}
            >
              <div className="relative shrink-0 w-12 h-12">
                {chat.avatar ? (
                  <img
                    src={chat.avatar}
                    alt={chat.name}
                    className="w-12 h-12 rounded-lg object-cover border border-hairline"
                  />
                ) : (
                  <div className="w-12 h-12 rounded-lg bg-surface-dim flex items-center justify-center text-on-surface-variant font-display-md">
                    {chat.fallback}
                  </div>
                )}
                {chat.active && (
                  <span className="absolute -bottom-1 -right-1 w-4 h-4 bg-success-green border-2 border-surface-container-lowest rounded-full"></span>
                )}
                {chat.unread > 0 && (
                  <div className="absolute -top-2 -right-2 bg-error text-on-error font-label-sm text-[10px] w-5 h-5 flex items-center justify-center rounded-full border-2 border-surface-container-lowest">
                    {chat.unread}
                  </div>
                )}
              </div>
              
              <div className="flex-1 min-w-0">
                <div className="flex justify-between items-center mb-1">
                  <span className="font-label-md text-[14px] text-on-surface truncate">
                    {chat.name}
                  </span>
                  <span className="text-label-sm text-[12px] text-outline">
                    {chat.time}
                  </span>
                </div>
                <p className={`text-[14px] truncate ${chat.unread > 0 ? "font-semibold text-on-surface" : "text-on-surface-variant"}`}>
                  {chat.lastMessage}
                </p>
                <p className={`text-[12px] mt-1 truncate ${chat.active ? "text-primary" : "text-outline"}`}>
                  {chat.productTitle}
                </p>
              </div>
            </div>
          ))}
        </div>
      </aside>

      {/* Chat Window */}
      <section className="flex-1 bg-surface-container-lowest rounded-xl border border-hairline flex flex-col shadow-soft relative overflow-hidden">
        {/* Chat Header */}
        <div className="p-4 border-b border-hairline flex items-center justify-between bg-surface-soft shrink-0">
          <div className="flex items-center gap-3">
            <span className="font-display-md text-[20px] text-on-surface">李明轩</span>
            <span className="bg-surface-dim text-on-surface-variant font-label-sm text-[12px] px-2 py-0.5 rounded-full flex items-center gap-1">
              <CheckCircle2 className="w-3.5 h-3.5" />
              已认证学生
            </span>
          </div>
          <button className="text-outline hover:text-primary transition-colors">
            <MoreVertical className="w-5 h-5" />
          </button>
        </div>

        {/* Product Info Banner */}
        <div className="p-3 bg-surface-bright border-b border-hairline flex items-center gap-4 shrink-0 hover:bg-surface-container-low transition-colors cursor-pointer">
          <img
            src="https://lh3.googleusercontent.com/aida-public/AB6AXuA-xFcuCl6i3RtIEkrb25G8VviUigXA1cyMnZARZ82pR98Qs-O0My-cS3Xrbp7xydmECsEQ1Y_RavvWmYoPUkQaSo5EXlUjpd8s7cl7iOFOi191rZ-gYLJUtqYnNHAtuAYSU9csNXFAL1rwHGrklRSXdPC_zn53riaZUIVD062w9MSjMMALW6HoLA_hRbk6PHvSLvEQzD-sq64Mq9I4gD886vXoxyVMprjAo_d6aG3deUpft0J2hTDaoWYLn2WBLoR4YL68kUfhiYA"
            alt="Product"
            className="w-14 h-14 rounded-lg object-cover border border-hairline"
          />
          <div className="flex-1">
            <h3 className="font-label-md text-[14px] text-on-surface">几乎全新的微积分教材</h3>
            <p className="font-price-display text-[16px] text-primary">¥ 35.00</p>
          </div>
          <button className="bg-surface-container-lowest border border-outline-variant text-on-surface-variant font-label-sm text-[12px] px-3 py-1.5 rounded-full hover:bg-surface-container-low transition-colors">
            查看详情
          </button>
        </div>

        {/* Message Area */}
        <div className="flex-1 overflow-y-auto p-6 space-y-6 custom-scrollbar bg-surface-container-lowest">
          <div className="text-center">
            <span className="text-[12px] font-semibold text-outline bg-surface-container px-3 py-1 rounded-full">今天 09:30 AM</span>
          </div>
          
          {/* Message (Other) */}
          <div className="flex items-end gap-2">
            <img
              src="https://lh3.googleusercontent.com/aida-public/AB6AXuDvHRkpK30_lKVB3YGqH7D1SWDnY4ijg-DHkllFTVurxEBDwAKFk_coQKANyuGmd7cG9lOd9wkZW9cUnMHilhWiR1Ars8tRqbBu7kSTnyRoC_H8TKn4ZGYWXBbDXcqQ2m0acvCdPTWBbO7qWm_3wMDVB_DYbpLFcK4fMHyj1YADpd5lbEPbbof_40pJ30fqlE1KUqhf8dPDbZ9ja3zRYMP-DFF67mf3tfrORqZdg7UkhMdLlf-DRVnzKSUHEWtB-g0iOkFKxYFbiRc"
              alt="Avatar"
              className="w-8 h-8 rounded-full object-cover shrink-0"
            />
            <div className="bg-surface-container-low text-on-surface font-body-md text-[16px] px-4 py-3 rounded-2xl rounded-bl-sm max-w-[70%]">
              你好！请问这本微积分教材还在吗？我这学期刚好需要。
            </div>
          </div>

          {/* Message (Self) */}
          <div className="flex items-end justify-end gap-2">
            <div className="bg-primary text-on-primary font-body-md text-[16px] px-4 py-3 rounded-2xl rounded-br-sm max-w-[70%] shadow-sm">
              你好！还在的，书基本是全新的，没做过笔记。
            </div>
          </div>

          {/* Message (Other) */}
          <div className="flex items-end gap-2">
            <img
              src="https://lh3.googleusercontent.com/aida-public/AB6AXuDvHRkpK30_lKVB3YGqH7D1SWDnY4ijg-DHkllFTVurxEBDwAKFk_coQKANyuGmd7cG9lOd9wkZW9cUnMHilhWiR1Ars8tRqbBu7kSTnyRoC_H8TKn4ZGYWXBbDXcqQ2m0acvCdPTWBbO7qWm_3wMDVB_DYbpLFcK4fMHyj1YADpd5lbEPbbof_40pJ30fqlE1KUqhf8dPDbZ9ja3zRYMP-DFF67mf3tfrORqZdg7UkhMdLlf-DRVnzKSUHEWtB-g0iOkFKxYFbiRc"
              alt="Avatar"
              className="w-8 h-8 rounded-full object-cover shrink-0"
            />
            <div className="bg-surface-container-low text-on-surface font-body-md text-[16px] px-4 py-3 rounded-2xl rounded-bl-sm max-w-[70%]">
              太好了。我能在学校里当面交易吗？这样比较方便。
            </div>
          </div>

          {/* Message (Self) */}
          <div className="flex items-end justify-end gap-2">
            <div className="bg-primary text-on-primary font-body-md text-[16px] px-4 py-3 rounded-2xl rounded-br-sm max-w-[70%] shadow-sm">
              当然可以。今天下午你有空吗？
            </div>
          </div>

          <div className="text-center">
            <span className="text-[12px] font-semibold text-outline bg-surface-container px-3 py-1 rounded-full">10:42 AM</span>
          </div>

          {/* Message (Other) */}
          <div className="flex items-end gap-2">
            <img
              src="https://lh3.googleusercontent.com/aida-public/AB6AXuDvHRkpK30_lKVB3YGqH7D1SWDnY4ijg-DHkllFTVurxEBDwAKFk_coQKANyuGmd7cG9lOd9wkZW9cUnMHilhWiR1Ars8tRqbBu7kSTnyRoC_H8TKn4ZGYWXBbDXcqQ2m0acvCdPTWBbO7qWm_3wMDVB_DYbpLFcK4fMHyj1YADpd5lbEPbbof_40pJ30fqlE1KUqhf8dPDbZ9ja3zRYMP-DFF67mf3tfrORqZdg7UkhMdLlf-DRVnzKSUHEWtB-g0iOkFKxYFbiRc"
              alt="Avatar"
              className="w-8 h-8 rounded-full object-cover shrink-0"
            />
            <div className="bg-surface-container-low text-on-surface font-body-md text-[16px] px-4 py-3 rounded-2xl rounded-bl-sm max-w-[70%]">
              好的，下午三点在图书馆南门见。
            </div>
          </div>
        </div>

        {/* Input Area */}
        <div className="p-4 bg-surface-soft border-t border-hairline shrink-0">
          <div className="flex items-center gap-2 mb-2">
            <button className="text-outline hover:text-primary transition-colors p-2 rounded-full hover:bg-surface-container-low">
              <ImageIcon className="w-5 h-5" />
            </button>
            <button className="text-outline hover:text-primary transition-colors p-2 rounded-full hover:bg-surface-container-low">
              <Smile className="w-5 h-5" />
            </button>
            <button className="text-outline hover:text-primary transition-colors p-2 rounded-full hover:bg-surface-container-low">
              <MapPin className="w-5 h-5" />
            </button>
          </div>
          <div className="flex items-end gap-3">
            <textarea
              className="w-full bg-surface-container-lowest border border-outline-variant rounded-xl p-3 text-[16px] focus:outline-none focus:border-primary transition-colors resize-none h-12 custom-scrollbar"
              placeholder="输入消息..."
            ></textarea>
            <button className="bg-primary text-on-primary font-label-md text-[14px] px-6 py-3 rounded-full hover:opacity-90 transition-opacity flex items-center justify-center shrink-0">
              发送
            </button>
          </div>
        </div>
      </section>
    </div>
  );
}
