import { X, ImagePlus, ChevronDown, Sparkles } from "lucide-react";

export default function Publish() {
  return (
    <div className="max-w-3xl mx-auto w-full">
      <div className="mb-8">
        <h1 className="font-display-lg text-[24px] text-on-surface mb-2">发布商品</h1>
        <p className="font-body-md text-[16px] text-on-surface-variant">填写商品信息，让更多同学看到你的闲置好物。</p>
      </div>
      
      <form className="bg-surface-container-lowest rounded-xl p-6 md:p-8 border border-hairline shadow-soft flex flex-col gap-8">
        
        {/* Image Upload */}
        <div>
          <label className="block font-label-md text-[14px] text-on-surface mb-3">
            商品图片 <span className="text-muted font-body-sm font-normal ml-2">最多可上传 6 张，建议比例 1:1</span>
          </label>
          <div className="grid grid-cols-3 sm:grid-cols-4 md:grid-cols-6 gap-4">
            {/* Uploaded Image 1 */}
            <div className="relative aspect-square rounded-lg overflow-hidden border border-hairline group">
              <img src="https://lh3.googleusercontent.com/aida-public/AB6AXuBlS7tBMGVsUfpwOs6_xjqCWkBl86bclKScGD1PTbh4ArbQsJvfto99gTHP3k4aEYPjKoJVjvOvV2RDa6wXr5Or5ODXgKtX1fHSGYvFZkzcgqtHnFfM5DCDEtVJED-9tJhJgdl2RIFkzExKcSDwFFFZDUnp89btVq7Cjxbn4d3KFULL1AB-Haz7KJvCY--6E4WxOxHuzINlMMyoYH_sfMG78Uj_zJld28VfyUaNPMs6fBs_TQC5JAxez1lxYjgsBD6Jufa1aQyX0lY" className="w-full h-full object-cover" alt="uploaded 1" />
              <button type="button" className="absolute top-1 right-1 bg-surface-container-highest/80 rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
                <X className="w-4 h-4 text-on-surface" />
              </button>
            </div>
            {/* Uploaded Image 2 */}
            <div className="relative aspect-square rounded-lg overflow-hidden border border-hairline group">
              <img src="https://lh3.googleusercontent.com/aida-public/AB6AXuCJhOu1XbpEbJVXGqltU8yi6Cmg2KX7Yml3DyuQ0S-mjdLeSSrRkS9ziwfRUohW58m0eALe6JejIO8-gudOV_BZ2dGXqPD8g8n6ROw5y5PR9G3UJ8evKLEpMftOW668MFFYIUcitt4cYcL06L8O1m27UNknKDAM-nmIPgLo4TNeT8ESTlvWsWMf6ay4GdBPwthuxq7y2bo5wct9cIcFyvGVlxbr3uhu9YX9yCsfY77abNn-E9Lprc7Z5PETJj9XbK8sm3cl6bQun9Q" className="w-full h-full object-cover" alt="uploaded 2" />
              <button type="button" className="absolute top-1 right-1 bg-surface-container-highest/80 rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
                <X className="w-4 h-4 text-on-surface" />
              </button>
            </div>
            {/* Upload Button */}
            <div className="aspect-square rounded-lg border-2 border-dashed border-outline-variant flex flex-col items-center justify-center gap-2 cursor-pointer hover:border-primary hover:bg-surface-bright transition-colors">
              <ImagePlus className="text-muted w-8 h-8" />
              <span className="font-body-sm text-muted">上传图片</span>
            </div>
          </div>
        </div>

        {/* Basic Info */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div className="md:col-span-2">
            <label className="block font-label-md text-[14px] text-on-surface mb-2">商品标题</label>
            <input type="text" className="w-full bg-surface rounded-lg border border-hairline p-3 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors" placeholder="例如：几乎全新的苹果妙控鼠标 2 代" />
          </div>
          <div>
            <label className="block font-label-md text-[14px] text-on-surface mb-2">商品分类</label>
            <div className="relative">
              <select className="w-full bg-surface rounded-lg border border-hairline p-3 pr-10 font-body-md appearance-none focus:border-primary focus:ring-0 outline-none transition-colors text-on-surface-variant">
                <option value="" disabled selected>选择分类</option>
                <option value="electronics">数码电子</option>
                <option value="books">书籍资料</option>
              </select>
              <ChevronDown className="absolute right-3 top-1/2 -translate-y-1/2 text-muted pointer-events-none w-5 h-5" />
            </div>
          </div>
          <div>
            <label className="block font-label-md text-[14px] text-on-surface mb-2">新旧程度</label>
            <div className="relative">
              <select className="w-full bg-surface rounded-lg border border-hairline p-3 pr-10 font-body-md appearance-none focus:border-primary focus:ring-0 outline-none transition-colors text-on-surface-variant">
                <option value="" disabled selected>选择成色</option>
                <option value="new">全新</option>
                <option value="99">99新 (仅拆封)</option>
              </select>
              <ChevronDown className="absolute right-3 top-1/2 -translate-y-1/2 text-muted pointer-events-none w-5 h-5" />
            </div>
          </div>
          <div className="md:col-span-2">
            <label className="block font-label-md text-[14px] text-on-surface mb-2">价格 (￥)</label>
            <div className="relative w-full md:w-1/2">
              <input type="number" className="w-full bg-surface rounded-lg border border-hairline p-3 pl-8 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors" placeholder="0.00" />
              <span className="absolute left-3 top-1/2 -translate-y-1/2 text-on-surface-variant font-body-md">￥</span>
            </div>
          </div>
        </div>

        {/* AI Description */}
        <div className="border border-hairline rounded-lg p-5 bg-surface">
          <label className="block font-label-md text-[14px] text-on-surface mb-3">AI 辅助生成商品描述</label>
          <div className="flex flex-col gap-4">
            <div className="flex flex-col md:flex-row gap-3">
              <input type="text" className="flex-grow bg-surface-container-lowest rounded-lg border border-hairline p-3 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors" placeholder="输入关键词（如：妙控鼠标、95新、带包装、换新出售）" />
              <button type="button" className="flex items-center justify-center gap-2 px-6 py-2 bg-primary text-on-primary rounded-lg font-label-md text-[14px] hover:opacity-90 transition-opacity whitespace-nowrap">
                <Sparkles className="w-4 h-4" /> 生成描述
              </button>
            </div>
            <div className="bg-surface-container-lowest rounded-lg border border-hairline p-4 min-h-[100px] text-body-md text-on-surface-variant flex items-center justify-center">
              <span className="text-muted">生成的描述将显示在这里...</span>
            </div>
            <button type="button" className="self-end px-4 py-2 border border-primary text-primary rounded-full font-label-md text-[14px] hover:bg-surface-bright transition-colors">
              应用到详细描述
            </button>
          </div>
        </div>

        {/* Detailed Description */}
        <div>
          <div className="flex items-center justify-between mb-2">
            <label className="block font-label-md text-[14px] text-on-surface">详细描述</label>
            <span className="font-body-sm text-[12px] text-muted">可直接编辑</span>
          </div>
          <textarea rows={6} className="w-full bg-surface rounded-lg border border-hairline p-3 font-body-md focus:border-primary focus:ring-0 outline-none transition-colors resize-y" placeholder="描述商品的购买时间、使用情况、转手原因等详细信息..." />
        </div>

        {/* Form Actions */}
        <div className="flex items-center justify-end gap-4 pt-4 border-t border-hairline mt-4">
          <button type="button" className="px-6 py-2 border border-hairline bg-surface-container-lowest text-on-surface rounded-full font-label-md text-[14px] hover:bg-surface-container transition-colors">
            保存草稿
          </button>
          <button type="button" className="px-8 py-2 bg-primary text-on-primary rounded-full font-label-md text-[14px] hover:opacity-90 transition-opacity shadow-sm">
            发布商品
          </button>
        </div>
      </form>
    </div>
  );
}
