// ============================================================
// 数据质量模块相关类型定义
// 后端接口尚未就绪，字段命名遵循项目 camelCase 约定（见 types/datasource.ts）。
// ============================================================
import type { ApiResponse } from './datasource'

export type { ApiResponse }

/** 质量维度 */
export type QualityDimension = '完整性' | '准确性' | '一致性' | '时效性' | '唯一性' | '有效性'

/** 规则重要程度：strong=强规则(阻塞)，weak=弱规则 */
export type RuleLevel = 'strong' | 'weak'

/** 校验/运行状态 */
export type CheckStatus = 'checking' | 'pass' | 'strong-red' | 'strong-orange' | 'weak-red' | 'weak-orange' | 'fail'

/** 数据源树节点 */
export interface DQTreeNode {
  id: string
  label: string
  type?: 'datasource' | 'database' | 'table' | 'category'
  count?: number
  children?: DQTreeNode[]
}

// ==================== 质量大盘 ====================

/** 维度通过率项 */
export interface DimensionPassRate {
  dimension: QualityDimension
  passed: number
  total: number
}

/** 流程引导步骤 */
export interface GuideStep {
  index: number
  title: string
  desc: string
}

/** 趋势分析柱（单时间点） */
export interface TrendPoint {
  label: string
  value: number
}

/** 运行状态分布项 */
export interface StatusSlice {
  key: CheckStatus
  label: string
  value: number
  color: string
}

/** TOP 质量问题表 */
export interface TopProblemTable {
  table: string
  project: string
  problemRuleCount: number
  strongRed: number
  strongOrange: number
}

/** TOP 质量问题负责人 */
export interface TopProblemOwner {
  rank: number
  owner: string
  problemRuleCount: number
  blockedRuleCount: number
  checkedRuleCount: number
  problemTableCount: number
}

/** 大盘聚合数据 */
export interface DashboardData {
  dimensionPassRate: number
  dimensions: DimensionPassRate[]
  focus: {
    configuredTableCount: number
    problemTableCount: number
    strongProblemTableCount: number
    weakProblemTableCount: number
  }
  trend: TrendPoint[]
  statusTotal: number
  statusDistribution: StatusSlice[]
  topProblemTables: TopProblemTable[]
  topProblemOwners: TopProblemOwner[]
}

// ==================== 规则列表 ====================

export interface QualityRule {
  id: number
  name: string
  level: RuleLevel
  table: string
  template: string
  dimension: QualityDimension
  source: string
  tags: string[]
}

// ==================== 规则模板库 ====================

export interface RuleTemplate {
  id: number
  name: string
  dimension: QualityDimension
  scope: string
  ruleCount: number
  desc: string
  category: 'system' | 'custom'
}

/** 模板库左侧维度分类 */
export interface TemplateCategory {
  name: string
  count: number
}

// ==================== 按表配置 ====================

export interface TableConfig {
  id: number
  tableName: string
  description: string
  path: string
  enabledRuleCount: number
  totalRuleCount: number
  owner: string
}

// ==================== 按模板配置 ====================

export interface TemplateApplyConfig {
  id: number
  name: string
  dimension: QualityDimension
  appliedTableCount: number
  ruleCount: number
  desc: string
}

// ==================== 质量监控 ====================

export interface QualityMonitor {
  id: number
  name: string
  description: string
  table: string
  tags: string[]
  trigger: string
}

// ==================== 运行记录 ====================

export interface RunRecord {
  id: number
  ruleName: string
  dimension: QualityDimension
  tags: string[]
  checkStatus: CheckStatus
  problemHandle: string
  handleStatus: string
  level: RuleLevel
}
