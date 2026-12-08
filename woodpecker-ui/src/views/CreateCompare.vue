<template>
  <div class="compare-workspace">
    <!-- 顶部工具栏（参考 DataWorks 节点编辑器顶栏） -->
    <div class="editor-toolbar">
      <div class="toolbar-group">
        <el-tooltip content="返回列表">
          <el-button class="tool-btn" :icon="Back" text @click="router.push('/compare')" />
        </el-tooltip>
        <el-divider direction="vertical" />
        <el-tooltip content="保存">
          <el-button class="tool-btn" :icon="Document" text :loading="submitting" @click="submitForm(false)" />
        </el-tooltip>
        <el-tooltip content="保存并立即执行">
          <el-button class="tool-btn" :icon="VideoPlay" text :loading="submitting" @click="submitForm(true)" />
        </el-tooltip>
        <el-divider direction="vertical" />
        <el-tooltip v-if="configView === 'SCRIPT'" content="格式化 JSON">
          <el-button class="tool-btn" :icon="MagicStick" text @click="formatScript" />
        </el-tooltip>
        <el-tooltip v-if="configView === 'SCRIPT'" content="校验并应用到表单">
          <el-button class="tool-btn" :icon="CircleCheck" text @click="applyScript" />
        </el-tooltip>
        <el-button class="switch-btn" :icon="Switch" plain size="small" @click="toggleConfigView">
          {{ configView === 'UI' ? '转换脚本' : '转换向导' }}
        </el-button>
      </div>
      <el-link class="help-link" :underline="false" @click="onHelpClick">
        <el-icon><QuestionFilled /></el-icon>
        帮助文档
      </el-link>
    </div>

    <div class="workspace-body">
      <div class="main-area">
        <!-- 脚本模式：Monaco 编辑器铺满主区 -->
        <MonacoEditor v-if="configView === 'SCRIPT'" v-model="scriptText" language="json" class="script-area" />

        <!-- 向导模式：数据配置 + 字段映射同屏 -->
        <template v-else>
          <div class="step-view wizard-view">
            <el-row :gutter="16">
              <el-col :span="12" v-for="side in (['source', 'target'] as const)" :key="side">
                <div class="side-card">
                  <div class="side-title">{{ side === 'source' ? 'A 侧（source）' : 'B 侧（target）' }}</div>
                  <el-form label-width="100px">
                    <template v-if="form.mode === 'TABLE'">
                      <el-form-item label="数据源类型:" required>
                        <el-select
                          v-model="sides[side].type"
                          placeholder="请选择"
                          class="side-select"
                          @change="(v: string) => onTypeChange(side, v)"
                        >
                          <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="数据源:" required>
                        <el-select
                          v-model="sides[side].datasource_id"
                          placeholder="请选择数据源"
                          class="side-select"
                          :loading="loading[side].sources"
                          @change="() => onSourceChange(side)"
                        >
                          <el-option v-for="ds in sources[side]" :key="ds.datasourceId" :label="ds.datasourceName" :value="ds.datasourceId" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="库名:" required>
                        <el-select
                          v-model="sides[side].database"
                          placeholder="请选择库"
                          class="side-select"
                          filterable
                          :loading="loading[side].databases"
                          @change="() => onDatabaseChange(side)"
                        >
                          <el-option v-for="db in databases[side]" :key="db" :label="db" :value="db" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="表名:" required>
                        <el-select
                          v-model="sides[side].table"
                          placeholder="请选择表"
                          class="side-select"
                          filterable
                          :loading="loading[side].tables"
                          @change="() => onTableChange(side)"
                        >
                          <el-option v-for="t in tableOptions[side]" :key="t" :label="t" :value="t" />
                        </el-select>
                      </el-form-item>
                      <el-form-item v-if="sides[side].type === 'hive'" label="分区信息:">
                        <el-select
                          v-model="sides[side].partition"
                          multiple
                          filterable
                          allow-create
                          default-first-option
                          placeholder="分区表至少选择一个分区，可手填表达式"
                          class="side-select"
                          :loading="loading[side].partitions"
                        >
                          <el-option v-for="p in partitions[side]" :key="p" :label="p" :value="p" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="过滤条件:">
                        <el-input
                          v-model="sides[side].where"
                          placeholder="其他过滤条件，无需写 where，如: status = 1"
                        />
                      </el-form-item>
                      <el-form-item label="唯一键:" required>
                        <el-select
                          v-model="sides[side].primary_key"
                          multiple
                          filterable
                          allow-create
                          default-first-option
                          placeholder="默认取主键，可更改"
                          class="side-select"
                        >
                          <el-option v-for="c in columnOptions[side]" :key="c.name" :label="c.name" :value="c.name">
                            <span>{{ c.name }}</span>
                            <span class="col-type">{{ c.type }}</span>
                          </el-option>
                        </el-select>
                      </el-form-item>
                    </template>
                    <template v-else>
                      <el-form-item label="数据源类型:" required>
                        <el-select
                          v-model="sides[side].type"
                          placeholder="请选择"
                          class="side-select"
                          @change="(v: string) => onTypeChange(side, v)"
                        >
                          <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="数据源:" required>
                        <el-select
                          v-model="sides[side].datasource_id"
                          placeholder="请选择数据源"
                          class="side-select"
                          :loading="loading[side].sources"
                        >
                          <el-option v-for="ds in sources[side]" :key="ds.datasourceId" :label="ds.datasourceName" :value="ds.datasourceId" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="SQL 别名:">
                        <el-input v-model="sides[side].alias" placeholder="如: a（可选）" />
                      </el-form-item>
                      <el-form-item label="SQL 语句:" required>
                        <div class="sql-editor-box">
                          <MonacoEditor v-model="sides[side].sql" language="sql" height="180px" />
                        </div>
                      </el-form-item>
                      <el-form-item>
                        <el-button size="small" :loading="parsing[side]" @click="parseSql(side)">解析字段</el-button>
                        <span class="script-tip">解析 SELECT 输出列，自动填充对比字段</span>
                      </el-form-item>
                      <el-form-item label="唯一键:" required>
                        <el-select
                          v-model="sides[side].primary_key"
                          multiple
                          filterable
                          allow-create
                          default-first-option
                          placeholder="请输入唯一键字段"
                          class="side-select"
                        >
                          <el-option v-for="c in parsedColumns[side]" :key="c" :label="c" :value="c" />
                        </el-select>
                      </el-form-item>
                    </template>
                  </el-form>
                </div>
              </el-col>
            </el-row>
            <!-- 字段映射（同屏 section，参考 DataWorks 字段映射版式） -->
            <div class="mapping-header">
              <div class="mapping-title">
                字段映射
                <el-tooltip content="A/B 侧字段按行配对进行差异校验；取消勾选的行不参与对比" placement="right">
                  <el-icon class="title-help"><QuestionFilled /></el-icon>
                </el-tooltip>
              </div>
            </div>
            <el-alert type="warning" :closable="false" class="mapping-alert">
              当前执行引擎要求 A/B 两侧使用同一数据源（单条 JOIN SQL 完成对比）
            </el-alert>
            <div class="mapping-toolbar">
              <div class="mapping-tabs">
                <button type="button" class="map-tab" :class="{ active: mappingTab === 'all' }" @click="mappingTab = 'all'">
                  全部映射
                </button>
                <button type="button" class="map-tab" :class="{ active: mappingTab === 'enabled' }" @click="mappingTab = 'enabled'">
                  仅看启用 ({{ enabledCount }}/{{ fieldMappings.length }})
                </button>
              </div>
              <div class="mapping-toolbar-right">
                <el-button :icon="RefreshRight" @click="resetMappings">重置</el-button>
                <el-button v-if="form.mode === 'TABLE'" :icon="Refresh" @click="autoFillMappings">按两侧字段自动填充</el-button>
                <el-button type="primary" plain :icon="Plus" @click="addMapping">添加字段</el-button>
              </div>
            </div>
            <el-alert type="info" :closable="false" class="mapping-alert">
              Diff 逻辑默认按字段类型推荐：字符串/整数 → 等值匹配，小数 → 差值绝对值
            </el-alert>
            <el-table
              :data="visibleMappings"
              border
              size="small"
              class="mapping-table"
              empty-text="暂无字段映射，请点击右上角「添加字段」或「按两侧字段自动填充」"
            >
              <el-table-column width="46" align="center">
                <template #default="{ row }">
                  <el-checkbox v-model="row.enabled" />
                </template>
              </el-table-column>
              <el-table-column label="序号" type="index" width="60" align="center" />
              <el-table-column label="A 侧字段" min-width="170">
                <template #default="{ row }">
                  <el-select v-model="row.source" filterable allow-create default-first-option placeholder="A 侧字段">
                    <el-option v-for="c in sourceFieldOptions" :key="c" :label="c" :value="c" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="A 侧字段类型" width="110">
                <template #default="{ row }">
                  <span class="field-type">{{ fieldType('source', row.source) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="B 侧字段" min-width="170">
                <template #default="{ row }">
                  <el-select v-model="row.target" filterable allow-create default-first-option placeholder="B 侧字段">
                    <el-option v-for="c in targetFieldOptions" :key="c" :label="c" :value="c" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="B 侧字段类型" width="110">
                <template #default="{ row }">
                  <span class="field-type">{{ fieldType('target', row.target) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="Diff 逻辑" width="130">
                <template #default="{ row }">
                  <el-select v-model="row.diffType">
                    <el-option label="等值匹配" value="EQUAL" />
                    <el-option label="差值绝对值" value="ABS" />
                  </el-select>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="130" align="center">
                <template #default="{ row }">
                  <el-tooltip content="上移">
                    <el-button class="row-action" :icon="Top" link @click="moveMapping(row, -1)" />
                  </el-tooltip>
                  <el-tooltip content="下移">
                    <el-button class="row-action" :icon="Bottom" link @click="moveMapping(row, 1)" />
                  </el-tooltip>
                  <el-tooltip content="删除">
                    <el-button class="row-action" :icon="Delete" link @click="removeMapping(row)" />
                  </el-tooltip>
                  <el-tooltip content="插入行">
                    <el-button class="row-action" :icon="Plus" link @click="insertMapping(row)" />
                  </el-tooltip>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </template>
      </div>

      <!-- 右侧配置抽屉（参考 DataWorks 调度配置抽屉） -->
      <aside v-if="drawerOpen" class="config-drawer">
        <div class="drawer-header">
          <el-icon class="close-icon" @click="drawerOpen = false"><Close /></el-icon>
          <span>任务配置</span>
        </div>
        <div class="drawer-body">
          <section class="drawer-section">
            <div class="drawer-section-header" @click="secBasic = !secBasic">
              <span>基础属性</span>
              <el-icon class="caret" :class="{ expanded: secBasic }"><ArrowRight /></el-icon>
            </div>
            <div v-show="secBasic" class="drawer-section-body">
              <el-form label-width="90px">
                <el-form-item label="任务名称:" required>
                  <el-input v-model="form.name" placeholder="请输入对比任务名称" />
                </el-form-item>
                <el-form-item label="对比模式:" required>
                  <el-radio-group v-model="form.mode" @change="onModeChange">
                    <el-radio-button label="TABLE">表模式</el-radio-button>
                    <el-radio-button label="SQL">SQL 模式</el-radio-button>
                  </el-radio-group>
                </el-form-item>
                <el-form-item label="配置方式:">
                  <span class="drawer-tip">{{ configView === 'UI' ? '向导模式' : '脚本模式' }}（通过工具栏按钮切换）</span>
                </el-form-item>
              </el-form>
            </div>
          </section>
          <section class="drawer-section">
            <div class="drawer-section-header" @click="secRun = !secRun">
              <span>运行参数</span>
              <el-icon class="caret" :class="{ expanded: secRun }"><ArrowRight /></el-icon>
            </div>
            <div v-show="secRun" class="drawer-section-body">
              <el-form label-width="150px">
                <el-form-item label="差异阈值 threshold:">
                  <el-input-number v-model="setting.threshold" :min="0" :max="1" :step="0.01" :precision="2" />
                  <span class="script-tip">字段差异率 ≤ 阈值判定为通过，默认 0.1</span>
                </el-form-item>
                <el-form-item label="查询 Diff 明细:">
                  <el-switch v-model="setting.detail_diff_report_output" />
                  <span class="script-tip">输出不匹配行明细（最多 1000 行）</span>
                </el-form-item>
                <el-form-item label="结果通知:">
                  <el-switch v-model="setting.notification_enabled" />
                  <span class="script-tip">执行完成/失败/超阈值时推送到当前空间配置的通知渠道</span>
                </el-form-item>
                <el-form-item label="输出模式:">
                  <el-select v-model="setting.output_model" class="output-select">
                    <el-option label="table（页面展示）" value="table" />
                  </el-select>
                </el-form-item>
              </el-form>
            </div>
          </section>
        </div>
      </aside>

      <!-- 右缘竖排标签轨 -->
      <div class="right-rail">
        <div class="rail-tab" :class="{ active: drawerOpen }" @click="drawerOpen = !drawerOpen">任务配置</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Back, Document, VideoPlay, MagicStick, CircleCheck, Switch, QuestionFilled,
  Refresh, RefreshRight, Plus, Top, Bottom, Delete, Close, ArrowRight,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import MonacoEditor from '@/components/MonacoEditor.vue'
import { API_BASE, authHeaders } from '@/utils/request'

const router = useRouter()
const route = useRoute()

type SideKey = 'source' | 'target'
type SideForm = {
  type: string
  datasource_id: string | null
  alias: string
  sql: string
  database: string
  table: string
  partition: string[]
  where: string
  primary_key: string[]
}

const emptySide = (): SideForm => ({
  type: 'hive',
  datasource_id: null,
  alias: '',
  sql: '',
  database: '',
  table: '',
  partition: [],
  where: '',
  primary_key: [],
})

const form = reactive({ name: '', mode: 'TABLE' })
const configView = ref<'UI' | 'SCRIPT'>('UI')
const scriptText = ref('')
const submitting = ref(false)

// 右侧抽屉 / 抽屉分区折叠 / 映射页签
const drawerOpen = ref(false)
const secBasic = ref(true)
const secRun = ref(true)
const mappingTab = ref<'all' | 'enabled'>('all')

const sides = reactive<Record<SideKey, SideForm>>({ source: emptySide(), target: emptySide() })
const setting = reactive({
  threshold: 0.1,
  detail_diff_report_output: true,
  output_model: 'table',
  output_table: '',
  overview_diff_report_output: true,
  notification_enabled: false,
})

// 元数据级联选项
const typeOptions = ['hive', 'mysql']
const sources = reactive<Record<SideKey, any[]>>({ source: [], target: [] })
const databases = reactive<Record<SideKey, string[]>>({ source: [], target: [] })
const tableOptions = reactive<Record<SideKey, string[]>>({ source: [], target: [] })
const partitions = reactive<Record<SideKey, string[]>>({ source: [], target: [] })
const columnOptions = reactive<Record<SideKey, { name: string; type: string }[]>>({ source: [], target: [] })
const parsedColumns = reactive<Record<SideKey, string[]>>({ source: [], target: [] })
const loading = reactive<Record<SideKey, Record<string, boolean>>>({
  source: { sources: false, databases: false, tables: false, partitions: false },
  target: { sources: false, databases: false, tables: false, partitions: false },
})
const parsing = reactive<Record<SideKey, boolean>>({ source: false, target: false })

// 字段映射表
type FieldMapping = { source: string; target: string; diffType: 'EQUAL' | 'ABS'; enabled: boolean }
const fieldMappings = ref<FieldMapping[]>([])

const sourceFieldOptions = computed(() => fieldCandidateOptions('source'))
const targetFieldOptions = computed(() => fieldCandidateOptions('target'))

// 映射页签：全部 / 仅看启用
const visibleMappings = computed(() =>
  mappingTab.value === 'all' ? fieldMappings.value : fieldMappings.value.filter(m => m.enabled)
)
const enabledCount = computed(() => fieldMappings.value.filter(m => m.enabled).length)

function fieldCandidateOptions(side: SideKey): string[] {
  if (form.mode === 'TABLE') {
    return columnOptions[side].map(c => c.name)
  }
  return parsedColumns[side]
}

// 映射行字段类型展示（TABLE 模式取元数据类型，SQL 模式无类型信息）
function fieldType(side: SideKey, name: string): string {
  if (form.mode !== 'TABLE' || !name) return '-'
  return columnOptions[side].find(c => c.name === name)?.type || '-'
}

const json = (url: string, options?: RequestInit) =>
  fetch(url, {
    ...options,
    headers: { ...authHeaders(), ...(options?.headers as Record<string, string>) },
  }).then(r => r.json())

// ==================== 级联加载 ====================

async function loadSources(side: SideKey, typeCode: string) {
  loading[side].sources = true
  try {
    const result = await json(`${API_BASE}/datasource/list`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ datasourceType: typeCode }),
    })
    if (result.code === 200) {
      sources[side] = result.data || []
    } else {
      ElMessage.error(result.message || '获取数据源失败')
    }
  } catch {
    ElMessage.error('获取数据源失败')
  } finally {
    loading[side].sources = false
  }
}

async function loadDatabases(side: SideKey) {
  const s = sides[side]
  databases[side] = []
  tableOptions[side] = []
  partitions[side] = []
  columnOptions[side] = []
  if (!s.datasource_id) return
  loading[side].databases = true
  try {
    const result = await json(`${API_BASE}/datasource/${s.datasource_id}/databases`)
    if (result.code === 200) {
      databases[side] = (result.data || []).map((db: any) => db.name ?? db.databaseName ?? db)
    } else {
      ElMessage.error(result.message || '获取数据库失败')
    }
  } catch {
    ElMessage.error('获取数据库失败')
  } finally {
    loading[side].databases = false
  }
}

async function loadTables(side: SideKey) {
  const s = sides[side]
  tableOptions[side] = []
  partitions[side] = []
  columnOptions[side] = []
  if (!s.datasource_id || !s.database) return
  loading[side].tables = true
  try {
    const result = await json(
      `${API_BASE}/datasource/${s.datasource_id}/${encodeURIComponent(s.database)}/tables`
    )
    if (result.code === 200) {
      tableOptions[side] = (result.data || []).map((t: any) => t.name ?? t.tableName ?? t)
    } else {
      ElMessage.error(result.message || '获取表失败')
    }
  } catch {
    ElMessage.error('获取表失败')
  } finally {
    loading[side].tables = false
  }
}

async function loadColumnsAndPartitions(side: SideKey) {
  const s = sides[side]
  partitions[side] = []
  columnOptions[side] = []
  if (!s.datasource_id || !s.database || !s.table) return
  const base = `${API_BASE}/datasource/${s.datasource_id}`
  const dbSeg = encodeURIComponent(s.database)
  const tblSeg = encodeURIComponent(s.table)
  try {
    const result = await json(`${base}/${dbSeg}/${tblSeg}/columns`)
    if (result.code === 200 && result.data) {
      columnOptions[side] = (result.data.columns || []).map((c: any) => ({ name: c.name, type: c.type }))
      const pks: string[] = result.data.primaryKeys || []
      // 唯一键默认取主键（仅当用户未选择时）
      if (pks.length && !s.primary_key.length) {
        s.primary_key = [...pks]
      }
    } else if (result.code !== 200) {
      ElMessage.error(result.message || '获取字段失败')
    }
  } catch {
    ElMessage.error('获取字段失败')
  }
  if (s.type === 'hive') {
    loading[side].partitions = true
    try {
      const result = await json(`${base}/${dbSeg}/${tblSeg}/partitions`)
      if (result.code === 200) {
        partitions[side] = result.data || []
      }
    } catch {
      // 非分区表或查询失败时忽略
    } finally {
      loading[side].partitions = false
    }
  }
}

function onTypeChange(side: SideKey, typeCode: string) {
  const s = sides[side]
  s.datasource_id = null
  s.database = ''
  s.table = ''
  s.partition = []
  databases[side] = []
  tableOptions[side] = []
  partitions[side] = []
  columnOptions[side] = []
  loadSources(side, typeCode)
}

function onSourceChange(side: SideKey) {
  sides[side].database = ''
  sides[side].table = ''
  sides[side].partition = []
  loadDatabases(side)
}

function onDatabaseChange(side: SideKey) {
  sides[side].table = ''
  sides[side].partition = []
  columnOptions[side] = []
  loadTables(side)
}

function onTableChange(side: SideKey) {
  sides[side].partition = []
  sides[side].primary_key = []
  loadColumnsAndPartitions(side)
}

// ==================== SQL 模式 ====================

async function parseSql(side: SideKey) {
  const sql = sides[side].sql?.trim()
  if (!sql) {
    ElMessage.warning('请先输入 SQL 语句')
    return
  }
  parsing[side] = true
  try {
    const res = await fetch(`${API_BASE}/compare/parse-sql`, {
      method: 'POST',
      headers: { ...authHeaders(), 'Content-Type': 'application/json' },
      body: JSON.stringify({ sql }),
    })
    const result = await res.json()
    if (result.code === 200) {
      parsedColumns[side] = result.data || []
      ElMessage.success(`解析到 ${parsedColumns[side].length} 个输出字段`)
      // 首次解析后按同名交集自动填充映射
      if (side === 'target') autoFillMappings()
    } else {
      ElMessage.error(result.message || 'SQL 解析失败')
    }
  } catch {
    ElMessage.error('SQL 解析失败')
  } finally {
    parsing[side] = false
  }
}

// ==================== 字段映射 ====================

function addMapping() {
  fieldMappings.value.push({ source: '', target: '', diffType: 'EQUAL', enabled: true })
}

function moveMapping(row: FieldMapping, dir: -1 | 1) {
  const arr = fieldMappings.value
  const i = arr.indexOf(row)
  const j = i + dir
  if (i < 0 || j < 0 || j >= arr.length) return
  const tmp = arr[i]!
  arr[i] = arr[j]!
  arr[j] = tmp
}

function insertMapping(row: FieldMapping) {
  const i = fieldMappings.value.indexOf(row)
  fieldMappings.value.splice(i + 1, 0, { source: '', target: '', diffType: 'EQUAL', enabled: true })
}

function removeMapping(row: FieldMapping) {
  const i = fieldMappings.value.indexOf(row)
  if (i >= 0) fieldMappings.value.splice(i, 1)
}

function resetMappings() {
  fieldMappings.value = []
}

function guessDiffType(type: string): 'EQUAL' | 'ABS' {
  const t = (type || '').toLowerCase()
  if (/decimal|double|float|numeric|real/.test(t)) return 'ABS'
  return 'EQUAL'
}

function autoFillMappings() {
  const srcFields = fieldCandidateOptions('source')
  const tgtFields = fieldCandidateOptions('target')
  if (!srcFields.length || !tgtFields.length) {
    ElMessage.warning('请先完成两侧表/SQL 字段加载')
    return
  }
  const mappings: FieldMapping[] = []
  for (const name of srcFields) {
    if (sides.source.primary_key.includes(name)) continue
    if (!tgtFields.includes(name)) continue
    const colType = columnOptions.source.find(c => c.name === name)?.type || ''
    mappings.push({ source: name, target: name, diffType: guessDiffType(colType), enabled: true })
  }
  if (!mappings.length) {
    ElMessage.warning('未找到两侧同名且非唯一键的字段，请手动添加')
    return
  }
  fieldMappings.value = mappings
}

// ==================== 脚本模式同步 ====================

function buildConfig() {
  const buildSide = (side: SideKey) => {
    const s = sides[side]
    const enabled = fieldMappings.value.filter(m => m.enabled && m.source && m.target)
    const base: any = {
      type: s.type,
      model: form.mode === 'TABLE' ? 'table' : 'sql',
      datasource_id: s.datasource_id,
      primary_key: [...s.primary_key],
      column: enabled.filter(m => m.diffType === 'EQUAL').map(m => (side === 'source' ? m.source : m.target)),
      threshold_column: enabled.filter(m => m.diffType === 'ABS').map(m => (side === 'source' ? m.source : m.target)),
    }
    if (form.mode === 'TABLE') {
      base.database = s.database
      base.table = s.table
      base.partition = [...s.partition]
      base.where = s.where
      base.exclude_column = []
    } else {
      base.alias = s.alias
      base.sql = s.sql
    }
    return base
  }
  return {
    source: buildSide('source'),
    target: buildSide('target'),
    setting: { ...setting },
  }
}

function applyConfigToForm(config: any): string | null {
  if (!config || !config.source || !config.target) return '配置缺少 source/target'
  const applySide = (side: SideKey, data: any) => {
    const s = sides[side]
    s.type = data.type || s.type
    s.datasource_id = data.datasource_id ?? null
    s.alias = data.alias || ''
    s.sql = data.sql || ''
    s.database = data.database || ''
    s.table = data.table || ''
    s.partition = data.partition || []
    s.where = data.where || ''
    s.primary_key = data.primary_key || []
  }
  applySide('source', config.source)
  applySide('target', config.target)
  if (config.setting) {
    setting.threshold = config.setting.threshold ?? 0.1
    setting.detail_diff_report_output = config.setting.detail_diff_report_output ?? true
    setting.output_model = config.setting.output_model || 'table'
    setting.output_table = config.setting.output_table || ''
    setting.notification_enabled = config.setting.notification_enabled ?? false
  }
  // 还原字段映射（column/threshold_column 按下标配对）
  const src = config.source
  const tgt = config.target
  const mappings: FieldMapping[] = []
  const equalCount = Math.max((src.column || []).length, (tgt.column || []).length)
  for (let i = 0; i < equalCount; i++) {
    mappings.push({
      source: (src.column || [])[i] || '',
      target: (tgt.column || [])[i] || '',
      diffType: 'EQUAL',
      enabled: true,
    })
  }
  const absCount = Math.max((src.threshold_column || []).length, (tgt.threshold_column || []).length)
  for (let i = 0; i < absCount; i++) {
    mappings.push({
      source: (src.threshold_column || [])[i] || '',
      target: (tgt.threshold_column || [])[i] || '',
      diffType: 'ABS',
      enabled: true,
    })
  }
  fieldMappings.value = mappings
  return null
}

// 工具栏「转换脚本 / 转换向导」双向切换
function toggleConfigView() {
  if (configView.value === 'UI') {
    scriptText.value = JSON.stringify(buildConfig(), null, 2)
    configView.value = 'SCRIPT'
  } else {
    let config: any
    try {
      config = JSON.parse(scriptText.value)
    } catch {
      ElMessage.error('脚本 JSON 解析失败，请修正后再转换向导')
      return
    }
    const err = applyConfigToForm(config)
    if (err) {
      ElMessage.error(err)
      return
    }
    configView.value = 'UI'
  }
}

function onModeChange() {
  // 模式切换后同步 model 到脚本
  if (configView.value === 'SCRIPT') {
    scriptText.value = JSON.stringify(buildConfig(), null, 2)
  }
}

function formatScript() {
  try {
    scriptText.value = JSON.stringify(JSON.parse(scriptText.value), null, 2)
  } catch {
    ElMessage.error('JSON 格式错误，无法格式化')
  }
}

function applyScript() {
  let config: any
  try {
    config = JSON.parse(scriptText.value)
  } catch {
    ElMessage.error('JSON 解析失败，请检查格式')
    return
  }
  const err = applyConfigToForm(config)
  if (err) {
    ElMessage.error(err)
    return
  }
  ElMessage.success('脚本已应用到表单')
}

function onHelpClick() {
  ElMessage.info('帮助文档敬请期待')
}

// ==================== 提交 ====================

async function submitForm(executeNow: boolean) {
  if (configView.value === 'SCRIPT') {
    // 脚本模式：先反解析回 UI 模型校验
    let config: any
    try {
      config = JSON.parse(scriptText.value)
    } catch {
      ElMessage.error('脚本 JSON 解析失败，请检查格式')
      return
    }
    const err = applyConfigToForm(config)
    if (err) {
      ElMessage.error(err)
      return
    }
  }
  if (!form.name.trim()) {
    ElMessage.warning('请输入任务名称')
    // 自动打开抽屉提示填写基础属性
    drawerOpen.value = true
    secBasic.value = true
    return
  }

  submitting.value = true
  try {
    const payload = {
      name: form.name.trim(),
      mode: form.mode,
      creator: 'system',
      config: buildConfig(),
    }
    const res = await fetch(`${API_BASE}/compare/create`, {
      method: 'POST',
      headers: { ...authHeaders(), 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    })
    const result = await res.json()
    if (result.code !== 200) {
      ElMessage.error(result.message || '创建失败')
      return
    }
    const taskId = result.data?.id
    if (executeNow && taskId) {
      const execRes = await fetch(`${API_BASE}/compare/${taskId}/execute`, { method: 'POST', headers: authHeaders() })
      const execResult = await execRes.json()
      if (execResult.code === 200) {
        ElMessage.success('创建成功，已开始执行')
        router.push('/compare')
        return
      }
      ElMessage.warning(`任务已创建（ID: ${taskId}），但执行触发失败: ${execResult.message || ''}`)
    } else {
      ElMessage.success('创建成功')
    }
    router.push('/compare')
  } catch {
    ElMessage.error('创建对比任务失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  // 复制预填：/compare/create?copyFrom=<taskId> 加载源任务配置回填表单
  const copyFrom = Number(route.query.copyFrom)
  if (copyFrom) {
    try {
      const res = await fetch(`${API_BASE}/compare/${copyFrom}`, { headers: authHeaders() })
      const data = await res.json()
      if (data.code === 200 && data.data) {
        const task = data.data
        form.name = `${task.name}_复制`
        form.mode = task.mode === 'SQL' ? 'SQL' : 'TABLE'
        const err = applyConfigToForm(JSON.parse(task.configJson || '{}'))
        if (err) ElMessage.warning(`配置回填不完整: ${err}`)
      } else {
        ElMessage.error(data.message || '加载被复制任务失败')
      }
    } catch {
      ElMessage.error('加载被复制任务失败')
    }
  }
  // 级联加载：数据源列表；复制预填时继续加载库/表/字段与分区
  const sideKeys: SideKey[] = ['source', 'target']
  await Promise.all(sideKeys.map(async side => {
    await loadSources(side, sides[side].type)
    if (!copyFrom) return
    await loadDatabases(side)
    await loadTables(side)
    await loadColumnsAndPartitions(side)
    if (form.mode === 'SQL' && sides[side].sql) {
      await parseSql(side)
    }
  }))
})
</script>

<style scoped>
.compare-workspace {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: #fff;
}

/* 顶部工具栏 */
.editor-toolbar {
  height: 48px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
  border-bottom: 1px solid #e4e7ed;
  background: #fff;
}

.toolbar-group {
  display: flex;
  align-items: center;
  gap: 4px;
}

.tool-btn {
  font-size: 18px;
  color: #606266;
  padding: 6px;
}

.tool-btn:hover {
  color: #409eff;
}

.switch-btn {
  margin-left: 8px;
}

.help-link {
  font-size: 13px;
}

/* 主体：主编辑区 + 抽屉 + 竖排标签轨 */
.workspace-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.main-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #fafbfc;
}

.script-area {
  flex: 1;
  min-height: 0;
}

/* 向导单屏视图 */
.wizard-view {
  display: flex;
  flex-direction: column;
}

.step-view {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 16px 24px;
}

/* 数据配置双栏 */
.side-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  background: #fff;
}

.side-title {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 16px;
}

.side-select {
  width: 100%;
}

.col-type {
  float: right;
  color: #909399;
  font-size: 12px;
}

.sql-editor-box {
  width: 100%;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.script-tip {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
}

/* 字段映射同屏 section */
.mapping-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 24px 0 12px;
}

.mapping-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}

