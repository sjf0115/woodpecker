import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { workspaceApi, type WorkSpace } from '@/api/workspace'
import { WORKSPACE_KEY } from '@/utils/request'

// ============================================================
// 工作空间状态（多租户切换）
// currentWorkspaceId 持久化到 sessionStorage(WORKSPACE_KEY)，
// request 请求拦截器会自动读取并以 workspace_id 头随业务请求发送，
// 后端 AuthenticationInterceptor 写入 ContextHolder 实现数据隔离。
// ============================================================

function readStoredWorkspaceId(): number | null {
  const raw = sessionStorage.getItem(WORKSPACE_KEY)
  if (!raw) return null
  const id = Number(raw)
  return Number.isFinite(id) ? id : null
}

export const useWorkspaceStore = defineStore('workspace', () => {
  // State
  const spaceList = ref<WorkSpace[]>([])
  const currentWorkspaceId = ref<number | null>(readStoredWorkspaceId())

  // Getters
  const currentWorkspace = computed<WorkSpace | null>(
    () => spaceList.value.find((s) => s.id === currentWorkspaceId.value) || null,
  )
  const currentWorkspaceName = computed<string>(
    () => currentWorkspace.value?.name || '默认空间',
  )

  // Actions

  /** 设置当前工作空间并持久化（供请求拦截器注入 workspace_id 头） */
  function setCurrentWorkspaceId(id: number | null) {
    currentWorkspaceId.value = id
    if (id !== null) {
      sessionStorage.setItem(WORKSPACE_KEY, String(id))
    } else {
      sessionStorage.removeItem(WORKSPACE_KEY)
    }
  }

  /** 拉取当前用户的工作空间列表，并确保选中一个有效空间 */
  async function loadSpaceList(): Promise<WorkSpace[]> {
    try {
      const response = await workspaceApi.list()
      const result = response.data
      if (result.code === 200 && Array.isArray(result.data)) {
        spaceList.value = result.data
        const stillExists = result.data.some((s) => s.id === currentWorkspaceId.value)
        if (!stillExists) {
          setCurrentWorkspaceId(result.data[0]?.id ?? null)
        }
      }
      return spaceList.value
    } catch (error) {
      console.error('Load workspace list error:', error)
      return []
    }
  }

  /** 切换工作空间 */
  function switchWorkspace(id: number) {
    setCurrentWorkspaceId(id)
  }

  /** 创建工作空间，成功后刷新列表并选中新空间 */
  async function createWorkspace(name: string): Promise<boolean> {
    try {
      const response = await workspaceApi.create(name)
      const result = response.data
      if (result.code === 200) {
        await loadSpaceList()
        if (typeof result.data === 'number') {
          setCurrentWorkspaceId(result.data)
        }
        return true
      }
      return false
    } catch (error) {
      console.error('Create workspace error:', error)
      return false
    }
  }

  /** 清空状态（退出登录时调用） */
  function clear() {
    spaceList.value = []
    setCurrentWorkspaceId(null)
  }

  return {
    spaceList,
    currentWorkspaceId,
    currentWorkspace,
    currentWorkspaceName,
    setCurrentWorkspaceId,
    loadSpaceList,
    switchWorkspace,
    createWorkspace,
    clear,
  }
})
