<template>
  <div class="quality-dashboard" v-loading="loading">
    <!-- 顶部控制区 -->
    <div class="dash-toolbar">
      <div class="toolbar-tabs">
        <el-radio-group v-model="datasource" size="small">
          <el-radio-button label="全部" />
          <el-radio-button label="MaxCompute" />
          <el-radio-button label="MySQL" />
        </el-radio-group>
      </div>
      <div class="toolbar-time">
        <el-radio-group v-model="timeRange" size="small" @change="loadData">
          <el-radio-button label="今日" />
          <el-radio-button label="昨日" />
          <el-radio-button label="前日" />
        </el-radio-group>
        <el-date-picker
          v-model="customDate"
          type="date"
          size="small"
          placeholder="选择日期"
          value-format="YYYY-MM-DD"
          style="width: 150px; margin-left: 8px"
          @change="loadData"
        />
      </div>
    </div>

    <!-- 流程引导 -->
    <div class="card guide-card">
      <div class="card-title">
        流程引导 · 新建质量监控
        <el-button type="primary" size="small" style="float: right" @click="onCreateMonitor">新建质量监控</el-button>
      </div>
      <div class="guide-steps">
        <div v-for="step in guideSteps" :key="step.index" class="guide-step">
          <div class="step-index">{{ step.index }}</div>
          <div class="step-body">
            <div class="step-title">{{ step.title }}</div>
            <div class="step-desc">{{ step.desc }}</div>
          </div>
          <el-icon v-if="step.index < guideSteps.length" class="step-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <div class="grid-2col">
      <!-- 质量维度通过率 -->
      <div class="card">
        <div class="card-title">质量维度通过率</div>
        <div class="pass-rate-body">
          <DonutChart
            :size="150"
            :stroke="18"
            :center-value="Math.round(data.dimensionPassRate * 100) + '%'"
            center-label="整体通过率"
            :slices="dimensionSlices"
          />
          <ul class="dim-list">
            <li v-for="d in data.dimensions" :key="d.dimension">
              <span class="dim-name">{{ d.dimension }}</span>
              <span class="dim-ratio">{{ d.passed }}/{{ d.total }}</span>
            </li>
          </ul>
        </div>
      </div>

      <!-- 重点关注 -->
      <div class="card">
        <div class="card-title">
          重点关注
          <el-radio-group v-model="focusTab" size="small" style="float: right">
            <el-radio-button label="规则" />
            <el-radio-button label="表" />
          </el-radio-group>
        </div>
        <div class="focus-cards">
          <div class="focus-item">
            <div class="focus-value">{{ data.focus.configuredTableCount }}</div>
            <div class="focus-label">已配置规则{{ focusTab }}</div>
          </div>
          <div class="focus-item">
            <div class="focus-value warn">{{ data.focus.problemTableCount }}</div>
            <div class="focus-label">质量问题{{ focusTab }}</div>
          </div>
          <div class="focus-item">
            <div class="focus-value">{{ data.focus.strongProblemTableCount }}</div>
            <div class="focus-label">强规则问题{{ focusTab }}</div>
          </div>
          <div class="focus-item">
            <div class="focus-value">{{ data.focus.weakProblemTableCount }}</div>
            <div class="focus-label">弱规则问题{{ focusTab }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 实例趋势分析 -->
    <div class="card">
      <div class="card-title">
        实例趋势分析
        <div class="trend-controls" style="float: right">
          <el-radio-group v-model="trendGranularity" size="small">
            <el-radio-button label="按天" />
            <el-radio-button label="按小时" />
          </el-radio-group>
          <el-select v-model="trendRuleType" size="small" style="width: 110px; margin-left: 8px">
            <el-option label="全部" value="全部" />
            <el-option label="强规则" value="强规则" />
            <el-option label="弱规则" value="弱规则" />
          </el-select>
        </div>
      </div>
      <BarChart :points="data.trend" :height="240" :label-every="1" />
    </div>

    <div class="grid-2col">
      <!-- 实例运行状态 -->
      <div class="card">
        <div class="card-title">实例运行状态</div>
        <div class="status-body">
          <DonutChart
            :size="150"
            :stroke="18"
            :center-value="String(data.statusTotal)"
            center-label="总数"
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

      <!-- TOP 质量问题表 -->
      <div class="card">
        <div class="card-title">TOP 质量问题表</div>
        <el-table :data="data.topProblemTables" size="small" border>
          <el-table-column prop="table" label="数据表" min-width="150" show-overflow-tooltip />
          <el-table-column prop="project" label="所属项目" width="100" />
          <el-table-column prop="problemRuleCount" label="问题规则数" width="100" align="center" />
          <el-table-column prop="strongRed" label="强规则红色" width="100" align="center" />
          <el-table-column prop="strongOrange" label="强规则橙色" width="100" align="center" />
        </el-table>
      </div>
    </div>

    <!-- TOP 质量问题负责人 -->
    <div class="card">
      <div class="card-title">TOP 质量问题负责人</div>
      <el-table :data="data.topProblemOwners" size="small" border>
        <el-table-column prop="rank" label="排名" width="70" align="center">
          <template #default="{ row }">
            <span class="rank-badge" :class="'rank-' + row.rank">{{ row.rank }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="owner" label="质量规则责任人" width="150" />
        <el-table-column prop="problemRuleCount" label="问题规则数" min-width="110" align="center" />
        <el-table-column prop="blockedRuleCount" label="阻塞规则数" min-width="110" align="center" />
        <el-table-column prop="checkedRuleCount" label="已检测规则数" min-width="120" align="center" />
        <el-table-column prop="problemTableCount" label="问题表数" min-width="100" align="center" />
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import DonutChart from '@/components/quality/DonutChart.vue'
import BarChart from '@/components/quality/BarChart.vue'
import { getDashboard, getGuideSteps } from '@/api/dataQuality'
import type { DashboardData, GuideStep } from '@/types/dataQuality'

const router = useRouter()
const loading = ref(false)
const datasource = ref('全部')
const timeRange = ref('今日')
const customDate = ref('')
const focusTab = ref('规则')
const trendGranularity = ref('按小时')
const trendRuleType = ref('全部')

const guideSteps = ref<GuideStep[]>([])
const data = ref<DashboardData>({
  dimensionPassRate: 0,
  dimensions: [],
  focus: { configuredTableCount: 0, problemTableCount: 0, strongProblemTableCount: 0, weakProblemTableCount: 0 },
  trend: [],
  statusTotal: 0,
  statusDistribution: [],
  topProblemTables: [],
  topProblemOwners: [],
})

const dimensionSlices = computed(() =>
  data.value.dimensions.map((d) => ({ value: d.passed, color: '#409EFF' })),
)
const statusSlices = computed(() =>
  data.value.statusDistribution.map((s) => ({ value: s.value, color: s.color })),
)

async function loadData() {
  loading.value = true
  try {
    const res = await getDashboard({ time: timeRange.value, datasource: datasource.value })
    data.value = res.data
  } finally {
    loading.value = false
  }
}

function onCreateMonitor() {
  router.push('/quality/monitor')
}

onMounted(async () => {
  const [g] = await Promise.all([getGuideSteps(), loadData()])
  guideSteps.value = g.data
})
</script>

<style scoped lang="scss">
.quality-dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dash-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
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
    overflow: hidden;
  }
}

