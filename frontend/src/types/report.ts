export type ReportTargetType = 'PRODUCT' | 'MESSAGE' | 'USER';
export type ReportStatus = 'PENDING' | 'RESOLVED' | 'REJECTED';

export interface Report {
  id: number;
  reporterId: number;
  reporterName?: string;
  targetType: ReportTargetType;
  targetId: number;
  targetSummary?: string;
  reason: string;
  status: ReportStatus;
  handleResult?: string;
  handlerId?: number;
  handledAt?: string;
  createdAt?: string;
}

export interface ReportCreateRequest {
  targetType: ReportTargetType;
  targetId: number;
  reason: string;
}
