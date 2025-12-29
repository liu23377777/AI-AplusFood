import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
    plugins: [vue()],
    server: {
        port: 5173 // 前端默认端口
    },
    resolve: {
        alias: {
            '@': '/src'
        }
    }
})