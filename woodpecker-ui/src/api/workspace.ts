import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

// ============================================================
// 工作空间（多租户）相关接口
// 对应后端 WorkSpaceController，路径前缀 /api/workspace
// 所有响应经 @RefreshToken AOP 包装为 ResultMap：{ code, msg, data, token }
// ============================================================

/** 工作空间（对应后端 WorkSpaceVO，camelCase） */
export interface WorkSpace {
  id: number
  name: string
  createBy?: number
  createTime?: string
  updateBy?: number
  updateTime?: string
}

/** 工作空间成员（对应后端 UserVO） */
export interface WorkSpaceUser {
  id: number
  userId: string
  userName?: string
  email?: string
  phone?: string
}

/** 通用分页结果（对应后端 PageResult<T>） */
export interface PageResult<T> {
  total: number
  records: T[]
  pageNumber: number
  pageSize: number
}

export const workspaceApi = {
  /** 当前用户所属工作空间列表 */
  list: () => request.get<ApiResult<WorkSpace[]>>('/workspace/list'),

  /** 创建工作空间，返回新空间 id */
  create: (name: string) => request.post<ApiResult<number>>('/workspace', { name }),

  /** 更新工作空间名称 */
  update: (id: number, name: string) =>
    request.put<ApiResult<boolean>>('/workspace', { id, name }),

  /** 删除工作空间 */
  remove: (id: number) => request.delete<ApiResult<number>>(`/workspace/${id}`),

  /** 邀请用户加入工作空间（按登录名匹配，email 可选校验） */
  inviteUser: (username: string, workspaceId: number, email?: string) =>
    request.post<ApiResult<number>>('/workspace/inviteUser', { username, email, workspaceId }),

  /** 将用户移出工作空间（DELETE 携带 JSON body） */
  removeUser: (userId: number, workspaceId: number) =>
    request.delete<ApiResult<boolean>>('/workspace/removeUser', { data: { userId, workspaceId } }),

  /** 工作空间成员分页 */
  userPage: (workspaceId: number, pageNumber = 1, pageSize = 10) =>
    request.get<ApiResult<PageResult<WorkSpaceUser>>>('/workspace/userPage', {
      params: { workspaceId, pageNumber, pageSize },
    }),
}
