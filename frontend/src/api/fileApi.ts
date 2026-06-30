import request from './request';
import type { ApiResponse } from '@/types/common';

interface FileUploadResponse {
  id: number;
  url: string;
  originalName: string;
}

export function uploadFile(file: File) {
  const formData = new FormData();
  formData.append('file', file);
  return request.post<ApiResponse<FileUploadResponse>>('/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
}
