<template>
  <div class="quality-list-page">
    <DatasourceTree :data="treeData" title="数据源" @select="page.num = 1" />

    <div class="list-content">
      <div class="page-desc">以质量监控粒度和规则粒度查询展示质量规则运行结果</div>

      <div class="list-header">
        <div class="filter-bar">
          <el-select v-model="viewMode" size="default" style="width: 120px">
            <el-option label="规则视角" value="rule" />
            <el-option label="监控视角" value="monitor" />
          </el-select>
          <el-input v-model="filter.name" placeholder="规则名称" clearable style="width: 150px" :prefix-icon="Search" />
          <el-input v-model="filter.table" placeholder="表名" clearable style="width: 140px" />
          <el-date-picker
            v-model="filter.dateRange"
            type="daterange"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="YYYY-MM-DD"
            style="width: 230px"
          />
          <el-select v-model="filter.dimension" placeholder="维度" clearable style="width: 110px">
            <el-option v-for="d in dimensionOptions" :key="d" :label="d" :value="d" />
          </el-select>
          <el-select v-model="filter.status" placeholder="校验状态" clearable style="width: 130px">
            <el-option label="通过" value="pass" />
            <el-option label="校验中" value="checking" />
            <el-option label="校验失败" value="fail" />
          </el-select>
          <el-select v-model="filter.level" placeholder="重要程度" clearable style="width: 120px">
            <el-option label="强规则" value="strong" />
            <el-option label="弱规则" value="weak" />
          </el-select>
          <el-button @click="resetFilter">重置</el-button>
        </div>
      </div>

      <el-table :data="pagedList" v-loading="loading" border size="small" empty-text="暂无运行记录">
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="ruleName" label="规则名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="dimension" label="质量维度" width="110">
          <template #default="{ row }"><el-tag size="small" effect="plain">{{ row.dimension }}</el-tag></template>
        </el-table-column>
        <el-table-column label="标签" width="110">
          <template #default="{ row }">
            <el-tag v-for="t in row.tags" :key="t" size="small" class="tag-item">{{ t }}</el-tag>
            <span v-if="!row.tags.length">-</span>
          </template>
        </el-table-column>
        <el-table-column label="校验状态" width="140">
          <template #default="{ row }"><StatusTag :status="row.checkStatus" /></template>
        </el-table-column>
        <el-table-column prop="problemHandle" label="问题处置" width="110" />
        <el-table-column prop="handleStatus" label="处理状态" width="100" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="onDetail(row)">详情</el-button>
            <el-button link type="primary" size="small" @click="onRule">规则</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="page.num"
          v-model:page-size="page.size"
          :total="filteredList.length"
          :page-sizes="[10, 20, 50]"
          layout="total, prev, pager, next, sizes"
          background
        />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="运行记录详情" width="600px">
      <el-descriptions v-if="current" :column="1" border size="small">
        <el-descriptions-item label="规则名称">{{ current.ruleName }}</el-descriptions-item>
        <el-descriptions-item label="质量维度">{{ current.dimension }}</el-descriptions-item>
        <el-descriptions-item label="重要程度">{{ current.level === 'strong' ? '强规则' : '弱规则' }}</el-descriptions-item>
        <el-descriptions-item label="校验状态"><StatusTag :status="current.checkStatus" /></el-descriptions-item>
        <el-descriptions-item label="问题处置">{{ current.problemHandle }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">{{ current.handleStatus }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import DatasourceTree from '@/components/quality/DatasourceTree.vue'
import StatusTag from '@/components/quality/StatusTag.vue'
import { getDatasourceTree, getRunRecords } from '@/api/dataQuality'
import type { DQTreeNode, RunRecord } from '@/types/dataQuality'

const router = useRouter()
const loading = ref(false)
const treeData = ref<DQTreeNode[]>([])
const records = ref<RunRecord[]>([])
const viewMode = ref('rule')
const dimensionOptions = ['完整性', '准确性', '一致性', '时效性', '唯一性', '有效性']
const filter = reactive({ name: '', table: '', dateRange: [] as string[], dimension: '', status: '', level: '' })
const page = reactive({ num: 1, size: 10 })

const detailVisible = ref(false)
const current = ref<RunRecord | null>(null)

const filteredList = computed(() =>
  records.value.filter(
    (r) =>
      (!filter.name || r.ruleName.includes(filter.name)) &&
      (!filter.dimension || r.dimension === filter.dimension) &&
      (!filter.level || r.level === filter.level) &&
      (!filter.status || r.checkStatus === filter.status),
  ),
)
const pagedList = computed(() => {
  const start = (page.num - 1) * page.size
  return filteredList.value.slice(start, start + page.size)
})

function resetFilter() {
  Object.assign(filter, { name: '', table: '', dateRange: [], dimension: '', status: '', level: '' })
  page.num = 1
}
function onDetail(row: RunRecord) {
  current.value = row
  detailVisible.value = true
}
function onRule() {
  router.push('/quality/rule')
}

onMounted(async () => {
  loading.value = true
  try {
    const [t, r] = await Promise.all([getDatasourceTree(), getRunRecords()])
    treeData.value = t.data
    records.value = r.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
@use './quality-list.scss';
</style>
