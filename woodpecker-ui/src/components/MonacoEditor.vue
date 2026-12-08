<template>
  <div ref="containerRef" class="monaco-editor-host" :style="{ height: height }"></div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as monaco from 'monaco-editor'
// monaco-editor 0.58 的 exports 映射为 "./*" -> "./esm/vs/*.js"，故 worker 子路径不带 esm/ 前缀
import editorWorker from 'monaco-editor/editor/editor.worker.js?worker'
import jsonWorker from 'monaco-editor/language/json/json.worker.js?worker'

// Monaco web worker 入口：json 语言走专用 json worker（语法校验/补全），其余语言（如 sql）走通用 editor worker
;(window as unknown as { MonacoEnvironment: monaco.Environment }).MonacoEnvironment = {
  getWorker(_workerId: string, label: string) {
    if (label === 'json') return new jsonWorker()
    return new editorWorker()
  },
}

const props = withDefaults(
  defineProps<{
    modelValue: string
    language?: 'json' | 'sql'
    height?: string
  }>(),
  { language: 'json', height: '100%' }
)
const emit = defineEmits<{ (e: 'update:modelValue', value: string): void }>()

const containerRef = ref<HTMLDivElement>()
let editor: monaco.editor.IStandaloneCodeEditor | null = null

onMounted(() => {
  editor = monaco.editor.create(containerRef.value!, {
    value: props.modelValue,
    language: props.language,
    automaticLayout: true,
    fontSize: 13,
    tabSize: 2,
    minimap: { enabled: false },
    scrollBeyondLastLine: false,
    fixedOverflowWidgets: true,
  })
  // 编辑内容变化时向外同步（v-model）
  editor.onDidChangeModelContent(() => {
    const value = editor!.getValue()
    if (value !== props.modelValue) emit('update:modelValue', value)
  })
})

// 外部值变化时回写编辑器（避免光标跳动：仅当值确实不同才 setValue）
watch(
  () => props.modelValue,
  (value) => {
    if (editor && value !== editor.getValue()) editor.setValue(value)
  }
)

// 语言切换（如 SQL 模式切换不影响，预留）
watch(
  () => props.language,
  (lang) => {
    const model = editor?.getModel()
    if (editor && model) monaco.editor.setModelLanguage(model, lang)
  }
)

onBeforeUnmount(() => {
  editor?.dispose()
  editor = null
})
</script>

<style scoped>
.monaco-editor-host {
  width: 100%;
  min-height: 120px;
}
</style>
