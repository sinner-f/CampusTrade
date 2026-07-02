import request from './request';
import type { ApiResponse, PageResult, PageQuery } from '@/types/common';
import type { Product } from '@/types/product';
import type { Report, ReportStatus, ReportTargetType } from '@/types/report';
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
  return request.get<ApiResponse<PageResult<Product>>>('/admin/products', {
    params: { status: 'PENDING_REVIEW', ...params },
  });
}

export function getAdminProducts(params?: PageQuery & { keyword?: string; status?: string }) {
  return request.get<ApiResponse<PageResult<Product>>>('/admin/products', { params });
}

export function approveProduct(id: number) {
  return request.put<ApiResponse<null>>(`/admin/products/${id}/approve`);
}

export function rejectProduct(id: number, reason: string) {
  return request.put<ApiResponse<null>>(`/admin/products/${id}/reject`, { reason });
}

export function offShelfProduct(id: number, reason: string) {
  return request.put<ApiResponse<null>>(`/admin/products/${id}/off-shelf`, { reason });
}

export function getUserList(params?: PageQuery & { keyword?: string; status?: string }) {
  return request.get<ApiResponse<PageResult<User>>>('/admin/users', { params });
}

export function banUser(id: number) {
  return request.put<ApiResponse<null>>(`/admin/users/${id}/ban`);
}

export function unbanUser(id: number) {
  return request.put<ApiResponse<null>>(`/admin/users/${id}/unban`);
}

export function getReports(params?: PageQuery & { status?: ReportStatus | ''; targetType?: ReportTargetType | '' }) {
  return request.get<ApiResponse<PageResult<Report>>>('/admin/reports', { params });
}

export function handleReport(id: number, status: Exclude<ReportStatus, 'PENDING'>, handleResult: string) {
  return request.put<ApiResponse<null>>(`/admin/reports/${id}/handle`, { status, handleResult });
}
