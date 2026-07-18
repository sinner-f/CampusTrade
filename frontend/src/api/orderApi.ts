import request from './request';
import type { ApiResponse, PageQuery, PageResult } from '@/types/common';

export interface OrderItem {
  id: number;
  productId: number;
  productTitle: string;
  productCover: string | null;
  buyerId: number;
  sellerId: number;
  price: number;
  status: string;
  remark: string | null;
  rejectReason: string | null;
  createdAt: string;
  acceptedAt: string | null;
  completedAt: string | null;
  cancelledAt: string | null;
}

export interface OrderCreateRequest {
  productId: number;
  remark?: string;
}

export function createOrder(data: OrderCreateRequest) {
  return request.post<ApiResponse<OrderItem>>('/orders', data);
}

export function listOrders(params: { role?: 'buyer' | 'seller'; status?: string } & PageQuery) {
  return request.get<ApiResponse<PageResult<OrderItem>>>('/orders', { params });
}

export function getOrder(orderId: number) {
  return request.get<ApiResponse<OrderItem>>(`/orders/${orderId}`);
}

export function acceptOrder(orderId: number) {
  return request.put<ApiResponse<null>>(`/orders/${orderId}/accept`);
}

export function rejectOrder(orderId: number, reason?: string) {
  return request.put<ApiResponse<null>>(`/orders/${orderId}/reject`, null, { params: { reason } });
}

export function completeOrder(orderId: number) {
  return request.put<ApiResponse<null>>(`/orders/${orderId}/complete`);
}

export function cancelOrder(orderId: number) {
  return request.put<ApiResponse<null>>(`/orders/${orderId}/cancel`);
}
