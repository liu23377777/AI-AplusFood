<template>
  <div class="container">
    <div class="section-header"><h2>食材搭配</h2></div>

    <!-- 1. 智能搭配面板 -->
    <div class="panel">
      <h3 class="panel-title">智能食材搭配</h3>
      <div class="pairing-form">
        <div class="form-group" style="flex: 2;">
          <label>输入主要食材</label>
          <input type="text" class="text-input" v-model="mainIngredient" placeholder="例如：鸡肉、番茄..." />
        </div>
        <div class="form-group" style="flex: 1;">
          <label>搭配偏好</label>
          <select v-model="preference" class="select-input">
            <option>快速搭配</option><option>经典搭配</option>
            <option>创新搭配</option><option>健康搭配</option>
          </select>
        </div>
        <div class="form-group btn-group">
          <button v-if="loading" class="btn-primary" disabled>思考中...</button>
          <button v-else class="btn-primary" @click="handlePairing">智能搭配</button>
        </div>
      </div>

      <!-- 推荐结果展示 -->
      <div v-if="result" class="result-box">
        <div v-if="result.error" class="error-msg">🛑 {{ result.error }}</div>
        <div v-else>
          <h4 style="color: #d35400; margin-bottom: 10px;">✨ {{ result.main }} 的推荐</h4>
          <p class="result-desc">{{ result.desc }}</p>

          <!-- 食材高亮区 (加框凸显) -->
          <div class="chips-highlight-box">
            <span class="box-label">推荐搭配：</span>
            <span v-for="item in result.pairings" :key="item" class="chip-highlight">{{ item }}</span>
          </div>

          <!-- 跳转按钮 -->
          <div class="action-row">
            <button class="btn-go-cook" @click="goToCook">🍳 点击跳转，AI做菜</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 2. 热门食材搭配 (样式修复版) -->
    <div class="section-header header-left">
      <h2>热门食材搭配 (滚轮滑动)</h2>
    </div>

    <div class="carousel-container" @wheel.prevent="handleWheel($event, carouselRef)" ref="carouselRef">
      <div class="carousel-track">
        <!-- 循环渲染后端数据 -->
        <div v-for="item in dbIngredients" :key="item.id" class="ing-card">
          <div class="card-head">
            <span class="icon">{{ getIcon(item.name) }}</span>
            <span class="card-title">{{ item.name }}搭配</span>
          </div>
          <div class="chips-container">
            <span v-for="(p, i) in parsePairings(item.pairings)" :key="i" class="chip-sm">{{ p }}</span>
          </div>
          <div class="nutrition-tag" v-if="item.nutrition">
            🔥 {{ parseNutrition(item.nutrition) }}
          </div>
        </div>
      </div>
    </div>

    <!-- 3. 季节性食材推荐 (样式美化) -->
    <div class="section-header header-left" style="margin-top: 50px;">
      <h2>季节性食材推荐</h2>
    </div>

    <div class="carousel-container" @wheel.prevent="handleWheel($event, seasonRef)" ref="seasonRef">
      <div class="carousel-track">
        <div v-for="(season, index) in seasonalData" :key="index" class="season-card">
          <div class="season-left">
            <div class="season-icon-box" :class="getSeasonClass(season.name)">
              {{ getSeasonIcon(season.name) }}
            </div>
            <div class="season-text">
              <h3>{{ season.name }}时令</h3>
              <p>{{ season.desc }}</p>
            </div>
          </div>

          <!-- 右侧4个食材 -->
          <div class="season-items">
            <div v-for="(ing, idx) in season.items" :key="idx" class="s-item">
              <div class="s-circle">{{ getIcon(ing) }}</div>
              <span>{{ ing }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router'; // 引入 router
import { getAiRecommendation } from '../services/ai';
import api from '../services/api';

const router = useRouter(); // 实例化 router

const mainIngredient = ref('');
const preference = ref('快速搭配');
const loading = ref(false);
const result = ref(null);
const dbIngredients = ref([]);
const seasonalData = ref([]);
const carouselRef = ref(null);
const seasonRef = ref(null);
const invalidWords = ['石头', '桌子', '椅子', '混凝土', '悲伤', '手机', '电脑', '塑料'];

// 获取数据
const fetchAllData = async () => {
  try {
    const resIng = await api.get('/ingredients');
    dbIngredients.value = resIng.data;

    const resSeason = await api.get('/seasonal');
    const grouped = {};
    resSeason.data.forEach(item => {
      if (!grouped[item.seasonName]) {
        grouped[item.seasonName] = {
          name: item.seasonName,
          desc: item.description,
          items: []
        };
      }
      grouped[item.seasonName].items.push(item.ingredientName);
    });
    // 按照 春夏秋冬 排序 (后端已经排好序，这里直接取values即可)
    seasonalData.value = Object.values(grouped);
  } catch (e) {}
};

// 滚轮逻辑
const handleWheel = (e, refEl) => {
  if (refEl) refEl.scrollLeft += e.deltaY;
};

// 智能搭配处理
const handlePairing = async () => {
  if (!mainIngredient.value) return alert("请输入食材");

  // 1. 隐藏设置拦截
  const hasInvalid = invalidWords.some(bad => mainIngredient.value.includes(bad));
  if (hasInvalid) {
    result.value = { error: "您输入的食材不合理，请重新输入！" };
    return;
  }

  loading.value = true;
  result.value = null;

  try {
    const res = await getAiRecommendation({
      ingredients: [mainIngredient.value],
      cuisines: [],
      taste: preference.value,
      dietary: []
    });

    // --- 🔍 调试日志 (按F12看控制台) ---
    console.log("AI返回的原始数据:", res);

    if (res.error) {
      result.value = { error: res.error };
    } else {
      // --- 🔧 核心修复：兼容数组和对象 ---
      // 1. 如果是数组 (例如 [{"tags":...}]), 取第一个元素
      const dataItem = Array.isArray(res) ? res[0] : res;

      // 2. 提取数据
      result.value = {
        main: mainIngredient.value,
        // 优先用 AI 返回的 description，如果没有就用默认文案
        desc: dataItem.description || `${mainIngredient.value}的${preference.value}方案如下：`,
        // 关键：确保 pairings 不为空
        pairings: (dataItem.tags && dataItem.tags.length > 0) ? dataItem.tags : ['暂无特定搭配', '自由发挥']
      };
    }
  } catch (e) {
    console.error(e);
    result.value = { error: "AI 思考超时，请检查后端日志" };
  } finally {
    loading.value = false;
  }
};

// 跳转逻辑
const goToCook = () => {
  if(!result.value || !result.value.pairings) return;
  // 把主食材 + 推荐食材拼在一起
  const allIng = [result.value.main, ...result.value.pairings].join(',');
  // 跳转到首页，并通过 query 传参
  router.push({ path: '/', query: { ing: allIng } });
};

// 工具函数
const parsePairings = (str) => {
  try {
    return JSON.parse(str);
  } catch {
    return [];
  }
};

const parseNutrition = (str) => {
  try {
    const o = JSON.parse(str);
    return o.desc || '营养丰富';
  } catch {
    return '';
  }
};

const getIcon = (name) => {
  if(name.includes('鸡') || name.includes('鸭')) return '🍗';
  if(name.includes('牛') || name.includes('羊') || name.includes('肉')) return '🥩';
  if(name.includes('鱼') || name.includes('蟹')) return '🦀';
  if(name.includes('蛋')) return '🥚';
  if(name.includes('瓜')) return '🍉';
  if(name.includes('菜') || name.includes('笋') || name.includes('藕') || name.includes('豆')) return '🥬';
  if(name.includes('果') || name.includes('梨')) return '🍓';
  return '🥘';
};

const getSeasonIcon = (n) => n.includes('春')?'🌱':n.includes('夏')?'☀':n.includes('秋')?'🍂':'❄';
const getSeasonClass = (n) => n.includes('春')?'s-spring':n.includes('夏')?'s-summer':n.includes('秋')?'s-autumn':'s-winter';

onMounted(() => fetchAllData());
</script>

<style scoped>
/* 头部和表单样式 */
.header-left {
  border-left: 5px solid #F6BA6B;
  padding-left: 12px;
  margin-bottom: 25px;
}

.section-header h2 {
  margin: 0;
  color: #333;
  font-size: 20px;
}

.panel {
  background: #fff;
  padding: 25px;
  border-radius: 12px;
  box-shadow: 0 5px 20px rgba(0,0,0,0.03);
  border: 1px solid #eee;
  margin-bottom: 40px;
}

.pairing-form {
  display: flex;
  gap: 15px;
  align-items: flex-end;
}

.form-group label {
  font-size: 13px;
  font-weight: bold;
  color: #555;
  display: block;
  margin-bottom: 8px;
}

.text-input, .select-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  outline: none;
}

