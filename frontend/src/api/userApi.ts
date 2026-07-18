import request from './request';
import type { ApiResponse } from '@/types/common';
import type { User, UserUpdateRequest } from '@/types/user';

export function getCurrentUser() {
  return request.get<ApiResponse<User>>('/auth/me');
}

export function getUserById(id: number) {
  return request.get<ApiResponse<User>>(`/users/${id}`);
}

export function updateCurrentUser(data: UserUpdateRequest) {
  return request.put<ApiResponse<User>>('/users/me', data);
}
