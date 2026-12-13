<template>
  <div class="quality-list-page">
    <DatasourceTree :data="treeData" title="数据源" @select="page.num = 1" />

    <div class="list-content">
      <div class="list-header">
        <div class="filter-bar">
          <el-input v-model="filter.keyword" placeholder="关键字查表" clearable style="width: 200px" :prefix-icon="Search" />
          <el-checkbox v-model="filter.noRule">未配置规则</el-checkbox>
          <el-checkbox v-model="filter.noEnabled">未启用规则</el-checkbox>
          <el-checkbox v-model="filter.mine">我负责的</el-checkbox>
          <el-button @click="resetFilter">重置</el-button>
        </div>
      </div>

      <el-table :data="pagedList" v-loading="loading" border size="small" empty-text="暂无数据表">
        <el-table-column label="表名 / 描述 / 路径" min-width="260">
          <template #default="{ row }">
            <div class="table-cell">
              <div class="t-name">{{ row.tableName }}</div>
              <div class="t-desc">{{ row.description }} · {{ row.path }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="enabledRuleCount" label="启用规则数" width="120" align="center" />
        <el-table-column prop="totalRuleCount" label="总规则数" width="110" align="center" />
        <el-table-column prop="owner" label="表责任人" width="120" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="onCreateMonitor(row)">新建监控</el-button>
            <el-button link type="primary" size="small" @click="onManageRule(row)">规则管理</el-button>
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
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import DatasourceTree from '@/components/quality/DatasourceTree.vue'
import { getDatasourceTree, getTableConfigList } from '@/api/dataQuality'
import type { DQTreeNode, TableConfig } from '@/types/dataQuality'

const router = useRouter()
const loading = ref(false)
const treeData = ref<DQTreeNode[]>([])
const list = ref<TableConfig[]>([])
const filter = reactive({ keyword: '', noRule: false, noEnabled: false, mine: false })
const page = reactive({ num: 1, size: 10 })

const filteredList = computed(() =>
  list.value.filter(
    (t) =>
      (!filter.keyword || t.tableName.includes(filter.keyword)) &&
      (!filter.noRule || t.totalRuleCount === 0) &&
      (!filter.noEnabled || t.enabledRuleCount === 0),
  ),
)
const pagedList = computed(() => {
  const start = (page.num - 1) * page.size
  return filteredList.value.slice(start, start + page.size)
})

function resetFilter() {
  Object.assign(filter, { keyword: '', noRule: false, noEnabled: false, mine: false })
  page.num = 1
}
function onCreateMonitor(_row?: TableConfig) {
  router.push('/quality/monitor')
}
function onManageRule(row: TableConfig) {
  ElMessage.info(`管理规则：${row.tableName}`)
}

onMounted(async () => {
  loading.value = true
  try {
    const [t, l] = await Promise.all([getDatasourceTree(), getTableConfigList()])
    treeData.value = t.data
    list.value = l.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
@use './quality-list.scss';

.table-cell {
  .t-name {
    font-weight: 500;
    color: #303133;
  }
  .t-desc {
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
  }
}
</style>
