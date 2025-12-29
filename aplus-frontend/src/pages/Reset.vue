<template>
  <div class="auth-wrapper">
    <div class="auth-box">
      <!-- 顶部 Logo (保持统一风格) -->
      <div class="auth-header">
        <div class="big-plus">A+</div>
        <div class="header-text">安全中心</div>
      </div>

      <h2 class="auth-title">重置密码</h2>
      <div class="auth-sub">
        请输入您的手机号以设置新密码
      </div>

      <div class="form-body">
        <!-- 手机号输入 -->
        <div class="input-group">
          <input
              type="text"
              class="auth-input"
              placeholder="请输入手机号"
              v-model="form.phone"
          />
        </div>

        <!-- 新密码输入 -->
        <div class="input-group">
          <input
              type="password"
              class="auth-input"
              placeholder="请输入新密码"
              v-model="form.newPassword"
          />
        </div>

        <!-- 确认密码输入 (为了安全通常需要) -->
        <div class="input-group">
          <input
              type="password"
              class="auth-input"
              placeholder="请再次确认新密码"
              v-model="form.confirmPassword"
          />
        </div>

        <!-- 提交按钮 -->
        <button class="full-width-btn" @click="handleReset">确认重置</button>

        <!-- 返回登录 -->
        <div style="text-align: center; margin-top: 20px;">
          <span class="link-text" @click="$router.push('/login')">想起密码了？返回登录</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const form = ref({
  phone: '',
  newPassword: '',
  confirmPassword: ''
});

const handleReset = () => {
  // 1. 基础校验
  if (!form.value.phone || !form.value.newPassword) {
    alert("请填写完整信息");
    return;
  }

  // 2. 密码一致性校验
  if (form.value.newPassword !== form.value.confirmPassword) {
    alert("两次输入的密码不一致");
    return;
  }

  // 模拟成功
  alert("密码重置成功！请使用新密码登录。");
  router.push('/login');
};
</script>

<style scoped>
/* 复用统一的认证页面样式 */
.auth-wrapper {
  background: linear-gradient(135deg, #fffcf5 0%, #fff 100%);
  padding: 60px 0;
  min-height: 80vh;
  display: flex;
  justify-content: center;
  align-items: center;
}

.auth-box {
  width: 420px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.05);
  border: 1px solid #eaeaea;
  overflow: hidden;
}

.auth-header {
  height: 80px;
  background: #fff;
  border-bottom: 1px solid #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.big-plus {
  font-size: 24px;
  font-weight: bold;
  color: var(--primary-color);
  border: 2px solid var(--primary-color);
  padding: 0 6px;
  border-radius: 4px;
}
.header-text { font-size: 18px; font-weight: bold; color: #333; }

.auth-title { text-align: center; margin-top: 30px; font-size: 20px; color: #333; }
.auth-sub { text-align: center; font-size: 13px; color: #999; margin-bottom: 30px; margin-top: 5px; }

.form-body { padding: 0 40px 40px; }
.input-group { margin-bottom: 15px; }

/* 输入框样式 */
.auth-input {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #eee;
  border-radius: 6px;
  background: #fafafa;
  outline: none;
  transition: 0.3s;
  font-size: 14px;
}
.auth-input:focus {
  background: #fff;
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(246, 186, 107, 0.1);
}

/* 底部链接文字 */
.link-text {
  font-size: 13px;
  color: #666;
  cursor: pointer;
  transition: 0.2s;
}
.link-text:hover {
  color: var(--primary-color);
  text-decoration: underline;
}
</style>