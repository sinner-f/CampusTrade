export type ConversationStatus = 'NORMAL' | 'CLOSED';

export interface Conversation {
  id: number;
  productId: number;
  buyerId: number;
  sellerId: number;
  contactRound: number;
  status: ConversationStatus;
  lastMessageAt?: string;
  createdAt: string;
  productTitle?: string;
  productImage?: string;
  productPrice?: number;
  otherParty?: {
    id: number;
    nickname: string;
    avatar: string;
  };
  lastMessage?: string;
  unreadCount?: number;
}

export interface MessageRecord {
  id: number;
  conversationId: number;
  senderId: number;
  receiverId: number;
  content: string;
  messageType: 'TEXT';
  isRead: boolean;
  readAt?: string;
  createdAt: string;
}

export interface MessageSendRequest {
  content: string;
}
