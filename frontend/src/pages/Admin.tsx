import { useEffect, useMemo, useState } from 'react';
import type React from 'react';
import { AlertTriangle, Check, Inbox, LayoutDashboard, Search, ShieldOff, Undo2, Users, X } from 'lucide-react';
import * as adminApi from '@/api/adminApi';
import type { Product, ProductStatus } from '@/types/product';
import type { Report, ReportStatus, ReportTargetType } from '@/types/report';
import type { User, UserStatus } from '@/types/user';
import { STATUS_LABELS } from '@/utils/constants';

type Tab = 'dashboard' | 'products' | 'users' | 'reports';
const ADMIN_PAGE_SIZE = 20;

const USER_STATUS_LABELS: Record<UserStatus, string> = {
  NORMAL: '正常',
  BANNED: '已封禁',
  DELETED: '已删除',
  CANCELLED: '已注销',
};

const REPORT_STATUS_LABELS: Record<ReportStatus, string> = {
  PENDING: '待处理',
  RESOLVED: '已处理',
  REJECTED: '已驳回',
};

export default function Admin() {
  const [activeTab, setActiveTab] = useState<Tab>('dashboard');
  const [stats, setStats] = useState({ totalProducts: 0, pendingReviewCount: 0, totalUsers: 0, pendingReportCount: 0 });
  const [products, setProducts] = useState<Product[]>([]);
  const [users, setUsers] = useState<User[]>([]);
  const [reports, setReports] = useState<Report[]>([]);
  const [productStatus, setProductStatus] = useState<ProductStatus | ''>('PENDING_REVIEW');
  const [userStatus, setUserStatus] = useState<UserStatus | ''>('');
  const [reportStatus, setReportStatus] = useState<ReportStatus | ''>('PENDING');
  const [targetType, setTargetType] = useState<ReportTargetType | ''>('');
  const [productKeyword, setProductKeyword] = useState('');
  const [userKeyword, setUserKeyword] = useState('');
  const [productPage, setProductPage] = useState(1);
  const [userPage, setUserPage] = useState(1);
  const [reportPage, setReportPage] = useState(1);
  const [productTotal, setProductTotal] = useState(0);
  const [userTotal, setUserTotal] = useState(0);
  const [reportTotal, setReportTotal] = useState(0);
  const [productLoading, setProductLoading] = useState(false);
  const [userLoading, setUserLoading] = useState(false);
  const [reportLoading, setReportLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [actionModal, setActionModal] = useState<ActionModalState | null>(null);
  const [modalReason, setModalReason] = useState('');

  const navItems = useMemo(() => [
    { key: 'dashboard' as const, label: '控制台', icon: LayoutDashboard },
    { key: 'products' as const, label: '商品审核', icon: Inbox },
    { key: 'users' as const, label: '用户管理', icon: Users },
    { key: 'reports' as const, label: '举报处理', icon: AlertTriangle },
  ], []);

  useEffect(() => {
    refreshStats();
  }, []);

  useEffect(() => {
    if (activeTab === 'products') loadProducts(1);
    if (activeTab === 'users') loadUsers(1);
    if (activeTab === 'reports') loadReports(1);
  }, [activeTab, productStatus, userStatus, reportStatus, targetType]);

  async function refreshStats() {
    const response = await adminApi.getDashboardStats();
    setStats(response.data.data);
  }

  async function loadProducts(page = productPage) {
    setProductLoading(true);
    try {
      const response = await adminApi.getAdminProducts({ page, size: ADMIN_PAGE_SIZE, status: productStatus || undefined, keyword: productKeyword || undefined });
      const result = response.data.data;
      setProducts(result.records);
      setProductPage(result.page);
      setProductTotal(result.total);
    } finally {
      setProductLoading(false);
    }
  }

  async function loadUsers(page = userPage) {
    setUserLoading(true);
    try {
      const response = await adminApi.getUserList({ page, size: ADMIN_PAGE_SIZE, status: userStatus || undefined, keyword: userKeyword || undefined });
      const result = response.data.data;
      setUsers(result.records);
      setUserPage(result.page);
      setUserTotal(result.total);
    } finally {
      setUserLoading(false);
    }
  }

  async function loadReports(page = reportPage) {
    setReportLoading(true);
    try {
      const response = await adminApi.getReports({ page, size: ADMIN_PAGE_SIZE, status: reportStatus, targetType });
      const result = response.data.data;
      setReports(result.records);
      setReportPage(result.page);
      setReportTotal(result.total);
    } finally {
      setReportLoading(false);
    }
  }

  async function runAction(action: () => Promise<unknown>, success: string) {
    setMessage('');
    try {
      await action();
      setMessage(success);
      await Promise.all([refreshStats(), loadCurrentTab()]);
    } catch (err) {
      setMessage(err instanceof Error ? err.message : '操作失败');
    }
  }

  function loadCurrentTab() {
    if (activeTab === 'products') return loadProducts(productPage);
    if (activeTab === 'users') return loadUsers(userPage);
    if (activeTab === 'reports') return loadReports(reportPage);
    return Promise.resolve();
  }

  function openActionModal(config: ActionModalState) {
    setModalReason('');
    setActionModal(config);
  }

  function closeActionModal() {
    setActionModal(null);
    setModalReason('');
  }

  function submitActionModal() {
    if (!actionModal) return;
    const reason = modalReason.trim();
    if (actionModal.requireReason && !reason) return;
    actionModal.onSubmit(reason);
    closeActionModal();
  }

  const statCards = [
    { label: '商品总数', value: stats.totalProducts, icon: Inbox },
    { label: '待审核商品', value: stats.pendingReviewCount, icon: LayoutDashboard },
    { label: '用户总数', value: stats.totalUsers, icon: Users },
    { label: '待处理举报', value: stats.pendingReportCount, icon: AlertTriangle },
  ];

  return (
    <div className="w-full -mt-6">
      <div className="mb-6 flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div>
          <h1 className="font-display-lg text-[26px] text-on-surface">管理后台</h1>
          <p className="text-on-surface-variant text-[14px] mt-1">商品、用户与举报处理</p>
        </div>
        <div className="flex flex-wrap gap-2">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.key;
            return (
              <button
                key={item.key}
                type="button"
                onClick={() => setActiveTab(item.key)}
                className={`h-10 px-4 rounded-full border text-[14px] flex items-center gap-2 ${active ? 'bg-primary text-on-primary border-primary' : 'bg-surface-container-lowest text-on-surface-variant border-hairline'}`}
              >
                <Icon className="w-4 h-4" />
                {item.label}
              </button>
            );
          })}
        </div>
      </div>

      {message && (
        <div className="mb-4 rounded-lg border border-hairline bg-surface-container-lowest px-4 py-3 text-[14px] text-on-surface-variant">
          {message}
        </div>
      )}

      {activeTab === 'dashboard' && (
        <section className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-4">
          {statCards.map((item) => {
            const Icon = item.icon;
            return (
              <div key={item.label} className="rounded-lg border border-hairline bg-surface-container-lowest p-5 shadow-soft">
                <div className="flex items-center justify-between">
                  <span className="text-[14px] text-on-surface-variant">{item.label}</span>
                  <Icon className="w-5 h-5 text-primary" />
                </div>
                <div className="mt-4 text-[28px] font-semibold text-on-surface">{item.value}</div>
              </div>
            );
          })}
        </section>
      )}

      {activeTab === 'products' && (
        <section className="rounded-lg border border-hairline bg-surface-container-lowest overflow-hidden">
          <Toolbar
            keyword={productKeyword}
            onKeywordChange={setProductKeyword}
            onSearch={() => loadProducts(1)}
            right={(
              <select value={productStatus} onChange={(event) => {
                setProductPage(1);
                setProductStatus(event.target.value as ProductStatus | '');
              }} className="h-10 rounded-full border border-hairline bg-surface-soft px-3 text-[14px]">
                <option value="">全部状态</option>
                <option value="PENDING_REVIEW">待审核</option>
                <option value="ON_SALE">在售</option>
                <option value="REJECTED">已拒绝</option>
                <option value="OFF_SHELF">已下架</option>
              </select>
            )}
          />
          <TableShell loading={productLoading} empty={products.length === 0}>
            {products.map((product) => (
              <tr key={product.id} className="border-t border-hairline">
                <td className="px-5 py-4">
                  <div className="font-semibold text-on-surface">{product.title}</div>
                  <div className="text-[12px] text-on-surface-variant mt-1">ID {product.id} · 卖家 {product.sellerId}</div>
                </td>
                <td className="px-5 py-4">¥{Number(product.price).toLocaleString()}</td>
                <td className="px-5 py-4">{STATUS_LABELS[product.status]}</td>
                <td className="px-5 py-4 text-right">
                  <div className="flex justify-end gap-2">
                    {product.status === 'PENDING_REVIEW' && (
                      <>
                        <IconButton label="通过" icon={Check} onClick={() => runAction(() => adminApi.approveProduct(product.id), '商品已通过审核')} />
                        <IconButton label="拒绝" icon={X} danger onClick={() => openActionModal({
                          title: '拒绝商品',
                          description: product.title,
                          submitLabel: '确认拒绝',
                          requireReason: true,
                          danger: true,
                          placeholder: '请输入拒绝原因',
                          onSubmit: (reason) => runAction(() => adminApi.rejectProduct(product.id, reason), '商品已拒绝'),
                        })} />
                      </>
                    )}
                    {product.status === 'ON_SALE' && (
                      <IconButton label="下架" icon={ShieldOff} danger onClick={() => openActionModal({
                        title: '下架商品',
                        description: product.title,
                        submitLabel: '确认下架',
                        requireReason: true,
                        danger: true,
                        placeholder: '请输入下架原因',
                        onSubmit: (reason) => runAction(() => adminApi.offShelfProduct(product.id, reason), '商品已下架'),
                      })} />
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </TableShell>
          <Pagination page={productPage} size={ADMIN_PAGE_SIZE} total={productTotal} onPageChange={loadProducts} />
        </section>
      )}

      {activeTab === 'users' && (
        <section className="rounded-lg border border-hairline bg-surface-container-lowest overflow-hidden">
          <Toolbar
            keyword={userKeyword}
            onKeywordChange={setUserKeyword}
            onSearch={() => loadUsers(1)}
            right={(
              <select value={userStatus} onChange={(event) => {
                setUserPage(1);
                setUserStatus(event.target.value as UserStatus | '');
              }} className="h-10 rounded-full border border-hairline bg-surface-soft px-3 text-[14px]">
                <option value="">全部状态</option>
                <option value="NORMAL">正常</option>
                <option value="BANNED">已封禁</option>
              </select>
            )}
          />
          <TableShell loading={userLoading} empty={users.length === 0}>
            {users.map((item) => (
              <tr key={item.id} className="border-t border-hairline">
                <td className="px-5 py-4">
                  <div className="font-semibold text-on-surface">{item.nickname}</div>
                  <div className="text-[12px] text-on-surface-variant mt-1">{item.email || item.phone || `ID ${item.id}`}</div>
                </td>
                <td className="px-5 py-4">{item.role}</td>
                <td className="px-5 py-4">{USER_STATUS_LABELS[item.status]}</td>
                <td className="px-5 py-4 text-right">
                  {item.status === 'BANNED' ? (
                    <IconButton label="解封" icon={Undo2} onClick={() => runAction(() => adminApi.unbanUser(item.id), '用户已解封')} />
                  ) : (
                    <IconButton label="封禁" icon={ShieldOff} danger onClick={() => openActionModal({
                      title: '封禁用户',
                      description: item.nickname,
                      submitLabel: '确认封禁',
                      danger: true,
                      onSubmit: () => runAction(() => adminApi.banUser(item.id), '用户已封禁'),
                    })} />
                  )}
                </td>
              </tr>
            ))}
          </TableShell>
          <Pagination page={userPage} size={ADMIN_PAGE_SIZE} total={userTotal} onPageChange={loadUsers} />
        </section>
      )}

      {activeTab === 'reports' && (
        <section className="rounded-lg border border-hairline bg-surface-container-lowest overflow-hidden">
          <div className="p-4 flex flex-wrap gap-3 border-b border-hairline bg-surface-soft">
            <select value={reportStatus} onChange={(event) => {
              setReportPage(1);
              setReportStatus(event.target.value as ReportStatus | '');
            }} className="h-10 rounded-full border border-hairline bg-surface-container-lowest px-3 text-[14px]">
              <option value="">全部状态</option>
              <option value="PENDING">待处理</option>
              <option value="RESOLVED">已处理</option>
              <option value="REJECTED">已驳回</option>
            </select>
            <select value={targetType} onChange={(event) => {
              setReportPage(1);
              setTargetType(event.target.value as ReportTargetType | '');
            }} className="h-10 rounded-full border border-hairline bg-surface-container-lowest px-3 text-[14px]">
              <option value="">全部目标</option>
              <option value="PRODUCT">商品</option>
              <option value="MESSAGE">消息</option>
              <option value="USER">用户</option>
            </select>
          </div>
          <TableShell loading={reportLoading} empty={reports.length === 0}>
            {reports.map((report) => (
              <tr key={report.id} className="border-t border-hairline">
                <td className="px-5 py-4">
                  <div className="font-semibold text-on-surface">{report.targetSummary || `${report.targetType} #${report.targetId}`}</div>
                  <div className="text-[12px] text-on-surface-variant mt-1">举报人：{report.reporterName || report.reporterId}</div>
                </td>
                <td className="px-5 py-4 max-w-md text-on-surface-variant">{report.reason}</td>
                <td className="px-5 py-4">{REPORT_STATUS_LABELS[report.status]}</td>
                <td className="px-5 py-4 text-right">
                  {report.status === 'PENDING' && (
                    <div className="flex justify-end gap-2">
                      <IconButton label="处理" icon={Check} onClick={() => openActionModal({
                        title: '处理举报',
                        description: report.targetSummary || `${report.targetType} #${report.targetId}`,
                        submitLabel: '确认处理',
                        requireReason: true,
                        placeholder: '请输入处理结果',
                        onSubmit: (result) => runAction(() => adminApi.handleReport(report.id, 'RESOLVED', result), '举报已处理'),
                      })} />
                      <IconButton label="驳回" icon={X} danger onClick={() => openActionModal({
                        title: '驳回举报',
                        description: report.targetSummary || `${report.targetType} #${report.targetId}`,
                        submitLabel: '确认驳回',
                        requireReason: true,
                        danger: true,
                        placeholder: '请输入驳回原因',
                        onSubmit: (result) => runAction(() => adminApi.handleReport(report.id, 'REJECTED', result), '举报已驳回'),
                      })} />
                    </div>
                  )}
                </td>
              </tr>
            ))}
          </TableShell>
          <Pagination page={reportPage} size={ADMIN_PAGE_SIZE} total={reportTotal} onPageChange={loadReports} />
        </section>
      )}

      {actionModal && (
        <ActionModal
          state={actionModal}
          reason={modalReason}
          onReasonChange={setModalReason}
          onClose={closeActionModal}
          onSubmit={submitActionModal}
        />
      )}
    </div>
  );
}

interface ActionModalState {
  title: string;
  description?: string;
  submitLabel: string;
  placeholder?: string;
  requireReason?: boolean;
  danger?: boolean;
  onSubmit: (reason: string) => void;
}

function Toolbar({ keyword, onKeywordChange, onSearch, right }: {
  keyword: string;
  onKeywordChange: (value: string) => void;
  onSearch: () => void;
  right: React.ReactNode;
}) {
  return (
    <div className="p-4 flex flex-col md:flex-row md:items-center md:justify-between gap-3 border-b border-hairline bg-surface-soft">
      <div className="relative w-full md:max-w-xs">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted" />
        <input
          value={keyword}
          onChange={(event) => onKeywordChange(event.target.value)}
          onKeyDown={(event) => {
            if (event.key === 'Enter') onSearch();
          }}
          placeholder="搜索关键词"
          className="w-full h-10 rounded-full border border-hairline bg-surface-container-lowest pl-10 pr-4 text-[14px] outline-none focus:border-primary"
        />
      </div>
      <div className="flex items-center gap-2">
        {right}
        <button type="button" onClick={onSearch} className="h-10 px-4 rounded-full bg-primary text-on-primary text-[14px]">搜索</button>
      </div>
    </div>
  );
}

function TableShell({ loading, empty, children }: { loading: boolean; empty: boolean; children: React.ReactNode }) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[760px] text-left text-[14px]">
        <tbody>
          {loading ? (
            <tr><td className="px-5 py-12 text-center text-on-surface-variant">加载中...</td></tr>
          ) : empty ? (
            <tr><td className="px-5 py-12 text-center text-on-surface-variant">暂无数据</td></tr>
          ) : children}
        </tbody>
      </table>
    </div>
  );
}

function Pagination({ page, size, total, onPageChange }: {
  page: number;
  size: number;
  total: number;
  onPageChange: (page: number) => void;
}) {
  const pages = Math.max(1, Math.ceil(total / size));
  const start = total === 0 ? 0 : (page - 1) * size + 1;
  const end = Math.min(total, page * size);
  const first = Math.max(1, Math.min(page - 2, pages - 4));
  const pageNumbers = Array.from({ length: Math.min(5, pages) }, (_, index) => first + index)
    .filter((item) => item <= pages);

  return (
    <div className="flex flex-col gap-3 border-t border-hairline bg-surface-soft px-4 py-3 md:flex-row md:items-center md:justify-between">
      <span className="text-[13px] text-on-surface-variant">
        显示 {start}-{end} 条，共 {total} 条
      </span>
      <div className="flex flex-wrap items-center gap-2">
        <button
          type="button"
          disabled={page <= 1}
          onClick={() => onPageChange(page - 1)}
          className="h-9 px-3 rounded-full border border-hairline bg-surface-container-lowest text-[13px] disabled:opacity-40"
        >
          上一页
        </button>
        {pageNumbers.map((item) => (
          <button
            key={item}
            type="button"
            onClick={() => onPageChange(item)}
            className={`h-9 min-w-9 rounded-full border px-3 text-[13px] ${item === page ? 'border-primary bg-primary text-on-primary' : 'border-hairline bg-surface-container-lowest text-on-surface-variant'}`}
          >
            {item}
          </button>
        ))}
        <button
          type="button"
          disabled={page >= pages}
          onClick={() => onPageChange(page + 1)}
          className="h-9 px-3 rounded-full border border-hairline bg-surface-container-lowest text-[13px] disabled:opacity-40"
        >
          下一页
        </button>
      </div>
    </div>
  );
}

function IconButton({ label, icon: Icon, danger = false, onClick }: {
  label: string;
  icon: React.ComponentType<{ className?: string }>;
  danger?: boolean;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      title={label}
      className={`h-9 px-3 rounded-full border text-[13px] inline-flex items-center gap-1.5 ${danger ? 'border-error/30 text-error hover:bg-error/10' : 'border-primary/30 text-primary hover:bg-primary/10'}`}
    >
      <Icon className="w-4 h-4" />
      {label}
    </button>
  );
}

function ActionModal({ state, reason, onReasonChange, onClose, onSubmit }: {
  state: ActionModalState;
  reason: string;
  onReasonChange: (value: string) => void;
  onClose: () => void;
  onSubmit: () => void;
}) {
  const disabled = Boolean(state.requireReason && reason.trim().length === 0);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/30 px-4">
      <div className="w-full max-w-md rounded-lg border border-hairline bg-surface-container-lowest p-6 shadow-soft">
        <div className="mb-4">
          <h2 className="font-display-md text-[20px] text-on-surface">{state.title}</h2>
          {state.description && (
            <p className="mt-1 text-[14px] text-on-surface-variant line-clamp-2">{state.description}</p>
          )}
        </div>

        {state.requireReason ? (
          <textarea
            value={reason}
            onChange={(event) => onReasonChange(event.target.value)}
            rows={5}
            maxLength={255}
            placeholder={state.placeholder || '请输入原因'}
            className="w-full rounded-lg border border-hairline bg-surface-soft px-4 py-3 text-[14px] outline-none focus:border-primary"
          />
        ) : (
          <p className="rounded-lg bg-surface-soft px-4 py-3 text-[14px] text-on-surface-variant">确认执行该操作？</p>
        )}

        <div className="mt-5 flex justify-end gap-3">
          <button
            type="button"
            onClick={onClose}
            className="h-10 px-4 rounded-full border border-hairline text-[14px] text-on-surface-variant"
          >
            取消
          </button>
          <button
            type="button"
            disabled={disabled}
            onClick={onSubmit}
            className={`h-10 px-5 rounded-full text-[14px] disabled:opacity-50 ${state.danger ? 'bg-error text-white' : 'bg-primary text-on-primary'}`}
          >
            {state.submitLabel}
          </button>
        </div>
      </div>
    </div>
  );
}
