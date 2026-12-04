<script setup lang="ts">
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import MainLayout from './layouts/MainLayout.vue'

const route = useRoute()
// 登录页不套用主布局（顶栏+侧边菜单）
const isLoginPage = computed(() => route.path === '/login')
</script>

<template>
  <MainLayout v-if="!isLoginPage" />
  <RouterView v-else />
</template>

<style scoped>
</style>
