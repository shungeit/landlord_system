import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth.js'

const routes = [
  { path: '/login', component: () => import('../views/LoginView.vue') },
  {
    path: '/',
    component: () => import('../views/MainLayout.vue'),
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: () => import('../views/DashboardView.vue') },
      { path: 'rooms', component: () => import('../views/RoomsView.vue') },
      { path: 'meters', component: () => import('../views/MetersView.vue') },
      { path: 'contracts', component: () => import('../views/ContractsView.vue') },
      { path: 'users', component: () => import('../views/UsersView.vue') },
      { path: 'settings', component: () => import('../views/SettingsView.vue') },
      { path: 'tenant/home', component: () => import('../views/tenant/TenantHomeView.vue') },
      { path: 'tenant/bills', component: () => import('../views/tenant/TenantBillsView.vue') },
      { path: 'tenant/contract', component: () => import('../views/tenant/TenantContractView.vue') },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const auth = useAuthStore()
  if (to.path !== '/login' && !auth.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && auth.isLoggedIn) {
    next(auth.isAdmin ? '/dashboard' : '/tenant/home')
  } else {
    next()
  }
})

export default router
