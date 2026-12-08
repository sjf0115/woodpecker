<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useWorkspaceStore } from '@/stores/workspace'
import {
  notificationApi,
  type NotificationSender,
  type NotificationReceiver,
} from '@/api/notification'

// ============================================================
// 通知配置页：渠道(sender) CRUD + 收件人(receiver) CRUD + 测试发送
// 仿 WorkspaceView 双栏风格；数据来自 NotificationController(/api/notification)
// 按当前工作空间隔离（workspaceStore.currentWorkspaceId）
// ============================================================

const workspaceStore = useWorkspaceStore()

// 支持的渠道类型
const supportTypes = ref<string[]>([])

// 发送器（渠道）
const senderLoading = ref(false)
const senders = ref<NotificationSender[]>([])
const senderPagination = reactive({ pageNumber: 1, pageSize: 10, total: 0 })
const selectedSenderId = ref<number | null>(null)

// 接收器（收件人）
const receiverLoading = ref(false)
const receivers = ref<NotificationReceiver[]>([])
const receiverPagination = reactive({ pageNumber: 1, pageSize: 10, total: 0 })

// 发送器对话框
const senderDialogVisible = ref(false)
const senderDialogMode = ref<'create' | 'edit'>('create')
const senderForm = reactive({ id: 0, type: '', name: '', config: '' })
const senderConfigTemplate = ref('')

// 接收器对话框
const receiverDialogVisible = ref(false)
const receiverDialogMode = ref<'create' | 'edit'>('create')
const receiverForm = reactive({ id: 0, senderId: 0, type: '', config: '' })
const receiverConfigTemplate = ref('')

// 测试发送对话框
const testDialogVisible = ref(false)
const testForm = reactive({ subject: 'Woodpecker 通知测试', content: '这是一条来自 Woodpecker 的测试通知消息。' })

function currentWorkspaceId(): number | null {
  return workspaceStore.currentWorkspaceId
}

async function loadSupportTypes() {
  try {
    const response = await notificationApi.supportPlugin()
    const result = response.data
    if (result.code === 200 && Array.isArray(result.data)) {
      supportTypes.value = result.data
    }
  } catch (error) {
    console.error('Load support plugins error:', error)
  }
}

async function loadSenders(keepSelection = true) {
  const wsId = currentWorkspaceId()
  if (wsId === null) {
    senders.value = []
    senderPagination.total = 0
    return
  }
  senderLoading.value = true
  try {
    const response = await notificationApi.senderPage(
      wsId,
      senderPagination.pageNumber,
      senderPagination.pageSize,
    )
    const result = response.data
    if (result.code === 200 && result.data) {
      senders.value = result.data.records || []
      senderPagination.total = result.data.total || 0
      if (!keepSelection || !senders.value.some((s) => s.id === selectedSenderId.value)) {
        selectedSenderId.value = senders.value[0]?.id ?? null
      }
      await loadReceivers()
    }
  } catch (error) {
    console.error('Load senders error:', error)
  } finally {
    senderLoading.value = false
  }
}

async function loadReceivers() {
  const wsId = currentWorkspaceId()
  if (wsId === null || selectedSenderId.value === null) {
    receivers.value = []
    receiverPagination.total = 0
    return
  }
  receiverLoading.value = true
  try {
    const response = await notificationApi.receiverPage(
      wsId,
      selectedSenderId.value,
      receiverPagination.pageNumber,
      receiverPagination.pageSize,
    )
    const result = response.data
    if (result.code === 200 && result.data) {
      receivers.value = result.data.records || []
      receiverPagination.total = result.data.total || 0
    }
  } catch (error) {
    console.error('Load receivers error:', error)
  } finally {
    receiverLoading.value = false
  }
}

function handleSelectSender(row: NotificationSender) {
  selectedSenderId.value = row.id
  receiverPagination.pageNumber = 1
  loadReceivers()
}

// ==================== 发送器 CRUD ====================

async function loadSenderTemplate(type: string) {
  senderConfigTemplate.value = ''
  if (!type) return
  try {
    const response = await notificationApi.senderConfigJson(type)
    if (response.data.code === 200) {
      senderConfigTemplate.value = response.data.data || ''
    }
  } catch (error) {
    console.error('Load sender template error:', error)
  }
}

