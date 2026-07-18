import request from './request';
import type { ApiResponse, PageQuery, PageResult } from '@/types/common';
import type {
  Category,
  Product,
  ProductCreateRequest,
  ProductCreateResponse,
  ProductListItem,
  ProductQuery,
} from '@/types/product';

export function getCategories() {
  return request.get<ApiResponse<Category[]>>('/categories');
}

export function listProducts(params: ProductQuery & PageQuery) {
  return request.get<ApiResponse<PageResult<ProductListItem>>>('/products', { params });
}

export function getProduct(productId: number) {
  return request.get<ApiResponse<Product>>(`/products/${productId}`);
}

export function createProduct(data: ProductCreateRequest) {
  return request.post<ApiResponse<ProductCreateResponse>>('/products', data);
}

export function updateProduct(productId: number, data: ProductCreateRequest) {
  return request.put<ApiResponse<ProductCreateResponse>>(`/products/${productId}`, data);
}

export function offShelfProduct(productId: number) {
  return request.delete<ApiResponse<null>>(`/products/${productId}`);
}

export function markSold(productId: number) {
  return request.put<ApiResponse<null>>(`/products/${productId}/sold`);
}

export function relistProduct(productId: number) {
  return request.put<ApiResponse<null>>(`/products/${productId}/relist`);
}
