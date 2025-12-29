<template>
  <div class="admin-container">
    <!-- 侧边栏 -->
    <div class="sidebar">
      <div class="admin-logo"><span>A+</span> 管理后台</div>
      <ul class="menu">
        <li :class="{active: currentTab === 'dashboard'}" @click="currentTab='dashboard'">📊 数据概览</li>
        <li :class="{active: currentTab === 'recipes'}" @click="currentTab='recipes'">🥘 菜谱管理</li>
        <li :class="{active: currentTab === 'users'}" @click="currentTab='users'">👥 用户管理</li>
        <li :class="{active: currentTab === 'settings'}" @click="fetchSettings(); currentTab='settings'">⚙️ 系统设置</li>
      </ul>
      <div class="sidebar-footer" @click="$router.push('/')">⬅ 返回前台</div>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <div class="top-bar">
        <h2>{{ pageTitles[currentTab] }}</h2>
        <div class="user-profile"><span class="avatar">Adm</span> 超级管理员</div>
      </div>

      <div class="content-body">

        <!-- 1. 数据概览 -->
        <div v-if="currentTab === 'dashboard'" class="dashboard-grid">
          <div class="stat-card"><h3>总菜谱数</h3><p class="num">{{ stats.recipeCount }}</p></div>
          <div class="stat-card"><h3>注册用户</h3><p class="num">{{ stats.userCount }}</p></div>
          <div class="stat-card"><h3>今日访问</h3><p class="num">{{ stats.visitCount }}</p></div>
          <div class="stat-card"><h3>API 调用</h3><p class="num">{{ stats.apiCount }}</p></div>
        </div>

        <!-- 2. 菜谱管理 -->
        <div v-if="currentTab === 'recipes'" class="table-panel">
          <div class="table-header">
            <button class="btn-add" @click="openRecipeModal()">+ 新增菜谱</button>
            <input type="text" placeholder="搜索..." class="search-input" />
          </div>
          <table class="data-table">
            <thead><tr><th>ID</th><th>菜名</th><th>菜系</th><th>难度</th><th>操作</th></tr></thead>
            <tbody>
            <tr v-for="r in recipes" :key="r.id">
              <td>{{ r.id }}</td><td>{{ r.name }}</td><td>{{ r.cuisine }}</td><td>{{ r.difficulty }}</td>
              <td>
                <span class="action-btn edit" @click="openRecipeModal(r)">编辑</span>
                <span class="action-btn delete" @click="deleteRecipe(r.id)">删除</span>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <!-- 3. 用户管理 -->
        <div v-if="currentTab === 'users'" class="table-panel">
          <table class="data-table">
            <thead><tr><th>ID</th><th>用户名</th><th>手机号</th><th>注册时间</th><th>操作</th></tr></thead>
            <tbody>
            <tr v-for="u in users" :key="u.id">
              <td>{{ u.id }}</td><td>{{ u.username }}</td><td>{{ u.phone }}</td>
              <td>{{ new Date(u.createdAt).toLocaleDateString() }}</td>
              <td><span class="action-btn delete" @click="deleteUser(u.id)">删除</span></td>
            </tr>
            </tbody>
          </table>
        </div>

        <!-- 4. 系统设置 -->
        <div v-if="currentTab === 'settings'" class="setting-panel">
          <div class="form-group">
            <label>阿里云 API Key (sk-开头)</label>
            <!-- 修复点：去掉了多余的 type="text"，只保留 type="password" -->
            <input v-model="settings.apiKey" class="setting-input" type="password" />
          </div>
          <div class="form-group">
            <label>AI 模型名称</label>
            <select v-model="settings.model" class="setting-input">
              <option value="qwen-turbo">qwen-turbo (性价比)</option>
              <option value="qwen-plus">qwen-plus (更智能)</option>
              <option value="qwen-max">qwen-max (最强)</option>
            </select>
          </div>
          <button class="btn-save" @click="saveSettings">保存配置</button>
        </div>

      </div>
    </div>

    <!-- 菜谱编辑弹窗 -->
    <div v-if="showModal" class="modal-overlay">
      <div class="modal-box">
        <h3>{{ isEdit ? '编辑菜谱' : '新增菜谱' }}</h3>
        <div class="modal-form">
          <input v-model="form.name" placeholder="菜名" />
          <select v-model="form.cuisine"><option>川菜</option><option>粤菜</option><option>家常菜</option><option>苏菜</option><option>浙菜</option></select>
          <input v-model="form.difficulty" placeholder="难度(1-5)" type="number" />
          <input v-model="form.duration" placeholder="耗时(分钟)" type="number" />
          <input v-model="form.coverImg" placeholder="图片URL (例如 /img/xxx.jpg)" />
        </div>
        <div class="modal-actions">
          <button @click="showModal=false">取消</button>
          <button class="primary" @click="saveRecipe">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import api from '../services/api';

