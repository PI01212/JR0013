import { createRouter, createWebHistory } from 'vue-router'

// 登录 & 主页
import Login from '@/pages/Login.vue'
import HomePage from '@/pages/HomePage.vue'
import SupervisorHomePage from '@/pages/SupervisorHomePage.vue'
import ProductionHomePage from '@/pages/ProductionHomePage.vue'
import ProcurementHomePage from '@/pages/ProcurementHomePage.vue'
import FollowUpHomePage from '@/pages/FollowUpHomePage.vue'
import { useAuthStore } from '@/utils/auth'
import defaultPage from '@/pages/default.vue'
const routes = [
  { path: '/', redirect: '/login' },  // 默认跳转到登录页
  { path: '/login', name: 'Login', component: Login },
  { path: '/work-order', redirect: '/supervisor/work-order' },

  {
    path: '/homepage',
    name: 'HomePage', 
    component: HomePage,
    meta: { requiresAuth: true },  // 需要登录
    children: [
      { path: '/homepage/default', name: 'defaultPage', component:defaultPage},
      //用户
      { path: '/user/manage', name: 'UsersManage', component: () => import('@/pages/Users/UsersManage.vue') },
      { path: '/settings/profile', name: 'SettingsProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: '/settings/password', name: 'SettingsPassword', component: () => import('@/pages/Settings/ChangePassword.vue') },

      //可视化
      { path: '/view/view', name: 'View', component: () => import('@/pages/view/view.vue') },
    ]
  },
  // 各角色主页
  {
    path: '/supervisor',
    name: 'SupervisorHomePage',
    component: SupervisorHomePage,
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'SupervisorWorkbench', component: () => import('@/pages/supervisor/Workbench.vue') },
      { path: 'work-order', name: 'SupervisorWorkOrder', component: () => import('@/pages/supervisor/WorkOrder.vue') },
      { path: 'enterprise', name: 'SupervisorEnterprise', component: () => import('@/pages/supervisor/Enterprise.vue') },
      { path: 'sales-order', name: 'SupervisorSalesOrder', component: () => import('@/pages/supervisor/SalesOrder.vue') },
      { path: 'purchase-order', name: 'SupervisorPurchaseOrder', component: () => import('@/pages/supervisor/PurchaseOrder.vue') },
      { path: 'order-tracking', name: 'SupervisorOrderTracking', component: () => import('@/pages/supervisor/OrderTracking.vue') },
      { path: 'operation-log', name: 'SupervisorOperationLog', component: () => import('@/pages/supervisor/OperationLog.vue') },
      { path: 'profile', name: 'SupervisorProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: 'password', name: 'SupervisorPassword', component: () => import('@/pages/Settings/ChangePassword.vue') }
    ]
  },
  {
    path: '/production',
    name: 'ProductionHomePage',
    component: ProductionHomePage,
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'ProductionWorkbench', component: () => import('@/pages/production/Workbench.vue') },
      { path: 'order-tracking', name: 'ProductionOrderTracking', component: () => import('@/pages/production/OrderTracking.vue') },
      { path: 'material-request', name: 'ProductionMaterialRequest', component: () => import('@/pages/production/MaterialRequest.vue') },
      { path: 'work-order', name: 'ProductionWorkOrder', component: () => import('@/pages/production/WorkOrder.vue') },
      { path: 'raw-material', name: 'ProductionRawMaterial', component: () => import('@/pages/production/RawMaterial.vue') },
      { path: 'profile', name: 'ProductionProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: 'password', name: 'ProductionPassword', component: () => import('@/pages/Settings/ChangePassword.vue') }
    ]
  },
  {
    path: '/procurement',
    name: 'ProcurementHomePage',
    component: ProcurementHomePage,
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'ProcurementWorkbench', component: () => import('@/pages/procurement/Workbench.vue') },
      { path: 'material-request', name: 'ProcurementMaterialRequest', component: () => import('@/pages/procurement/MaterialRequest.vue') },
      { path: 'purchase-order', name: 'ProcurementPurchaseOrder', component: () => import('@/pages/procurement/PurchaseOrder.vue') },
      { path: 'enterprise', name: 'ProcurementEnterprise', component: () => import('@/pages/procurement/Enterprise.vue') },
      { path: 'profile', name: 'ProcurementProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: 'password', name: 'ProcurementPassword', component: () => import('@/pages/Settings/ChangePassword.vue') }
    ]
  },
  {
    path: '/follow-up',
    name: 'FollowUpHomePage',
    component: FollowUpHomePage,
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'FollowUpWorkbench', component: () => import('@/pages/follow-up/Workbench.vue') },
      { path: 'sales-order', name: 'FollowUpSalesOrder', component: () => import('@/pages/follow-up/SalesOrder.vue') },
      { path: 'style-stock', name: 'FollowUpStyleStock', component: () => import('@/pages/follow-up/StyleStock.vue') },
      { path: 'customer', name: 'FollowUpCustomer', component: () => import('@/pages/follow-up/Customer.vue') },
      { path: 'production-tracking', name: 'FollowUpProductionTracking', component: () => import('@/pages/follow-up/ProductionTracking.vue') },
      { path: 'profile', name: 'FollowUpProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: 'password', name: 'FollowUpPassword', component: () => import('@/pages/Settings/ChangePassword.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})


// **添加全局前置守卫**

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  console.log('🔍 当前路由:', to.path)
  console.log('🛡️ 用户 Token:', authStore.userToken)

  if (to.meta.requiresAuth && !authStore.userToken) {
    console.log('🚨 未登录，跳转至 /login')
    next('/login')
  } else {
    next()
  }
})
export default router
