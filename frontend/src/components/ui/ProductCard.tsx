import { Heart, BadgeCheck } from "lucide-react";
import { Link } from "react-router-dom";

interface ProductCardProps {
  key?: string;
  id: string;
  title: string;
  price: number;
  image: string;
  condition: string;
  timeAgo: string;
  sellerName: string;
  sellerAvatar: string;
  isVerified?: boolean;
}

export function ProductCard({
  id,
  title,
  price,
  image,
  condition,
  timeAgo,
  sellerName,
  sellerAvatar,
  isVerified = true
}: ProductCardProps) {
  return (
    <Link to={`/products/${id}`} className="block">
      <article className="bg-surface-container-lowest rounded-xl overflow-hidden border border-hairline hover:shadow-soft transition-shadow duration-300 group cursor-pointer flex flex-col h-full relative">
        <button 
          className="absolute top-3 right-3 z-10 w-8 h-8 bg-surface-container-lowest/80 backdrop-blur-sm rounded-full flex items-center justify-center text-on-surface-variant hover:text-error hover:bg-surface-container-lowest transition-colors shadow-sm hidden group-hover:flex"
          onClick={(e) => { e.preventDefault(); /* toggle favorite */ }}
        >
          <Heart className="w-[18px] h-[18px]" />
        </button>
        <div className="relative w-full aspect-[4/3] bg-surface-container">
          <img 
            src={image} 
            alt={title} 
            className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" 
          />
        </div>
        <div className="p-4 flex flex-col flex-grow">
          <div className="flex items-center justify-between mb-2">
            <span className="bg-primary/10 text-primary px-2 py-0.5 rounded text-[11px] font-semibold leading-tight">
              {condition}
            </span>
            <span className="text-xs text-muted">{timeAgo}</span>
          </div>
          <h3 className="font-body-md text-[16px] font-semibold text-on-surface line-clamp-2 mb-2 group-hover:text-primary transition-colors">
            {title}
          </h3>
          <div className="mt-auto flex items-end justify-between pt-2">
            <span className="font-price-display text-[22px] text-primary font-bold">
              ¥{price.toLocaleString()}
            </span>
            <div className="relative flex items-center gap-1.5" title="Verified Student">
              <img 
                src={sellerAvatar} 
                alt={sellerName} 
                className="w-5 h-5 rounded-full object-cover" 
              />
              <span className="font-label-sm text-[11px] text-on-surface-variant">
                {sellerName}
              </span>
              {isVerified && (
                <div className="absolute -bottom-1 -right-1 w-2.5 h-2.5 bg-success-green rounded-full border border-surface-container-lowest flex items-center justify-center">
                  {/* Small visual indicator for verified */}
                </div>
              )}
            </div>
          </div>
        </div>
      </article>
    </Link>
  );
}