.text-input:focus, .select-input:focus {
  border-color: #F6BA6B;
}

.btn-primary {
  background: #F6BA6B;
  color: white;
  border: none;
  padding: 12px 25px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: bold;
  transition: background 0.3s;
}

.btn-primary:hover {
  background: #e5a95a;
}

.btn-primary:disabled {
  background: #cccccc;
  cursor: not-allowed;
}

/* 结果展示样式 */
.result-box {
  margin-top: 20px;
  background: #FFF8E1;
  padding: 20px;
  border-radius: 8px;
  border: 1px dashed #F6BA6B;
}

.error-msg {
  color: #ff4444;
  font-weight: bold;
}

.result-desc {
  color: #666;
  line-height: 1.5;
  margin-bottom: 15px;
}

/* 食材高亮区样式 */
.chips-highlight-box {
  margin-top: 15px;
  padding: 15px;
  background: #fff;
  border: 2px solid #FFE0B2;
  border-radius: 8px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.box-label {
  font-weight: bold;
  color: #E65100;
  font-size: 14px;
}

.chip-highlight {
  background: #FFF3E0;
  color: #E65100;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 14px;
  border: 1px solid #FFCC80;
  font-weight: bold;
}

/* 跳转按钮样式 */
.action-row {
  margin-top: 20px;
  text-align: center;
}

.btn-go-cook {
  background: linear-gradient(135deg, #FF7043 0%, #FF5722 100%);
  color: #fff;
  border: none;
  padding: 12px 30px;
  border-radius: 30px;
  font-size: 16px;
  font-weight: bold;
  box-shadow: 0 4px 15px rgba(255, 87, 34, 0.3);
  cursor: pointer;
  transition: 0.3s;
}

.btn-go-cook:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 87, 34, 0.4);
}

