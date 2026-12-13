<template>
  <span class="status-tag" :class="statusClass">{{ statusLabel }}</span>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { CheckStatus } from '@/types/dataQuality'

const props = defineProps<{ status: CheckStatus }>()

const LABELS: Record<CheckStatus, string> = {
  checking: '校验中',
  pass: '通过',
  'strong-red': '强规则红色异常',
  'strong-orange': '强规则橙色异常',
  'weak-red': '弱规则红色异常',
  'weak-orange': '弱规则橙色异常',
  fail: '校验失败',
}

const statusLabel = computed(() => LABELS[props.status] || props.status)
const statusClass = computed(() => `st-${props.status}`)
</script>

<style scoped lang="scss">
.status-tag {
  display: inline-flex;
  align-items: center;
  font-size: 12px;
  &::before {
    content: '';
    display: inline-block;
    width: 6px;
    height: 6px;
    border-radius: 50%;
    margin-right: 6px;
    background: currentColor;
  }
}
.st-checking { color: #409eff; }
.st-pass { color: #67c23a; }
.st-strong-red { color: #f56c6c; }
.st-strong-orange { color: #e6a23c; }
.st-weak-red { color: #f89d9d; }
.st-weak-orange { color: #f3c777; }
.st-fail { color: #909399; }
</style>
