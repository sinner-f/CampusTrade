import request from './request';
import type { ApiResponse } from '@/types/common';
import type { LoginRequest, RegisterRequest, LoginResponse, RegisterResponse, User } from '@/types/user';

export function login(data: LoginRequest) {
  return request.post<ApiResponse<LoginResponse>>('/auth/login', data);
}

export function register(data: RegisterRequest) {
  return request.post<ApiResponse<RegisterResponse>>('/auth/register', data);
}

export function sendVerificationCode(email: string) {
  return request.post<ApiResponse<null>>('/auth/verification-code', { email, scene: 'REGISTER' });
}

export function me() {
  return request.get<ApiResponse<User>>('/auth/me');
}

export function logout() {
  return request.post<ApiResponse<null>>('/auth/logout');
}
