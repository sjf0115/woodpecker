// ============================================================
// 数据质量模块 API
// 对接后端 /api/quality 接口（见 QualityMetaController / QualityTemplateController /
// QualityRuleController / QualityTableConfigController / QualityMonitorController）。
// 统一返回 ApiResponse<T>：{ code, message, data }，与视图 res.data 取数保持一致。
// ============================================================
import request from '@/utils/request'
import type {
  ApiResponse,
  DashboardData,
  DQTreeNode,
  GuideStep,
  QualityRule,
  RuleTemplate,
  TemplateCategory,
  TableConfig,
  TemplateApplyConfig,
  QualityMonitor,
  RunRecord,
} from '@/types/dataQuality'

// ==================== 数据源树（列表页左侧通用） ====================

export const getDatasourceTree = () =>
  request.get<ApiResponse<DQTreeNode[]>>('/quality/tree').then((r) => r.data)

// ==================== 质量大盘 ====================

export const getGuideSteps = () =>
  request.get<ApiResponse<GuideStep[]>>('/quality/guide-steps').then((r) => r.data)

export const getDashboard = (params?: { time?: string; datasource?: string }) =>
  request
    .get<ApiResponse<DashboardData>>('/quality/dashboard', { params })
    .then((r) => r.data)

// ==================== 规则列表 ====================

export const getRuleList = (params?: Record<string, any>) =>
  request
    .post<ApiResponse<QualityRule[]>>('/quality/rule/list', params || {})
    .then((r) => r.data)

// 规则 CRUD
export const createRule = (data: Partial<QualityRule>) =>
  request.post<ApiResponse<QualityRule>>('/quality/rule', data).then((r) => r.data)
export const updateRule = (id: number, data: Partial<QualityRule>) =>
  request.put<ApiResponse<number>>(`/quality/rule/${id}`, data).then((r) => r.data)
export const deleteRule = (id: number) =>
  request.delete<ApiResponse<number>>(`/quality/rule/${id}`).then((r) => r.data)

// ==================== 规则模板库 ====================

export const getTemplateCategories = () =>
  request.get<ApiResponse<TemplateCategory[]>>('/quality/template/categories').then((r) => r.data)

export const getTemplateList = (params?: { category?: string; dimension?: string; keyword?: string }) =>
  request
    .post<ApiResponse<RuleTemplate[]>>('/quality/template/list', params || {})
    .then((r) => r.data)

export const getTemplateStats = () =>
  request
    .get<ApiResponse<{
      dimensionType: string
      relatedTemplateCount: number
      relatedRuleCount: number
      systemCount: number
      customCount: number
    }>>('/quality/template/stats')
    .then((r) => r.data)

// 模板 CRUD
export const createTemplate = (data: Partial<RuleTemplate>) =>
  request.post<ApiResponse<RuleTemplate>>('/quality/template', data).then((r) => r.data)
export const updateTemplate = (id: number, data: Partial<RuleTemplate>) =>
  request.put<ApiResponse<number>>(`/quality/template/${id}`, data).then((r) => r.data)
export const deleteTemplate = (id: number) =>
  request.delete<ApiResponse<number>>(`/quality/template/${id}`).then((r) => r.data)

// ==================== 按表配置 ====================

export const getTableConfigList = (params?: Record<string, any>) =>
  request
    .post<ApiResponse<TableConfig[]>>('/quality/table-config/list', params || {})
    .then((r) => r.data)

// 表配置 CRUD
export const createTableConfig = (data: Partial<TableConfig>) =>
  request.post<ApiResponse<TableConfig>>('/quality/table-config', data).then((r) => r.data)
export const updateTableConfig = (id: number, data: Partial<TableConfig>) =>
  request.put<ApiResponse<number>>(`/quality/table-config/${id}`, data).then((r) => r.data)
export const deleteTableConfig = (id: number) =>
  request.delete<ApiResponse<number>>(`/quality/table-config/${id}`).then((r) => r.data)

// ==================== 按模板配置 ====================

export const getTemplateApplyList = (_params?: Record<string, any>) =>
  request.get<ApiResponse<TemplateApplyConfig[]>>('/quality/template/apply-list').then((r) => r.data)

// ==================== 质量监控 ====================

export const getMonitorList = (params?: Record<string, any>) =>
  request
    .post<ApiResponse<QualityMonitor[]>>('/quality/monitor/list', params || {})
    .then((r) => r.data)

// 监控 CRUD
export const createMonitor = (data: Partial<QualityMonitor>) =>
  request.post<ApiResponse<QualityMonitor>>('/quality/monitor', data).then((r) => r.data)
export const updateMonitor = (id: number, data: Partial<QualityMonitor>) =>
  request.put<ApiResponse<number>>(`/quality/monitor/${id}`, data).then((r) => r.data)
export const updateMonitorStatus = (id: number, status: number) =>
  request.put<ApiResponse<number>>(`/quality/monitor/${id}/status?status=${status}`).then((r) => r.data)
export const deleteMonitor = (id: number) =>
  request.delete<ApiResponse<number>>(`/quality/monitor/${id}`).then((r) => r.data)

// ==================== 运行记录 ====================

export const getRunRecords = (params?: Record<string, any>) =>
  request
    .post<ApiResponse<RunRecord[]>>('/quality/run-record/list', params || {})
    .then((r) => r.data)
