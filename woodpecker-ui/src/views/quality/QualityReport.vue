<template>
  <div class="quality-report" v-loading="loading">
    <!-- 顶部工具栏 -->
    <div class="report-toolbar">
      <div class="report-title">质量报告</div>
      <div class="report-actions">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          size="small"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 240px"
          @change="loadData"
        />
        <el-button size="small" @click="loadData">刷新</el-button>
        <el-button type="primary" size="small" @click="onExport">导出报告</el-button>
      </div>
    </div>

    <!-- 概览指标卡 -->
    <div class="overview-cards">
      <div class="ov-card">
        <div class="ov-value">{{ checkedTotal }}</div>
        <div class="ov-label">检测规则总数</div>
      </div>
      <div class="ov-card">
        <div class="ov-value pass">{{ Math.round(data.dimensionPassRate * 100) }}%</div>
        <div class="ov-label">整体通过率</div>
      </div>
      <div class="ov-card">
        <div class="ov-value danger">{{ blockedCount }}</div>
        <div class="ov-label">阻塞问题数</div>
      </div>
      <div class="ov-card">
        <div class="ov-value warn">{{ pendingCount }}</div>
        <div class="ov-label">待处理问题数</div>
      </div>
    </div>

    <div class="grid-2col">
      <!-- 维度得分 -->
      <div class="card">
        <div class="card-title">质量维度得分</div>
        <div class="dimension-body">
          <DonutChart
            :size="150"
            :stroke="18"
            :center-value="Math.round(data.dimensionPassRate * 100) + '%'"
            center-label="综合得分"
            :slices="dimensionSlices"
          />
          <ul class="dim-score-list">
            <li v-for="d in data.dimensions" :key="d.dimension">
              <span class="ds-name">{{ d.dimension }}</span>
              <el-progress
                :percentage="d.total ? Math.round((d.passed / d.total) * 100) : 0"
                :stroke-width="8"
                style="flex: 1"
              />
            </li>
          </ul>
        </div>
      </div>

      <!-- 运行状态分布 -->
      <div class="card">
        <div class="card-title">问题状态分布</div>
        <div class="status-body">
          <DonutChart
            :size="150"
            :stroke="18"
            :center-value="String(data.statusTotal)"
            center-label="实例总数"
            :slices="statusSlices"
          />
          <ul class="status-legend">
            <li v-for="s in data.statusDistribution" :key="s.key">
              <span class="legend-dot" :style="{ background: s.color }"></span>
              <span class="legend-label">{{ s.label }}</span>
              <span class="legend-value">{{ s.value }}</span>
            </li>
          </ul>
        </div>
      </div>
    </div>

    <!-- 趋势 -->
    <div class="card">
      <div class="card-title">质量问题趋势</div>
      <BarChart :points="data.trend" :height="240" color="#E6A23C" />
    </div>

    <!-- TOP 问题表 -->
    <div class="card">
      <div class="card-title">TOP 质量问题表</div>
      <el-table :data="data.topProblemTables" size="small" border>
        <el-table-column prop="table" label="数据表" min-width="160" show-overflow-tooltip />
        <el-table-column prop="project" label="所属项目" width="120" />
        <el-table-column prop="problemRuleCount" label="问题规则数" width="120" align="center" />
        <el-table-column prop="strongRed" label="强规则红色异常" width="140" align="center" />
        <el-table-column prop="strongOrange" label="强规则橙色异常" width="140" align="center" />
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import DonutChart from '@/components/quality/DonutChart.vue'
import BarChart from '@/components/quality/BarChart.vue'
import { getDashboard } from '@/api/dataQuality'
import type { DashboardData } from '@/types/dataQuality'

const loading = ref(false)
const dateRange = ref<string[]>([])

const empty: DashboardData = {
  dimensionPassRate: 0,
  dimensions: [],
  focus: { configuredTableCount: 0, problemTableCount: 0, strongProblemTableCount: 0, weakProblemTableCount: 0 },
  trend: [],
  statusTotal: 0,
  statusDistribution: [],
  topProblemTables: [],
  topProblemOwners: [],
}
const data = ref<DashboardData>({ ...empty })

const checkedTotal = computed(() => data.value.dimensions.reduce((s, d) => s + d.total, 0))
const blockedCount = computed(() =>
  data.value.statusDistribution.filter((s) => s.key === 'strong-red' || s.key === 'strong-orange')
    .reduce((s, x) => s + x.value, 0),
)
const pendingCount = computed(() =>
  data.value.statusDistribution.filter((s) => s.key.startsWith('weak')).reduce((s, x) => s + x.value, 0),
)
const dimensionSlices = computed(() => data.value.dimensions.map((d) => ({ value: d.passed, color: '#67C23A' })))
const statusSlices = computed(() => data.value.statusDistribution.map((s) => ({ value: s.value, color: s.color })))

async function loadData() {
  loading.value = true
  try {
    const res = await getDashboard({})
    data.value = res.data
  } finally {
    loading.value = false
  }
}
function onExport() {
  ElMessage.success('报告导出任务已提交（待接入）')
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.quality-report {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.report-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  .report-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
  .report-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.card {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.04);
  .card-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 16px;
  }
}
.grid-2col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;

  .ov-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 1px 4px rgba(0, 21, 41, 0.04);
    .ov-value {
      font-size: 28px;
      font-weight: 600;
      color: #409eff;
      &.pass { color: #67c23a; }
      &.danger { color: #f56c6c; }
      &.warn { color: #e6a23c; }
    }
    .ov-label {
      font-size: 13px;
      color: #909399;
      margin-top: 6px;
    }
  }
}

.dimension-body,
.status-body {
  display: flex;
  align-items: center;
  gap: 28px;
}
.dim-score-list {
  list-style: none;
  margin: 0;
  padding: 0;
  flex: 1;
  li {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 6px 0;
    .ds-name {
      width: 56px;
      font-size: 13px;
      color: #606266;
    }
  }
}
.status-legend {
  list-style: none;
  margin: 0;
  padding: 0;
  flex: 1;
  li {
    display: flex;
    align-items: center;
    padding: 5px 0;
    font-size: 13px;
  }
  .legend-dot {
    width: 10px;
    height: 10px;
    border-radius: 2px;
    margin-right: 8px;
  }
  .legend-label { color: #606266; flex: 1; }
  .legend-value { color: #303133; font-weight: 500; }
}
</style>
