export type ConversationStatus = 'OPEN' | 'CLOSED';

export interface Conversation {
  id: number;
  productId: number;
  buyerId: number;
  sellerId: number;
  contactRound: number;
  status: ConversationStatus;
  lastMessageAt: string;
  createdAt: string;
  productTitle?: string;
  productImage?: string;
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
  content: string;
  messageType: 'TEXT' | 'IMAGE' | 'SYSTEM';
  isRead: boolean;
  createdAt: string;
}

export interface MessageSendRequest {
  conversationId: number;
  content: string;
  messageType?: 'TEXT' | 'IMAGE';
}
