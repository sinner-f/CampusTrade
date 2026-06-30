export type ProductStatus =
  | 'DRAFT'
  | 'PENDING_REVIEW'
  | 'ON_SALE'
  | 'OFF_SHELF'
  | 'SOLD'
  | 'REJECTED';

export type ProductCondition =
  | 'NEW'
  | 'LIKE_NEW'
  | 'GOOD'
  | 'FAIR'
  | 'POOR';

export interface Product {
  id: number;
  userId: number;
  categoryId: number;
  title: string;
  description: string;
  price: number;
  originalPrice: number;
  condition: ProductCondition;
  status: ProductStatus;
  viewCount: number;
  createdAt: string;
  updatedAt: string;
  images: ProductImage[];
  seller?: SellerBrief;
}

export interface ProductImage {
  id: number;
  productId: number;
  imageUrl: string;
  sortOrder: number;
}

export interface SellerBrief {
  id: number;
  nickname: string;
  avatar: string;
}

export interface ProductCreateRequest {
  title: string;
  description: string;
  categoryId: number;
  price: number;
  originalPrice?: number;
  condition: ProductCondition;
  imageIds: number[];
}

export interface ProductQuery {
  keyword?: string;
  categoryId?: number;
  minPrice?: number;
  maxPrice?: number;
  condition?: ProductCondition;
  status?: ProductStatus;
  page?: number;
  size?: number;
}
