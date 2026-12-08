<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useWorkspaceStore } from '@/stores/workspace'
import { workspaceApi, type WorkSpace, type WorkSpaceUser } from '@/api/workspace'

// ============================================================
// 工作空间管理页：空间 CRUD + 设为当前空间 + 成员邀请/移除（分页）
// 仿 UserListView 风格；数据均来自 WorkSpaceController(/api/workspace)
// ============================================================

const workspaceStore = useWorkspaceStore()

const loading = ref(false)
const selectedSpaceId = ref<number | null>(null)

// 成员分页
const memberLoading = ref(false)
const members = ref<WorkSpaceUser[]>([])
const pagination = reactive({ pageNumber: 1, pageSize: 10, total: 0 })

// 对话框
const createDialogVisible = ref(false)
const createForm = reactive({ name: '' })
const renameDialogVisible = ref(false)
const renameForm = reactive({ id: 0, name: '' })
const inviteDialogVisible = ref(false)
const inviteForm = reactive({ username: '', email: '' })

async function loadSpaces(keepSelection = true) {
  loading.value = true
  try {
    await workspaceStore.loadSpaceList()
    const list = workspaceStore.spaceList
    if (list.length === 0) {
      selectedSpaceId.value = null
      members.value = []
      pagination.total = 0
      return
    }
    if (!keepSelection || !list.some((s) => s.id === selectedSpaceId.value)) {
      selectedSpaceId.value = workspaceStore.currentWorkspaceId ?? list[0]?.id ?? null
    }
    await loadMembers()
  } finally {
    loading.value = false
  }
}

async function loadMembers() {
  if (selectedSpaceId.value === null) return
  memberLoading.value = true
  try {
    const response = await workspaceApi.userPage(
      selectedSpaceId.value,
      pagination.pageNumber,
      pagination.pageSize,
    )
    const result = response.data
    if (result.code === 200 && result.data) {
      members.value = result.data.records || []
      pagination.total = result.data.total || 0
    }
  } catch (error) {
    console.error('Load members error:', error)
  } finally {
    memberLoading.value = false
  }
}

function handleSelectSpace(row: WorkSpace) {
  selectedSpaceId.value = row.id
  pagination.pageNumber = 1
  loadMembers()
}

// 创建空间
function openCreate() {
  createForm.name = ''
  createDialogVisible.value = true
}

async function submitCreate() {
  const name = createForm.name.trim()
  if (!name) {
    ElMessage.warning('请输入空间名称')
    return
  }
  const ok = await workspaceStore.createWorkspace(name)
  if (ok) {
    ElMessage.success('创建成功')
    createDialogVisible.value = false
    selectedSpaceId.value = workspaceStore.currentWorkspaceId
    pagination.pageNumber = 1
    await loadSpaces(false)
  }
}

// 重命名
function openRename(row: WorkSpace) {
  renameForm.id = row.id
  renameForm.name = row.name
  renameDialogVisible.value = true
}

async function submitRename() {
  const name = renameForm.name.trim()
  if (!name) {
    ElMessage.warning('请输入空间名称')
    return
  }
  try {
    const response = await workspaceApi.update(renameForm.id, name)
    if (response.data.code === 200) {
      ElMessage.success('重命名成功')
      renameDialogVisible.value = false
      await loadSpaces()
    }
  } catch (error) {
    console.error('Rename workspace error:', error)
  }
}

