import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'
import { resolve } from 'path'

/**
 * Vite 配置：
 * - 开发服务器 5173 端口，/api 代理到后端 8080
 * - 构建产物输出到后端的 static 目录，实现单体部署
 */
export default defineConfig({
  plugins: [vue(), tailwindcss()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  build: {
    outDir: resolve(__dirname, '../baseplatform/src/main/resources/static'),
    emptyOutDir: true,
  },
})
