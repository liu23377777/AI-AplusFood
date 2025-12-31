<template>
  <div class="app-wrapper">
    <!-- 顶部导航 -->
    <header>
      <div class="container nav-bar">
        <!-- Logo 区域 -->
        <div class="logo-area" @click="$router.push('/')">
          <div class="logo-box">A+</div>
          <span class="logo-text">美食推荐系统</span>
        </div>

        <!-- 导航菜单 -->
        <ul class="nav-links">
          <li :class="{active: $route.path === '/'}" @click="$router.push('/')">首页</li>
          <li :class="{active: $route.path === '/recipes'}" @click="$router.push('/recipes')">菜谱大全</li>
          <li :class="{active: $route.path === '/pairing'}" @click="$router.push('/pairing')">食材搭配</li>
          <li :class="{active: $route.path === '/skills'}" @click="$router.push('/skills')">烹饪技巧</li>
          <li :class="{active: $route.path === '/about'}" @click="$router.push('/about')">关于我们</li>
          <!-- 仅管理员可见 -->
          <li v-if="user && user.role === 'ADMIN'"
              style="color: #d35400; font-weight: bold; border-bottom: 2px solid transparent;"
              @click="$router.push('/admin')">
              管理员界面
          </li>
        </ul>

        <!-- 登录/注册按钮区域 -->
        <div class="auth-area">
          <template v-if="user">
            <span class="welcome" @click="$router.push('/profile')" style="cursor: pointer;">
            欢迎, {{ user.username }}
            </span>
            <button class="nav-btn btn-outline" @click="logout">退出</button>
          </template>
          <template v-else>
            <!-- 这里的按钮使用了专门的 nav-btn 样式，不会变得巨大 -->
            <button class="nav-btn btn-login" @click="$router.push('/login')">登录</button>
            <button class="nav-btn btn-register" @click="$router.push('/register')">注册</button>
          </template>
        </div>
      </div>
    </header>

    <!-- 主体内容 -->
    <main>
      <router-view @login-success="handleLogin"></router-view>
    </main>

    <!-- 底部 Footer -->
    <footer>
      <div class="container footer-content">
        <div class="footer-col">
          <h3>美食推荐系统</h3>
          <p>利用AI技术，为您推荐最合适的美食菜谱，让烹饪变得更简单、更有趣。</p>
        </div>
        <div class="footer-col">
          <h3>快速链接</h3>
          <ul>
            <li @click="$router.push('/')">首页</li>
            <li @click="$router.push('/recipes')">菜谱大全</li>
            <li @click="$router.push('/pairing')">食材搭配</li>
            <li @click="$router.push('/skills')">烹饪技巧</li>
          </ul>
        </div>
        <div class="footer-col">
          <h3>联系我们</h3>
          <p>✉ contact@airecipe.com</p>
          <p>📞 400-123-4567</p>
          <p>📍 杭州市拱墅区树人街8号A队</p>
        </div>
      </div>
      <div class="copyright">
        © 2025 A+美食推荐系统. 保留所有权利.
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const user = ref(null);

const handleLogin = (userInfo) => {
  user.value = userInfo;
  localStorage.setItem('user', JSON.stringify(userInfo));
};

const logout = () => {
  user.value = null;
  localStorage.removeItem('user');
  router.push('/');
};

onMounted(() => {
  const stored = localStorage.getItem('user');
  if(stored) user.value = JSON.parse(stored);
});
</script>

<style scoped>
/* Header */
header { background: #fff; border-bottom: 1px solid #f0f0f0; box-shadow: 0 2px 10px rgba(0,0,0,0.02); }
.nav-bar { height: 70px; display: flex; justify-content: space-between; align-items: center; }

/* Logo */
.logo-area { display: flex; align-items: center; cursor: pointer; }
.logo-box {
  border: 2px solid #F6BA6B;
  color: #F6BA6B;
  font-weight: 900;
  padding: 0 6px;
  margin-right: 8px;
  font-size: 20px;
  border-radius: 4px;
}
.logo-text { font-size: 18px; font-weight: bold; color: #333; letter-spacing: 1px; }

/* Navigation */
.nav-links { display: flex; gap: 40px; }
.nav-links li {
  font-size: 15px; color: #555; cursor: pointer; padding: 5px 0; font-weight: 500; transition: 0.3s;
}
.nav-links li.active, .nav-links li:hover {
  color: #F6BA6B;
  font-weight: bold;
}

/* --- 重点修改：顶部的按钮样式 --- */
.auth-area { display: flex; align-items: center; gap: 15px; }
.welcome { font-size: 14px; color: #666; margin-right: 5px; }

/* 导航栏专用按钮：更小、更精致 */
.nav-btn {
  padding: 6px 20px;
  font-size: 14px;
  border-radius: 20px; /* 圆角小一点 */
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 600;
  border: 1px solid transparent;
}

/* 登录按钮：空心 */
.btn-login {
  background: transparent;
  border: 1px solid #F6BA6B;
  color: #F6BA6B;
}
.btn-login:hover {
  background: #FFF8E1; /* 极淡的橙色背景 */
}

/* 注册按钮：实心，但尺寸适中 */
.btn-register {
  background: #F6BA6B;
  color: #fff;
  box-shadow: 0 2px 6px rgba(246, 186, 107, 0.4);
}
.btn-register:hover {
  background: #EAA04B;
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(246, 186, 107, 0.5);
}

/* Footer (保持之前的深色) */
footer {
  background-color: #2c3e50;
  color: #bdc3c7;
  padding-top: 50px;
  margin-top: 60px;
}
.footer-content { display: grid; grid-template-columns: 2fr 1fr 1fr; gap: 40px; padding-bottom: 40px; border-bottom: 1px solid rgba(255,255,255,0.1); }
.footer-col h3 { color: #fff; font-size: 16px; margin-bottom: 20px; }
.footer-col li { font-size: 13px; margin-bottom: 12px; cursor: pointer; }
.footer-col li:hover { color: #F6BA6B; }
.copyright { text-align: center; padding: 20px 0; font-size: 12px; color: #7f8c8d; background-color: #233140; }
</style>