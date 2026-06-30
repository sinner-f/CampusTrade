import request from './request';
import type { ApiResponse } from '@/types/common';

export function generateDescription(keywords: string) {
  return request.post<ApiResponse<{ description: string }>>('/ai/generate-description', { keywords });
}

export function auditContent(content: string) {
  return request.post<ApiResponse<{ result: string }>>('/ai/audit', { content });
}
