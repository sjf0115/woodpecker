import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import request, { TOKEN_KEY, WORKSPACE_KEY } from '@/utils/request'

// ============================================================
// 用户状态（JWT 认证）
// 登录成功后将 JWT 存入 sessionStorage，由 request 实例的请求拦截器
// 自动注入 Authorization 头；后端 @RefreshToken 会滑动续期并回写新 token。
// 后端契约（ResultMap）：{ code:200, msg, data:<用户信息>, token:<jwt> }
// ============================================================

export interface User {
  id?: number
  /** 登录名 */
  userId: string
  /** 展示名 */
  userName?: string
  email?: string
  phone?: string
  admin?: boolean
  creator?: string
  gmtCreate?: string
}

export const useUserStore = defineStore('user', () => {
  // State
  const currentUser = ref<User | null>(null)
  const token = ref<string | null>(sessionStorage.getItem(TOKEN_KEY))
  const isLoggedIn = computed(() => !!token.value)

  function setToken(newToken: string | null) {
    token.value = newToken
    if (newToken) {
      sessionStorage.setItem(TOKEN_KEY, newToken)
    } else {
      sessionStorage.removeItem(TOKEN_KEY)
    }
  }

  // Actions

  /** 登录：POST /login，成功后保存 JWT 与当前用户 */
  async function login(userId: string, password: string): Promise<boolean> {
    try {
      const response = await request.post('/login', { userId, password })
      const result = response.data
      if (result.code === 200 && result.token) {
        setToken(result.token)
        currentUser.value =
          result.data && typeof result.data === 'object' ? (result.data as User) : { userId }
        return true
      }
      return false
    } catch (error) {
      console.error('Login error:', error)
      return false
    }
  }

  /** 退出登录：后端无 logout 端点，客户端清理 token 与上下文即可 */
  async function logout(): Promise<boolean> {
    setToken(null)
    currentUser.value = null
    sessionStorage.removeItem(WORKSPACE_KEY)
    return true
  }

  /** 校验登录状态：有本地 token 时拉取当前用户，成功则刷新用户信息 */
  async function checkLoginStatus(): Promise<boolean> {
    const savedToken = sessionStorage.getItem(TOKEN_KEY)
    if (!savedToken) {
      currentUser.value = null
      token.value = null
      return false
    }
    try {
      const response = await request.get('/user/current')
      const result = response.data
      if (result.code === 200 && result.data && typeof result.data === 'object') {
        currentUser.value = result.data as User
        token.value = sessionStorage.getItem(TOKEN_KEY)
        return true
      }
      currentUser.value = null
      return false
    } catch (error) {
      console.error('Check login status error:', error)
      currentUser.value = null
      return false
    }
  }

  /** 用户列表：GET /user/list */
  async function getUserList(): Promise<User[]> {
    try {
      const response = await request.get('/user/list')
      const result = response.data
      if (result.code === 200 && Array.isArray(result.data)) {
        return result.data as User[]
      }
      return []
    } catch (error) {
      console.error('Get user list error:', error)
      return []
    }
  }

  /** 创建用户：POST /user/create */
  async function createUser(userId: string, userName: string, password: string): Promise<boolean> {
    try {
      const response = await request.post('/user/create', { userId, userName, password })
      return response.data.code === 200
    } catch (error) {
      console.error('Create user error:', error)
      return false
    }
  }

  /** 禁用用户：PUT /user/disable/{userId} */
  async function disableUser(userId: string): Promise<boolean> {
    try {
      const response = await request.put(`/user/disable/${userId}`)
      return response.data.code === 200
    } catch (error) {
      console.error('Disable user error:', error)
      return false
    }
  }

  /** 注册：POST /register */
  async function register(user: {
    userId: string
    userName?: string
    password: string
    email?: string
    phone?: string
  }): Promise<boolean> {
    try {
      const response = await request.post('/register', user)
      return response.data.code === 200
    } catch (error) {
      console.error('Register error:', error)
      return false
    }
  }

  return {
    currentUser,
    token,
    isLoggedIn,
    setToken,
    login,
    logout,
    checkLoginStatus,
    getUserList,
    createUser,
    disableUser,
    register,
  }
})
