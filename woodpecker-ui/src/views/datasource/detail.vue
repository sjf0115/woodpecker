<template>
  <div class="datasource-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="back-btn" @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </div>
      <h2 class="page-title">数据源详情</h2>
    </div>

    <el-card v-loading="loading" class="detail-card">
      <template v-if="dataSource">
        <!-- 基础信息 -->
        <div class="detail-section">
          <h3 class="section-title">基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="数据源名称">
              {{ dataSource.datasourceName }}
            </el-descriptions-item>
            <el-descriptions-item label="数据源类型">
              <el-tag size="small" type="info">{{ dataSource.datasourceType?.toUpperCase() }}</el-tag>
              <el-tag v-if="dataSource.sourceType === 1" size="small" type="warning" style="margin-left: 8px">内置</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="数据源ID">
              {{ dataSource.datasourceId }}
            </el-descriptions-item>
            <el-descriptions-item label="数据源描述">
              {{ dataSource.datasourceDesc || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">
              {{ formatDateTime(dataSource.gmtCreate) }}
            </el-descriptions-item>
            <el-descriptions-item label="修改时间">
              {{ formatDateTime(dataSource.gmtModified) }}
            </el-descriptions-item>
            <el-descriptions-item label="负责人">
              {{ dataSource.ownerName || dataSource.owner || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="创建人">
              {{ dataSource.creatorName || dataSource.creator || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="修改人">
              {{ dataSource.modifierName || dataSource.modifier || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 连接信息 - 根据配置动态渲染 -->
        <div class="detail-section">
          <h3 class="section-title">连接信息</h3>
          <el-descriptions :column="2" border v-if="pluginParams.length > 0">
            <el-descriptions-item
              v-for="param in visibleParams"
              :key="param.field"
              :label="param.title"
            >
              {{ getConfigValue(param) }}
            </el-descriptions-item>
          </el-descriptions>
          <el-empty v-else-if="loadingConfig" description="加载配置中..." />
          <el-empty v-else description="暂无连接信息" />
        </div>
      </template>

      <el-empty v-else description="数据源不存在或已被删除" />
    </el-card>

    <!-- 操作按钮 -->
    <div class="action-bar">
      <el-button @click="handleBack">返回</el-button>
      <el-button type="primary" @click="handleEdit">编辑</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import type { DataSource, PluginParam } from '@/types/datasource'
import { dataSourceApi, dataSourceTypeApi } from '@/api/datasource'

const route = useRoute()
const router = useRouter()

// 数据源业务ID
const datasourceId = computed(() => route.params.id as string)

// 加载状态
const loading = ref(false)
const loadingConfig = ref(false)

// 数据源详情
const dataSource = ref<DataSource | null>(null)

// 插件参数列表（动态表单配置）
const pluginParams = ref<PluginParam[]>([])

// 解析后的配置对象
const parsedConfig = computed<Record<string, any>>(() => {
  if (!dataSource.value?.config) return {}
  try {
    return typeof dataSource.value.config === 'string'
      ? JSON.parse(dataSource.value.config)
      : dataSource.value.config
  } catch (e) {
    console.error('解析 config 失败:', e)
    return {}
  }
})

// 条件展示判断：无 showWhen 始终展示；有则要求配置中指定字段取值匹配
const isParamVisible = (param: PluginParam): boolean => {
  if (!param.showWhen) return true
  return parsedConfig.value[param.showWhen.field] === param.showWhen.value
}

// 仅展示满足条件的参数（如未选 Kerberos 则不展示 keytab 三件套）
const visibleParams = computed(() => pluginParams.value.filter((param) => isParamVisible(param)))

// 获取配置项的显示值
const getConfigValue = (param: PluginParam): string => {
  const value = parsedConfig.value[param.field]
  if (value === undefined || value === null || value === '') {
    return '-'
  }
  // 密码字段脱敏显示
  if (isPasswordField(param)) {
    return '******'
  }
  // 下拉/单选等选项类字段展示 label 而非原始 value
  if (param.options && param.options.length > 0) {
    const option = param.options.find((opt) => String(opt.value) === String(value))
    if (option) return option.label
  }
  return String(value)
}

// 判断是否为密码字段：woodpecker JDBC 的 password 字段 props.type 为 text，
// 故按字段名判断（后端 config 中 field=password 标识密码字段）。
const isPasswordField = (param: PluginParam): boolean => {
  return param.field === 'password' || param.props?.type === 'password'
}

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

// 获取数据源详情
const fetchDataSourceDetail = async () => {
  if (!datasourceId.value) return
  loading.value = true
  try {
    const res = await dataSourceApi.getDetail(datasourceId.value)
    dataSource.value = res.data.data
    // 获取到数据源后，加载对应的配置
    if (dataSource.value?.datasourceType) {
      await fetchDataSourceConfig(dataSource.value.datasourceType)
    }
  } catch (error) {
    console.error('获取数据源详情失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取数据源类型配置（动态表单配置）
const fetchDataSourceConfig = async (type: string) => {
  loadingConfig.value = true
  try {
    const res = await dataSourceTypeApi.getConfig(type)
    let configData: any = res.data.data
    // 后端返回的是 JSON 字符串，需要解析
    if (typeof configData === 'string') {
      try {
        configData = JSON.parse(configData)
      } catch (e) {
        console.error('解析配置数据失败:', e)
        return
      }
    }
    if (configData && Array.isArray(configData)) {
      pluginParams.value = configData as PluginParam[]
    }
  } catch (error) {
    console.error('获取数据源配置失败:', error)
  } finally {
    loadingConfig.value = false
  }
}

// 返回
const handleBack = () => {
  router.back()
}

// 编辑
const handleEdit = () => {
  router.push({
    path: `/datasource/edit/${datasourceId.value}`,
  })
}

onMounted(() => {
  fetchDataSourceDetail()
})
</script>

<style scoped lang="scss">
.datasource-detail-page {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;

  .back-btn {
    display: flex;
    align-items: center;
    cursor: pointer;
    color: #606266;
    font-size: 14px;
    margin-right: 16px;

    &:hover {
      color: #409eff;
    }

    .el-icon {
      margin-right: 4px;
    }
  }

  .page-title {
    margin: 0;
    font-size: 20px;
    font-weight: 500;
  }
}

.detail-card {
  margin-bottom: 20px;
}

.detail-section {
  margin-bottom: 30px;

  &:last-child {
    margin-bottom: 0;
  }

  .section-title {
    font-size: 16px;
    font-weight: 500;
    margin: 0 0 16px 0;
    padding-left: 12px;
    border-left: 4px solid #409eff;
  }
}

.action-bar {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 20px 0;
}
</style>
