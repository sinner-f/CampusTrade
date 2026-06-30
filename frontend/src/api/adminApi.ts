import request from './request';
import type { ApiResponse, PageResult, PageQuery } from '@/types/common';
import type { Product } from '@/types/product';
import type { User } from '@/types/user';

export function getDashboardStats() {
  return request.get<ApiResponse<{
    totalProducts: number;
    pendingReviewCount: number;
    totalUsers: number;
    pendingReportCount: number;
  }>>('/admin/dashboard');
}

export function getPendingProducts(params?: PageQuery) {
  return request.get<ApiResponse<PageResult<Product>>>('/admin/products/pending', { params });
}

export function auditProduct(id: number, action: 'approve' | 'reject', reason?: string) {
  return request.post<ApiResponse<null>>(`/admin/products/${id}/audit`, { action, reason });
}

export function getUserList(params?: PageQuery & { keyword?: string }) {
  return request.get<ApiResponse<PageResult<User>>>('/admin/users', { params });
}

export function banUser(id: number) {
  return request.post<ApiResponse<null>>(`/admin/users/${id}/ban`);
}

export function unbanUser(id: number) {
  return request.post<ApiResponse<null>>(`/admin/users/${id}/unban`);
}
