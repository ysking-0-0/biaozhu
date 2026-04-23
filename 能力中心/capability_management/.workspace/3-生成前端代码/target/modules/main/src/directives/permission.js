
import { useAuthStore } from '../stores/auth.js'

export const permissionDirective = {
  mounted(el, binding) {
    const authStore = useAuthStore()
    const requiredPermissions = binding.value
    if (!Array.isArray(requiredPermissions) || requiredPermissions.length === 0) return
    const hasPermission = requiredPermissions.some(p => authStore.permissions.includes(p))
    if (!hasPermission) {
      el.parentNode && el.parentNode.removeChild(el)
    }
  }
}
