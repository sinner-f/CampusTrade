import request from './request';
import type { ApiResponse } from '@/types/common';

export type UploadType = 'product' | 'avatar';

export interface FileUploadResponse {
  url: string;
  filename: string;
  size: number;
  contentType: string;
}

export interface FileInfoResponse extends FileUploadResponse {
  id: number;
  uploaderId: number;
  fileType: string;
  status: string;
}

export function uploadImage(file: File, type: UploadType = 'product', onProgress?: (percent: number) => void) {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('type', type);
  return request.post<ApiResponse<FileUploadResponse>>('/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress(event) {
      if (event.total && onProgress) {
        onProgress(Math.round((event.loaded / event.total) * 100));
      }
    },
  });
}

export function getFileInfo(url: string) {
  return request.get<ApiResponse<FileInfoResponse>>('/files/info', { params: { url } });
}
