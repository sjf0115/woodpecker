<template>
  <div class="create-compare">
    <!-- 基本信息 -->
    <div class="section">
      <div class="section-title">基本信息</div>
      <div class="section-content">
        <el-form label-width="120px" class="compare-form">
          <el-form-item label="任务名称:" required>
            <el-input v-model="form.name" placeholder="请输入对比任务名称" class="form-input" />
          </el-form-item>
          <el-form-item label="对比模式:" required>
            <el-radio-group v-model="form.mode" @change="onModeChange">
              <el-radio-button label="TABLE">表模式</el-radio-button>
              <el-radio-button label="SQL">SQL 模式</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="配置方式:">
            <el-radio-group v-model="configView" @change="onConfigViewChange">
              <el-radio-button label="UI">UI 模式</el-radio-button>
              <el-radio-button label="SCRIPT">脚本模式</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-form>
      </div>
    </div>

    <!-- 脚本模式 -->
    <div v-if="configView === 'SCRIPT'" class="section">
      <div class="section-title">脚本配置（JSON）</div>
      <div class="section-content">
        <div class="script-toolbar">
          <el-button size="small" @click="formatScript">格式化</el-button>
          <el-button size="small" type="primary" @click="applyScript">校验并应用</el-button>
          <span class="script-tip">脚本与 UI 表单双向同步，应用后可切回 UI 模式查看</span>
        </div>
        <el-input
          v-model="scriptText"
          type="textarea"
          :rows="24"
          class="script-editor"
          spellcheck="false"
        />
      </div>
    </div>

    <template v-else>
      <!-- A/B 数据配置 -->
      <div class="section">
        <div class="section-title">对比数据配置（A 侧 source / B 侧 target）</div>
        <div class="section-content">
          <el-alert type="info" :closable="false" class="ds-alert">
            <template #title>
              当前执行引擎要求 A/B 两侧使用同一数据源（单条 JOIN SQL 完成对比）
            </template>
          </el-alert>
          <el-row :gutter="24">
            <el-col :span="12" v-for="side in (['source', 'target'] as const)" :key="side">
              <div class="side-card">
                <div class="side-title">{{ side === 'source' ? 'A 侧（source）' : 'B 侧（target）' }}</div>
                <el-form label-width="110px">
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
                      <el-input
                        v-model="sides[side].sql"
                        type="textarea"
                        :rows="6"
                        placeholder="SELECT user_id, amount FROM db.tbl WHERE dt = '20201016'"
                        spellcheck="false"
                      />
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
        </div>
      </div>

      <!-- 字段映射 -->
      <div class="section">
        <div class="section-title">对比字段映射</div>
        <div class="section-content">
          <el-table :data="fieldMappings" border size="small" class="mapping-table">
            <el-table-column label="校验" width="60" align="center">
              <template #default="{ row }">
                <el-checkbox v-model="row.enabled" />
              </template>
            </el-table-column>
            <el-table-column label="A 侧字段" min-width="180">
              <template #default="{ row }">
                <el-select v-model="row.source" filterable allow-create default-first-option placeholder="A 侧字段">
                  <el-option v-for="c in sourceFieldOptions" :key="c" :label="c" :value="c" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="B 侧字段" min-width="180">
              <template #default="{ row }">
                <el-select v-model="row.target" filterable allow-create default-first-option placeholder="B 侧字段">
                  <el-option v-for="c in targetFieldOptions" :key="c" :label="c" :value="c" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="Diff 逻辑" width="160">
              <template #default="{ row }">
                <el-select v-model="row.diffType">
                  <el-option label="等值匹配" value="EQUAL" />
                  <el-option label="差值绝对值" value="ABS" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ $index }">
                <el-button link type="danger" size="small" @click="fieldMappings.splice($index, 1)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="mapping-actions">
            <el-button size="small" @click="addMapping">+ 添加字段</el-button>
            <el-button v-if="form.mode === 'TABLE'" size="small" type="primary" plain @click="autoFillMappings">
              按两侧字段自动填充
            </el-button>
            <span class="script-tip">
              Diff 逻辑默认按字段类型推荐：字符串/整数 → 等值匹配，小数 → 差值绝对值
            </span>
          </div>
        </div>
      </div>

      <!-- 运行参数 -->
      <div class="section">
        <div class="advanced-header" @click="showAdvanced = !showAdvanced">
          <el-icon class="arrow-icon" :class="{ expanded: showAdvanced }"><ArrowRight /></el-icon>
          <span>运行参数（高级设置）</span>
        </div>
        <div v-show="showAdvanced" class="advanced-content">
          <el-form label-width="160px">
            <el-form-item label="差异阈值 threshold:">
              <el-input-number v-model="setting.threshold" :min="0" :max="1" :step="0.01" :precision="2" />
              <span class="script-tip">字段差异率 ≤ 阈值判定为通过，默认 0.1</span>
            </el-form-item>
            <el-form-item label="查询 Diff 明细:">
              <el-switch v-model="setting.detail_diff_report_output" />
              <span class="script-tip">输出不匹配行明细（最多 1000 行）</span>
            </el-form-item>
            <el-form-item label="输出模式:">
              <el-select v-model="setting.output_model" class="output-select">
                <el-option label="table（页面展示）" value="table" />
              </el-select>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </template>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button @click="router.push('/compare')">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submitForm(false)">保存</el-button>
      <el-button type="success" :loading="submitting" @click="submitForm(true)">保存并立即执行</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const API_BASE = 'http://localhost:8080/api'
