<template>
  <div class="auth-wrapper">
    <div class="auth-box">
      <div class="auth-header">
        <div class="big-plus">A+</div>
        <div class="header-text">欢迎回来</div>
      </div>

      <h2 class="auth-title">登录您的账户</h2>
      <div class="auth-sub">
        没有账号？ <span @click="$router.push('/register')" class="link">免费注册</span>
      </div>

      <div class="form-body">
        <div class="input-group">
          <input type="text" class="auth-input" placeholder="手机号 / 用户名" v-model="form.username" />
        </div>
        <div class="input-group">
          <input type="password" class="auth-input" placeholder="密码" v-model="form.password" />
        </div>

        <div class="form-footer">
          <label class="checkbox-label"><input type="checkbox"> 记住我</label>
          <span class="link" @click="$router.push('/reset')">忘记密码?</span>
        </div>

        <button class="full-width-btn" @click="handleLogin" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </div>
    </div>

    <!-- 管理员二次验证弹窗 -->
    <div v-if="showAdminVerify" class="modal-overlay">
      <div class="modal-box">
        <h3>🛡️ 管理员身份验证</h3>
        <p>检测到管理员账号，请输入安全手机号进行验证。</p>
        <input type="text" class="verify-input" v-model="adminPhone" placeholder="请输入管理员手机号" />
        <div class="modal-actions">
          <button class="btn-cancel" @click="showAdminVerify = false">取消</button>
          <button class="btn-confirm" @click="handleAdminVerify">验证并登录</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import api from '../services/api';

const router = useRouter();
const form = ref({ username: '', password: '' });
const loading = ref(false);
const emit = defineEmits(['login-success']);

// 管理员验证状态
const showAdminVerify = ref(false);
const adminPhone = ref('');

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) return alert("请输入账号和密码");
  loading.value = true;

  try {
    const res = await api.post('/login', form.value);

    // 情况1：管理员第一步成功
    if (res.data.code === 202) {
      showAdminVerify.value = true;
      loading.value = false;
      return;
    }

    // 情况2：普通用户登录成功
    if (res.data.code === 200) {
      emit('login-success', { username: res.data.username, role: 'USER' });
      router.push('/');
    } else {
      alert(res.data.msg || "登录失败");
    }
  } catch (error) {
    console.error(error);
    alert("服务器连接失败");
  } finally {
    loading.value = false;
  }
};

const handleAdminVerify = async () => {
  if(!adminPhone.value) return alert("请输入手机号");

  try {
    // 把 form.value.username (第一步输入的账号) 传给后端
    const res = await api.post('/admin/verify', {
      username: form.value.username,
      phone: adminPhone.value
    });

    if(res.data.code === 200) {
      emit('login-success', { username: res.data.username, role: 'ADMIN' });
      router.push('/admin');
    } else {
      alert(res.data.msg);
    }
  } catch(e) {
    alert("验证失败");
  }
};
</script>

<style scoped>
/* 保持原有样式 ... */
.auth-wrapper { background: linear-gradient(135deg, #fffcf5 0%, #fff 100%); padding: 60px 0; min-height: 80vh; display: flex; justify-content: center; align-items: center; }
.auth-box { width: 420px; background: #fff; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,0.05); border: 1px solid #eaeaea; overflow: hidden; }
.auth-header { height: 80px; background: #fff; border-bottom: 1px solid #f5f5f5; display: flex; align-items: center; justify-content: center; gap: 10px; }
.big-plus { font-size: 24px; font-weight: bold; color: #F6BA6B; border: 2px solid #F6BA6B; padding: 0 6px; border-radius: 4px; }
.header-text { font-size: 18px; font-weight: bold; color: #333; }
.auth-title { text-align: center; margin-top: 30px; font-size: 20px; color: #333; }
.auth-sub { text-align: center; font-size: 13px; color: #999; margin-bottom: 30px; margin-top: 5px; }
.link { color: #F6BA6B; font-weight: bold; cursor: pointer; }
.form-body { padding: 0 40px 40px; }
.input-group { margin-bottom: 15px; }
.auth-input { width: 100%; padding: 12px 15px; border: 1px solid #eee; border-radius: 6px; background: #fafafa; outline: none; transition: 0.3s; }
.auth-input:focus { background: #fff; border-color: #F6BA6B; box-shadow: 0 0 0 3px rgba(246, 186, 107, 0.1); }
.form-footer { display: flex; justify-content: space-between; margin-bottom: 25px; font-size: 12px; color: #666; }
.checkbox-label { display: flex; align-items: center; gap: 5px; cursor: pointer; }

/* --- 弹窗样式 --- */
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.5); display: flex; justify-content: center; align-items: center; z-index: 999; }
.modal-box { background: #fff; padding: 30px; border-radius: 12px; width: 360px; text-align: center; box-shadow: 0 10px 40px rgba(0,0,0,0.2); }
.modal-box h3 { color: #333; margin-bottom: 10px; }
.modal-box p { color: #666; font-size: 13px; margin-bottom: 20px; }
.verify-input { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 6px; margin-bottom: 20px; outline: none; }
.verify-input:focus { border-color: #F6BA6B; }
.modal-actions { display: flex; gap: 10px; justify-content: center; }
.btn-cancel { background: #f5f5f5; color: #666; border: none; padding: 8px 20px; border-radius: 4px; }
.btn-confirm { background: #F6BA6B; color: #fff; border: none; padding: 8px 20px; border-radius: 4px; font-weight: bold; }
</style>