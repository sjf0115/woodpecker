<template>
  <div class="bar-chart" ref="chartRef">
    <svg :width="width" :height="height">
      <!-- Y 轴网格线 -->
      <g>
        <line
          v-for="(g, i) in gridLines"
          :key="'grid-' + i"
          :x1="padding.left"
          :x2="width - padding.right"
          :y1="g.y"
          :y2="g.y"
          stroke="#ebeef5"
          stroke-width="1"
        />
        <text
          v-for="(g, i) in gridLines"
          :key="'grid-label-' + i"
          :x="padding.left - 6"
          :y="g.y + 4"
          text-anchor="end"
          class="axis-label"
        >
          {{ g.value }}
        </text>
      </g>
      <!-- 柱子 -->
      <g v-for="(p, i) in points" :key="'bar-' + i">
        <rect
          :x="barX(i)"
          :y="barY(p.value)"
          :width="barWidth"
          :height="barHeight(p.value)"
          :fill="color"
          rx="2"
          class="bar-rect"
        >
          <title>{{ p.label }}: {{ p.value }}</title>
        </rect>
        <text
          v-if="showEveryLabel(i)"
          :x="barX(i) + barWidth / 2"
          :y="height - padding.bottom + 14"
          text-anchor="middle"
          class="axis-label"
        >
          {{ p.label }}
        </text>
      </g>
      <!-- 基线 -->
      <line
        :x1="padding.left"
        :x2="width - padding.right"
        :y1="height - padding.bottom"
        :y2="height - padding.bottom"
        stroke="#dcdfe6"
        stroke-width="1"
      />
    </svg>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'

interface Point {
  label: string
  value: number
}

const props = withDefaults(
  defineProps<{
    points?: Point[]
    height?: number
    color?: string
    labelEvery?: number
  }>(),
  {
    points: () => [],
    height: 260,
    color: '#409EFF',
    labelEvery: 1,
  },
)

const chartRef = ref<HTMLElement | null>(null)
const width = ref(720)
const padding = { top: 20, right: 20, bottom: 30, left: 40 }

onMounted(() => {
  if (chartRef.value) width.value = chartRef.value.clientWidth || 720
})

const maxValue = computed(() => {
  const m = Math.max(...props.points.map((p) => p.value), 1)
  // 向上取整到便于阅读的刻度
  return Math.ceil(m / 5) * 5
})

const plotHeight = computed(() => props.height - padding.top - padding.bottom)
const innerWidth = computed(() => width.value - padding.left - padding.right)
const barWidth = computed(() => {
  const n = props.points.length || 1
  return Math.max(6, Math.min(36, (innerWidth.value / n) * 0.6))
})

const gridLines = computed(() => {
  const steps = 5
  return Array.from({ length: steps + 1 }, (_, i) => {
    const value = Math.round((maxValue.value / steps) * i)
    const y = padding.top + plotHeight.value - (value / maxValue.value) * plotHeight.value
    return { value, y }
  })
})

function barX(i: number) {
  const n = props.points.length || 1
  const slot = innerWidth.value / n
  return padding.left + slot * i + (slot - barWidth.value) / 2
}
function barHeight(v: number) {
  return (v / maxValue.value) * plotHeight.value
}
function barY(v: number) {
  return padding.top + plotHeight.value - barHeight(v)
}
function showEveryLabel(i: number) {
  return i % Math.max(1, props.labelEvery) === 0
}
</script>

<style scoped>
.bar-chart {
  width: 100%;
}
.bar-rect {
  transition: opacity 0.2s ease;
}
.bar-rect:hover {
  opacity: 0.8;
}
.axis-label {
  font-size: 11px;
  fill: #909399;
}
</style>
