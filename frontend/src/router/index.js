import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  // ==================== 学生端 ====================
  {
    path: '/student',
    component: () => import('../views/student/Layout.vue'),
    meta: { requiresAuth: true, role: 'student' },
    children: [
      {
        path: '',
        redirect: '/student/jobs'
      },
      {
        path: 'jobs',
        name: 'StudentJobs',
        component: () => import('../views/student/JobList.vue')
      },
      {
        path: 'applications',
        name: 'MyApplications',
        component: () => import('../views/student/MyApplications.vue')
      },
      {
        path: 'ai-check',
        name: 'AiCheck',
        component: () => import('../views/student/AiCheck.vue')
      },
      {
        path: 'profile',
        name: 'StudentProfile',
        component: () => import('../views/student/Profile.vue')
      }
    ]
  },
  // ==================== 商家端 ====================
  {
    path: '/business',
    component: () => import('../views/business/Layout.vue'),
    meta: { requiresAuth: true, role: 'business' },
    children: [
      {
        path: '',
        redirect: '/business/publish'
      },
      {
        path: 'publish',
        name: 'PublishJob',
        component: () => import('../views/business/PublishJob.vue')
      },
      {
        path: 'jobs',
        name: 'MyJobs',
        component: () => import('../views/business/MyJobs.vue')
      },
      {
        path: 'applications/:jobId',
        name: 'ManageApplications',
        component: () => import('../views/business/ManageApplications.vue')
      },
      {
        path: 'profile',
        name: 'BusinessProfile',
        component: () => import('../views/business/Profile.vue')
      }
    ]
  },
  // ==================== 管理员端 ====================
  {
    path: '/admin',
    component: () => import('../views/admin/Layout.vue'),
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/admin/Dashboard.vue')
      },
      {
        path: 'approve-business',
        name: 'ApproveBusiness',
        component: () => import('../views/admin/ApproveBusiness.vue')
      },
      {
        path: 'approve-job',
        name: 'ApproveJob',
        component: () => import('../views/admin/ApproveJob.vue')
      },
      {
        path: 'users',
        name: 'ManageUsers',
        component: () => import('../views/admin/ManageUsers.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.meta.requiresAuth) {
    if (!token) {
      next('/login')
      return
    }
    if (to.meta.role && to.meta.role !== role) {
      next('/login')
      return
    }
  }

  next()
})

export default router
