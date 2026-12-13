<template>
  <div class="quality-list-page">
    <!-- 左侧：模板分类树 -->
    <div class="tpl-tree">
      <div class="tpl-tree-title">规则模板分类</div>
      <el-tree
        :data="categoryTree"
        node-key="id"
        :props="{ label: 'label', children: 'children' }"
        default-expand-all
        highlight-current
        :expand-on-click-node="false"
        @node-click="onCatSelect"
      />
    </div>

    <div class="list-content">
      <div class="list-header">
        <div class="filter-bar">
          <el-input v-model="filter.name" placeholder="模板名称" clearable style="width: 200px" :prefix-icon="Search" />
          <el-select v-model="filter.dimension" placeholder="质量维度" clearable style="width: 140px">
            <el-option v-for="d in dimensionOptions" :key="d" :label="d" :value="d" />
          </el-select>
          <el-input v-model="filter.scope" placeholder="关联范围" clearable style="width: 140px" />
          <el-button @click="resetFilter">重置</el-button>
        </div>
      </div>

      <el-table :data="pagedList" v-loading="loading" border size="small" empty-text="暂无模板">
        <el-table-column prop="name" label="模板名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="dimension" label="质量维度" width="120">
          <template #default="{ row }"><el-tag size="small" effect="plain">{{ row.dimension }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="appliedTableCount" label="已应用表数" width="120" align="center" />
        <el-table-column prop="ruleCount" label="规则数" width="100" align="center" />
        <el-table-column prop="desc" label="模板描述" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="onViewTables(row)">查看应用表</el-button>
            <el-button link type="primary" size="small" @click="onGoConfig">去配置</el-button>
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
import { getTemplateApplyList } from '@/api/dataQuality'
import type { DQTreeNode, TemplateApplyConfig } from '@/types/dataQuality'

const router = useRouter()
const loading = ref(false)
const list = ref<TemplateApplyConfig[]>([])
const dimensionOptions = ['完整性', '准确性', '一致性', '时效性', '唯一性', '有效性']
const filter = reactive({ name: '', dimension: '', scope: '' })
const page = reactive({ num: 1, size: 10 })

const categoryTree = ref<DQTreeNode[]>([
  { id: '完整性', label: '完整性', type: 'category' },
  { id: '准确性', label: '准确性', type: 'category' },
  { id: '一致性', label: '一致性', type: 'category' },
  { id: '时效性', label: '时效性', type: 'category' },
  { id: '唯一性', label: '唯一性', type: 'category' },
  { id: '有效性', label: '有效性', type: 'category' },
])

const filteredList = computed(() =>
  list.value.filter(
    (t) =>
      (!filter.name || t.name.includes(filter.name)) &&
      (!filter.dimension || t.dimension === filter.dimension) &&
      (!filter.scope || t.desc.includes(filter.scope)),
  ),
)
const pagedList = computed(() => {
  const start = (page.num - 1) * page.size
  return filteredList.value.slice(start, start + page.size)
})

function resetFilter() {
  Object.assign(filter, { name: '', dimension: '', scope: '' })
  page.num = 1
}
function onCatSelect(node: DQTreeNode) {
  filter.dimension = node.type === 'category' ? node.label : ''
  page.num = 1
}
function onViewTables(row: TemplateApplyConfig) {
  ElMessage.info(`查看应用表：${row.name}（${row.appliedTableCount} 张）`)
}
function onGoConfig() {
  router.push('/quality/config/table')
}

onMounted(async () => {
  loading.value = true
  try {
    const r = await getTemplateApplyList()
    list.value = r.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
@use './quality-list.scss';

.tpl-tree {
  width: 220px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid #ebeef5;
  padding: 12px;

  .tpl-tree-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
  }
}
</style>
