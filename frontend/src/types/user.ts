export type UserRole = 'USER' | 'ADMIN';
export type UserStatus = 'NORMAL' | 'BANNED' | 'DELETED' | 'CANCELLED';

export interface User {
  id: number;
  nickname: string;
  avatar?: string;
  contact?: string;
  phone?: string;
  email?: string;
  role: UserRole;
  status: UserStatus;
  createdAt?: string;
  updatedAt?: string;
}

export interface LoginRequest {
  account: string;
  password: string;
}

export interface RegisterRequest {
  password: string;
  nickname: string;
  email?: string;
  phone?: string;
  verificationCode: string;
}

export interface LoginResponse {
  token: string;
  user: User;
}

export interface RegisterResponse {
  userId: number;
}

export interface UserUpdateRequest {
  nickname?: string;
  avatar?: string;
  contact?: string;
}
