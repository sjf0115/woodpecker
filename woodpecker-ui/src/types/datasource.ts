// ============================================================
// 数据源管理相关类型定义
// 注意：woodpecker 后端使用 Jackson 默认序列化（camelCase），
//       与 profile-platform 的 Gson(snake_case) 不同，故此处字段均为 camelCase。
//       例外：数据对比配置 CompareScriptConfig 的 Java 字段本身即下划线风格，
//       其 JSON 保持 snake_case（见 CreateCompare.vue）。
// ============================================================

/** 统一响应体（对应后端 com.data.woodpecker.common.Result） */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/** 数据源（对应后端 DataSourceVO / DataSourceDTO，camelCase） */
export interface DataSource {
  id?: number
  status?: number
  datasourceId?: string
  datasourceName: string
  datasourceDesc?: string
  datasourceType?: string
  sourceType?: number
  owner?: string
  ownerName?: string
  creator?: string
  creatorName?: string
  modifier?: string
  modifierName?: string
  gmtCreate?: string
  gmtModified?: string
  /** 连接配置，后端存储为 JSON 字符串 */
  config?: string
}

/** 数据源列表查询参数（对应后端 DataSourceParam） */
export interface DataSourceQueryParams {
  datasourceName?: string
  datasourceType?: string
  status?: number
}

/** 数据源创建/编辑请求（对应后端 DataSourceRequest） */
export interface DataSourceRequest {
  datasourceName: string
  datasourceDesc?: string
  datasourceType: string
  owner?: string
  config?: string
}

/** 测试连接请求（对应后端 TestConnectionRequestParam） */
export interface TestConnectionRequest {
  type: string
  dataSourceParam: string
}

/** 插件类型项（对应后端 com.data.woodpecker.vo.Item） */
export interface ItemType {
  label: string
  key: string
}

// ==================== 动态表单（PluginParams） ====================

/** 表单组件类型（对应后端 FormType 描述值） */
export type FormType =
  | 'input'
  | 'radio'
  | 'select'
  | 'checkbox'
  | 'cascader'
  | 'textarea'
  | 'group'

/** 校验规则（对应后端 Validate） */
export interface ValidateRule {
  required?: boolean
  message?: string
  type?: string
  trigger?: string
  min?: number
  max?: number
  pattern?: string
}

/** 选项（select/radio/cascader） */
export interface ParamOption {
  label: string
  value: string | number | boolean
  disabled?: boolean
}

/** 组件属性（对应后端 InputParamsProps 等） */
export interface ParamProps {
  placeholder?: string
  size?: 'large' | 'default' | 'small'
  /** html 输入类型：text/password/textarea（对应后端 PropsType） */
  type?: string
  rows?: number
  disabled?: boolean
  [key: string]: any
}

/** 动态表单参数项（对应后端 PluginParams） */
export interface PluginParam {
  field: string
  type: FormType
  title: string
  value?: any
  props?: ParamProps
  validate?: ValidateRule[]
  options?: ParamOption[]
  emit?: string[]
  /** 条件展示：仅当指定字段等于指定值时才展示（对应后端 PluginParams.showWhen） */
  showWhen?: { field: string; value: any }
}

// ==================== 元数据浏览（Connector 实体，camelCase） ====================

/** 数据库信息 */
export interface DatabaseInfo {
  name: string
  type?: string
}

/** 数据表信息 */
export interface TableInfo {
  database: string
  name: string
  type?: string
  comment?: string
  owner?: string
  createTime?: string
}

/** 列信息 */
export interface ColumnInfo {
  name: string
  type: string
  comment?: string
  primaryKey?: boolean
}

/** 数据表列信息 */
export interface TableColumnInfo {
  database?: string
  table: string
  primaryKeys?: string[]
  columns: ColumnInfo[]
}