// 删除
async function handleDelete(row: WorkSpace) {
  try {
    await ElMessageBox.confirm(`确定要删除工作空间 "${row.name}" 吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const response = await workspaceApi.remove(row.id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      if (selectedSpaceId.value === row.id) selectedSpaceId.value = null
      await loadSpaces(false)
    }
  } catch (error) {
    // 用户取消或请求失败（拦截器已提示）
  }
}

// 设为当前空间
function handleSetCurrent(row: WorkSpace) {
  workspaceStore.switchWorkspace(row.id)
  ElMessage.success(`已切换到 "${row.name}"`)
}

// 邀请成员
function openInvite() {
  if (selectedSpaceId.value === null) {
    ElMessage.warning('请先选择工作空间')
    return
  }
  inviteForm.username = ''
  inviteForm.email = ''
  inviteDialogVisible.value = true
}

async function submitInvite() {
  const username = inviteForm.username.trim()
  if (!username) {
    ElMessage.warning('请输入被邀请用户的登录名')
    return
  }
  try {
    const response = await workspaceApi.inviteUser(
      username,
      selectedSpaceId.value as number,
      inviteForm.email.trim() || undefined,
    )
    if (response.data.code === 200) {
      ElMessage.success('邀请成功')
      inviteDialogVisible.value = false
      await loadMembers()
    }
  } catch (error) {
    console.error('Invite user error:', error)
  }
}

// 移除成员
async function handleRemoveMember(row: WorkSpaceUser) {
  try {
    await ElMessageBox.confirm(
      `确定要将用户 "${row.userName || row.userId}" 移出该空间吗？`,
      '确认移除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      },
    )
    const response = await workspaceApi.removeUser(row.id, selectedSpaceId.value as number)
    if (response.data.code === 200) {
      ElMessage.success('已移除')
      await loadMembers()
    }
  } catch (error) {
    // 用户取消或请求失败（拦截器已提示）
  }
}

function handlePageChange(page: number) {
  pagination.pageNumber = page
  loadMembers()
}

function formatDate(dateStr?: string) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

onMounted(() => {
  loadSpaces()
})
</script>

<template>
  <div class="workspace-container">
    <div class="page-header">
      <h2>工作空间管理</h2>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>
        创建空间
      </el-button>
    </div>

    <el-row :gutter="20">
      <el-col :span="10">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <span>我的工作空间</span>
              <el-tag size="small" type="info">当前：{{ workspaceStore.currentWorkspaceName }}</el-tag>
            </div>
          </template>
          <el-table
            v-loading="loading"
            :data="workspaceStore.spaceList"
            stripe
            highlight-current-row
            style="width: 100%"
            @row-click="handleSelectSpace"
          >
            <el-table-column prop="name" label="空间名称" min-width="120" />
            <el-table-column label="创建时间" min-width="160">
              <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="210" fixed="right">
              <template #default="{ row }">
                <el-button
                  type="primary"
                  link
                  size="small"
                  :disabled="row.id === workspaceStore.currentWorkspaceId"
                  @click.stop="handleSetCurrent(row)"
                >
                  设为当前
                </el-button>
                <el-button type="primary" link size="small" @click.stop="openRename(row)">
                  重命名
                </el-button>
                <el-button type="danger" link size="small" @click.stop="handleDelete(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty
            v-if="!loading && workspaceStore.spaceList.length === 0"
            description="暂无工作空间"
          />
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <span>空间成员</span>
              <el-button
                type="primary"
                size="small"
                :disabled="selectedSpaceId === null"
                @click="openInvite"
              >
                <el-icon><Plus /></el-icon>
                邀请成员
              </el-button>
            </div>
          </template>
          <el-table v-loading="memberLoading" :data="members" stripe style="width: 100%">
            <el-table-column prop="userId" label="登录名" min-width="120" />
            <el-table-column prop="userName" label="用户名" min-width="120" />
            <el-table-column prop="email" label="邮箱" min-width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" link size="small" @click="handleRemoveMember(row)">
                  移除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty
            v-if="!memberLoading && members.length === 0"
            description="该空间暂无成员"
          />
          <div class="pagination-bar">
            <el-pagination
              layout="total, prev, pager, next"
              :total="pagination.total"
              :page-size="pagination.pageSize"
              :current-page="pagination.pageNumber"
              @current-change="handlePageChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 创建空间 -->
    <el-dialog v-model="createDialogVisible" title="创建工作空间" width="420px">
      <el-form label-width="80px">
        <el-form-item label="空间名称">
          <el-input
            v-model="createForm.name"
            placeholder="请输入空间名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">确定</el-button>
      </template>
    </el-dialog>

    <!-- 重命名空间 -->
    <el-dialog v-model="renameDialogVisible" title="重命名工作空间" width="420px">
      <el-form label-width="80px">
        <el-form-item label="空间名称">
          <el-input
            v-model="renameForm.name"
            placeholder="请输入空间名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="renameDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRename">确定</el-button>
      </template>
    </el-dialog>

    <!-- 邀请成员 -->
    <el-dialog v-model="inviteDialogVisible" title="邀请成员" width="420px">
      <el-form label-width="80px">
        <el-form-item label="登录名">
          <el-input v-model="inviteForm.username" placeholder="被邀请用户的登录名(userId)" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="inviteForm.email" placeholder="可选，用于校验用户" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inviteDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInvite">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.workspace-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.panel-card {
  min-height: 420px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-bar {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
