<template>
  <div class="auth-wrapper">
    <div class="auth-box">
      <!-- 头部保持不变 -->
      <div class="auth-header">
        <div class="big-plus">A+</div>
        <div class="header-text">加入我们</div>
      </div>

      <h2 class="auth-title">创建新账户</h2>
      <div class="auth-sub">
        已有账号？ <router-link to="/login" class="link">立即登录</router-link>
      </div>

      <div class="form-body">
        <div class="input-group">
          <input type="text" class="auth-input" placeholder="用户名" v-model="form.username" />
        </div>
        <div class="input-group">
          <input type="text" class="auth-input" placeholder="手机号" v-model="form.phone" />
        </div>
        <div class="input-group">
          <input type="password" class="auth-input" placeholder="设置密码" v-model="form.password" />
        </div>
        <div class="input-group">
          <input type="password" class="auth-input" placeholder="确认密码" v-model="form.confirmPass" />
        </div>

        <!-- 按钮 -->
        <button class="full-width-btn" @click="handleRegister" :disabled="loading">
          {{ loading ? '注册中...' : '立即注册' }}
        </button>

        <div style="text-align: center; margin-top: 15px;">
          <button class="btn-outline" style="border:none; font-size:13px;" @click="$router.push('/login')">返回登录</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api'; // 引入封装好的 axios

const router = useRouter();
const loading = ref(false);
const form = ref({ username: '', phone: '', password: '', confirmPass: '' });

const handleRegister = async () => {
  // 1. 前端校验
  if(!form.value.username || !form.value.password) {
    alert("请填写用户名和密码");
    return;
  }
  if(form.value.password !== form.value.confirmPass) {
    alert("两次密码输入不一致");
    return;
  }

  loading.value = true;

  try {
    // 2. 调用后端接口
    // 注意：这里发送的数据结构要和后端 Entity 对应 (username, password, phone)
    const res = await api.post('/register', {
      username: form.value.username,
      password: form.value.password,
      phone: form.value.phone
    });

    // 3. 处理响应
    if (res.data.code === 200) {
      alert("注册成功！请登录");
      router.push('/login');
    } else {
      alert(res.data.msg || "注册失败");
    }
  } catch (error) {
    console.error(error);
    alert("服务器连接失败");
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
/* 样式保持不变 */
.auth-wrapper { background: linear-gradient(135deg, #fffcf5 0%, #fff 100%); padding: 60px 0; min-height: 85vh; display: flex; justify-content: center; align-items: center; }
.auth-box { width: 420px; background: #fff; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,0.05); border: 1px solid #eaeaea; overflow: hidden; }
.auth-header { height: 80px; background: #fff; border-bottom: 1px solid #f5f5f5; display: flex; align-items: center; justify-content: center; gap: 10px; }
.big-plus { font-size: 24px; font-weight: bold; color: var(--primary-color); border: 2px solid var(--primary-color); padding: 0 6px; border-radius: 4px; }
.header-text { font-size: 18px; font-weight: bold; color: #333; }
.auth-title { text-align: center; margin-top: 30px; font-size: 20px; color: #333; margin-bottom: 20px; }
.auth-sub { text-align: center; font-size: 13px; color: #999; margin-bottom: 30px; margin-top: 5px; }
.link { color: var(--primary-color); font-weight: bold; cursor: pointer; }
.form-body { padding: 0 40px 40px; }
.input-group { margin-bottom: 15px; }
.auth-input { width: 100%; padding: 12px 15px; border: 1px solid #eee; border-radius: 6px; background: #fafafa; outline: none; transition: 0.3s; }
.auth-input:focus { background: #fff; border-color: var(--primary-color); box-shadow: 0 0 0 3px rgba(246, 186, 107, 0.1); }
</style>