/* 热门搭配卡片样式 */
.carousel-container {
  overflow-x: auto;
  scrollbar-width: none; /* 隐藏滚动条 */
  padding: 10px 5px 20px 5px;
  cursor: grab;
}

.carousel-container::-webkit-scrollbar {
  display: none;
}

.carousel-track {
  display: flex; /* 关键：让子元素横向排列 */
  gap: 25px;
  width: max-content; /* 关键：宽度自适应内容，防止换行 */
}

.ing-card {
  width: 320px; /* 固定宽度 */
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 10px rgba(0,0,0,0.03);
  transition: transform 0.3s;
  display: flex;
  flex-direction: column;
}

.ing-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(246, 186, 107, 0.2);
  border-color: #F6BA6B;
}

.card-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  font-weight: bold;
  font-size: 16px;
  color: #333;
}

.icon {
  background: #FFF3E0;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.chips-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 15px;
}

.chip-sm {
  background: #f9f9f9;
  border: 1px solid #eee;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  color: #666;
}

.nutrition-tag {
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px dashed #eee;
  font-size: 12px;
  color: #999;
}

/* 季节卡片样式 */
.season-card {
  min-width: 900px; /* 大卡片 */
  width: 100%;
  background: #fff;
  border: 1px solid #eee;
  border-radius: 16px;
  padding: 30px 40px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.03);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.season-left {
  display: flex;
  align-items: center;
  gap: 20px;
  width: 40%;
}

.season-icon-box {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
}

.s-spring {
  background: #E8F5E9;
  color: #4CAF50;
}

.s-summer {
  background: #FFF3E0;
  color: #FF9800;
}

.s-autumn {
  background: #FFF8E1;
  color: #FFC107;
}

.s-winter {
  background: #E3F2FD;
  color: #2196F3;
}

.season-text h3 {
  margin: 0 0 5px 0;
  font-size: 20px;
  color: #333;
}

.season-text p {
  margin: 0;
  color: #888;
  font-size: 14px;
}

.season-items {
  display: flex;
  gap: 50px;
  width: 60%;
  justify-content: flex-end;
}

.s-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.s-circle {
  width: 60px;
  height: 60px;
  background: #F8F9FA;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  border: 1px solid #eee;
}

.s-item span {
  font-size: 14px;
  color: #555;
}
</style>