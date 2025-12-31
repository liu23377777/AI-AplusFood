<template>
  <div class="container profile-page">
    <div class="sidebar">
      <div class="user-card">
        <div class="avatar">{{ user.username ? user.username.charAt(0).toUpperCase() : 'U' }}</div>
        <h3>{{ user.username }}</h3>
        <p>加入时间: {{ formatDate(user.createdAt) }}</p>
      </div>
      <ul class="menu">
        <li :class="{active: tab==='info'}" @click="tab='info'">📝 基本资料</li>
        <li :class="{active: tab==='pref'}" @click="tab='pref'">❤️ 饮食偏好</li>
        <li :class="{active: tab==='safe'}" @click="tab='safe'">🔒 安全设置</li>
      </ul>
    </div>

    <div class="content">
      <!-- 基本资料 -->
      <div v-if="tab==='info'" class="card">
        <h3>基本资料</h3>
        <div class="form-item">
          <label>用户名</label>
          <input v-model="form.username" class="text-input" />
        </div>
        <div class="form-item">
          <label>手机号</label>
          <input v-model="form.phone" class="text-input" />
        </div>
        <button class="btn-primary" @click="saveInfo">保存修改</button>
      </div>

      <!-- 饮食偏好 (更新) -->
      <div v-if="tab==='pref'" class="card">
        <h3>我的饮食偏好模版</h3>
        <p class="tip">设置后，可在首页一键应用这些信息，让AI更懂你。</p>

        <div class="form-row">
          <div class="form-item">
            <label>常选菜系</label>
            <select v-model="pref.cuisine" class="text-input">
              <option value="">无偏好</option>
              <option>川菜</option><option>粤菜</option><option>湘菜</option><option>鲁菜</option>
              <option>苏菜</option><option>浙菜</option><option>闽菜</option><option>徽菜</option>
            </select>
          </div>
          <div class="form-item">
            <label>口味倾向</label>
            <select v-model="pref.taste" class="text-input">
              <option value="">无偏好</option>
              <option>微辣</option><option>中辣</option><option>清淡</option>
              <option>酸甜</option>
            </select>
          </div>
        </div>

        <div class="form-item">
          <label>饮食限制 (多选)</label>
          <div class="chips">
            <span v-for="d in ['低盐','低脂','低卡','素食']" :key="d"
                  class="chip" :class="{active: pref.dietary.includes(d)}"
                  @click="toggleDiet(d)">
              {{ d }}
            </span>
          </div>
        </div>

        <!-- 忌口 -->
        <div class="form-item">
          <label>❌ 我的忌口 (AI 将严格避开)</label>
          <input v-model="pref.restrictions" class="text-input" placeholder="例如：香菜、葱、海鲜、花生..." />
        </div>

        <!-- 个人情况描述 -->
        <div class="form-item">
          <label>📝 个人情况与备注 (告诉AI你的故事)</label>
          <textarea
              v-model="pref.bio"
              class="text-area auto-resize"
              rows="3"
              placeholder="例如：我生活在地球，喜爱吃快餐，炸鸡为我的最爱，当然我比较胖，所以高油脂的东西我又不能多吃，最近我也是有在减肥..."
              @input="autoResize"
              ref="bioInput"
          ></textarea>
        </div>

        <button class="btn-primary" @click="savePref">保存偏好</button>
      </div>

      <!-- 安全设置 -->
      <div v-if="tab==='safe'" class="card">
        <h3>修改密码</h3>
        <div class="form-item"><label>新密码</label><input type="password" v-model="pass.new" class="text-input"/></div>
        <div class="form-item"><label>确认密码</label><input type="password" v-model="pass.confirm" class="text-input"/></div>
        <button class="btn-primary" @click="savePass">更新密码</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import api from '../services/api';
import { ref, onMounted, nextTick } from 'vue'; // 引入 nextTick

const tab = ref('info');
const user = ref({ username: '', createdAt: new Date() });
const form = ref({});
// 增加 restrictions 和 bio 字段
const pref = ref({ cuisine: '', taste: '', dietary: [], restrictions: '', bio: '' });
const pass = ref({ new: '', confirm: '' });
const bioInput = ref(null); // 绑定 ref

