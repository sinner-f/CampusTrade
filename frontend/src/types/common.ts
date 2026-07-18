/** 统一响应格式 */
export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[];
  page: number;
  size: number;
  total: number;
  pages: number;
}

/** 分页查询参数 */
export interface PageQuery {
  page?: number;
  size?: number;
}
