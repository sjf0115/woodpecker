<template>
  <div class="compare-list">
    <!-- 任务列表 -->
    <div class="section">
      <div class="section-title">
        数据对比任务
        <el-button type="primary" size="small" class="create-btn" @click="router.push('/compare/create')">
          + 新建对比
        </el-button>
      </div>
      <div class="section-content">
        <el-table :data="tasks" border size="small" v-loading="loadingTasks">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="name" label="任务名称" min-width="180" />
          <el-table-column label="对比模式" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="row.mode === 'TABLE' ? 'primary' : 'warning'">
                {{ row.mode === 'TABLE' ? '表模式' : 'SQL模式' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="statusType(row.status)">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="creator" label="创建人" width="100" />
          <el-table-column label="创建时间" width="170">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="220">
            <template #default="{ row }">
              <el-button link type="primary" size="small" :loading="executingId === row.id" @click="executeTask(row)">
                执行
              </el-button>
              <el-button link type="primary" size="small" @click="viewExecutions(row)">执行记录</el-button>
              <el-button link type="info" size="small" @click="viewConfig(row)">配置</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 执行记录 -->
    <div v-if="currentTask" class="section">
      <div class="section-title">执行记录 - {{ currentTask.name }}</div>
      <div class="section-content">
        <el-table :data="executions" border size="small" v-loading="loadingExecutions">
          <el-table-column prop="id" label="执行ID" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="statusType(row.status)">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="开始时间" width="170">
            <template #default="{ row }">{{ formatTime(row.startedAt) }}</template>
          </el-table-column>
          <el-table-column label="结束时间" width="170">
            <template #default="{ row }">{{ formatTime(row.finishedAt) }}</template>
          </el-table-column>
          <el-table-column prop="errorMsg" label="错误信息" min-width="200" show-overflow-tooltip />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button link type="primary" size="small" :disabled="!['SUCCESS', 'FAILED'].includes(row.status)"
                @click="viewResult(row)">
                查看结果
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 执行结果弹窗 -->
    <el-dialog v-model="resultVisible" title="对比结果" width="900px" top="5vh">
      <template v-if="result">
        <div v-if="result.execution?.status === 'FAILED'" class="failed-box">
          <el-alert type="error" :closable="false" :title="'执行失败: ' + (result.execution.errorMsg || '')" />
        </div>
        <!-- 概况卡片 -->
        <div v-if="result.summary" class="summary-cards">
          <div class="summary-card">
            <div class="card-value">{{ result.summary.source_rows ?? '-' }}</div>
            <div class="card-label">A 侧行数</div>
          </div>
          <div class="summary-card">
            <div class="card-value">{{ result.summary.target_rows ?? '-' }}</div>
            <div class="card-label">B 侧行数</div>
          </div>
          <div class="summary-card">
            <div class="card-value">{{ result.summary.matched_rows ?? '-' }}</div>
            <div class="card-label">唯一键匹配行数</div>
          </div>
          <div class="summary-card">
            <div class="card-value warn">{{ result.summary.only_in_source ?? '-' }}</div>
            <div class="card-label">仅 A 侧存在</div>
          </div>
          <div class="summary-card">
            <div class="card-value warn">{{ result.summary.only_in_target ?? '-' }}</div>
            <div class="card-label">仅 B 侧存在</div>
          </div>
          <div class="summary-card">
            <div class="card-value" :class="result.summary.pass ? 'pass' : 'fail'">
              {{ result.summary.match_rate != null ? (result.summary.match_rate * 100).toFixed(2) + '%' : '-' }}
            </div>
            <div class="card-label">匹配率（{{ result.summary.pass ? '通过' : '未通过' }}）</div>
          </div>
        </div>

        <!-- 字段级结果 -->
        <div class="result-subtitle">字段级 Diff 结果</div>
        <el-table :data="result.fieldResults || []" border size="small">
          <el-table-column prop="sourceField" label="A 侧字段" min-width="120" />
          <el-table-column prop="targetField" label="B 侧字段" min-width="120" />
          <el-table-column label="Diff 逻辑" width="110">
            <template #default="{ row }">
              {{ row.diffType === 'EQUAL' ? '等值匹配' : '差值绝对值' }}
            </template>
          </el-table-column>
          <el-table-column label="匹配行" width="90">
            <template #default="{ row }">{{ row.matchedRows ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="不匹配行" width="90">
            <template #default="{ row }">{{ row.mismatchedRows ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="差异率" width="100">
            <template #default="{ row }">
              {{ row.diffRatio != null ? (row.diffRatio * 100).toFixed(4) + '%' : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="是否通过" width="90" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="row.pass ? 'success' : 'danger'">{{ row.pass ? '通过' : '未通过' }}</el-tag>
            </template>
          </el-table-column>
        </el-table>

        <!-- Diff 明细 -->
        <template v-if="result.details && result.details.length">
          <div class="result-subtitle">Diff 明细（最多 1000 行，共 {{ result.details.length }} 行）</div>
          <el-table :data="result.details" border size="small" max-height="320">
            <el-table-column
              v-for="col in detailColumns"
              :key="col"
              :prop="col"
              :label="col"
              min-width="110"
              show-overflow-tooltip
            />
          </el-table>
        </template>

        <!-- 对比 SQL -->
        <template v-if="result.execution?.compareSql">
          <div class="result-subtitle">实际执行的对比 SQL</div>
          <pre class="sql-box">{{ result.execution.compareSql }}</pre>
        </template>
      </template>
    </el-dialog>

    <!-- 配置弹窗 -->
    <el-dialog v-model="configVisible" title="任务配置（脚本模式 JSON）" width="760px" top="5vh">
      <pre class="sql-box">{{ configText }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const API_BASE = 'http://localhost:8080/api'
const router = useRouter()

const tasks = ref<any[]>([])
const loadingTasks = ref(false)
const executingId = ref<number | null>(null)

const currentTask = ref<any>(null)
const executions = ref<any[]>([])
const loadingExecutions = ref(false)

const resultVisible = ref(false)
const result = ref<any>(null)
const configVisible = ref(false)
const configText = ref('')

let pollTimer: number | undefined

const detailColumns = computed(() => {
  const rows = result.value?.details
  if (!rows || !rows.length) return []
  return Object.keys(rows[0])
})

function statusType(status: string) {
  switch (status) {
    case 'SUCCESS': return 'success'
    case 'FAILED': return 'danger'
    case 'RUNNING': return 'warning'
    case 'PENDING': return 'info'
    default: return 'info'
  }
}

function formatTime(time: string) {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

async function fetchTasks() {
  loadingTasks.value = true
  try {
    const res = await fetch(`${API_BASE}/compare/list`)
    const data = await res.json()
    if (data.code === 200) {
      tasks.value = data.data || []
    }
  } catch {
    // 静默失败，轮询会重试
  } finally {
    loadingTasks.value = false
  }
}

async function fetchExecutions(taskId: number) {
  loadingExecutions.value = true
  try {
    const res = await fetch(`${API_BASE}/compare/executions?taskId=${taskId}`)
    const data = await res.json()
    if (data.code === 200) {
      executions.value = data.data || []
    }
  } catch {
    // 静默失败
  } finally {
    loadingExecutions.value = false
  }
}

async function executeTask(task: any) {
  executingId.value = task.id
  try {
    const res = await fetch(`${API_BASE}/compare/${task.id}/execute`, { method: 'POST' })
    const data = await res.json()
    if (data.code === 200) {
      ElMessage.success('已触发执行')
      currentTask.value = task
      await fetchExecutions(task.id)
      startPolling()
    } else {
      ElMessage.error(data.message || '执行失败')
    }
  } catch {
    ElMessage.error('执行请求失败')
  } finally {
    executingId.value = null
  }
}

function viewExecutions(task: any) {
  currentTask.value = task
  fetchExecutions(task.id)
  startPolling()
}

async function viewResult(execution: any) {
  try {
    const res = await fetch(`${API_BASE}/compare/execution/${execution.id}/result`)
    const data = await res.json()
    if (data.code === 200) {
      result.value = data.data
      resultVisible.value = true
    } else {
      ElMessage.error(data.message || '获取结果失败')
    }
  } catch {
    ElMessage.error('获取结果失败')
  }
}

function viewConfig(task: any) {
  try {
    configText.value = JSON.stringify(JSON.parse(task.configJson), null, 2)
  } catch {
    configText.value = task.configJson || ''
  }
  configVisible.value = true
}

// RUNNING/PENDING 状态轮询刷新
function startPolling() {
  stopPolling()
  pollTimer = window.setInterval(async () => {
    const hasRunning =
      tasks.value.some(t => ['RUNNING', 'PENDING'].includes(t.status)) ||
      executions.value.some(e => ['RUNNING', 'PENDING'].includes(e.status))
    if (!hasRunning) {
      stopPolling()
      return
    }
    await fetchTasks()
    if (currentTask.value) {
      await fetchExecutions(currentTask.value.id)
    }
  }, 3000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = undefined
  }
}

onMounted(fetchTasks)
onUnmounted(stopPolling)
</script>

<style scoped>
.compare-list {
  padding: 24px;
  max-width: 1200px;
}

.section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.create-btn {
  font-weight: 400;
}

.section-content {
  padding-left: 4px;
}

.summary-cards {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.summary-card {
  flex: 1;
  min-width: 120px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 12px 16px;
  text-align: center;
  background-color: #fafafa;
}

.card-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.card-value.warn {
  color: #e6a23c;
}

.card-value.pass {
  color: #67c23a;
}

.card-value.fail {
  color: #f56c6c;
}

.card-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.result-subtitle {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 16px 0 8px;
}

.failed-box {
  margin-bottom: 16px;
}

.sql-box {
  background-color: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 12px;
  font-size: 12px;
  font-family: 'SF Mono', Menlo, Consolas, monospace;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 260px;
  overflow: auto;
}
</style>
