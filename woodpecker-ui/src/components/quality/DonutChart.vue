<template>
  <div class="donut-chart">
    <svg :width="size" :height="size" :viewBox="`0 0 ${size} ${size}`">
      <g :transform="`rotate(-90 ${size / 2} ${size / 2})`">
        <!-- 背景环 -->
        <circle
          :cx="size / 2"
          :cy="size / 2"
          :r="radius"
          fill="none"
          :stroke="trackColor"
          :stroke-width="stroke"
        />
        <!-- 分段环 -->
        <circle
          v-for="(seg, i) in segments"
          :key="i"
          :cx="size / 2"
          :cy="size / 2"
          :r="radius"
          fill="none"
          :stroke="seg.color"
          :stroke-width="stroke"
          :stroke-dasharray="`${seg.len} ${circumference - seg.len}`"
          :stroke-dashoffset="-seg.offset"
          class="donut-seg"
        />
      </g>
      <!-- 中心文本 -->
      <text :x="size / 2" :y="size / 2 - 4" text-anchor="middle" class="donut-center-value">
        {{ centerValue }}
      </text>
      <text v-if="centerLabel" :x="size / 2" :y="size / 2 + 16" text-anchor="middle" class="donut-center-label">
        {{ centerLabel }}
      </text>
    </svg>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Slice {
  value: number
  color: string
}

const props = withDefaults(
  defineProps<{
    size?: number
    stroke?: number
    trackColor?: string
    centerValue?: string
    centerLabel?: string
    slices?: Slice[]
  }>(),
  {
    size: 140,
    stroke: 18,
    trackColor: '#f0f2f5',
    centerValue: '',
    centerLabel: '',
    slices: () => [],
  },
)

const radius = computed(() => (props.size - props.stroke) / 2)
const circumference = computed(() => 2 * Math.PI * radius.value)

const segments = computed(() => {
  const total = props.slices.reduce((s, x) => s + x.value, 0) || 1
  let acc = 0
  return props.slices.map((x) => {
    const len = (x.value / total) * circumference.value
    const seg = { len, offset: acc, color: x.color }
    acc += len
    return seg
  })
})
</script>

<style scoped>
.donut-chart {
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.donut-seg {
  transition: stroke-dasharray 0.4s ease;
}
.donut-center-value {
  font-size: 22px;
  font-weight: 600;
  fill: #303133;
}
.donut-center-label {
  font-size: 12px;
  fill: #909399;
}
</style>
