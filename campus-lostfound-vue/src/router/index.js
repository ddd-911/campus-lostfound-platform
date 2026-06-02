import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // ====== 前台路由 ======
  {
    path: '/',
    redirect: '/index'
  },
  {
    path: '/index',
    name: 'Index',
    component: () => import('@/views/front/Index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/publish-lost',
    name: 'PublishLost',
    component: () => import('@/views/front/PublishLost.vue'),
    meta: { title: '发布失物' }
  },
  {
    path: '/publish-find',
    name: 'PublishFind',
    component: () => import('@/views/front/PublishFind.vue'),
    meta: { title: '发布拾物' }
  },
  {
    path: '/goods-detail/:type/:id',
    name: 'GoodsDetail',
    component: () => import('@/views/front/GoodsDetail.vue'),
    meta: { title: '物品详情' }
  },
  {
    path: '/user-center',
    name: 'UserCenter',
    component: () => import('@/views/front/UserCenter.vue'),
    meta: { title: '个人中心' },
    redirect: '/user-center/info',
    children: [
      { path: 'info', name: 'UserInfo', meta: { title: '个人信息' } },
      { path: 'my-lost', name: 'MyLost', meta: { title: '我的失物' } },
      { path: 'my-find', name: 'MyFind', meta: { title: '我的拾物' } },
      { path: 'my-claims', name: 'MyClaims', meta: { title: '我的认领' } },
      { path: 'received-claims', name: 'ReceivedClaims', meta: { title: '收到的申请' } }
    ]
  },

  // ====== 后台路由 ======
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/Login.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requireAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据统计', requireAdmin: true }
      },
      {
        path: 'lost-audit',
        name: 'LostAudit',
        component: () => import('@/views/admin/LostAudit.vue'),
        meta: { title: '失物审核', requireAdmin: true }
      },
      {
        path: 'find-audit',
        name: 'FindAudit',
        component: () => import('@/views/admin/FindAudit.vue'),
        meta: { title: '拾物审核', requireAdmin: true }
      },
      {
        path: 'user-manage',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', requireAdmin: true }
      },
      {
        path: 'type-manage',
        name: 'TypeManage',
        component: () => import('@/views/admin/TypeManage.vue'),
        meta: { title: '分类管理', requireAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 模拟管理员登录检查
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园失物智能招领平台` : '校园失物智能招领平台'
  if (to.meta.requireAdmin) {
    const adminToken = sessionStorage.getItem('adminToken')
    if (!adminToken) {
      next('/admin/login')
      return
    }
  }
  next()
})

export default router
