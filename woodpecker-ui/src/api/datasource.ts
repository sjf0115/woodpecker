import request from '@/utils/request'
import type {
  ApiResponse,
  DataSource,
  DataSourceQueryParams,
  DataSourceRequest,
  TestConnectionRequest,
  ItemType,
  DatabaseInfo,
  TableInfo,
  TableColumnInfo,
} from '@/types/datasource'

// 数据源相关接口（对应后端 DataSourceController，路径前缀 /api/datasource）
export const dataSourceApi = {
  // 获取数据源列表（POST，body 为查询条件）
  getList: (params?: DataSourceQueryParams) => {
    return request.post<ApiResponse<DataSource[]>>('/datasource/list', params || {})
  },

  // 获取数据源详情
  getDetail: (datasourceId: string) => {
    return request.get<ApiResponse<DataSource>>(`/datasource/${datasourceId}/detail`)
  },

  // 创建数据源
  create: (data: DataSourceRequest) => {
    return request.post<ApiResponse<DataSource>>('/datasource', data)
  },

  // 更新数据源
  update: (datasourceId: string, data: DataSourceRequest) => {
    return request.put<ApiResponse<number>>(`/datasource/${datasourceId}`, data)
  },

  // 更新数据源状态（启用/停用）
  updateStatus: (datasourceId: string, status: number) => {
    return request.put<ApiResponse<number>>(`/datasource/${datasourceId}/status?status=${status}`)
  },

  // 删除数据源
  delete: (datasourceId: string) => {
    return request.delete<ApiResponse<number>>(`/datasource/${datasourceId}`)
  },

  // 测试连接
  testConnection: (data: TestConnectionRequest) => {
    return request.post<ApiResponse<string>>('/datasource/test', data)
  },

  // 获取数据库列表
  getDatabases: (datasourceId: string) => {
    return request.get<ApiResponse<DatabaseInfo[]>>(`/datasource/${datasourceId}/databases`)
  },

  // 获取数据表列表
  getTables: (datasourceId: string, database: string) => {
    return request.get<ApiResponse<TableInfo[]>>(
      `/datasource/${datasourceId}/${database}/tables`,
    )
  },

  // 获取数据表列信息
  getColumns: (datasourceId: string, database: string, table: string) => {
    return request.get<ApiResponse<TableColumnInfo>>(
      `/datasource/${datasourceId}/${database}/${table}/columns`,
    )
  },

  // 获取数据表分区（仅 Hive，非分区表返回空列表）
  getPartitions: (datasourceId: string, database: string, table: string) => {
    return request.get<ApiResponse<string[]>>(
      `/datasource/${datasourceId}/${database}/${table}/partitions`,
    )
  },
}

// 数据源类型相关接口（通过 Connector 插件动态提供）
export const dataSourceTypeApi = {
  // 获取所有支持的数据源类型（返回 Item[]：{ label, key }）
  getList: () => {
    return request.get<ApiResponse<ItemType[]>>('/datasource/type/list')
  },

  // 获取指定类型的动态表单配置（返回 JSON 字符串）
  getConfig: (type: string) => {
    return request.get<ApiResponse<string>>(`/datasource/config/${type}`)
  },
}
