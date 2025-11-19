import { createRouter, createWebHistory } from 'vue-router'
import MainView from '@/views/HomeView.vue';
import EmployeesView from '@/views/EmployeesView.vue'
import EmployeeShiftsView from '@/views/EmployeeShiftsView.vue';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: MainView,
    },
    {
      path: '/employees',
      name: 'employees',
      component: EmployeesView
    },
    {
      path: '/profile/:id',
      name: 'profile',
      component: EmployeeShiftsView
    }
  ],
})

export default router
