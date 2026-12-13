<template>
  <div class="quality-list-page">
    <DatasourceTree :data="treeData" title="数据源" @select="page.num = 1" />

    <div class="list-content">
      <div class="list-header">
        <div class="filter-bar">
          <el-input v-model="filter.keyword" placeholder="关键词" clearable style="width: 160px" :prefix-icon="Search" />
          <el-input v-model="filter.table" placeholder="表名" clearable style="width: 160px" />
          <el-select v-model="filter.tag" placeholder="标签" clearable style="width: 120px">
            <el-option v-for="t in tagOptions" :key="t" :label="t" :value="t" />
          </el-select>
          <el-select v-model="filter.trigger" placeholder="触发方式" clearable style="width: 140px">
            <el-option v-for="t in triggerOptions" :key="t" :label="t" :value="t" />
          </el-select>
          <el-input v-model="filter.owner" placeholder="责任人" clearable style="width: 120px" />
          <el-checkbox v-model="filter.mine">我的订阅</el-checkbox>
          <el-button @click="resetFilter">重置</el-button>
        </div>
        <el-button @click="onDenoise">去噪管理</el-button>
      </div>

      <el-table :data="pagedList" v-loading="loading" border size="small" empty-text="暂无监控">
        <el-table-column label="质量监控" min-width="240">
          <template #default="{ row }">
            <div class="monitor-cell">
              <div class="m-name">{{ row.name }} <span class="m-id">#{{ row.id }}</span></div>
              <div class="m-desc">{{ row.description }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="table" label="表名" min-width="160" show-overflow-tooltip />
        <el-table-column label="标签" width="120">
          <template #default="{ row }">
            <el-tag v-for="t in row.tags" :key="t" size="small" class="tag-item">{{ t }}</el-tag>
            <span v-if="!row.tags.length">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="trigger" label="触发方式" width="130" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="onLastRecord">最近一次运行记录</el-button>
            <el-dropdown trigger="click" @command="(c: string) => onCommand(c, row)">
              <el-button link type="primary" size="small">更多</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">编辑</el-dropdown-item>
                  <el-dropdown-item command="run">立即运行</el-dropdown-item>
                  <el-dropdown-item command="pause">暂停</el-dropdown-item>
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
import { getDatasourceTree, getMonitorList } from '@/api/dataQuality'
import type { DQTreeNode, QualityMonitor } from '@/types/dataQuality'

const router = useRouter()
const loading = ref(false)
const treeData = ref<DQTreeNode[]>([])
const list = ref<QualityMonitor[]>([])
const tagOptions = ['核心', '资金']
const triggerOptions = ['调度触发', '定时触发', '数据变更触发', '手动触发']
const filter = reactive({ keyword: '', table: '', tag: '', trigger: '', owner: '', mine: false })
const page = reactive({ num: 1, size: 10 })

const filteredList = computed(() =>
  list.value.filter(
    (m) =>
      (!filter.keyword || m.name.includes(filter.keyword)) &&
      (!filter.table || m.table.includes(filter.table)) &&
      (!filter.tag || m.tags.includes(filter.tag)) &&
      (!filter.trigger || m.trigger === filter.trigger),
  ),
)
const pagedList = computed(() => {
  const start = (page.num - 1) * page.size
  return filteredList.value.slice(start, start + page.size)
})

function resetFilter() {
  Object.assign(filter, { keyword: '', table: '', tag: '', trigger: '', owner: '', mine: false })
  page.num = 1
}
function onDenoise() {
  ElMessage.info('打开去噪管理（待接入）')
}
function onLastRecord() {
  router.push('/quality/record')
}
function onCommand(cmd: string, row: QualityMonitor) {
  if (cmd === 'delete') ElMessage.warning(`删除监控：${row.name}（待接入）`)
  else ElMessage.info(`${cmd}：${row.name}`)
}

onMounted(async () => {
  loading.value = true
  try {
    const [t, m] = await Promise.all([getDatasourceTree(), getMonitorList()])
    treeData.value = t.data
    list.value = m.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
@use './quality-list.scss';

.monitor-cell {
  .m-name {
    font-weight: 500;
    color: #303133;
    .m-id {
      color: #c0c4cc;
      font-weight: 400;
      font-size: 12px;
    }
  }
  .m-desc {
    font-size: 12px;
    color: #909399;
    margin-top: 2px;
  }
}
</style>
