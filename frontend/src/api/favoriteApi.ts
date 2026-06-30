import request from './request';
import type { ApiResponse, PageResult, PageQuery } from '@/types/common';
import type { Favorite } from '@/types/favorite';

export function getFavorites(params?: PageQuery) {
  return request.get<ApiResponse<PageResult<Favorite>>>('/favorites', { params });
}

export function addFavorite(productId: number) {
  return request.post<ApiResponse<null>>('/favorites', { productId });
}

export function removeFavorite(productId: number) {
  return request.delete<ApiResponse<null>>(`/favorites/${productId}`);
}

export function checkIsFavorite(productId: number) {
  return request.get<ApiResponse<{ isFavorite: boolean }>>(`/favorites/check/${productId}`);
}