.title-help {
  color: #409eff;
  cursor: help;
}

.mapping-alert {
  margin-bottom: 10px;
}

.mapping-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.mapping-tabs {
  display: flex;
}

.map-tab {
  padding: 7px 16px;
  font-size: 13px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
  background: #fff;
  color: #606266;
}

.map-tab:first-child {
  border-radius: 4px 0 0 4px;
}

.map-tab + .map-tab {
  border-left: none;
  border-radius: 0 4px 4px 0;
}

.map-tab.active {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}

.mapping-toolbar-right {
  display: flex;
  gap: 8px;
}

.mapping-table {
  width: 100%;
}

.field-type {
  color: #909399;
  font-size: 12px;
}

.row-action {
  color: #606266;
  padding: 2px;
}

.row-action:hover {
  color: #409eff;
}

/* 右侧配置抽屉 */
.config-drawer {
  width: 460px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  border-left: 1px solid #e4e7ed;
  background: #fff;
}

.drawer-header {
  height: 48px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  border-bottom: 1px solid #e4e7ed;
  font-weight: 600;
  color: #303133;
}

.close-icon {
  cursor: pointer;
  color: #606266;
}

.close-icon:hover {
  color: #409eff;
}

.drawer-body {
  flex: 1;
  overflow: auto;
  padding: 12px 16px;
}

.drawer-section {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 12px;
}

.drawer-section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  user-select: none;
}

.drawer-section-header:hover {
  color: #409eff;
}

.caret {
  transition: transform 0.2s;
}

.caret.expanded {
  transform: rotate(90deg);
}

.drawer-section-body {
  padding: 12px;
  border-top: 1px solid #ebeef5;
}

.drawer-tip {
  font-size: 12px;
  color: #909399;
}

.output-select {
  width: 200px;
}

/* 右缘竖排标签轨 */
.right-rail {
  width: 40px;
  flex-shrink: 0;
  border-left: 1px solid #e4e7ed;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 12px;
}

.rail-tab {
  writing-mode: vertical-rl;
  letter-spacing: 6px;
  padding: 14px 10px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  border-radius: 4px;
  user-select: none;
}

.rail-tab:hover,
.rail-tab.active {
  color: #409eff;
  background: #ecf5ff;
}
</style>
