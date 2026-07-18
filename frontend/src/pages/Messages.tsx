import { useEffect, useMemo, useState } from 'react';
import { CheckCircle2, MessageCircle, RefreshCw, Search, Send } from 'lucide-react';
import { Link, useSearchParams } from 'react-router-dom';
import * as messageApi from '@/api/messageApi';
import { useAuthStore } from '@/store/authStore';
import type { Conversation, MessageRecord } from '@/types/message';

const CONVERSATION_PAGE = { page: 1, size: 50 };
const MESSAGE_PAGE = { page: 1, size: 100 };

export default function Messages() {
  const [searchParams, setSearchParams] = useSearchParams();
  const { user } = useAuthStore();
  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [messages, setMessages] = useState<MessageRecord[]>([]);
  const [selectedId, setSelectedId] = useState<number | null>(() => Number(searchParams.get('conversationId')) || null);
  const [keyword, setKeyword] = useState('');
  const [draft, setDraft] = useState('');
  const [loadingConversations, setLoadingConversations] = useState(true);
  const [loadingMessages, setLoadingMessages] = useState(false);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');

  const selectedConversation = conversations.find((conversation) => conversation.id === selectedId) ?? conversations[0];
  const visibleConversations = useMemo(() => {
    const text = keyword.trim();
    if (!text) return conversations;
    return conversations.filter((conversation) => {
      const otherName = conversation.otherParty?.nickname ?? '';
      return otherName.includes(text) || (conversation.productTitle ?? '').includes(text) || (conversation.lastMessage ?? '').includes(text);
    });
  }, [conversations, keyword]);

  useEffect(() => {
    loadConversations();
  }, []);

  useEffect(() => {
    if (!selectedConversation) return;
    setSelectedId(selectedConversation.id);
    setSearchParams({ conversationId: String(selectedConversation.id) }, { replace: true });
    loadMessages(selectedConversation.id);
    messageApi.markConversationRead(selectedConversation.id)
      .then(() => loadConversations(false))
      .catch(() => undefined);
  }, [selectedConversation?.id]);

  useEffect(() => {
    const timer = window.setInterval(() => {
      loadConversations(false);
      if (selectedId) {
        loadMessages(selectedId, false);
      }
    }, 15000);
    return () => window.clearInterval(timer);
  }, [selectedId]);

  async function loadConversations(showLoading = true) {
    if (showLoading) setLoadingConversations(true);
    try {
      const response = await messageApi.getConversations(CONVERSATION_PAGE);
      const records = response.data.data.records;
      setConversations(records);
      if (!selectedId && records.length > 0) {
        setSelectedId(records[0].id);
      }
    } finally {
      if (showLoading) setLoadingConversations(false);
    }
  }

  async function loadMessages(conversationId: number, showLoading = true) {
    if (showLoading) setLoadingMessages(true);
    try {
      const response = await messageApi.getMessages(conversationId, MESSAGE_PAGE);
      setMessages([...response.data.data.records].sort((a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime()));
    } finally {
      if (showLoading) setLoadingMessages(false);
    }
  }

  async function send() {
    if (!selectedConversation || !draft.trim()) return;
    setSending(true);
    setError('');
    try {
      await messageApi.sendMessage(selectedConversation.id, { content: draft.trim() });
      setDraft('');
      await loadMessages(selectedConversation.id);
      await loadConversations();
    } catch (err) {
      setError(err instanceof Error ? err.message : '发送失败');
    } finally {
      setSending(false);
    }
  }

  function selectConversation(conversation: Conversation) {
    setSelectedId(conversation.id);
    setSearchParams({ conversationId: String(conversation.id) });
  }

  return (
    <div className="flex h-[calc(100vh-160px)] gap-6 w-full max-w-[1200px] mx-auto">
      <aside className="w-1/3 min-w-[300px] bg-surface-container-lowest rounded-xl border border-hairline flex flex-col shadow-soft overflow-hidden">
        <div className="p-4 border-b border-hairline bg-surface-soft shrink-0">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-outline w-4 h-4" />
            <input
              value={keyword}
              onChange={(event) => setKeyword(event.target.value)}
              placeholder="搜索联系人或商品"
              className="w-full bg-surface-container-lowest border border-outline-variant rounded-full pl-10 pr-4 py-2 text-[14px] font-body-sm focus:outline-none focus:border-primary transition-colors"
            />
          </div>
        </div>

        <div className="overflow-y-auto custom-scrollbar flex-1 bg-surface-container-lowest">
          {loadingConversations ? (
            <div className="p-4 space-y-3">
              {Array.from({ length: 4 }).map((_, index) => <div key={index} className="h-16 rounded-lg bg-surface-container animate-pulse" />)}
            </div>
          ) : visibleConversations.length > 0 ? (
            visibleConversations.map((conversation) => {
              const active = conversation.id === selectedConversation?.id;
              const unread = conversation.unreadCount ?? 0;
              const name = conversation.otherParty?.nickname ?? '校园同学';
              return (
                <button
                  type="button"
                  key={conversation.id}
                  onClick={() => selectConversation(conversation)}
                  className={`w-full text-left p-4 border-b border-hairline flex items-start gap-3 transition-colors ${
                    active ? 'bg-surface-container-low' : 'hover:bg-surface-soft'
                  }`}
                >
                  <div className="relative shrink-0 w-12 h-12">
                    {conversation.otherParty?.avatar ? (
                      <img src={conversation.otherParty.avatar} alt={name} className="w-12 h-12 rounded-lg object-cover border border-hairline" />
                    ) : (
                      <div className="w-12 h-12 rounded-lg bg-surface-dim flex items-center justify-center text-on-surface-variant font-display-md">
                        {name.slice(0, 1)}
                      </div>
                    )}
                    {unread > 0 && (
                      <div className="absolute -top-2 -right-2 bg-error text-on-error font-label-sm text-[10px] min-w-5 h-5 px-1 flex items-center justify-center rounded-full border-2 border-surface-container-lowest">
                        {unread}
                      </div>
                    )}
                  </div>

                  <div className="flex-1 min-w-0">
                    <div className="flex justify-between items-center mb-1 gap-2">
                      <span className="font-label-md text-[14px] text-on-surface truncate">{name}</span>
                      <span className="text-label-sm text-[12px] text-outline whitespace-nowrap">
                        {conversation.lastMessageAt ? new Date(conversation.lastMessageAt).toLocaleString() : ''}
                      </span>
                    </div>
                    <p className={`text-[14px] truncate ${unread > 0 ? 'font-semibold text-on-surface' : 'text-on-surface-variant'}`}>
                      {conversation.lastMessage || '还没有消息'}
                    </p>
                    <p className={`text-[12px] mt-1 truncate ${active ? 'text-primary' : 'text-outline'}`}>
                      关于：{conversation.productTitle ?? `商品 ${conversation.productId}`}
                    </p>
                  </div>
                </button>
              );
            })
          ) : (
            <div className="px-6 py-16 text-center text-on-surface-variant">
              <MessageCircle className="w-10 h-10 mx-auto mb-3 text-muted" />
              暂无会话
            </div>
          )}
        </div>
      </aside>

      <section className="flex-1 bg-surface-container-lowest rounded-xl border border-hairline flex flex-col shadow-soft relative overflow-hidden">
        {selectedConversation ? (
          <>
            <div className="p-4 border-b border-hairline flex items-center justify-between bg-surface-soft shrink-0">
              <div className="flex items-center gap-3 min-w-0">
                <span className="font-display-md text-[20px] text-on-surface truncate">{selectedConversation.otherParty?.nickname ?? '校园同学'}</span>
                <span className="bg-surface-dim text-on-surface-variant font-label-sm text-[12px] px-2 py-0.5 rounded-full flex items-center gap-1">
                  <CheckCircle2 className="w-3.5 h-3.5" />
                  会话中
                </span>
              </div>
              <button
                type="button"
                onClick={() => {
                  loadConversations();
                  loadMessages(selectedConversation.id);
                }}
                className="text-outline hover:text-primary transition-colors"
                aria-label="刷新"
                title="刷新"
              >
                <RefreshCw className="w-5 h-5" />
              </button>
            </div>

            <Link to={`/products/${selectedConversation.productId}`} className="p-3 bg-surface-bright border-b border-hairline flex items-center gap-4 shrink-0 hover:bg-surface-container-low transition-colors">
              {selectedConversation.productImage ? (
                <img src={selectedConversation.productImage} alt={selectedConversation.productTitle} className="w-14 h-14 rounded-lg object-cover border border-hairline" />
              ) : (
                <div className="w-14 h-14 rounded-lg bg-surface-container flex items-center justify-center text-muted">图</div>
              )}
              <div className="flex-1 min-w-0">
                <h3 className="font-label-md text-[14px] text-on-surface truncate">{selectedConversation.productTitle ?? `商品 ${selectedConversation.productId}`}</h3>
                {selectedConversation.productPrice !== undefined && <p className="font-price-display text-[16px] text-primary">¥ {Number(selectedConversation.productPrice).toLocaleString()}</p>}
              </div>
              <span className="bg-surface-container-lowest border border-outline-variant text-on-surface-variant font-label-sm text-[12px] px-3 py-1.5 rounded-full">查看详情</span>
            </Link>

            <div className="flex-1 overflow-y-auto p-6 space-y-4 custom-scrollbar bg-surface-container-lowest">
              {loadingMessages ? (
                <div className="space-y-3">
                  {Array.from({ length: 5 }).map((_, index) => <div key={index} className="h-12 rounded-xl bg-surface-container animate-pulse" />)}
                </div>
              ) : messages.length > 0 ? (
                messages.map((message) => {
                  const mine = message.senderId === user?.id;
                  return (
                    <div key={message.id} className={`flex items-end gap-2 ${mine ? 'justify-end' : 'justify-start'}`}>
                      <div className={`font-body-md text-[15px] px-4 py-3 max-w-[70%] break-words ${
                        mine
                          ? 'bg-primary text-on-primary rounded-2xl rounded-br-sm shadow-sm'
                          : 'bg-surface-container-low text-on-surface rounded-2xl rounded-bl-sm'
                      }`}>
                        {message.content}
                        <div className={`text-[11px] mt-1 ${mine ? 'text-on-primary/70' : 'text-outline'}`}>
                          {new Date(message.createdAt).toLocaleString()}
                        </div>
                      </div>
                    </div>
                  );
                })
              ) : (
                <div className="h-full flex items-center justify-center text-on-surface-variant">还没有消息，先打个招呼吧</div>
              )}
            </div>

            <div className="p-4 bg-surface-soft border-t border-hairline shrink-0">
              {error && <p className="mb-2 text-error text-[14px]">{error}</p>}
              <div className="flex items-end gap-3">
                <textarea
                  value={draft}
                  onChange={(event) => setDraft(event.target.value)}
                  onKeyDown={(event) => {
                    if (event.key === 'Enter' && !event.shiftKey) {
                      event.preventDefault();
                      send();
                    }
                  }}
                  maxLength={500}
                  className="w-full bg-surface-container-lowest border border-outline-variant rounded-xl p-3 text-[16px] focus:outline-none focus:border-primary transition-colors resize-none h-12 custom-scrollbar"
                  placeholder="输入消息..."
                />
                <button
                  type="button"
                  disabled={sending || !draft.trim()}
                  onClick={send}
                  className="bg-primary text-on-primary font-label-md text-[14px] px-5 py-3 rounded-full hover:opacity-90 transition-opacity flex items-center gap-2 justify-center shrink-0 disabled:opacity-50"
                >
                  <Send className="w-4 h-4" /> {sending ? '发送中' : '发送'}
                </button>
              </div>
            </div>
          </>
        ) : (
          <div className="h-full flex flex-col items-center justify-center text-on-surface-variant">
            <MessageCircle className="w-12 h-12 mb-4 text-muted" />
            暂无私信会话
          </div>
        )}
      </section>
    </div>
  );
}
