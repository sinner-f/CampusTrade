/** 商品成色映射 */
export const CONDITION_LABELS: Record<string, string> = {
  NEW: '全新',
  LIKE_NEW: '几乎全新',
  GOOD: '九成新',
  NORMAL: '正常使用痕迹',
};

/** 商品状态映射 */
export const STATUS_LABELS: Record<string, string> = {
  PENDING_REVIEW: '待审核',
  ON_SALE: '在售',
  OFF_SHELF: '已下架',
  SOLD: '已售出',
  REJECTED: '审核未通过',
};

/** 订单状态映射 */
export const ORDER_STATUS_LABELS: Record<string, string> = {
  PENDING: '待接单',
  ACCEPTED: '待交易',
  COMPLETED: '已完成',
  REJECTED: '已拒绝',
  CANCELLED: '已取消',
};

/** 商品分类（初始，后续从后端拉取） */
export const DEFAULT_CATEGORIES = [
  { id: 1, name: '数码电子', code: 'electronics', sortOrder: 1 },
  { id: 2, name: '书籍资料', code: 'books', sortOrder: 2 },
  { id: 3, name: '生活用品', code: 'daily', sortOrder: 3 },
  { id: 4, name: '服饰鞋包', code: 'clothing', sortOrder: 4 },
  { id: 5, name: '运动器材', code: 'sports', sortOrder: 5 },
  { id: 6, name: '其他', code: 'other', sortOrder: 99 },
];

/** 每页条数 */
export const PAGE_SIZE = 12;
