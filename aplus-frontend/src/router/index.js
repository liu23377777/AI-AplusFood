import { createRouter, createWebHistory } from 'vue-router'
import Home from '../pages/Home.vue'
import Login from '../pages/Login.vue'
import Register from '../pages/Register.vue'
import Reset from '../pages/Reset.vue'
import Recipes from '../pages/Recipes.vue'
import Pairing from '../pages/Pairing.vue'
import Skills from '../pages/Skills.vue'
import About from '../pages/About.vue'
import AdminDashboard from '../pages/AdminDashboard.vue'
import Profile from '../pages/Profile.vue';

const routes = [
    { path: '/', component: Home },
    { path: '/recipes', component: Recipes },
    { path: '/pairing', component: Pairing },
    { path: '/skills', component: Skills },
    { path: '/about', component: About },
    { path: '/login', component: Login },
    { path: '/register', component: Register },
    { path: '/reset', component: Reset },
    { path: '/profile', component: Profile },
    { path: '/admin', component: AdminDashboard }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router