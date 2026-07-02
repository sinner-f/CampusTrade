import request from './request';
import type { ApiResponse, PageQuery, PageResult } from '@/types/common';
import type { Report, ReportCreateRequest } from '@/types/report';

export function createReport(data: ReportCreateRequest) {
  return request.post<ApiResponse<{ reportId: number; status: string }>>('/reports', data);
}

export function getMyReports(params?: PageQuery) {
  return request.get<ApiResponse<PageResult<Report>>>('/reports/my', { params });
}
