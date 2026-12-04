<template>
  <el-container class="main-layout">
    <!-- 顶部导航栏 -->
    <el-header class="top-header">
      <div class="top-header-left">
        <div class="logo">
          <el-icon size="28" color="#409EFF"><DataLine /></el-icon>
          <span class="logo-text">Data Explorer</span>
        </div>
      </div>

      <!-- 顶部导航菜单 -->
      <div class="top-nav">
        <!-- 数据探查 - 无下拉 -->
        <div
          class="nav-item"
          :class="{ active: activeTopNav === 'explore' }"
          @click="router.push('/')"
        >
          数据探查
        </div>

        <!-- 数据对比 - 有下拉 -->
        <el-dropdown class="nav-dropdown" trigger="hover" popper-class="nav-dropdown-popper">
          <div class="nav-item" :class="{ active: activeTopNav === 'compare' }">
            数据对比
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/compare')">
                <el-icon><CopyDocument /></el-icon>
                <span>对比任务</span>
              </el-dropdown-item>
              <el-dropdown-item @click="router.push('/compare/create')">
                <el-icon><EditPen /></el-icon>
                <span>创建对比</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <!-- 数据源管理 - 有下拉 -->
        <el-dropdown class="nav-dropdown" trigger="hover" popper-class="nav-dropdown-popper">
          <div class="nav-item" :class="{ active: activeTopNav === 'datasource' }">
            数据源管理
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/datasource')">
                <el-icon><Coin /></el-icon>
                <span>数据源列表</span>
              </el-dropdown-item>
              <el-dropdown-item @click="router.push('/datasource/select-type')">
                <el-icon><FolderAdd /></el-icon>
                <span>创建数据源</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <!-- 系统管理 - 有下拉 -->
        <el-dropdown class="nav-dropdown" trigger="hover" popper-class="nav-dropdown-popper">
          <div class="nav-item" :class="{ active: activeTopNav === 'system' }">
            系统管理
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/users')">
                <el-icon><User /></el-icon>
                <span>用户管理</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>

      <div class="top-header-right">
        <!-- 用户信息（登录功能暂未启用，固定展示默认用户） -->
        <el-dropdown>
          <span class="user-info">
            <el-avatar :size="32" :icon="UserFilled" />
            <span class="user-name">{{ displayName }}</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>个人中心</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-container class="main-container">
      <!-- 左侧菜单：随顶部导航上下文切换 -->
      <el-aside width="220px" class="sidebar" v-if="showSidebar">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          router
          background-color="#f5f7fa"
          text-color="#303133"
          active-text-color="#409EFF"
        >
          <!-- 数据对比子菜单 -->
          <template v-if="activeTopNav === 'compare'">
            <div class="menu-group-title">数据对比</div>
            <el-menu-item index="/compare">
              <el-icon><CopyDocument /></el-icon>
              <span>对比任务</span>
            </el-menu-item>
            <el-menu-item index="/compare/create">
              <el-icon><EditPen /></el-icon>
              <span>创建对比</span>
            </el-menu-item>
          </template>

          <!-- 数据源管理子菜单 -->
          <template v-if="activeTopNav === 'datasource'">
            <div class="menu-group-title">数据源管理</div>
            <el-menu-item index="/datasource">
              <el-icon><Coin /></el-icon>
              <span>数据源列表</span>
            </el-menu-item>
            <el-menu-item index="/datasource/select-type">
              <el-icon><FolderAdd /></el-icon>
              <span>创建数据源</span>
            </el-menu-item>
          </template>

          <!-- 系统管理子菜单 -->
          <template v-if="activeTopNav === 'system'">
            <div class="menu-group-title">系统管理</div>
            <el-menu-item index="/users">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>

      <el-container>
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DataLine, ArrowDown, User, UserFilled, CopyDocument, EditPen, Coin, FolderAdd,
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 显示用户名（登录暂未启用，回退为默认用户 system）
const displayName = computed(() => userStore.currentUser?.userName || 'system')

// 当前激活的顶部导航
const activeTopNav = computed(() => {
  const path = route.path
  if (path.startsWith('/compare')) return 'compare'
  if (path.startsWith('/datasource')) return 'datasource'
  if (path.startsWith('/users')) return 'system'
  return 'explore'
})

// 数据探查为单页功能，不显示侧边栏
const showSidebar = computed(() => activeTopNav.value !== 'explore')

// 侧边栏激活项：详情/表单页映射到对应列表或入口菜单项
const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/datasource/create') || path.startsWith('/datasource/edit/') || path.startsWith('/datasource/select-type')) {
    return '/datasource/select-type'
  }
  if (path.startsWith('/datasource/detail/')) return '/datasource'
  if (path.startsWith('/users/create')) return '/users'
  return path
})
</script>

<style scoped lang="scss">
.main-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

// 顶部导航栏
.top-header {
  height: 64px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;

  .top-header-left {
    display: flex;
    align-items: center;
    gap: 24px;

    .logo {
      display: flex;
      align-items: center;

      .logo-text {
        color: #001529;
        font-size: 18px;
        font-weight: 600;
        margin-left: 12px;
      }
    }
  }

  .top-nav {
    display: flex;
    align-items: center;
    gap: 4px;
    flex: 1;
    justify-content: center;

    .nav-item {
      cursor: pointer;
      padding: 8px 16px;
      color: #606266;
      font-size: 14px;
      border-radius: 4px;
      display: flex;
      align-items: center;
      white-space: nowrap;

      &:hover {
        color: #409EFF;
        background-color: #f5f7fa;
      }

      &.active {
        color: #409EFF;
        font-weight: 500;
      }
    }

    .nav-dropdown {
      :deep(.el-tooltip__trigger) {
        outline: none;
      }
    }
  }

  // 下拉菜单样式 - 顶部导航二级菜单
  :deep(.el-dropdown__popper.nav-dropdown-popper) {
    .el-dropdown-menu {
      padding: 12px 0;
      min-width: 180px;
      border-radius: 8px;
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);

      .el-dropdown-menu__item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px 20px;
        font-size: 14px;
        line-height: 1.5;
        margin: 0 8px;
        border-radius: 6px;

        .el-icon {
          font-size: 18px;
          color: #909399;
        }

        &:hover {
          background-color: #f0f7ff;
          color: #409EFF;

          .el-icon {
            color: #409EFF;
          }
        }

        &:active {
          background-color: #e6f2ff;
        }
      }
    }
  }

  .top-header-right {
    display: flex;
    align-items: center;
    gap: 8px;

    .user-info {
      cursor: pointer;
      color: #606266;
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 4px 8px;
      border-radius: 4px;

      &:hover {
        background-color: #f5f7fa;
      }

      .user-name {
        font-size: 14px;
      }
    }
  }
}

.main-container {
  flex: 1;
  overflow: hidden;
}

.sidebar {
  background-color: #f5f7fa;
  border-right: 1px solid #e4e7ed;

  .sidebar-menu {
    border-right: none;
    background-color: #f5f7fa !important;

    .menu-group-title {
      padding: 16px 20px 8px;
      font-size: 12px;
      color: #909399;
      font-weight: 500;
    }

    :deep(.el-menu-item) {
      height: 40px;
      line-height: 40px;
      margin: 4px 8px;
      border-radius: 4px;

      &:hover {
        background-color: #e6f2ff !important;
      }

      &.is-active {
        background-color: #409eff !important;
        color: #fff !important;
      }
    }
  }
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
