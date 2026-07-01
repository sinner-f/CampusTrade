import request from './request';
import type { ApiResponse, PageResult, PageQuery } from '@/types/common';
import type { Conversation, MessageRecord, MessageSendRequest } from '@/types/message';

export function getConversations(params?: PageQuery) {
  return request.get<ApiResponse<PageResult<Conversation>>>('/conversations', { params });
}

/** 发起新会话（联系卖家） */
export function createConversation(productId: number, sellerId: number) {
  return request.post<ApiResponse<Conversation>>('/conversations', { productId, sellerId });
}

export function getMessages(conversationId: number, params?: PageQuery) {
  return request.get<ApiResponse<PageResult<MessageRecord>>>(`/conversations/${conversationId}/messages`, { params });
}

export function sendMessage(conversationId: number, data: MessageSendRequest) {
  return request.post<ApiResponse<MessageRecord>>(`/conversations/${conversationId}/messages`, data);
}

export function markConversationRead(conversationId: number) {
  return request.put<ApiResponse<null>>(`/conversations/${conversationId}/read`);
}
