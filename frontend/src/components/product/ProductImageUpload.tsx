import { ChangeEvent, useRef, useState } from 'react';
import { ImagePlus, Loader2, X } from 'lucide-react';
import * as fileApi from '@/api/fileApi';

interface ProductImageUploadProps {
  value: string[];
  onChange: (urls: string[]) => void;
  max?: number;
}

export function ProductImageUpload({ value, onChange, max = 6 }: ProductImageUploadProps) {
  const inputRef = useRef<HTMLInputElement>(null);
  const [progress, setProgress] = useState<number | null>(null);
  const [error, setError] = useState('');

  async function handleFiles(event: ChangeEvent<HTMLInputElement>) {
    const files = Array.from(event.currentTarget.files ?? []) as File[];
    event.target.value = '';
    setError('');
    for (const file of files.slice(0, Math.max(0, max - value.length))) {
      try {
        setProgress(1);
        const response = await fileApi.uploadImage(file, 'product', setProgress);
        onChange([...value, response.data.data.url]);
      } catch (err) {
        setError(err instanceof Error ? err.message : '上传失败');
      } finally {
        setProgress(null);
      }
    }
  }

  function remove(url: string) {
    onChange(value.filter((item) => item !== url));
  }

  return (
    <div>
      <div className="grid grid-cols-3 sm:grid-cols-4 md:grid-cols-6 gap-4">
        {value.map((url) => (
          <div key={url} className="relative aspect-square rounded-lg overflow-hidden border border-hairline group bg-surface-container">
            <img src={url} alt="商品图片" className="w-full h-full object-cover" />
            <button
              type="button"
              onClick={() => remove(url)}
              className="absolute top-1 right-1 bg-surface-container-highest/80 rounded-full p-1 opacity-0 group-hover:opacity-100 transition-opacity"
              aria-label="删除图片"
              title="删除图片"
            >
              <X className="w-4 h-4 text-on-surface" />
            </button>
          </div>
        ))}
        {value.length < max && (
          <button
            type="button"
            onClick={() => inputRef.current?.click()}
            className="aspect-square rounded-lg border-2 border-dashed border-outline-variant flex flex-col items-center justify-center gap-2 hover:border-primary hover:bg-surface-bright transition-colors"
          >
            {progress === null ? <ImagePlus className="text-muted w-8 h-8" /> : <Loader2 className="text-primary w-8 h-8 animate-spin" />}
            <span className="font-body-sm text-muted">{progress === null ? '上传图片' : `${progress}%`}</span>
          </button>
        )}
      </div>
      <input ref={inputRef} type="file" accept="image/jpeg,image/png,image/webp" multiple className="hidden" onChange={handleFiles} />
      {error && <p className="mt-2 text-sm text-error">{error}</p>}
    </div>
  );
}
