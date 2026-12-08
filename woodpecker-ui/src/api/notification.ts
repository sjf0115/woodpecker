import request from '@/utils/request'
import type { ApiResult } from '@/utils/request'

// ============================================================
// 通知配置相关接口
// 对应后端 NotificationController，路径前缀 /api/notification
// 所有响应经 @RefreshToken AOP 包装为 ResultMap：{ code, msg, data, token }
// 发送器(sender)=通知渠道配置；接收器(receiver)=某渠道下的收件人配置
// ============================================================

/** 通知发送器（对应后端 NotificationSender，camelCase） */
export interface NotificationSender {
  id: number
  workspaceId: number
  type: string
  name: string
  config?: string
  createBy?: number
  createTime?: string
  updateBy?: number
  updateTime?: string
}

/** 通知接收器（对应后端 NotificationReceiver） */
export interface NotificationReceiver {
  id: number
  workspaceId: number
  senderId: number
  type?: string
  config?: string
  createBy?: number
  createTime?: string
  updateBy?: number
  updateTime?: string
}

/** 通用分页结果（对应后端 PageResult<T>） */
export interface PageResult<T> {
  total: number
  records: T[]
  pageNumber: number
  pageSize: number
}

/** 单条渠道发送记录（对应后端 SlaNotificationResultRecord） */
export interface NotificationResultRecord {
  status?: boolean
  message?: string
}

/** 测试发送结果（对应后端 SlaNotificationResult） */
export interface NotificationResult {
  status: boolean
  records?: NotificationResultRecord[]
}

export const notificationApi = {
  // ==================== 插件 / 配置模板 ====================

  /** 支持的通知渠道类型集合(email/dingtalk/lark/wecombot) */
  supportPlugin: () => request.get<ApiResult<string[]>>('/notification/plugin/support'),

  /** 指定渠道的发送器配置 JSON 模板 */
  senderConfigJson: (type: string) =>
    request.get<ApiResult<string>>(`/notification/sender/config/${type}`),

  /** 指定渠道的接收器配置 JSON 模板 */
  receiverConfigJson: (type: string) =>
    request.get<ApiResult<string>>(`/notification/receiver/config/${type}`),

  // ==================== 发送器 CRUD ====================

  /** 发送器分页 */
  senderPage: (workspaceId: number, pageNumber = 1, pageSize = 10, searchVal?: string) =>
    request.get<ApiResult<PageResult<NotificationSender>>>('/notification/sender/page', {
      params: { workspaceId, pageNumber, pageSize, searchVal },
    }),

  /** 发送器列表（type 可选过滤） */
  senderList: (workspaceId: number, type?: string) =>
    request.get<ApiResult<NotificationSender[]>>('/notification/sender/list', {
      params: { workspaceId, type },
    }),

  /** 创建发送器，返回新 id */
  createSender: (data: { workspaceId: number; type: string; name: string; config?: string }) =>
    request.post<ApiResult<number>>('/notification/sender', data),

  /** 更新发送器 */
  updateSender: (data: {
    id: number
    workspaceId: number
    type: string
    name: string
    config?: string
  }) => request.put<ApiResult<boolean>>('/notification/sender', data),

  /** 删除发送器（级联删除其下接收器） */
  removeSender: (id: number) => request.delete<ApiResult<number>>(`/notification/sender/${id}`),

  // ==================== 接收器 CRUD ====================

  /** 接收器分页（senderId 可选过滤） */
  receiverPage: (workspaceId: number, senderId?: number, pageNumber = 1, pageSize = 10) =>
    request.get<ApiResult<PageResult<NotificationReceiver>>>('/notification/receiver/page', {
      params: { workspaceId, senderId, pageNumber, pageSize },
    }),

  /** 某发送器下的接收器列表 */
  receiverList: (senderId: number) =>
    request.get<ApiResult<NotificationReceiver[]>>(`/notification/receiver/list/${senderId}`),

  /** 创建接收器，返回新 id */
  createReceiver: (data: {
    workspaceId: number
    senderId: number
    type?: string
    config?: string
  }) => request.post<ApiResult<number>>('/notification/receiver', data),

  /** 更新接收器 */
  updateReceiver: (data: { id: number; senderId?: number; type?: string; config?: string }) =>
    request.put<ApiResult<boolean>>('/notification/receiver', data),

  /** 删除接收器 */
  removeReceiver: (id: number) => request.delete<ApiResult<number>>(`/notification/receiver/${id}`),

  // ==================== 测试发送 ====================

  /** 组装当前 workspace 全部通知配置并发送测试消息 */
  test: (data: { workspaceId: number; subject?: string; content?: string }) =>
    request.post<ApiResult<NotificationResult>>('/notification/test', data),
}
