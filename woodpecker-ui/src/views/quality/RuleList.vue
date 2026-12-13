<template>
  <div class="quality-list-page">
    <DatasourceTree :data="treeData" title="数据源" @select="onTreeSelect" />

    <div class="list-content">
      <div class="list-header">
        <div class="filter-bar">
          <el-input v-model="filter.name" placeholder="规则名称" clearable style="width: 160px" :prefix-icon="Search" />
          <el-input v-model="filter.table" placeholder="表名" clearable style="width: 160px" />
          <el-select v-model="filter.template" placeholder="规则模板" clearable style="width: 140px">
            <el-option v-for="t in templateOptions" :key="t" :label="t" :value="t" />
          </el-select>
          <el-select v-model="filter.dimension" placeholder="质量维度" clearable style="width: 130px">
            <el-option v-for="d in dimensionOptions" :key="d" :label="d" :value="d" />
          </el-select>
          <el-select v-model="filter.source" placeholder="配置来源" clearable style="width: 130px">
            <el-option label="按表配置" value="按表配置" />
            <el-option label="按模板配置" value="按模板配置" />
          </el-select>
          <el-button text type="primary" @click="showMore = !showMore">
            {{ showMore ? '收起' : '更多' }}
            <el-icon><ArrowDown v-if="!showMore" /><ArrowUp v-else /></el-icon>
          </el-button>
          <el-button @click="resetFilter">重置</el-button>
        </div>
        <el-button type="primary" @click="onCreate">创建规则</el-button>
      </div>

      <el-table :data="pagedRules" v-loading="loading" border size="small" empty-text="暂无规则">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="规则名称" min-width="150" show-overflow-tooltip />
        <el-table-column label="重要程度" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.level === 'strong' ? 'danger' : 'info'" effect="plain">
              {{ row.level === 'strong' ? '强规则' : '弱规则' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="table" label="表名" min-width="160" show-overflow-tooltip />
        <el-table-column prop="template" label="规则模板" width="120" />
        <el-table-column prop="dimension" label="质量维度" width="100" />
        <el-table-column label="标签" width="120">
          <template #default="{ row }">
            <el-tag v-for="t in row.tags" :key="t" size="small" class="tag-item">{{ t }}</el-tag>
            <span v-if="!row.tags.length">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="onEdit(row)">修改</el-button>
            <el-button link type="primary" size="small" @click="onSubscribe(row)">告警订阅</el-button>
            <el-button link type="primary" size="small" @click="onRecords">运行记录</el-button>
            <el-dropdown trigger="click" @command="(c: string) => onCommand(c, row)">
              <el-button link type="primary" size="small">更多</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="copy">复制</el-dropdown-item>
                  <el-dropdown-item command="run">立即运行</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="page.num"
          v-model:page-size="page.size"
          :total="filteredRules.length"
          :page-sizes="[10, 20, 50]"
          layout="total, prev, pager, next, sizes"
          background
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search, ArrowDown, ArrowUp } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import DatasourceTree from '@/components/quality/DatasourceTree.vue'
import { getDatasourceTree, getRuleList } from '@/api/dataQuality'
import type { DQTreeNode, QualityRule } from '@/types/dataQuality'

const router = useRouter()
const loading = ref(false)
const showMore = ref(false)
const treeData = ref<DQTreeNode[]>([])
const rules = ref<QualityRule[]>([])

const dimensionOptions = ['完整性', '准确性', '一致性', '时效性', '唯一性', '有效性']
const templateOptions = computed(() => Array.from(new Set(rules.value.map((r) => r.template))))

const filter = reactive({ name: '', table: '', template: '', dimension: '', source: '' })
const page = reactive({ num: 1, size: 10 })

const filteredRules = computed(() =>
  rules.value.filter(
    (r) =>
      (!filter.name || r.name.includes(filter.name)) &&
      (!filter.table || r.table.includes(filter.table)) &&
      (!filter.template || r.template === filter.template) &&
      (!filter.dimension || r.dimension === filter.dimension) &&
      (!filter.source || r.source === filter.source),
  ),
)
const pagedRules = computed(() => {
  const start = (page.num - 1) * page.size
  return filteredRules.value.slice(start, start + page.size)
})

function resetFilter() {
  Object.assign(filter, { name: '', table: '', template: '', dimension: '', source: '' })
  page.num = 1
}
function onTreeSelect() {
  page.num = 1
}
function onCreate() {
  ElMessage.info('打开创建规则表单（待接入）')
}
function onEdit(row: QualityRule) {
  ElMessage.info(`修改规则：${row.name}`)
}
function onSubscribe(row: QualityRule) {
  ElMessage.info(`配置告警订阅：${row.name}`)
}
function onRecords() {
  router.push('/quality/record')
}
function onCommand(cmd: string, row: QualityRule) {
  if (cmd === 'delete') ElMessage.warning(`删除规则：${row.name}（待接入）`)
  else if (cmd === 'run') ElMessage.success(`已触发运行：${row.name}`)
  else ElMessage.info(`${cmd}：${row.name}`)
}

onMounted(async () => {
  loading.value = true
  try {
    const [t, r] = await Promise.all([getDatasourceTree(), getRuleList()])
    treeData.value = t.data
    rules.value = r.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
@use './quality-list.scss';
</style>
