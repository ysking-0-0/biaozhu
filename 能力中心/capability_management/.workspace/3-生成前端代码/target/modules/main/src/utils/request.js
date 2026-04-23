
import axios from 'axios'

const request = axios.create({
  baseURL: window.g.BASE_URL || '',
  timeout: 30000
})

request.interceptors.request.use(

  config => {
    const token = 'eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJkYTViYjk1NzZlMjM0NGFlODJlMjk1NmQyZjdlZjcwZiIsInVzZXJfaWQiOiJkYTViYjk1NzZlMjM0NGFlODJlMjk1NmQyZjdlZjcwZiIsIm9yZ19pZCI6IjIzMmRkYjU4LWQ1NjAtNDY0NS05M2I0LWQ5ZTgyYWYyYzdmNSIsInVzZXJuYW1lIjoiYWRtaW4iLCJyZWFsX25hbWUiOiLotoXnuqfnrqHnkIblkZgiLCJwZXJtaXNzaW9ucyI6WyJPUkdBTklaQVRJT05fTUdNVCIsIm9yZ2FuaXphdGlvbmFsIiwib3JnVXBkYXRlIiwib3JnQWRkIiwib3JnU3RhdHVzIiwib3JnRGVsZXRlIiwidXNlckxpc3QiLCJ1c2VyVXBkYXRlIiwidXNlckRlbGV0ZSIsInVzZXJTdGF0dXMiLCJ1c2VySW1wb3J0IiwidXNlckFkZCIsIlNZU1RFTV9NR01UIiwicm9sZUxpc3QiLCJyb2xlVXBkYXRlIiwicm9sZURlbGV0ZSIsInJvbGVTdGF0dXMiLCJyb2xlQWRkIiwibWFya1Rhc2siLCJtYXJrVGFza0FkZCIsIm1hcmtUYXNrQ2VudGVyIiwibWFya1Rhc2tDb3B5IiwibWFya1Rhc2tVcGRhdGUiLCJ0YXNrRXhwb3J0IiwidGFza1BhdXNlIiwidGFza0ZpbmlzaCIsInRhc2tDbGVhciIsInRhc2tEZWxldGUiLCJwcm9jZXNzTGlzdCIsInByb2Nlc3NBZGQiLCJwcm9jZXNzVXBkYXRlIiwiaG9tZSIsInRlYW1MaXN0IiwidGVhbUFkZCIsInRlYW1EZXRhaWwiLCJ0ZWFtVXBkYXRlIiwidGVhbVN0YXR1cyIsInRlYW1EZWxldGUiLCJ0ZWFtTWVtYmVyQWRkIiwidGVhbU1lbWJlckltcG9ydCIsInRlYW1NZW1iZXJVcGRhdGUiLCJ0ZWFtTWVtYmVyU3RhdHVzIiwidGVhbU1lbWJlckRlbGV0ZSIsInByb2Nlc3NDb3B5IiwidG9vbExpc3QiLCJ0b29sQWRkIiwidG9vbFZpZXciLCJ0b29sVXBkYXRlIiwidG9vbERlbGV0ZSIsInByb2Nlc3NEZWxldGUiLCJwcm9qZWN0TGlzdCIsInByb2plY3RBZGQiLCJwcm9qZWN0VmlldyIsInByb2plY3RVcGRhdGUiLCJwcm9qZWN0RGVsZXRlIiwiaW50ZXJmYWNlU2V0dGluZ3MiLCJtYXJrVGFza092ZXJhbGxQcm9ncmVzcyIsIm1hcmtUYXNrQ29uZmlnSW5mbyIsIm1hcmtUYXNrVGVhbSIsIm1hcmtUYXNrRGF0YSIsIkRBVEFfQ0VOVEVSIiwiQ0FQQUJJTElUWV9DRU5URVIiLCJMSUJSQVJZX01HTVQiLCJkYXRhTWFuYWdlIiwiZGF0YXNldFVwbG9hZCIsImRhdGFzZXRCYXNpYyIsImRhdGFzZXRUYWciLCJkYXRhc2V0RGVsZXRlIiwiZGF0YXNldERvd25sb2FkIiwicHJvZ3Jlc3NWaWV3IiwiZGF0YVByb2dyZXNzTG9nIiwiZGF0YVByb2dyZXNzT3V0cHV0IiwibW9kZWxNYW5hZ2UiLCJtb2RlbEFkZCIsIm1vZGVsVXBkYXRlIiwibW9kZWxEZWxldGUiLCJtb2RlbEVuYWJsZSIsImNhcGFiaWxpdHlNYW5hZ2UiLCJjYXBhYmlsaXR5QWRkIiwiY2FwYWJpbGl0eVVwZGF0ZSIsImNhcGFiaWxpdHlEZWxldGUiLCJjYXBhYmlsaXR5UHVibGlzaCIsImNhcGFiaWxpdHlSdW4iLCJjYXBhYmlsaXR5RGV0YWlsIiwiY2FwYWJpbGl0eVZlcnNpb24iLCJwcm9jZXNzUmVjb3JkIiwicHJvY2Vzc0xvZyIsInByb2Nlc3NTdG9wIiwicHJvY2Vzc0RldGFpbCIsImFuc3dlckxpYnJhcnkiLCJhbnN3ZXJBZGQiLCJhbnN3ZXJVcGRhdGUiLCJhbnN3ZXJEZWxldGUiLCJ0aGVtZVNldHRpbmdzIiwiaW1hZ2VDb3B5cmlnaHQiLCJzeXN0ZW1MYW5ndWFnZSJdLCJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiaWF0IjoxNzc2OTM3MDM3LCJleHAiOjE3NzcwMjM0Mzd9.s1nlacovyGTxLSbRxGdnjNcjhHWP5QSsJvPXhlAg95k'
    // const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          console.error('未授权，请重新登录')
          break
        case 403:
          console.error('禁止访问')
          break
        case 404:
          console.error('请求的资源不存在')
          break
        case 500:
          console.error('服务器错误')
          break
        default:
          console.error('请求失败')
      }
    }
    return Promise.reject(error)
  }
)

export default window.global_func_request || request
