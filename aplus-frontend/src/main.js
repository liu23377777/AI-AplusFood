import { createApp } from 'vue'
import './style.css' // 引入样式
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(router)
app.mount('#app')