function openSenderCreate() {
  if (currentWorkspaceId() === null) {
    ElMessage.warning('请先选择工作空间')
    return
  }
  senderDialogMode.value = 'create'
  senderForm.id = 0
  senderForm.type = supportTypes.value[0] || ''
  senderForm.name = ''
  senderForm.config = ''
  senderConfigTemplate.value = ''
  loadSenderTemplate(senderForm.type)
  senderDialogVisible.value = true
}

function openSenderEdit(row: NotificationSender) {
  senderDialogMode.value = 'edit'
  senderForm.id = row.id
  senderForm.type = row.type
  senderForm.name = row.name
  senderForm.config = row.config || ''
  senderConfigTemplate.value = ''
  loadSenderTemplate(row.type)
  senderDialogVisible.value = true
}

function handleSenderTypeChange(type: string) {
  loadSenderTemplate(type)
}

function fillSenderTemplate() {
  if (!senderConfigTemplate.value) {
    ElMessage.info('该渠道暂无配置模板')
    return
  }
  senderForm.config = senderConfigTemplate.value
}

async function submitSender() {
  const wsId = currentWorkspaceId()
  if (wsId === null) {
    ElMessage.warning('请先选择工作空间')
    return
  }
  if (!senderForm.type) {
    ElMessage.warning('请选择渠道类型')
    return
  }
  if (!senderForm.name.trim()) {
    ElMessage.warning('请输入渠道名称')
    return
  }
  try {
    let response
    if (senderDialogMode.value === 'create') {
      response = await notificationApi.createSender({
        workspaceId: wsId,
        type: senderForm.type,
        name: senderForm.name.trim(),
        config: senderForm.config,
      })
    } else {
      response = await notificationApi.updateSender({
        id: senderForm.id,
        workspaceId: wsId,
        type: senderForm.type,
        name: senderForm.name.trim(),
        config: senderForm.config,
      })
    }
    if (response.data.code === 200) {
      ElMessage.success(senderDialogMode.value === 'create' ? '创建成功' : '更新成功')
      senderDialogVisible.value = false
      await loadSenders()
    }
  } catch (error) {
    console.error('Submit sender error:', error)
  }
}

async function handleDeleteSender(row: NotificationSender) {
  try {
    await ElMessageBox.confirm(
      `确定要删除渠道 "${row.name}" 吗？其下所有收件人配置将一并删除。`,
      '确认删除',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' },
    )
    const response = await notificationApi.removeSender(row.id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      if (selectedSenderId.value === row.id) selectedSenderId.value = null
      await loadSenders(false)
    }
  } catch (error) {
    // 用户取消或请求失败（拦截器已提示）
  }
}

// ==================== 接收器 CRUD ====================

async function loadReceiverTemplate(type: string) {
  receiverConfigTemplate.value = ''
  if (!type) return
  try {
    const response = await notificationApi.receiverConfigJson(type)
    if (response.data.code === 200) {
      receiverConfigTemplate.value = response.data.data || ''
    }
  } catch (error) {
    console.error('Load receiver template error:', error)
  }
}

function selectedSenderType(): string {
  const sender = senders.value.find((s) => s.id === selectedSenderId.value)
  return sender?.type || ''
}

function openReceiverCreate() {
  if (selectedSenderId.value === null) {
    ElMessage.warning('请先选择一个通知渠道')
    return
  }
  receiverDialogMode.value = 'create'
  receiverForm.id = 0
  receiverForm.senderId = selectedSenderId.value
  receiverForm.type = selectedSenderType()
  receiverForm.config = ''
  receiverConfigTemplate.value = ''
  loadReceiverTemplate(receiverForm.type)
  receiverDialogVisible.value = true
}

function openReceiverEdit(row: NotificationReceiver) {
  receiverDialogMode.value = 'edit'
  receiverForm.id = row.id
  receiverForm.senderId = row.senderId
  receiverForm.type = row.type || selectedSenderType()
  receiverForm.config = row.config || ''
  receiverConfigTemplate.value = ''
  loadReceiverTemplate(receiverForm.type)
  receiverDialogVisible.value = true
}

