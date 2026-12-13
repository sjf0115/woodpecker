<template>
  <div class="quality-list-page">
    <!-- 左侧：质量维度分类树 -->
    <div class="tpl-tree">
      <div class="tpl-tree-title">质量维度</div>
      <ul class="dim-tree">
        <li
          v-for="c in categories"
          :key="c.name"
          :class="{ active: activeCategory === c.name }"
          @click="selectCategory(c.name)"
        >
          <span>{{ c.name }}</span>
          <span class="dim-count">{{ c.count }}</span>
        </li>
      </ul>
      <div class="tpl-tree-title" style="margin-top: 16px">自定义模板类目</div>
      <el-tree :data="customTree" node-key="id" :props="{ label: 'label', children: 'children' }" />
    </div>

    <div class="list-content">
      <!-- 右上统计 -->
      <div class="tpl-stats">
        <div class="stat-item">
          <div class="stat-label">维度类型</div>
          <div class="stat-value text">{{ stats.dimensionType }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">关联模板数</div>
          <div class="stat-value">{{ stats.relatedTemplateCount }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">关联规则数</div>
          <div class="stat-value">{{ stats.relatedRuleCount }}</div>
        </div>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane :label="`系统模版 ${stats.systemCount}`" name="system" />
        <el-tab-pane :label="`自定义模版 ${stats.customCount}`" name="custom" />
      </el-tabs>

      <el-table :data="filteredList" v-loading="loading" border size="small" empty-text="暂无模板">
        <el-table-column prop="name" label="模板名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="dimension" label="质量维度" width="120">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.dimension }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="scope" label="关联范围" width="120" />
        <el-table-column prop="ruleCount" label="规则数" width="100" align="center" />
        <el-table-column prop="desc" label="模板描述" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="onView(row)">查看</el-button>
            <el-button link type="primary" size="small" @click="onApply">去配置</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getTemplateCategories, getTemplateList, getTemplateStats } from '@/api/dataQuality'
import type { DQTreeNode, RuleTemplate, TemplateCategory } from '@/types/dataQuality'

const router = useRouter()
const loading = ref(false)
const categories = ref<TemplateCategory[]>([])
const templates = ref<RuleTemplate[]>([])
const activeCategory = ref('全部')
const activeTab = ref<'system' | 'custom'>('system')
const stats = ref({ dimensionType: '', relatedTemplateCount: 0, relatedRuleCount: 0, systemCount: 0, customCount: 0 })

const customTree = ref<DQTreeNode[]>([
  { id: 'c1', label: '资金专项', type: 'category', count: 2 },
  { id: 'c2', label: '核心链路', type: 'category', count: 3 },
])

const filteredList = computed(() =>
  templates.value.filter(
    (t) =>
      t.category === activeTab.value &&
      (activeCategory.value === '全部' || t.dimension === activeCategory.value),
  ),
)

function selectCategory(name: string) {
  activeCategory.value = name
}
function onView(row: RuleTemplate) {
  ElMessage.info(`查看模板：${row.name}`)
}
function onApply() {
  router.push('/quality/config/template')
}

onMounted(async () => {
  loading.value = true
  try {
    const [c, t, s] = await Promise.all([getTemplateCategories(), getTemplateList(), getTemplateStats()])
    categories.value = c.data
    templates.value = t.data
    stats.value = s.data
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
  overflow-y: auto;

  .tpl-tree-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
  }
}

.dim-tree {
  list-style: none;
  margin: 0;
  padding: 0;

  li {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 12px;
    border-radius: 4px;
    font-size: 13px;
    color: #606266;
    cursor: pointer;

    &:hover {
      background: #f5f7fa;
    }
    &.active {
      background: #ecf5ff;
      color: #409eff;
      font-weight: 500;
    }
    .dim-count {
      color: #909399;
      font-size: 12px;
    }
  }
}

.tpl-stats {
  display: flex;
  gap: 40px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 6px;
  margin-bottom: 12px;

  .stat-item {
    .stat-label {
      font-size: 12px;
      color: #909399;
    }
    .stat-value {
      font-size: 20px;
      font-weight: 600;
      color: #303133;
      margin-top: 4px;
      &.text {
        font-size: 15px;
        color: #409eff;
      }
    }
  }
}
</style>
