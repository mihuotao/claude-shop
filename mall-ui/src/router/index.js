import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('@/views/home/Index.vue'), meta: { title: '首页' } },
      { path: 'product/list', name: 'ProductList', component: () => import('@/views/product/List.vue'), meta: { title: '商品列表' } },
      { path: 'product/:id', name: 'ProductDetail', component: () => import('@/views/product/Detail.vue'), meta: { title: '商品详情' } },
      { path: 'seckill', name: 'Seckill', component: () => import('@/views/seckill/Index.vue'), meta: { title: '秒杀活动' } },
      { path: 'cart', name: 'Cart', component: () => import('@/views/cart/Index.vue'), meta: { title: '购物车', needLogin: true } },
      { path: 'order/checkout', name: 'Checkout', component: () => import('@/views/order/Checkout.vue'), meta: { title: '订单结算', needLogin: true } },
      { path: 'order/list', name: 'OrderList', component: () => import('@/views/order/List.vue'), meta: { title: '我的订单', needLogin: true } },
      { path: 'order/:id', name: 'OrderDetail', component: () => import('@/views/order/Detail.vue'), meta: { title: '订单详情', needLogin: true } },
      { path: 'payment/pay', name: 'Pay', component: () => import('@/views/payment/Pay.vue'), meta: { title: '收银台', needLogin: true } },
      { path: 'user/profile', name: 'Profile', component: () => import('@/views/user/Profile.vue'), meta: { title: '个人中心', needLogin: true } },
      { path: 'user/address', name: 'Address', component: () => import('@/views/user/Address.vue'), meta: { title: '收货地址', needLogin: true } },
      { path: 'user/coupon', name: 'MyCoupon', component: () => import('@/views/user/Coupon.vue'), meta: { title: '我的优惠券', needLogin: true } },
    ],
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { needLogin: true, needAdmin: true },
    children: [
      { path: '', name: 'Dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '管理后台' } },
      { path: 'product/list', name: 'AdminProduct', component: () => import('@/views/admin/product/List.vue'), meta: { title: '商品管理' } },
      { path: 'order/list', name: 'AdminOrder', component: () => import('@/views/admin/order/List.vue'), meta: { title: '订单管理' } },
      { path: 'user/list', name: 'AdminUser', component: () => import('@/views/admin/user/List.vue'), meta: { title: '用户管理' } },
      { path: 'inventory/list', name: 'AdminInventory', component: () => import('@/views/admin/inventory/List.vue'), meta: { title: '库存管理' } },
      { path: 'coupon/list', name: 'AdminCoupon', component: () => import('@/views/admin/coupon/List.vue'), meta: { title: '优惠券管理' } },
      { path: 'seckill/config', name: 'AdminSeckill', component: () => import('@/views/admin/seckill/Config.vue'), meta: { title: '秒杀配置' } },
    ],
  },
  { path: '/login', name: 'Login', component: () => import('@/views/auth/Login.vue'), meta: { title: '登录' } },
  { path: '/register', name: 'Register', component: () => import('@/views/auth/Register.vue'), meta: { title: '注册' } },
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: () => import('@/views/error/404.vue'), meta: { title: '页面不存在' } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - My-Mall` : 'My-Mall 商城'
  const authStore = useAuthStore()

  if (to.meta.needLogin && !authStore.token) {
    return next({ name: 'Login', query: { redirect: to.fullPath } })
  }
  if (to.meta.needAdmin && !authStore.isAdmin) {
    return next({ name: 'Home' })
  }
  next()
})

export default router
