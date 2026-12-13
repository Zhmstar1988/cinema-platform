import { createRouter, createWebHistory } from 'vue-router';
import NProgress from 'nprogress';

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页', public: true },
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/movies',
    name: 'MovieList',
    component: () => import('@/views/MovieList.vue'),
    meta: { title: '电影列表', public: true },
  },
  {
    path: '/movies/:id',
    name: 'MovieDetail',
    component: () => import('@/views/MovieDetail.vue'),
    meta: { title: '电影详情', public: true },
  },
  {
    path: '/screening/:id',
    name: 'SeatPicker',
    component: () => import('@/views/SeatPicker.vue'),
    meta: { title: '选择座位', needAuth: true },
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: () => import('@/views/Checkout.vue'),
    meta: { title: '确认订单', needAuth: true },
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('@/views/OrderList.vue'),
    meta: { title: '我的订单', needAuth: true },
  },
  {
    path: '/tickets',
    name: 'TicketList',
    component: () => import('@/views/TicketList.vue'),
    meta: { title: '我的票', needAuth: true },
  },
  {
    path: '/user',
    name: 'UserProfile',
    component: () => import('@/views/UserProfile.vue'),
    meta: { title: '个人中心', needAuth: true },
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 };
  },
});

NProgress.configure({ showSpinner: false });

router.beforeEach((to, _from, next) => {
  NProgress.start();
  document.title = `${to.meta.title || '小徐影城'} - 小徐影城`;
  if (to.meta.needAuth) {
    const token = localStorage.getItem('token');
    if (!token) {
      next({ name: 'Login', query: { redirect: to.fullPath } });
      return;
    }
  }
  next();
});

router.afterEach(() => {
  NProgress.done();
});

export default router;
