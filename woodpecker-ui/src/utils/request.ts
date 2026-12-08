import axios from 'axios'
import type { AxiosInstance, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'

// ============================================================
// 统一 axios 实例（JWT 认证）
// 后端契约：
//  - ResultMap（认证域）：{ code, msg, data, token? }，code=200 成功
//  - Result（业务域 DataSource/Compare/Explorer）：{ code, message, data }，code=200 成功
//  - 鉴权失败：HTTP 200 + { code: 10010004(PLEASE_LOGIN), msg: '请登录' }
// 说明：woodpecker 后端未配置 vite 代理，直接使用绝对地址；后端已开启 CORS。
// ============================================================

/** 兼容 ResultMap(msg/token) 与 Result(message) 的统一响应体 */
export interface ApiResult<T = any> {
  code: number
  msg?: string
  message?: string
  data: T
  token?: string
}

/** 后端 Status.PLEASE_LOGIN 错误码，命中即需重新登录 */
const PLEASE_LOGIN_CODE = 10010004

/** sessionStorage 中存放 JWT token 的键 */
export const TOKEN_KEY = 'woodpecker_token'
/** sessionStorage 中存放当前工作空间 id 的键（多租户隔离，Task8 使用） */
export const WORKSPACE_KEY = 'woodpecker_workspace_id'

/** 后端 API 根地址（唯一来源，供 axios 与原生 fetch 复用，避免各处硬编码端口不一致） */
export const API_BASE = 'http://localhost:8081/api'

/**
 * 生成鉴权请求头（Authorization + workspace_id），供未走 axios 的原生 fetch 复用，
 * 与下方 axios 请求拦截器注入逻辑保持一致。
 */
export function authHeaders(): Record<string, string> {
  const headers: Record<string, string> = {}
  const token = sessionStorage.getItem(TOKEN_KEY)
  if (token) headers['Authorization'] = token
  const workspaceId = sessionStorage.getItem(WORKSPACE_KEY)
  if (workspaceId) headers['workspace_id'] = workspaceId
  return headers
}

const request: AxiosInstance = axios.create({
  baseURL: API_BASE,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 请求拦截器：注入 JWT token（Authorization 头）与当前工作空间（workspace_id 头）
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = sessionStorage.getItem(TOKEN_KEY)
    if (token) {
      config.headers = config.headers || ({} as any)
      // 后端 TokenManager.getClaims 会自动剥离 Bearer 前缀，此处直接发送原始 JWT
      config.headers['Authorization'] = token
    }
    const workspaceId = sessionStorage.getItem(WORKSPACE_KEY)
    if (workspaceId) {
      config.headers = config.headers || ({} as any)
      config.headers['workspace_id'] = workspaceId
    }
    return config
  },
  (error) => Promise.reject(error),
)

// 统一跳转到登录页（清理 token，避免在拦截器中引入 router 造成循环依赖）
function redirectToLogin() {
  sessionStorage.removeItem(TOKEN_KEY)
  if (window.location.pathname !== '/login') {
    window.location.href = '/login'
  }
}

// 响应拦截器：token 滑动续期 + 统一错误处理 + 鉴权失败跳转
request.interceptors.response.use(
  (response: AxiosResponse<ApiResult>) => {
    const { data } = response

    // token 滑动续期：后端 @RefreshToken AOP 会在响应体回写新 token
    if (data && data.token) {
      sessionStorage.setItem(TOKEN_KEY, data.token)
    }

    // 仅当响应体是带 code 的统一契约时才做业务码判断
    if (data && typeof data === 'object' && data.code !== undefined && data.code !== 200) {
      if (data.code === PLEASE_LOGIN_CODE) {
        redirectToLogin()
        return Promise.reject(new Error(data.msg || data.message || '请登录'))
      }
      const message = data.msg || data.message || '请求失败'
      ElMessage.error(message)
      return Promise.reject(new Error(message))
    }
    return response
  },
  (error) => {
    // HTTP 层错误（含 401/403）
    const status = error.response?.status
    if (status === 401 || status === 403) {
      redirectToLogin()
    }
    const message =
      error.response?.data?.msg ||
      error.response?.data?.message ||
      error.message ||
      '网络错误'
    ElMessage.error(message)
    return Promise.reject(error)
  },
)

export default request
