import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'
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
  ],
})

// 路由守卫：登录功能暂时禁用，后续再完善，此处直接放行所有路由
router.beforeEach(async (to, from, next) => {
  next()
  // TODO: 登录功能完善后恢复以下校验逻辑
  // const userStore = useUserStore()
  //
  // // 如果是公开页面，直接放行
  // if (to.meta.public) {
  //   next()
  //   return
  // }
  //
  // // 检查登录状态
  // const isLoggedIn = await userStore.checkLoginStatus()
  //
  // if (!isLoggedIn) {
  //   // 未登录，跳转到登录页
  //   next('/login')
  // } else {
  //   // 已登录，放行
  //   next()
  // }
})

export default router
