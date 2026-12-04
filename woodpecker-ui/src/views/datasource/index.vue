<template>
  <div class="datasource-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="title">数据源管理</span>
        </div>
      </template>

      <!-- 搜索和操作区域 -->
      <div class="toolbar">
        <div class="left-actions">
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增数据源</el-button>
        </div>
        <div class="right-filters">
          <el-select
            v-model="queryParams.datasourceType"
            placeholder="数据源类型"
            clearable
            style="width: 180px"
            @change="handleSearch"
          >
            <el-option
              v-for="item in dataSourceTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
          <el-input
            v-model="queryParams.datasourceName"
            placeholder="数据源名称"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
        </div>
      </div>

      <!-- 数据表格 -->
      <el-table v-loading="loading" :data="pagedData" stripe border style="width: 100%">
        <el-table-column label="数据源信息" min-width="200">
          <template #default="{ row }">
            <div class="datasource-info">
              <div class="datasource-name">{{ row.datasourceName }}</div>
              <div class="datasource-type">
                <el-tag size="small" type="info">{{ row.datasourceType?.toUpperCase() }}</el-tag>
                <el-tag v-if="row.sourceType === 1" size="small" type="warning">内置</el-tag>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="datasourceDesc" label="描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success" size="small">启用</el-tag>
            <el-tag v-else type="danger" size="small">停用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="负责人" width="120">
          <template #default="{ row }">{{ row.ownerName || row.owner || '-' }}</template>
        </el-table-column>
        <el-table-column label="修改时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.gmtModified) }}</template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.gmtCreate) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button
              link
              type="danger"
              :disabled="row.sourceType === 1"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页（客户端分页，后端一次性返回匹配列表） -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="tableData.length"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import type { DataSource, DataSourceQueryParams } from '@/types/datasource'
import { dataSourceApi, dataSourceTypeApi } from '@/api/datasource'

const router = useRouter()

// 格式化日期时间
const formatDateTime = (dateStr?: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const loading = ref(false)
const tableData = ref<DataSource[]>([])

// 查询参数（camelCase，对应后端 DataSourceParam）
const queryParams = reactive<DataSourceQueryParams>({
  datasourceType: undefined,
  datasourceName: '',
})

// 客户端分页
const pageNum = ref(1)
const pageSize = ref(10)
const pagedData = computed(() => {
  const start = (pageNum.value - 1) * pageSize.value
  return tableData.value.slice(start, start + pageSize.value)
})

// 数据源类型选项
const dataSourceTypeOptions = ref<{ label: string; value: string }[]>([])

// 获取数据源列表
const fetchData = async () => {
  loading.value = true
  try {
    const res = await dataSourceApi.getList(queryParams)
    tableData.value = res.data.data || []
    pageNum.value = 1
  } catch (error) {
    console.error('获取数据源列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取数据源类型列表（Item: { label, key }）
const fetchDataSourceTypeList = async () => {
  try {
    const res = await dataSourceTypeApi.getList()
    dataSourceTypeOptions.value = (res.data.data || []).map((item) => ({
      label: item.label,
      value: item.key,
    }))
  } catch (error) {
    console.error('获取数据源类型列表失败:', error)
  }
}

const handleSearch = () => fetchData()

const handleReset = () => {
  queryParams.datasourceType = undefined
  queryParams.datasourceName = ''
  fetchData()
}

// 新增 - 跳转到数据源类型选择页面
const handleAdd = () => router.push('/datasource/select-type')

const handleView = (row: DataSource) => router.push(`/datasource/detail/${row.datasourceId}`)

const handleEdit = (row: DataSource) => router.push(`/datasource/edit/${row.datasourceId}`)

// 切换启用/禁用状态
const handleToggleStatus = async (row: DataSource) => {
  const newStatus = row.status === 1 ? 2 : 1
  const actionText = newStatus === 1 ? '启用' : '禁用'
  try {
    await dataSourceApi.updateStatus(row.datasourceId!, newStatus)
    ElMessage.success(`${actionText}成功`)
    fetchData()
  } catch (error) {
    console.error(`${actionText}失败:`, error)
  }
}

// 删除
const handleDelete = (row: DataSource) => {
  ElMessageBox.confirm(`确定要删除数据源 "${row.datasourceName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await dataSourceApi.delete(row.datasourceId!)
        ElMessage.success('删除成功')
        fetchData()
      } catch (error) {
        console.error('删除失败:', error)
      }
    })
    .catch(() => {
      // 取消删除
    })
}

onMounted(() => {
  fetchData()
  fetchDataSourceTypeList()
})
</script>

<style scoped lang="scss">
.datasource-page {
  padding: 20px;

  .page-card {
    min-height: calc(100vh - 104px);
  }

  .card-header {
    .title {
      font-size: 16px;
      font-weight: 600;
    }
  }

  .toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 12px;

    .left-actions {
      display: flex;
      gap: 10px;
    }

    .right-filters {
      display: flex;
      gap: 10px;
      align-items: center;
    }
  }

  .datasource-info {
    .datasource-name {
      font-weight: 500;
      color: #303133;
      margin-bottom: 6px;
    }

    .datasource-type {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
