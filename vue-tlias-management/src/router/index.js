import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue')
    },
    {
      path: '/',
      component: () => import('@/views/layout/index.vue'),
      redirect: '/index',
      meta: { role: 2 },
      children: [
        { path: 'index', name: 'index', component: () => import('@/views/index/index.vue') },
        { path: 'category', name: 'category', component: () => import('@/views/category/index.vue') },
        { path: 'product', name: 'product', component: () => import('@/views/product/index.vue') },
        { path: 'order', name: 'order', component: () => import('@/views/order/index.vue') },
        { path: 'order/detail/:id', name: 'orderDetail', component: () => import('@/views/order/detail.vue') },
        { path: 'user', name: 'user', component: () => import('@/views/user/index.vue') },
        { path: 'stats', name: 'stats', component: () => import('@/views/stats/index.vue') }
      ]
    },
    {
      path: '/student',
      component: () => import('@/views/student/StudentLayout.vue'),
      redirect: '/student/home',
      meta: { role: 1 },
      children: [
        { path: 'home', name: 'studentHome', component: () => import('@/views/student/Home.vue') },
        { path: 'cart', name: 'studentCart', component: () => import('@/views/student/Cart.vue') },
        { path: 'checkout', name: 'studentCheckout', component: () => import('@/views/student/Checkout.vue') },
        { path: 'orders', name: 'studentOrders', component: () => import('@/views/student/Orders.vue') },
        { path: 'profile', name: 'studentProfile', component: () => import('@/views/student/Profile.vue') },
        { path: 'password', name: 'studentPassword', component: () => import('@/views/student/Password.vue') }
      ]
    }
  ]
})

// Route guard: role-based access control
router.beforeEach((to, from, next) => {
  const loginUser = JSON.parse(localStorage.getItem('loginUser') || 'null')
  const role = loginUser?.role

  if (to.path === '/login') {
    if (loginUser) {
      next(role === 2 ? '/index' : '/student/home')
    } else { next() }
    return
  }

  if (!loginUser) { next('/login'); return }

  if (to.meta.role && to.meta.role !== role) {
    next(role === 2 ? '/index' : '/student/home')
    return
  }

  next()
})

export default router
