export type ProductStatus =
  | 'ON_SALE'
  | 'PENDING_REVIEW'
  | 'REJECTED'
  | 'OFF_SHELF'
  | 'SOLD';

export type ProductCondition = 'NEW' | 'LIKE_NEW' | 'GOOD' | 'NORMAL';

export type ProductSort = 'NEWEST' | 'PRICE_ASC' | 'PRICE_DESC';

export interface SellerSummary {
  id: number;
  nickname: string;
  avatar?: string;
  role?: string;
}

export interface Category {
  id: number;
  name: string;
  code: string;
  sortOrder: number;
}

export interface ProductListItem {
  id: number;
  sellerId: number;
  title: string;
  price: number;
  categoryCode: string;
  categoryName: string;
  condition: ProductCondition;
  status: ProductStatus;
  coverImage?: string;
  seller?: SellerSummary;
  createdAt?: string;
}

export interface Product {
  id: number;
  sellerId: number;
  title: string;
  description: string;
  price: number;
  categoryCode: string;
  categoryName: string;
  condition: ProductCondition;
  status: ProductStatus;
  auditResult?: string;
  auditReason?: string;
  viewCount: number;
  favoriteCount: number;
  seller?: SellerSummary;
  images: string[];
  createdAt?: string;
  updatedAt?: string;
}

export interface ProductFormValue {
  title: string;
  description: string;
  price: number | '';
  categoryCode: string;
  condition: ProductCondition | '';
  imageUrls: string[];
}

export interface ProductCreateRequest {
  title: string;
  description: string;
  price: number;
  categoryCode: string;
  condition: ProductCondition;
  imageUrls: string[];
}

export interface ProductCreateResponse {
  productId: number;
  status: ProductStatus;
  auditResult: string;
  auditReason: string;
}

export interface ProductQuery {
  keyword?: string;
  categoryCode?: string;
  minPrice?: number;
  maxPrice?: number;
  sort?: ProductSort;
  status?: ProductStatus;
  sellerId?: number;
}
