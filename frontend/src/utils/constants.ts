/** 商品成色映射 */
export const CONDITION_LABELS: Record<string, string> = {
  NEW: '全新',
  LIKE_NEW: '几乎全新',
  GOOD: '九成新',
  FAIR: '八成新',
  POOR: '七成新以下',
};

/** 商品状态映射 */
export const STATUS_LABELS: Record<string, string> = {
  DRAFT: '草稿',
  PENDING_REVIEW: '待审核',
  ON_SALE: '在售',
  OFF_SHELF: '已下架',
  SOLD: '已售出',
  REJECTED: '审核未通过',
};

/** 商品分类（初始，后续从后端拉取） */
export const DEFAULT_CATEGORIES = [
  { id: 1, name: '数码电子' },
  { id: 2, name: '书籍资料' },
  { id: 3, name: '生活用品' },
  { id: 4, name: '服饰鞋包' },
  { id: 5, name: '运动器材' },
  { id: 6, name: '其他' },
];

/** 每页条数 */
export const PAGE_SIZE = 12;
