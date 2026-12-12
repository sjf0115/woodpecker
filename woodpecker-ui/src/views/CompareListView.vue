<template>
  <div class="compare-list-page">
    <!-- ==================== 顶部导航与操作区 ==================== -->
    <div class="page-header">
      <el-tabs v-model="activeTab" class="page-tabs">
        <el-tab-pane label="对比结果" name="result" />
        <el-tab-pane label="定时对比" name="schedule" />
      </el-tabs>
      <div class="header-actions">
        <el-button type="primary" :loading="refreshing" @click="onRefresh">刷新</el-button>
        <el-button type="primary" @click="router.push('/compare/create')">+ 新建对比</el-button>
      </div>
    </div>

    <!-- ==================== 定时对比 ==================== -->
    <template v-if="activeTab === 'schedule'">
      <div class="filter-bar">
        <el-button type="primary" @click="openScheduleDialog()">+ 新建调度</el-button>
        <el-button :loading="loadingSchedules" @click="loadSchedules">刷新</el-button>
      </div>
      <el-table :data="schedules" v-loading="loadingSchedules" border size="small" empty-text="暂无定时调度">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="taskName" label="对比任务" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">{{ row.taskName || ('任务#' + row.taskId) }}</template>
        </el-table-column>
        <el-table-column prop="cronExpression" label="cron 表达式" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              inline-prompt
              active-text="启"
              inactive-text="停"
              @change="(v: any) => toggleSchedule(row, !!v)"
            />
          </template>
        </el-table-column>
        <el-table-column label="下次触发时间" min-width="170">
          <template #default="{ row }">{{ row.nextFireTime || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openScheduleDialog(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="deleteSchedule(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </template>

    <template v-else>
      <!-- ==================== 筛选查询区 ==================== -->
      <div class="filter-bar">
        <div class="filter-item">
          <span class="filter-label">引擎</span>
          <el-select v-model="filter.engine" placeholder="请选择" clearable style="width: 150px" @change="resetPage">
            <el-option v-for="t in engineOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </div>
        <el-input
          v-model="filter.datasourceName"
          placeholder="请输入数据源名称"
          :prefix-icon="Search"
          clearable
          style="width: 200px"
          @input="resetPage"
        />
        <div class="filter-item">
          <span class="filter-label">提交日期</span>
          <el-date-picker
            v-model="filter.dateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
            @change="resetPage"
          />
        </div>
        <div class="filter-item">
          <span class="filter-label">运行状态</span>
          <el-select v-model="filter.status" placeholder="在这里进行选择" clearable style="width: 150px" @change="resetPage">
            <el-option label="运行成功" value="SUCCESS" />
            <el-option label="运行中" value="RUNNING" />
            <el-option label="运行失败" value="FAILED" />
            <el-option label="已终止" value="KILL" />
            <el-option label="等待中" value="CREATED" />
          </el-select>
        </div>
        <el-checkbox v-model="filter.onlyMine" @change="resetPage">我的对比</el-checkbox>
      </div>

      <!-- ==================== 数据列表区 ==================== -->
      <el-table :data="pagedTasks" v-loading="loadingTasks" border size="small" empty-text="暂无数据">
        <el-table-column prop="id" label="对比ID" width="80" />
        <el-table-column label="对比模式" width="90">
          <template #default="{ row }">{{ row.mode === 'TABLE' ? '表' : 'SQL' }}</template>
        </el-table-column>
        <el-table-column prop="engine" label="引擎" width="100" show-overflow-tooltip />
        <el-table-column label="数据源" min-width="170" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="two-line">
              <div class="line">A: {{ dsName(row.sourceId) }}</div>
              <div class="line">B: {{ dsName(row.targetId) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="对比分区" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="two-line">
              <div class="line">A: {{ joinPart(row.sourcePartition) }}</div>
              <div class="line">B: {{ joinPart(row.targetPartition) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="creator" label="操作人" width="100" show-overflow-tooltip />
        <el-table-column label="执行方式" width="90">
          <template #default="{ row }">{{ triggerLabel(row.id) }}</template>
        </el-table-column>
        <el-table-column label="提交时间" width="165">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="运行状态" width="100">
          <template #default="{ row }">
            <span class="status-text" :class="statusClass(row.status)">
              <el-icon v-if="row.status === 'RUNNING'" class="is-loading"><Loading /></el-icon>
              {{ statusLabel(row.status) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" :disabled="row.status !== 'SUCCESS'" @click="viewReport(row)">
              对比报告
            </el-button>
            <el-button link type="primary" size="small" @click="viewLog(row)">运行日志</el-button>
            <el-button
              v-if="row.status === 'RUNNING' || row.status === 'PENDING'"
              link
              type="danger"
              size="small"
              @click="killExecution(row)"
            >终止</el-button>
            <el-dropdown trigger="click" @command="(cmd: string) => onCommand(cmd, row)">
              <el-button link type="primary" size="small" class="more-btn">...</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="copy">复制</el-dropdown-item>
                  <el-dropdown-item command="rerun" :disabled="row.status === 'RUNNING'">重跑</el-dropdown-item>
                  <el-dropdown-item command="share">分享</el-dropdown-item>
                  <el-dropdown-item command="sql">查看SQL</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <!-- ==================== 底部分页区 ==================== -->
      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="page.num"
          v-model:page-size="page.size"
          :total="filteredTasks.length"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, prev, pager, next, sizes"
          background
        />
      </div>
    </template>

    <!-- ==================== 对比报告弹窗 ==================== -->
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

    <!-- ==================== 查看SQL弹窗 ==================== -->
    <el-dialog v-model="sqlVisible" title="对比 SQL" width="760px" top="8vh">
      <pre class="sql-box">{{ sqlText || '暂无 SQL（任务尚未执行）' }}</pre>
    </el-dialog>

    <!-- ==================== 运行日志弹窗 ==================== -->
    <el-dialog v-model="logVisible" title="运行日志" width="860px" top="6vh" @closed="stopLogPolling">
      <div class="log-toolbar">
        <span class="log-hint">执行 #{{ logExecutionId }}{{ logPolling ? '（实时刷新中）' : '' }}</span>
        <el-button size="small" @click="fetchLog(true)">刷新</el-button>
      </div>
      <pre ref="logBoxRef" class="log-box">{{ logContent || '暂无日志' }}</pre>
    </el-dialog>

    <!-- ==================== 新建/编辑调度弹窗 ==================== -->
    <el-dialog
      v-model="scheduleDialogVisible"
      :title="scheduleForm.id ? '编辑定时调度' : '新建定时调度'"
      width="560px"
    >
      <el-form :model="scheduleForm" label-width="100px">
        <el-form-item label="对比任务">
          <el-select
            v-model="scheduleForm.taskId"
            placeholder="请选择对比任务"
            :disabled="!!scheduleForm.id"
            style="width: 100%"
          >
            <el-option v-for="t in tasks" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="cron 表达式">
          <el-input v-model="scheduleForm.cronExpression" placeholder="如 0 0/5 * * * ?（每5分钟）" />
        </el-form-item>
        <el-form-item>
          <el-button size="small" @click="previewCron">预览未来触发时间</el-button>
          <div v-if="cronPreview.length" class="cron-preview">
            <div v-for="(t, i) in cronPreview" :key="i" class="cron-preview-item">{{ i + 1 }}. {{ t }}</div>
          </div>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="scheduleForm.enabled" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingSchedule" @click="saveSchedule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Loading } from '@element-plus/icons-vue'
import { API_BASE, authHeaders } from '@/utils/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// ==================== 状态 ====================

/** 列表行（任务维度 + configJson 解析出的展示字段） */
interface TaskRow {
  id: number
  name: string
  mode: string
  status: string
  creator: string
  createdAt: string
  engine: string
  sourceId: string | null
  targetId: string | null
  sourcePartition: string[]
  targetPartition: string[]
}

const activeTab = ref<'result' | 'schedule'>('result')
const tasks = ref<TaskRow[]>([])
const loadingTasks = ref(false)
const refreshing = ref(false)

const filter = reactive({
  engine: '',
  datasourceName: '',
  dateRange: null as string[] | null,
  status: '',
  onlyMine: true,
})
const page = reactive({ num: 1, size: 10 })

const engineOptions = ref<string[]>([])
const dsNameMap = ref<Record<string, string>>({})

const resultVisible = ref(false)
const result = ref<any>(null)
const sqlVisible = ref(false)
const sqlText = ref('')

/** taskId → 最近一次执行记录（执行方式列展示 trigger_type） */
const execMap = ref<Record<number, any>>({})

// ==================== 运行日志 ====================
const logVisible = ref(false)
const logExecutionId = ref<number>(0)
const logContent = ref('')
const logOffset = ref(0)
const logPolling = ref(false)
const logBoxRef = ref<HTMLElement | null>(null)
let logTimer: number | undefined

// ==================== 定时调度 ====================
const schedules = ref<any[]>([])
const loadingSchedules = ref(false)
const scheduleDialogVisible = ref(false)
const savingSchedule = ref(false)
const cronPreview = ref<string[]>([])
const scheduleForm = reactive({
  id: null as number | null,
  taskId: null as number | null,
  cronExpression: '',
  enabled: false,
})

let pollTimer: number | undefined
let refreshTimer: number | undefined

const detailColumns = computed(() => {
  const rows = result.value?.details
  if (!rows || !rows.length) return []
  return Object.keys(rows[0])
})

// ==================== 筛选与分页（内存） ====================

const filteredTasks = computed(() => {
  const myName = userStore.currentUser?.userId || ''
  const kw = filter.datasourceName.trim().toLowerCase()
  const [start, end] = filter.dateRange || []
  const list = tasks.value.filter(row => {
    if (filter.engine && row.engine !== filter.engine) return false
    if (kw) {
      const a = dsName(row.sourceId).toLowerCase()
      const b = dsName(row.targetId).toLowerCase()
      if (!a.includes(kw) && !b.includes(kw)) return false
    }
    if (start && end) {
      const day = (row.createdAt || '').substring(0, 10)
      if (day < start || day > end) return false
    }
    if (filter.status && row.status !== filter.status) return false
    if (filter.onlyMine && myName && row.creator !== myName) return false
    return true
  })
  return list.sort((x, y) => (y.createdAt || '').localeCompare(x.createdAt || ''))
})

const pagedTasks = computed(() => {
  const startIdx = (page.num - 1) * page.size
  return filteredTasks.value.slice(startIdx, startIdx + page.size)
})

function resetPage() {
  page.num = 1
}

// ==================== 展示辅助 ====================

function dsName(id: string | null) {
  if (!id) return '-'
  return dsNameMap.value[id] || id
}

function joinPart(parts: string[]) {
  return parts && parts.length ? parts.join(',') : '-'
}

function statusLabel(status: string) {
  switch (status) {
    case 'SUCCESS': return '运行成功'
    case 'RUNNING': return '运行中'
    case 'FAILED': return '运行失败'
    case 'KILL': return '已终止'
    default: return '等待中'
  }
}

function statusClass(status: string) {
  switch (status) {
    case 'SUCCESS': return 'st-success'
    case 'RUNNING': return 'st-running'
    case 'FAILED': return 'st-failed'
    case 'KILL': return 'st-kill'
    default: return 'st-waiting'
  }
}

function formatTime(time: string) {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

// ==================== 数据加载 ====================

/** 解析 configJson 提取展示字段（引擎/数据源ID/分区） */
function parseConfig(row: any): Partial<TaskRow> {
  try {
    const cfg = JSON.parse(row.configJson || '{}')
    return {
      engine: cfg.source?.type || '-',
      sourceId: cfg.source?.datasource_id ?? null,
      targetId: cfg.target?.datasource_id ?? null,
      sourcePartition: cfg.source?.partition || [],
      targetPartition: cfg.target?.partition || [],
    }
  } catch {
    return { engine: '-', sourceId: null, targetId: null, sourcePartition: [], targetPartition: [] }
  }
}

async function fetchTasks() {
  loadingTasks.value = true
  try {
    const res = await fetch(`${API_BASE}/compare/list`, { headers: authHeaders() })
    const data = await res.json()
    if (data.code === 200) {
      tasks.value = (data.data || []).map((t: any) => ({
        id: t.id,
        name: t.name,
        mode: t.mode,
        status: t.status,
        creator: t.creator,
        createdAt: t.createdAt,
        ...parseConfig(t),
      }))
    }
  } catch {
    // 静默失败，轮询会重试
  } finally {
    loadingTasks.value = false
  }
}

/** 引擎选项 + datasource_id→名称 映射 */
async function loadDsMeta() {
  try {
    const res = await fetch(`${API_BASE}/datasource/type/list`, { headers: authHeaders() })
    const data = await res.json()
    if (data.code !== 200 || !Array.isArray(data.data)) return
    const types: string[] = data.data.map((t: any) => t.key ?? t)
    engineOptions.value = types
    const map: Record<string, string> = {}
    await Promise.all(types.map(async type => {
      const r = await fetch(`${API_BASE}/datasource/list`, {
        method: 'POST',
        headers: { ...authHeaders(), 'Content-Type': 'application/json' },
        body: JSON.stringify({ datasourceType: type }),
      })
      const d = await r.json()
      if (d.code === 200 && Array.isArray(d.data)) {
        for (const ds of d.data) {
          if (ds.datasource_id) map[ds.datasource_id] = ds.datasource_name || ds.datasource_id
        }
      }
    }))
    dsNameMap.value = map
  } catch {
    // 元数据加载失败不阻塞列表展示（名称回退显示 ID）
  }
}

/** 刷新按钮：300ms 防抖 */
function onRefresh() {
  if (refreshTimer) window.clearTimeout(refreshTimer)
  refreshTimer = window.setTimeout(async () => {
    refreshing.value = true
    try {
      await Promise.all([fetchTasks(), loadDsMeta()])
    } finally {
      refreshing.value = false
    }
  }, 300)
}

// ==================== 行操作 ====================

/** 懒加载最近一次执行记录 */
async function latestExecution(taskId: number): Promise<any | null> {
  const res = await fetch(`${API_BASE}/compare/executions?taskId=${taskId}`, { headers: authHeaders() })
  const data = await res.json()
  if (data.code !== 200 || !Array.isArray(data.data) || !data.data.length) return null
  return data.data.reduce((a: any, b: any) => ((a.id ?? 0) > (b.id ?? 0) ? a : b))
}

async function openReport(executionId: number) {
  try {
    const res = await fetch(`${API_BASE}/compare/execution/${executionId}/result`, { headers: authHeaders() })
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

async function viewReport(row: TaskRow) {
  const exec = await latestExecution(row.id)
  if (!exec) {
    ElMessage.warning('暂无执行记录')
    return
  }
  await openReport(exec.id)
}

async function viewSql(row: TaskRow) {
  const exec = await latestExecution(row.id)
  sqlText.value = exec?.compareSql || ''
  sqlVisible.value = true
}

async function share(row: TaskRow) {
  const exec = await latestExecution(row.id)
  if (!exec) {
    ElMessage.warning('暂无执行记录，无法分享')
    return
  }
  const url = `${window.location.origin}/compare?executionId=${exec.id}`
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('报告地址已复制到剪贴板')
  } catch {
    ElMessage.error('复制失败，请手动复制: ' + url)
  }
}

async function rerun(row: TaskRow) {
  try {
    await ElMessageBox.confirm(`确认重跑对比任务「${row.name}」吗？`, '重跑确认', {
      type: 'warning',
      confirmButtonText: '确认重跑',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  try {
    const res = await fetch(`${API_BASE}/compare/${row.id}/execute`, { method: 'POST', headers: authHeaders() })
    const data = await res.json()
    if (data.code === 200) {
      ElMessage.success('已触发重跑')
      await fetchTasks()
      startPolling()
    } else {
      ElMessage.error(data.message || '重跑失败')
    }
  } catch {
    ElMessage.error('重跑请求失败')
  }
}

function onCommand(cmd: string, row: TaskRow) {
  if (cmd === 'copy') {
    router.push(`/compare/create?copyFrom=${row.id}`)
  } else if (cmd === 'rerun') {
    rerun(row)
  } else if (cmd === 'share') {
    share(row)
  } else if (cmd === 'sql') {
    viewSql(row)
  }
}

// ==================== 执行方式 / 终止 / 日志 ====================

/** 执行方式标签：按最近一次执行的 trigger_type 显示 手动/定时 */
function triggerLabel(taskId: number) {
  const exec = execMap.value[taskId]
  if (!exec) return '-'
  return exec.triggerType === 'SCHEDULE' ? '定时' : '手动'
}

/** 拉取最近执行记录（workspace 最近 50 条），构建 taskId→最新执行映射 */
async function loadExecutions() {
  try {
    const res = await fetch(`${API_BASE}/compare/executions`, { headers: authHeaders() })
    const data = await res.json()
    if (data.code === 200 && Array.isArray(data.data)) {
      const map: Record<number, any> = {}
      for (const e of data.data) {
        if (e.taskId == null) continue
        const cur = map[e.taskId]
        if (!cur || (e.id ?? 0) > (cur.id ?? 0)) map[e.taskId] = e
      }
      execMap.value = map
    }
  } catch {
    // 静默失败
  }
}

/** 终止执行：取最近执行→校验 RUNNING/PENDING→confirm→kill API */
async function killExecution(row: TaskRow) {
  const exec = await latestExecution(row.id)
  if (!exec) {
    ElMessage.warning('暂无执行记录')
    return
  }
  if (exec.status !== 'RUNNING' && exec.status !== 'PENDING') {
    ElMessage.warning('该执行已结束，无法终止')
    await Promise.all([fetchTasks(), loadExecutions()])
    return
  }
  try {
    await ElMessageBox.confirm(`确认终止对比任务「${row.name}」的执行吗？`, '终止确认', {
      type: 'warning',
      confirmButtonText: '确认终止',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  try {
    const res = await fetch(`${API_BASE}/compare/execution/${exec.id}/kill`, { method: 'POST', headers: authHeaders() })
    const data = await res.json()
    if (data.code === 200) {
      ElMessage.success('已提交终止指令')
      await Promise.all([fetchTasks(), loadExecutions()])
      startPolling()
    } else {
      ElMessage.error(data.message || '终止失败')
    }
  } catch {
    ElMessage.error('终止请求失败')
  }
}

/** 打开运行日志弹窗：拉全量，运行中则 3s 增量轮询 */
async function viewLog(row: TaskRow) {
  const exec = await latestExecution(row.id)
  if (!exec) {
    ElMessage.warning('暂无执行记录')
    return
  }
  logExecutionId.value = exec.id
  logContent.value = ''
  logOffset.value = 0
  logVisible.value = true
  await fetchLog(true)
  if (exec.status === 'RUNNING' || exec.status === 'PENDING') {
    startLogPolling()
  }
}

/** 拉取日志：reset= true 从头拉；否则按 offsetLine 游标增量拉 */
async function fetchLog(reset = false) {
  if (!logExecutionId.value) return
  if (reset) {
    logOffset.value = 0
    logContent.value = ''
  }
  try {
    const res = await fetch(
      `${API_BASE}/compare/execution/${logExecutionId.value}/log?offsetLine=${logOffset.value}`,
      { headers: authHeaders() },
    )
    const data = await res.json()
    if (data.code === 200 && data.data) {
      if (data.data.content) {
        logContent.value += data.data.content
        scrollLogToBottom()
      }
      logOffset.value = data.data.offsetLine ?? logOffset.value
    }
  } catch {
    // 静默失败，轮询会重试
  }
}

function scrollLogToBottom() {
  nextTick(() => {
    if (logBoxRef.value) logBoxRef.value.scrollTop = logBoxRef.value.scrollHeight
  })
}

function startLogPolling() {
  stopLogPolling()
  logPolling.value = true
  logTimer = window.setInterval(() => fetchLog(false), 3000)
}

function stopLogPolling() {
  logPolling.value = false
  if (logTimer) {
    clearInterval(logTimer)
    logTimer = undefined
  }
}

// ==================== 定时调度 ====================

async function loadSchedules() {
  loadingSchedules.value = true
  try {
    const res = await fetch(`${API_BASE}/compare/schedule/list`, { headers: authHeaders() })
    const data = await res.json()
    if (data.code === 200) schedules.value = data.data || []
  } catch {
    // 静默失败
  } finally {
    loadingSchedules.value = false
  }
}

function openScheduleDialog(row?: any) {
  cronPreview.value = []
  if (row) {
    scheduleForm.id = row.id
    scheduleForm.taskId = row.taskId
    scheduleForm.cronExpression = row.cronExpression
    scheduleForm.enabled = row.status === 1
  } else {
    scheduleForm.id = null
    scheduleForm.taskId = null
    scheduleForm.cronExpression = ''
    scheduleForm.enabled = false
  }
  scheduleDialogVisible.value = true
}

async function previewCron() {
  const cron = scheduleForm.cronExpression.trim()
  if (!cron) {
    ElMessage.warning('请输入 cron 表达式')
    return
  }
  try {
    const res = await fetch(
      `${API_BASE}/compare/schedule/preview-cron?cron=${encodeURIComponent(cron)}`,
      { headers: authHeaders() },
    )
    const data = await res.json()
    if (data.code === 200) {
      cronPreview.value = data.data || []
    } else {
      cronPreview.value = []
      ElMessage.error(data.message || 'cron 预览失败')
    }
  } catch {
    ElMessage.error('cron 预览请求失败')
  }
}

async function saveSchedule() {
  if (!scheduleForm.taskId) {
    ElMessage.warning('请选择对比任务')
    return
  }
  if (!scheduleForm.cronExpression.trim()) {
    ElMessage.warning('请输入 cron 表达式')
    return
  }
  const payload = {
    id: scheduleForm.id,
    taskId: scheduleForm.taskId,
    cronExpression: scheduleForm.cronExpression.trim(),
    status: scheduleForm.enabled ? 1 : 0,
  }
  savingSchedule.value = true
  try {
    const url = scheduleForm.id ? `${API_BASE}/compare/schedule/update` : `${API_BASE}/compare/schedule/create`
    const method = scheduleForm.id ? 'PUT' : 'POST'
    const res = await fetch(url, {
      method,
      headers: { ...authHeaders(), 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    })
    const data = await res.json()
    if (data.code === 200) {
      ElMessage.success('保存成功')
      scheduleDialogVisible.value = false
      await loadSchedules()
    } else {
      ElMessage.error(data.message || '保存失败')
    }
  } catch {
    ElMessage.error('保存请求失败')
  } finally {
    savingSchedule.value = false
  }
}

async function toggleSchedule(row: any, val: boolean) {
  const status = val ? 1 : 0
  try {
    const res = await fetch(`${API_BASE}/compare/schedule/${row.id}/status?status=${status}`, {
      method: 'PUT',
      headers: authHeaders(),
    })
    const data = await res.json()
    if (data.code === 200) {
      ElMessage.success(status === 1 ? '已启用' : '已停用')
    } else {
      ElMessage.error(data.message || '操作失败')
    }
  } catch {
    ElMessage.error('操作请求失败')
  } finally {
    await loadSchedules()
  }
}

async function deleteSchedule(row: any) {
  try {
    await ElMessageBox.confirm(
      `确认删除任务「${row.taskName || row.taskId}」的定时调度吗？`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' },
    )
  } catch {
    return
  }
  try {
    const res = await fetch(`${API_BASE}/compare/schedule/${row.id}`, { method: 'DELETE', headers: authHeaders() })
    const data = await res.json()
    if (data.code === 200) {
      ElMessage.success('已删除')
      await loadSchedules()
    } else {
      ElMessage.error(data.message || '删除失败')
    }
  } catch {
    ElMessage.error('删除请求失败')
  }
}

// ==================== 轮询与生命周期 ====================

// RUNNING 状态轮询刷新
function startPolling() {
  stopPolling()
  pollTimer = window.setInterval(async () => {
    if (!tasks.value.some(t => t.status === 'RUNNING')) {
      stopPolling()
      return
    }
    await fetchTasks()
  }, 3000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = undefined
  }
}

onMounted(async () => {
  if (!userStore.currentUser) {
    await userStore.checkLoginStatus()
  }
  await Promise.all([fetchTasks(), loadDsMeta(), loadExecutions()])
  startPolling()
  // 分享链接回填：?executionId=xxx 直接打开对比报告
  const execId = Number(route.query.executionId)
  if (execId) {
    await openReport(execId)
  }
})

// 切换到定时对比 tab 时加载调度列表
watch(activeTab, (tab) => {
  if (tab === 'schedule') loadSchedules()
})

onUnmounted(() => {
  stopPolling()
  stopLogPolling()
})
</script>

<style scoped>
.compare-list-page {
  padding: 16px 24px;
}

.page-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.page-tabs {
  flex: 1;
}

.page-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.header-actions {
  display: flex;
  gap: 8px;
  padding-top: 4px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  padding: 16px 0;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}

.two-line .line {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 20px;
}

.status-text {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
}

.st-success { color: #67c23a; }
.st-running { color: #409eff; }
.st-failed { color: #f56c6c; }
.st-kill { color: #909399; }
.st-waiting { color: #909399; }

.log-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.log-hint {
  font-size: 13px;
  color: #606266;
}

.log-box {
  background-color: #1e1e1e;
  color: #d4d4d4;
  border-radius: 4px;
  padding: 12px;
  font-size: 12px;
  line-height: 1.6;
  font-family: 'SF Mono', Menlo, Consolas, monospace;
  white-space: pre-wrap;
  word-break: break-all;
  height: 460px;
  overflow: auto;
}

.cron-preview {
  margin-top: 8px;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  width: 100%;
}

.cron-preview-item {
  font-size: 12px;
  color: #606266;
  line-height: 20px;
}

.disabled-wrap {
  display: inline-block;
}

.more-btn {
  font-weight: 600;
  letter-spacing: 1px;
}

.pagination-bar {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 4px;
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

.card-value.warn { color: #e6a23c; }
.card-value.pass { color: #67c23a; }
.card-value.fail { color: #f56c6c; }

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
  max-height: 320px;
  overflow: auto;
}
</style>