.grid-2col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

// 流程引导
.guide-steps {
  display: flex;
  align-items: stretch;
  gap: 8px;

  .guide-step {
    flex: 1;
    display: flex;
    align-items: center;
    gap: 12px;
    background: #f5f7fa;
    border-radius: 6px;
    padding: 14px;
    position: relative;

    .step-index {
      width: 28px;
      height: 28px;
      border-radius: 50%;
      background: #409eff;
      color: #fff;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: 600;
      flex-shrink: 0;
    }
    .step-body {
      .step-title {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
      }
      .step-desc {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
      }
    }
    .step-arrow {
      position: absolute;
      right: -14px;
      color: #c0c4cc;
      z-index: 1;
    }
  }
}

// 通过率 / 状态
.pass-rate-body,
.status-body {
  display: flex;
  align-items: center;
  gap: 28px;
}

.dim-list,
.status-legend {
  list-style: none;
  margin: 0;
  padding: 0;
  flex: 1;

  li {
    display: flex;
    align-items: center;
    padding: 6px 0;
    font-size: 13px;
  }
}
.dim-list li {
  justify-content: space-between;
  border-bottom: 1px dashed #f0f2f5;
  .dim-name { color: #606266; }
  .dim-ratio { color: #409eff; font-weight: 500; }
}
.status-legend {
  .legend-dot {
    width: 10px;
    height: 10px;
    border-radius: 2px;
    margin-right: 8px;
  }
  .legend-label { color: #606266; flex: 1; }
  .legend-value { color: #303133; font-weight: 500; }
}

// 重点关注
.focus-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;

  .focus-item {
    background: #f5f7fa;
    border-radius: 6px;
    padding: 18px;
    text-align: center;

    .focus-value {
      font-size: 26px;
      font-weight: 600;
      color: #409eff;
      &.warn { color: #e6a23c; }
    }
    .focus-label {
      font-size: 13px;
      color: #909399;
      margin-top: 6px;
    }
  }
}

.trend-controls {
  display: flex;
  align-items: center;
}

.rank-badge {
  display: inline-flex;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  color: #606266;
  font-size: 12px;
  &.rank-1 { background: #f56c6c; color: #fff; }
  &.rank-2 { background: #e6a23c; color: #fff; }
  &.rank-3 { background: #409eff; color: #fff; }
}
</style>