onMounted(async () => {
  const localUser = JSON.parse(localStorage.getItem('user'));
  if(localUser && localUser.id) {
    const res = await api.get(`/user/profile?userId=${localUser.id}`);
    if(res.data.code === 200) {
      user.value = res.data.data;
      form.value = { ...user.value };
      if(user.value.preferences) {
        try {
          const p = JSON.parse(user.value.preferences);
          // 合并对象，防止旧数据缺少字段报错
          pref.value = { ...pref.value, ...p };
        } catch(e){}
      }

      if (pref.value.bio) {
        nextTick(() => {
          if(bioInput.value) {
            bioInput.value.style.height = 'auto';
            bioInput.value.style.height = bioInput.value.scrollHeight + 'px';
          }
        });
      }

    }
  }
});

const toggleDiet = (d) => {
  if(pref.value.dietary.includes(d)) pref.value.dietary = pref.value.dietary.filter(i=>i!==d);
  else pref.value.dietary.push(d);
};

const saveCommon = async () => {
  const res = await api.post('/user/update', form.value);
  if(res.data.code === 200) alert('保存成功');
  else alert(res.data.msg);
};

const saveInfo = async () => saveCommon();
const savePref = async () => {
  form.value.preferences = JSON.stringify(pref.value);
  saveCommon();
};

const savePass = async () => {
  if(pass.value.new !== pass.value.confirm) return alert('两次密码不一致');
  await api.post('/user/password', { id: user.value.id, password: pass.value.new });
  alert('密码修改成功，请重新登录');
};

const formatDate = (date) => new Date(date).toLocaleDateString();

const autoResize = (event) => {
  const el = event.target || bioInput.value; // 兼容直接调用和事件调用
  if(!el) return;
  el.style.height = 'auto';
  el.style.height = el.scrollHeight + 'px';
};
</script>

<style scoped>
.profile-page { display: flex; gap: 30px; padding: 40px 0; min-height: 80vh; }
.sidebar { width: 250px; background: #fff; padding: 20px; border-radius: 8px; border: 1px solid #eee; height: fit-content; }
.user-card { text-align: center; padding-bottom: 20px; border-bottom: 1px solid #eee; margin-bottom: 20px; }
.avatar { width: 80px; height: 80px; background: #F6BA6B; color: #fff; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 32px; margin: 0 auto 15px; font-weight: bold; }
.menu li { padding: 12px 15px; cursor: pointer; border-radius: 6px; transition: 0.2s; color: #666; margin-bottom: 5px; }
.menu li:hover, .menu li.active { background: #FFF8E1; color: #F6BA6B; font-weight: bold; }

.content { flex: 1; }
.card { background: #fff; padding: 30px; border-radius: 8px; border: 1px solid #eee; }
.card h3 { border-left: 4px solid #F6BA6B; padding-left: 10px; margin-bottom: 25px; color: #333; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.form-item { margin-bottom: 20px; }
.form-item label { display: block; margin-bottom: 8px; font-weight: bold; color: #555; font-size: 14px; }
.text-input { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; outline: none; transition: 0.3s; }
.text-area {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  outline: none;
  resize: none; /* 禁用手动调整 */
  overflow-y: hidden; /* 隐藏滚动条 */
  font-family: inherit;
  transition: 0.3s;
  min-height: 80px; /* Profile页默认高一点 */
  line-height: 1.5;
}
.text-area:focus {
  border-color: #F6BA6B;
  box-shadow: 0 0 0 3px rgba(246, 186, 107, 0.1);
}
.text-input:focus, .text-area:focus { border-color: #F6BA6B; }

.chip { display: inline-block; padding: 5px 15px; border: 1px solid #ddd; border-radius: 20px; margin-right: 10px; cursor: pointer; font-size: 13px; color: #666; }
.chip.active { background: #F6BA6B; color: #fff; border-color: #F6BA6B; }
.tip { color: #888; font-size: 13px; margin-bottom: 20px; }
.btn-primary { background: #F6BA6B; color: #fff; border: none; padding: 10px 25px; border-radius: 4px; cursor: pointer; font-weight: bold; }
</style>