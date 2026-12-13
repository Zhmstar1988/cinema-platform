import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router';

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/movies' },
  { path: '/movies', name: 'MovieList', component: () => import('@/views/movie/MovieList.vue') },
  { path: '/movie/:id', name: 'MovieDetail', component: () => import('@/views/movie/MovieDetail.vue') },
  { path: '/screening/:movieId', name: 'ScreeningList', component: () => import('@/views/screening/ScreeningList.vue') },
  { path: '/screening/:id/seat', name: 'SelectSeat', component: () => import('@/views/seat/SelectSeat.vue') },
  { path: '/order/create', name: 'CreateOrder', component: () => import('@/views/order/CreateOrder.vue') },
  { path: '/order/list', name: 'OrderList', component: () => import('@/views/order/OrderList.vue') },
  { path: '/order/:orderNo', name: 'OrderDetail', component: () => import('@/views/order/OrderDetail.vue') },
  { path: '/login', component: () => import('@/views/user/Login.vue') },
  { path: '/register', component: () => import('@/views/user/Register.vue') },
  { path: '/profile', component: () => import('@/views/user/Profile.vue') },
  { path: '/favorites', component: () => import('@/views/user/Favorites.vue') },
  { path: '/tickets', component: () => import('@/views/ticket/MyTickets.vue') },
  { path: '/search', component: () => import('@/views/search/Search.vue') },
  { path: '/cinema', component: () => import('@/views/cinema/CinemaList.vue') },
  { path: '/:pathMatch(.*)*', redirect: '/movies' },
];

const router = createRouter({ history: createWebHistory(), routes });
export default router;