function fillReceiverTemplate() {
  if (!receiverConfigTemplate.value) {
    ElMessage.info('该渠道暂无配置模板')
    return
  }
  receiverForm.config = receiverConfigTemplate.value
}

async function submitReceiver() {
  const wsId = currentWorkspaceId()
  if (wsId === null) {
    ElMessage.warning('请先选择工作空间')
    return
  }
  if (receiverForm.senderId === null) {
    ElMessage.warning('请先选择通知渠道')
    return
  }
  try {
    let response
    if (receiverDialogMode.value === 'create') {
      response = await notificationApi.createReceiver({
        workspaceId: wsId,
        senderId: receiverForm.senderId,
        type: receiverForm.type,
        config: receiverForm.config,
      })
    } else {
      response = await notificationApi.updateReceiver({
        id: receiverForm.id,
        senderId: receiverForm.senderId,
        type: receiverForm.type,
        config: receiverForm.config,
      })
    }
    if (response.data.code === 200) {
      ElMessage.success(receiverDialogMode.value === 'create' ? '创建成功' : '更新成功')
      receiverDialogVisible.value = false
      await loadReceivers()
    }
  } catch (error) {
    console.error('Submit receiver error:', error)
  }
}

async function handleDeleteReceiver(row: NotificationReceiver) {
  try {
    await ElMessageBox.confirm('确定要删除该收件人配置吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const response = await notificationApi.removeReceiver(row.id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      await loadReceivers()
    }
  } catch (error) {
    // 用户取消或请求失败（拦截器已提示）
  }
}

// ==================== 测试发送 ====================

function openTest() {
  if (currentWorkspaceId() === null) {
    ElMessage.warning('请先选择工作空间')
    return
  }
  testDialogVisible.value = true
}

async function submitTest() {
  const wsId = currentWorkspaceId()
  if (wsId === null) return
  try {
    const response = await notificationApi.test({
      workspaceId: wsId,
      subject: testForm.subject,
      content: testForm.content,
    })
    const result = response.data
    if (result.code === 200) {
      if (result.data && result.data.status) {
        ElMessage.success('测试消息发送成功')
      } else {
        ElMessage.warning('测试消息发送完成，但部分渠道可能失败')
      }
      testDialogVisible.value = false
    }
  } catch (error) {
    console.error('Send test notification error:', error)
  }
}

// ==================== 分页 & 工具 ====================

function handleSenderPageChange(page: number) {
  senderPagination.pageNumber = page
  loadSenders()
}

function handleReceiverPageChange(page: number) {
  receiverPagination.pageNumber = page
  loadReceivers()
}

function formatDate(dateStr?: string) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

function truncate(text?: string, len = 40) {
  if (!text) return '-'
  return text.length > len ? text.slice(0, len) + '...' : text
}

onMounted(async () => {
  if (workspaceStore.spaceList.length === 0) {
    await workspaceStore.loadSpaceList()
  }
  await loadSupportTypes()
  await loadSenders(false)
})
</script>

