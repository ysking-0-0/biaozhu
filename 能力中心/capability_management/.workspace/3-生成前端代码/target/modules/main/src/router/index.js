
import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/admin',
    component: () => import('@backend_layout/views/capability/CapabilityList.vue'),
    redirect: '/admin/capabilityManage',
    children: [
      {
        path: 'capabilityManage',
        name: 'CapabilityManage',
        component: () => import('@backend_layout/views/capability/CapabilityList.vue'),
        meta: {
          title: 'route.capabilityManage',
          // permission: 'capabilityManage',
          icon: '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/><path d="M9 9h6M9 12h6M9 15h4"/></svg>',
          order: 2,
          // requiresAuth: true
        }
      },
      {
        path: 'capabilityCreate',
        name: 'CapabilityCreate',
        component: () => import('@backend_layout/views/capability/CapabilityCreate.vue'),
        meta: {
          title: 'route.capabilityCreate',
          // permission: 'capabilityAdd',
          // requiresAuth: true,
          hidden: true
        }
      },
      {
        path: 'capabilityEdit',
        name: 'CapabilityEdit',
        component: () => import('@backend_layout/views/capability/CapabilityEdit.vue'),
        meta: {
          title: 'route.capabilityEdit',
          // permission: 'capabilityUpdate',
          // requiresAuth: true,
          hidden: true
        }
      },
      {
        path: 'capabilityRun',
        name: 'CapabilityRun',
        component: () => import('@backend_layout/views/capability/CapabilityRun.vue'),
        meta: {
          title: 'route.capabilityRun',
          // permission: 'capabilityRun',
          // requiresAuth: true,
          hidden: true
        }
      },
      {
        path: 'capabilityVersionList',
        name: 'CapabilityVersionList',
        component: () => import('@backend_layout/views/capability/version/VersionList.vue'),
        meta: {
          title: 'route.capabilityVersionList',
          // permission: 'capabilityVersion',
          // requiresAuth: true,
          hidden: true
        }
      },
      {
        path: 'capabilityVersionCreate',
        name: 'CapabilityVersionCreate',
        component: () => import('@backend_layout/views/capability/version/VersionCreate.vue'),
        meta: {
          title: 'route.capabilityVersionCreate',
          // permission: 'capabilityVersion',
          // requiresAuth: true,
          hidden: true
        }
      },
      {
        path: 'capabilityVersionEdit',
        name: 'CapabilityVersionEdit',
        component: () => import('@backend_layout/views/capability/version/VersionEdit.vue'),
        meta: {
          title: 'route.capabilityVersionEdit',
          // permission: 'capabilityVersion',
          // requiresAuth: true,
          hidden: true
        }
      }
    ]
  },
  {
    path: '/',
    redirect: '/admin/capabilityManage'
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

export default router
