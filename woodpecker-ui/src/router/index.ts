import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'
import { TOKEN_KEY } from '../utils/request'
import CreateExplorer from '../views/CreateExplorer.vue'
import LoginView from '../views/LoginView.vue'
import UserListView from '../views/UserListView.vue'
import UserCreateView from '../views/UserCreateView.vue'
import CreateCompare from '../views/CreateCompare.vue'
import CompareListView from '../views/CompareListView.vue'
import DataSourceList from '../views/datasource/index.vue'
import DataSourceSelectType from '../views/datasource/select-type.vue'
import DataSourceCreate from '../views/datasource/create.vue'
import DataSourceDetail from '../views/datasource/detail.vue'
import WorkspaceView from '../views/WorkspaceView.vue'
import NotificationView from '../views/NotificationView.vue'
import QualityDashboard from '../views/quality/Dashboard.vue'
import QualityRuleList from '../views/quality/RuleList.vue'
import QualityTemplateLibrary from '../views/quality/TemplateLibrary.vue'
import QualityConfigByTable from '../views/quality/ConfigByTable.vue'
import QualityConfigByTemplate from '../views/quality/ConfigByTemplate.vue'
import QualityMonitor from '../views/quality/QualityMonitor.vue'
import QualityRunRecord from '../views/quality/RunRecord.vue'
import QualityReport from '../views/quality/QualityReport.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { public: true }
    },
    {
      path: '/',
      name: 'create-explorer',
      component: CreateExplorer,
    },
    {
      path: '/users',
      name: 'user-list',
      component: UserListView,
    },
    {
      path: '/users/create',
      name: 'user-create',
      component: UserCreateView,
    },
    {
      path: '/compare',
      name: 'compare-list',
      component: CompareListView,
    },
    {
      path: '/compare/create',
      name: 'compare-create',
      component: CreateCompare,
    },
    {
      path: '/datasource',
      name: 'datasource-list',
      component: DataSourceList,
    },
    {
      path: '/datasource/select-type',
      name: 'datasource-select-type',
      component: DataSourceSelectType,
    },
    {
      path: '/datasource/create',
      name: 'datasource-create',
      component: DataSourceCreate,
    },
    {
      path: '/datasource/detail/:id',
      name: 'datasource-detail',
      component: DataSourceDetail,
    },
    {
      path: '/datasource/edit/:id',
      name: 'datasource-edit',
      component: DataSourceCreate,
    },
    {
      path: '/workspace',
      name: 'workspace',
      component: WorkspaceView,
    },
    {
      path: '/notification',
      name: 'notification',
      component: NotificationView,
    },
    // ==================== 数据质量 ====================
    {
      path: '/quality',
      redirect: '/quality/dashboard',
    },
    {
      path: '/quality/dashboard',
      name: 'quality-dashboard',
      component: QualityDashboard,
    },
    {
      path: '/quality/rule',
      name: 'quality-rule',
      component: QualityRuleList,
    },
    {
      path: '/quality/template',
      name: 'quality-template',
      component: QualityTemplateLibrary,
    },
    {
      path: '/quality/config/table',
      name: 'quality-config-table',
      component: QualityConfigByTable,
    },
    {
      path: '/quality/config/template',
      name: 'quality-config-template',
      component: QualityConfigByTemplate,
    },
    {
      path: '/quality/monitor',
      name: 'quality-monitor',
      component: QualityMonitor,
    },
    {
      path: '/quality/record',
      name: 'quality-record',
      component: QualityRunRecord,
    },
    {
      path: '/quality/report',
      name: 'quality-report',
      component: QualityReport,
    },
  ],
})

// 路由守卫：基于 JWT（sessionStorage 中的 token）做登录校验
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const hasToken = !!sessionStorage.getItem(TOKEN_KEY)

  // 公开页面（登录页）直接放行；已登录再访问登录页则回首页
  if (to.meta.public) {
    if (hasToken && to.path === '/login') {
      next('/')
      return
    }
    next()
    return
  }

  // 需要鉴权的页面：无 token 跳转登录页
  if (!hasToken) {
    next('/login')
    return
  }

  // 有 token 但尚未加载用户信息时校验一次（token 失效会被响应拦截器清理并跳登录）
  if (!userStore.currentUser) {
    const ok = await userStore.checkLoginStatus()
    if (!ok) {
      next('/login')
      return
    }
  }
  next()
})

export default router
