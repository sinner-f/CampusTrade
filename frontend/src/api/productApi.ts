import request from './request';
import type { ApiResponse, PageResult, PageQuery } from '@/types/common';
import type { Product, ProductCreateRequest, ProductQuery } from '@/types/product';

export function getProductList(params: ProductQuery & PageQuery) {
  return request.get<ApiResponse<PageResult<Product>>>('/products', { params });
}

export function getProductById(id: number) {
  return request.get<ApiResponse<Product>>(`/products/${id}`);
}

export function createProduct(data: ProductCreateRequest) {
  return request.post<ApiResponse<Product>>('/products', data);
}

export function updateProduct(id: number, data: Partial<ProductCreateRequest>) {
  return request.put<ApiResponse<Product>>(`/products/${id}`, data);
}

export function deleteProduct(id: number) {
  return request.delete<ApiResponse<null>>(`/products/${id}`);
}

export function offShelfProduct(id: number) {
  return request.patch<ApiResponse<null>>(`/products/${id}/off-shelf`);
}

/** 获取当前用户发布的商品 */
export function getMyProducts(params: PageQuery) {
  return request.get<ApiResponse<PageResult<Product>>>('/products/mine', { params });
}
