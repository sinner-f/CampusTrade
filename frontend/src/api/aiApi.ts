import request from './request';
import type { ApiResponse } from '@/types/common';
import type { ProductCondition } from '@/types/product';

export interface GenerateDescriptionPayload {
  keywords: string;
  categoryCode: string;
  condition: ProductCondition;
  price: number;
}

export interface GenerateDescriptionResult {
  title: string;
  description: string;
  fake: boolean;
}

export interface AuditContentResult {
  result: string;
  riskLevel: string;
  reason: string;
  suggestion?: string;
}

export function generateDescription(payload: GenerateDescriptionPayload) {
  return request.post<ApiResponse<GenerateDescriptionResult>>('/ai/generate-description', payload);
}

export function auditContent(content: string) {
  return request.post<ApiResponse<AuditContentResult>>('/ai/audit-content', { content });
}