<template>
  <div class="notification-container">
    <div class="page-header">
      <h2>通知配置</h2>
      <div class="header-actions">
        <el-tag size="small" type="info">当前空间：{{ workspaceStore.currentWorkspaceName }}</el-tag>
        <el-button type="success" plain @click="openTest">
          <el-icon><Promotion /></el-icon>
          测试发送
        </el-button>
      </div>
    </div>

    <el-row :gutter="20">
      <!-- 左：通知渠道（发送器） -->
      <el-col :span="11">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <span>通知渠道</span>
              <el-button type="primary" size="small" @click="openSenderCreate">
                <el-icon><Plus /></el-icon>
                新增渠道
              </el-button>
            </div>
          </template>
          <el-table
            v-loading="senderLoading"
            :data="senders"
            stripe
            highlight-current-row
            style="width: 100%"
            @row-click="handleSelectSender"
          >
            <el-table-column prop="name" label="渠道名称" min-width="120" />
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column label="创建时间" min-width="150">
              <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click.stop="openSenderEdit(row)">
                  编辑
                </el-button>
                <el-button type="danger" link size="small" @click.stop="handleDeleteSender(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!senderLoading && senders.length === 0" description="暂无通知渠道" />
          <div class="pagination-bar">
            <el-pagination
              layout="total, prev, pager, next"
              :total="senderPagination.total"
              :page-size="senderPagination.pageSize"
              :current-page="senderPagination.pageNumber"
              @current-change="handleSenderPageChange"
            />
          </div>
        </el-card>
      </el-col>

      <!-- 右：收件人（接收器） -->
      <el-col :span="13">
        <el-card class="panel-card">
          <template #header>
            <div class="card-header">
              <span>收件人配置</span>
              <el-button
                type="primary"
                size="small"
                :disabled="selectedSenderId === null"
                @click="openReceiverCreate"
              >
                <el-icon><Plus /></el-icon>
                新增收件人
              </el-button>
            </div>
          </template>
          <el-table v-loading="receiverLoading" :data="receivers" stripe style="width: 100%">
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column label="配置" min-width="220">
              <template #default="{ row }">{{ truncate(row.config) }}</template>
            </el-table-column>
            <el-table-column label="创建时间" min-width="150">
              <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="openReceiverEdit(row)">
                  编辑
                </el-button>
                <el-button type="danger" link size="small" @click="handleDeleteReceiver(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty
            v-if="!receiverLoading && receivers.length === 0"
            :description="selectedSenderId === null ? '请先选择左侧通知渠道' : '该渠道暂无收件人'"
          />
          <div class="pagination-bar">
            <el-pagination
              layout="total, prev, pager, next"
              :total="receiverPagination.total"
              :page-size="receiverPagination.pageSize"
              :current-page="receiverPagination.pageNumber"
              @current-change="handleReceiverPageChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 发送器对话框 -->
    <el-dialog
      v-model="senderDialogVisible"
      :title="senderDialogMode === 'create' ? '新增通知渠道' : '编辑通知渠道'"
      width="560px"
    >
      <el-form label-width="90px">
        <el-form-item label="渠道类型">
          <el-select
            v-model="senderForm.type"
            placeholder="请选择渠道类型"
            style="width: 100%"
            :disabled="senderDialogMode === 'edit'"
            @change="handleSenderTypeChange"
          >
            <el-option v-for="t in supportTypes" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="渠道名称">
          <el-input v-model="senderForm.name" placeholder="请输入渠道名称" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="渠道配置">
          <el-input
            v-model="senderForm.config"
            type="textarea"
            :rows="8"
            placeholder="渠道配置 JSON（如 SMTP/webhook 等）"
          />
          <div class="template-bar">
            <el-button size="small" text type="primary" @click="fillSenderTemplate">
              填充模板
            </el-button>
            <span v-if="senderConfigTemplate" class="template-hint">可点击“填充模板”获取该渠道配置样例</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="senderDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSender">确定</el-button>
      </template>
    </el-dialog>

    <!-- 接收器对话框 -->
    <el-dialog
      v-model="receiverDialogVisible"
      :title="receiverDialogMode === 'create' ? '新增收件人' : '编辑收件人'"
      width="560px"
    >
      <el-form label-width="90px">
        <el-form-item label="渠道类型">
          <el-input v-model="receiverForm.type" disabled />
        </el-form-item>
        <el-form-item label="收件配置">
          <el-input
            v-model="receiverForm.config"
            type="textarea"
            :rows="8"
            placeholder="收件人配置 JSON（如收件邮箱、@ 手机号等）"
          />
          <div class="template-bar">
            <el-button size="small" text type="primary" @click="fillReceiverTemplate">
              填充模板
            </el-button>
            <span v-if="receiverConfigTemplate" class="template-hint">可点击“填充模板”获取该渠道收件配置样例</span>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="receiverDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReceiver">确定</el-button>
      </template>
    </el-dialog>

    <!-- 测试发送对话框 -->
    <el-dialog v-model="testDialogVisible" title="测试发送" width="520px">
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="将使用当前空间已配置的全部渠道与收件人发送一条测试消息"
        style="margin-bottom: 16px"
      />
      <el-form label-width="70px">
        <el-form-item label="主题">
          <el-input v-model="testForm.subject" placeholder="消息主题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="testForm.content" type="textarea" :rows="4" placeholder="消息正文" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="testDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitTest">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.notification-container {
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

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.panel-card {
  min-height: 460px;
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

.template-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}

.template-hint {
  font-size: 12px;
  color: #909399;
}
</style>
