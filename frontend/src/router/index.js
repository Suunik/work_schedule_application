import { createRouter, createWebHistory } from 'vue-router'
import auth, {requireOrganization, getRole} from "@/services/auth";

import MainView from '@/views/HomeView.vue';
import EmployeesView from '@/views/EmployeesView.vue'
import EmployeeShiftsView from '@/views/EmployeeShiftsView.vue';
import ProfileView from '@/views/ProfileView.vue';
import AuthView from '@/views/AuthView.vue';
import AddEmployeeView from '@/views/AddEmployeeView.vue';
import OrganizationRequestsView from '@/views/OrganizationRequestsView.vue';
import AddWorkExemptionView from '@/views/AddWorkExemptionView.vue';
import WorkExemptionsView from '@/views/WorkExemptionsView.vue';
import CalendarView from "@/views/CalendarView.vue";
import AddShiftView from '@/views/AddShiftView.vue';
import AddScheduleView from '@/views/AddScheduleView.vue';
import SchedulesView from '@/views/SchedulesView.vue';
import UpdateScheduleView from '@/views/UpdateScheduleView.vue';
import SchedulesPanelView from '@/views/SchedulesPanelView.vue';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: MainView,
      meta: { requiresAuth: true }
    },
    {
      path: '/employees',
      name: 'employees',
      component: EmployeesView,
      beforeEnter: requireOrganization
    },
    {
      path: '/login',
      name: 'login',
      component: AuthView
    },
    {
      path: '/calendar/:scheduleId?',
      name: 'calendar',
      component: CalendarView,
      props: true
    },
    {
      path: '/profile',
      name: 'profile',
      component: ProfileView,
    },
    {
      path: '/shifts/:id',
      name: 'shifts',
      component: EmployeeShiftsView,
    },
    {
      path: '/add-employee',
      name: 'add-employee',
      component: AddEmployeeView,
      beforeEnter: requireOrganization
    },
    {
      path: '/organization-requests',
      name: 'organization-requests',
      component: OrganizationRequestsView,
    },
    {
      path: '/add-work-exemption',
      name: 'add-work-exemption',
      component: AddWorkExemptionView,
    },
    {
      path: '/schedules',
      name: 'schedules',
      component: SchedulesView,
      beforeEnter: requireOrganization
    },
    {
      path: '/add-schedule',
      name: 'add-schedule',
      component: AddScheduleView,
      beforeEnter: requireOrganization
    },
    {
      path: '/schedules/:id',
      name: 'schedule-edit',
      component: UpdateScheduleView,
      beforeEnter: requireOrganization
    },
    {
      path: '/add-shift',
      name: 'add-shift',
      component: AddShiftView,
      beforeEnter: requireOrganization
    },
    {
      path: '/work-exemptions/:id',
      name: 'work-exemptions',
      component: WorkExemptionsView,
    },
    {
      path: '/schedule-panels',
      name: 'schedule-panels',
      component: SchedulesPanelView,
      beforeEnter: requireOrganization
    },
  ],
});

router.beforeEach((to, from, next) => {
  const role = getRole();

  // Redirect '/' depending on role
  if (to.path === '/') {
    if (role === "employee") return next("/calendar");
    if (role === "organization") return next("/schedule-panels");

    return next("/login");
  }

  if (to.meta.requiresAuth && !auth.isLoggedIn()) {
    return next('/login');
  }

  // Default: allow navigation
  next();
});

export default router;
