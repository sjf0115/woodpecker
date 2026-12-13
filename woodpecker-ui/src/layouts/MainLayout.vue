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

        <!-- 数据质量 - 有下拉 -->
        <el-dropdown class="nav-dropdown" trigger="hover" popper-class="nav-dropdown-popper">
          <div class="nav-item" :class="{ active: activeTopNav === 'quality' }">
            数据质量
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/quality/dashboard')">
                <el-icon><DataLine /></el-icon>
                <span>质量大盘</span>
              </el-dropdown-item>
              <el-dropdown-item @click="router.push('/quality/rule')">
                <el-icon><Files /></el-icon>
                <span>规则列表</span>
              </el-dropdown-item>
              <el-dropdown-item @click="router.push('/quality/monitor')">
                <el-icon><Monitor /></el-icon>
                <span>质量监控</span>
              </el-dropdown-item>
              <el-dropdown-item @click="router.push('/quality/report')">
                <el-icon><DataAnalysis /></el-icon>
                <span>质量报告</span>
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
              <el-dropdown-item @click="router.push('/notification')">
                <el-icon><Bell /></el-icon>
                <span>通知配置</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>

      <div class="top-header-right">
        <!-- 工作空间切换（多租户） -->
        <el-dropdown class="workspace-switcher" trigger="click" @command="handleWorkspaceCommand">
          <span class="workspace-current">
            <el-icon><FolderOpened /></el-icon>
            <span class="workspace-name">{{ workspaceStore.currentWorkspaceName }}</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item
                v-for="space in workspaceStore.spaceList"
                :key="space.id"
                :command="space.id"
              >
                <span
                  :style="{ fontWeight: space.id === workspaceStore.currentWorkspaceId ? '600' : '400' }"
                >
                  {{ space.name }}
                </span>
              </el-dropdown-item>
              <el-dropdown-item divided command="__manage__">
                <el-icon><Setting /></el-icon>
                <span>空间管理</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <!-- 用户信息（登录后展示真实用户名，下拉含退出登录） -->
        <el-dropdown>
          <span class="user-info">
            <el-avatar :size="32" :icon="UserFilled" />
            <span class="user-name">{{ displayName }}</span>
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item>个人中心</el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">
                <el-icon><SwitchButton /></el-icon>
                <span>退出登录</span>
              </el-dropdown-item>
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
          <!-- 数据质量子菜单 -->
          <template v-if="activeTopNav === 'quality'">
            <div class="menu-group-title">质量概览</div>
            <el-menu-item index="/quality/dashboard">
              <el-icon><DataLine /></el-icon>
              <span>质量大盘</span>
            </el-menu-item>
            <div class="menu-group-title">质量资产</div>
            <el-menu-item index="/quality/rule">
              <el-icon><Files /></el-icon>
              <span>规则列表</span>
            </el-menu-item>
            <el-menu-item index="/quality/template">
              <el-icon><DocumentChecked /></el-icon>
              <span>规则模板库</span>
            </el-menu-item>
            <div class="menu-group-title">规则配置</div>
            <el-menu-item index="/quality/config/table">
              <el-icon><SetUp /></el-icon>
              <span>按表配置</span>
            </el-menu-item>
            <el-menu-item index="/quality/config/template">
              <el-icon><TrendCharts /></el-icon>
              <span>按模板配置</span>
            </el-menu-item>
            <div class="menu-group-title">质量运维</div>
            <el-menu-item index="/quality/monitor">
              <el-icon><Monitor /></el-icon>
              <span>质量监控</span>
            </el-menu-item>
            <el-menu-item index="/quality/record">
              <el-icon><Histogram /></el-icon>
              <span>运行记录</span>
            </el-menu-item>
            <div class="menu-group-title">质量分析</div>
            <el-menu-item index="/quality/report">
              <el-icon><DataAnalysis /></el-icon>
              <span>质量报告</span>
            </el-menu-item>
          </template>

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
            <el-menu-item index="/notification">
              <el-icon><Bell /></el-icon>
              <span>通知配置</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>

      <el-container>
        <el-main :class="['main-content', { 'main-content--bleed': isEditorPage }]">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DataLine, ArrowDown, User, UserFilled, CopyDocument, EditPen, Coin, FolderAdd, SwitchButton, Bell,
  DataAnalysis, Files, Monitor, TrendCharts, DocumentChecked, SetUp, Histogram,
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useWorkspaceStore } from '@/stores/workspace'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const workspaceStore = useWorkspaceStore()

// 进入主布局即加载当前用户的工作空间列表（并确定当前空间）
onMounted(() => {
  workspaceStore.loadSpaceList()
})

// 切换工作空间 / 进入空间管理
const handleWorkspaceCommand = (command: number | string) => {
  if (command === '__manage__') {
    router.push('/workspace')
    return
  }
  const id = Number(command)
  if (Number.isFinite(id) && id !== workspaceStore.currentWorkspaceId) {
    workspaceStore.switchWorkspace(id)
    ElMessage.success('已切换工作空间')
    // 切换后刷新当前页，使各业务模块按新空间重新拉取数据
    window.location.reload()
  }
}

// 显示用户名（登录后展示真实用户名，回退默认 system）
const displayName = computed(() => userStore.currentUser?.userName || 'system')

// 退出登录：清理本地 token 并跳转登录页
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (error) {
    // 用户取消
  }
}

// 当前激活的顶部导航
const activeTopNav = computed(() => {
  const path = route.path
  if (path.startsWith('/compare')) return 'compare'
  if (path.startsWith('/quality')) return 'quality'
  if (path.startsWith('/datasource')) return 'datasource'
  if (path.startsWith('/users')) return 'system'
  if (path.startsWith('/notification')) return 'system'
  return 'explore'
})

// 数据探查为单页功能，不显示侧边栏
const showSidebar = computed(() => activeTopNav.value !== 'explore')

// 编辑器类页面（对比任务配置）full-bleed，去掉主区内边距
const isEditorPage = computed(() => route.path.startsWith('/compare/create'))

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

    .workspace-current {
      cursor: pointer;
      color: #409eff;
      display: flex;
      align-items: center;
      gap: 6px;
      padding: 4px 10px;
      border-radius: 4px;
      font-size: 14px;
      font-weight: 500;
      background-color: #ecf5ff;

      &:hover {
        background-color: #d9ecff;
      }

      .workspace-name {
        max-width: 160px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }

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

  &.main-content--bleed {
    padding: 0;
    overflow: hidden;
  }
}
</style>