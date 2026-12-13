<template>
  <div class="ds-tree">
    <div class="ds-tree-header">
      <span class="ds-tree-title">{{ title }}</span>
      <el-input
        v-if="searchable"
        v-model="keyword"
        size="small"
        placeholder="搜索"
        :prefix-icon="Search"
        clearable
      />
    </div>
    <el-tree
      :data="filteredData"
      node-key="id"
      :props="treeProps"
      :default-expanded-keys="expandedKeys"
      highlight-current
      :expand-on-click-node="false"
      @node-click="onNodeClick"
    >
      <template #default="{ data }">
        <span class="tree-node">
          <el-icon class="node-icon">
            <Folder v-if="data.type === 'database'" />
            <Coin v-else-if="data.type === 'datasource'" />
            <Document v-else />
          </el-icon>
          <span class="node-label">{{ data.label }}</span>
          <span v-if="data.count != null" class="node-count">{{ data.count }}</span>
        </span>
      </template>
    </el-tree>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { Search, Folder, Coin, Document } from '@element-plus/icons-vue'
import type { DQTreeNode } from '@/types/dataQuality'

const props = withDefaults(
  defineProps<{
    data: DQTreeNode[]
    title?: string
    searchable?: boolean
  }>(),
  {
    title: '数据源',
    searchable: true,
  },
)

const emit = defineEmits<{ (e: 'select', node: DQTreeNode): void }>()

const keyword = ref('')
const treeProps = { label: 'label', children: 'children' }
const expandedKeys = computed(() => props.data.map((d) => d.id))

const filteredData = computed<DQTreeNode[]>(() => {
  const kw = keyword.value.trim().toLowerCase()
  if (!kw) return props.data
  return props.data
    .map((node) => {
      const selfMatch = node.label.toLowerCase().includes(kw)
      const children = (node.children || []).filter((c) => c.label.toLowerCase().includes(kw))
      if (selfMatch) return { ...node }
      if (children.length) return { ...node, children }
      return null
    })
    .filter((x): x is DQTreeNode => x !== null)
})

function onNodeClick(node: DQTreeNode) {
  emit('select', node)
}
</script>

<style scoped lang="scss">
.ds-tree {
  width: 220px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid #ebeef5;
  padding: 12px;
  overflow-y: auto;

  .ds-tree-header {
    margin-bottom: 12px;

    .ds-tree-title {
      display: block;
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }
  }

  .tree-node {
    display: flex;
    align-items: center;
    gap: 6px;
    width: 100%;
    font-size: 13px;

    .node-icon {
      color: #909399;
      font-size: 14px;
    }

    .node-label {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .node-count {
      color: #909399;
      font-size: 12px;
    }
  }

  :deep(.el-tree-node__content) {
    height: 32px;
  }
  :deep(.el-tree-node.is-current > .el-tree-node__content) {
    background-color: #ecf5ff;
    color: #409eff;
  }
}
</style>