const currentTab = ref('dashboard');
const pageTitles = { dashboard: '数据概览', recipes: '菜谱管理', users: '用户管理', settings: '系统设置' };

// 数据状态
const stats = ref({});
const recipes = ref([]);
const users = ref([]);
const settings = ref({ apiKey: '', model: '' });

// 弹窗状态
const showModal = ref(false);
const isEdit = ref(false);
const form = ref({});

// 初始化加载
onMounted(() => {
  loadStats();
  loadRecipes();
  loadUsers();
});

// 加载数据
const loadStats = async () => { const res = await api.get('/admin/stats'); stats.value = res.data; };
const loadRecipes = async () => { const res = await api.get('/recipes'); recipes.value = res.data; };
const loadUsers = async () => { const res = await api.get('/admin/users'); users.value = res.data; };
const fetchSettings = async () => { const res = await api.get('/admin/settings'); settings.value = res.data; };

// 菜谱操作
const openRecipeModal = (r) => {
  isEdit.value = !!r;
  form.value = r ? { ...r } : { name: '', cuisine: '家常菜', difficulty: 1, duration: 10, coverImg: '', tags: '[]', ingredients: '[]', steps: '[]' };
  showModal.value = true;
};
const saveRecipe = async () => {
  const url = isEdit.value ? '/recipes/update' : '/recipes/add';
  await api.post(url, form.value);
  showModal.value = false;
  loadRecipes();
  loadStats(); // 刷新统计
};
const deleteRecipe = async (id) => {
  if(confirm('确定删除吗？')) { await api.delete(`/recipes/delete/${id}`); loadRecipes(); loadStats(); }
};

// 用户操作
const deleteUser = async (id) => {
  if(confirm('确定删除该用户？')) { await api.delete(`/admin/users/${id}`); loadUsers(); loadStats(); }
};

// 设置操作
const saveSettings = async () => {
  await api.post('/admin/settings', settings.value);
  alert("配置已更新，AI 服务将立即生效");
};
</script>

<style scoped>
/* 样式部分 */
.admin-container { display: flex; height: 100vh; background: #f5f7fa; font-family: sans-serif; }
.sidebar { width: 240px; background: #2c3e50; color: white; display: flex; flex-direction: column; }
.admin-logo { height: 60px; display: flex; align-items: center; justify-content: center; font-weight: bold; border-bottom: 1px solid #34495e; }
.menu li { padding: 15px 25px; cursor: pointer; transition: 0.2s; }
.menu li:hover, .menu li.active { background: #F6BA6B; }
.sidebar-footer { padding: 20px; text-align: center; margin-top: auto; cursor: pointer; border-top: 1px solid #34495e; }

.main-content { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.top-bar { height: 60px; background: #fff; display: flex; justify-content: space-between; align-items: center; padding: 0 30px; border-bottom: 1px solid #ddd; }
.content-body { flex: 1; padding: 30px; overflow-y: auto; }

.dashboard-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.stat-card { background: #fff; padding: 25px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
.stat-card .num { font-size: 28px; font-weight: bold; color: #333; margin-top: 10px; }

.table-panel, .setting-panel { background: #fff; padding: 25px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
.data-table { width: 100%; border-collapse: collapse; margin-top: 20px; }
.data-table th, .data-table td { padding: 12px; border-bottom: 1px solid #eee; text-align: left; }
.action-btn { margin-right: 10px; cursor: pointer; font-size: 13px; }
.edit { color: blue; } .delete { color: red; }

.setting-input { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; margin-top: 5px; margin-bottom: 20px; }
.btn-save, .btn-add, .primary { background: #F6BA6B; color: white; border: none; padding: 8px 20px; border-radius: 4px; cursor: pointer; }

/* 弹窗样式 */
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.5); display: flex; justify-content: center; align-items: center; }
.modal-box { background: white; padding: 30px; border-radius: 8px; width: 400px; }
.modal-form input, .modal-form select { width: 100%; padding: 10px; margin-bottom: 10px; border: 1px solid #ddd; }
.modal-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px; }
.avatar { display: inline-block; width: 30px; height: 30px; line-height: 30px; text-align: center; border-radius: 50%; background-color: #F6BA6B;  /* 主色调 */ color: white; margin-right: 8px; font-size: 14px; }
</style>