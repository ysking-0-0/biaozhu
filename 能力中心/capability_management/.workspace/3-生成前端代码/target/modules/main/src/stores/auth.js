
import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    permissions: [
      'capabilityManage',
      'capabilityAdd',
      'capabilityUpdate',
      'capabilityDelete',
      'capabilityPublish',
      'capabilityRun',
      'capabilityDetail',
      'capabilityVersion',
      'processRecord',
      'processLog',
      'processStop',
      'processDetail'
    ]
  }),
  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    setPermissions(permissions) {
      this.permissions = permissions
    }
  }
})
