
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  base: './',
  plugins: [vue()],
  resolve: {
    alias: {
      '@backend_layout': resolve(__dirname, 'modules/main/src')
    }
  },
  server: {
    port: 3000
  }
})
