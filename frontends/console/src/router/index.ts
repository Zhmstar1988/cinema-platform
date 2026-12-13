import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router';
const routes: RouteRecordRaw[] = [
  { path: '/login', component: () => import('@/views/Login.vue') },
  { path: '/', component: () => import('@/views/Layout.vue'), children: [
    { path: '', redirect: '/dashboard' },
    { path: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '运营看板' } },
    { path: 'cinema', component: () => import('@/views/cinema/CinemaManage.vue'), meta: { title: '影院管理' } },
    { path: 'hall', component: () => import('@/views/cinema/HallManage.vue'), meta: { title: '影厅管理' } },
    { path: 'movie', component: () => import('@/views/movie/MovieManage.vue'), meta: { title: '电影管理' } },
    { path: 'actor', component: () => import('@/views/movie/ActorManage.vue'), meta: { title: '演员管理' } },
    { path: 'screening', component: () => import('@/views/screening/ScreeningManage.vue'), meta: { title: '排片管理' } },
    { path: 'order', component: () => import('@/views/order/OrderManage.vue'), meta: { title: '订单管理' } },
    { path: 'refund', component: () => import('@/views/order/RefundManage.vue'), meta: { title: '退款审核' } },
    { path: 'sales', component: () => import('@/views/sales/SalesReport.vue'), meta: { title: '销售报表' } },
    { path: 'user', component: () => import('@/views/user/UserManage.vue'), meta: { title: '用户管理' } },
    { path: 'audit', component: () => import('@/views/audit/AuditLog.vue'), meta: { title: '审计日志' } },
  ] },
];
export default createRouter({ history: createWebHistory(), routes });