const router = useRouter()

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
const showAdvanced = ref(false)
const submitting = ref(false)

const sides = reactive<Record<SideKey, SideForm>>({ source: emptySide(), target: emptySide() })
const setting = reactive({
  threshold: 0.1,
  detail_diff_report_output: true,
  output_model: 'table',
  output_table: '',
  overview_diff_report_output: true,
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

function fieldCandidateOptions(side: SideKey): string[] {
  if (form.mode === 'TABLE') {
    return columnOptions[side].map(c => c.name)
  }
  return parsedColumns[side]
}

const json = (url: string, options?: RequestInit) =>
  fetch(url, options).then(r => r.json())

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
      headers: { 'Content-Type': 'application/json' },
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

function onConfigViewChange(view: string) {
  if (view === 'SCRIPT') {
    scriptText.value = JSON.stringify(buildConfig(), null, 2)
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
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    })
    const result = await res.json()
    if (result.code !== 200) {
      ElMessage.error(result.message || '创建失败')
      return
    }
    const taskId = result.data?.id
    if (executeNow && taskId) {
      const execRes = await fetch(`${API_BASE}/compare/${taskId}/execute`, { method: 'POST' })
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

onMounted(() => {
  loadSources('source', sides.source.type)
  loadSources('target', sides.target.type)
})
</script>

<style scoped>
.create-compare {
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
}

.section-content {
  padding-left: 16px;
}

.compare-form {
  max-width: 600px;
}

.form-input {
  width: 320px;
}

.ds-alert {
  margin-bottom: 16px;
  max-width: 900px;
}

.side-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  background-color: #fafafa;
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

.mapping-table {
  max-width: 900px;
}

.mapping-actions {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.script-toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.script-tip {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
}

.script-editor :deep(textarea) {
  font-family: 'SF Mono', Menlo, Consolas, monospace;
  font-size: 13px;
}

.advanced-header {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 12px 0;
  color: #606266;
  font-size: 14px;
  user-select: none;
}

.advanced-header:hover {
  color: #409eff;
}

.arrow-icon {
  margin-right: 8px;
  transition: transform 0.3s;
}

.arrow-icon.expanded {
  transform: rotate(90deg);
}

.advanced-content {
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-top: 8px;
  max-width: 800px;
}

.output-select {
  width: 220px;
}

.action-buttons {
  display: flex;
  justify-content: flex-start;
  gap: 12px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #e4e7ed;
}
</style>
