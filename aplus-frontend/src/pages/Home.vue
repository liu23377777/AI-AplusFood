<template>
  <div class="home-page">
    <!-- Hero Banner -->
    <div class="hero-section">
      <div class="container hero-inner">
        <div class="hero-text">
          <h1>输入食材，AI为你推荐专属美味</h1>
          <p>不管有什么食材，都能搭配出可口佳肴，满足你的口味偏好</p>
        </div>
        <div class="hero-img">
          <img src="https://images.unsplash.com/photo-1546069901-ba9599a7e63c?ixlib=rb-4.0.3&w=800&q=80" alt="Hero Food" />
        </div>
      </div>
    </div>

    <div class="container">
      <div class="ai-panel">
        <div class="panel-header-line"><span>|</span> 开始定制你的美食</div>

        <!-- 1. 食材输入 -->
        <div class="form-group">
          <label>输入可用食材</label>
          <div class="ing-input-box">
            <div class="chips inline-chips">
               <span v-for="(ing, i) in ingredients" :key="i" class="chip active-chip" @click="removeIng(i)">
                 {{ ing }} ✕
               </span>
            </div>
            <input
                type="text"
                v-model="inputVal"
                @keydown.enter="addIng"
                placeholder="输入食材或偏好 (回车添加)..."
            />
          </div>
        </div>

        <!-- 2. 选项区域 (两列布局) -->
        <div class="form-row">

          <!-- 左列：菜系和生成数量 -->
          <div class="form-col left-col">
            <!-- 菜系选择 -->
            <div class="setting-block cuisine-block">
              <label>偏好菜系 <span class="sub-label">(可多选)</span></label>
              <div class="chips cuisine-chips">
                <!-- 不限按钮：数组为空时激活 -->
                <span class="chip"
                      :class="{active: selectedCuisines.length === 0}"
                      @click="selectedCuisines = []">
                   不限
                 </span>
                <!-- 菜系选项 -->
                <span v-for="c in cuisines" :key="c" class="chip"
                      :class="{active: selectedCuisines.includes(c)}"
                      @click="toggleCuisine(c)">
                   {{ c }}
                 </span>
              </div>
            </div>

            <!-- 生成数量 -->
            <div class="setting-block count-block">
              <label class="block-label">📦 生成数量</label>
              <div class="count-control">
                <button @click="recipeCount > 1 && recipeCount--">-</button>
                <input type="number" v-model="recipeCount" readonly />
                <button @click="recipeCount < 5 && recipeCount++">+</button>
                <span class="count-tip">道菜谱</span>
              </div>
            </div>
          </div>

          <!-- 右列：属性设置 (拆分为两个独立块) -->
          <div class="form-col right-col">
            <!-- 块1：健康饮食 -->
            <div class="setting-block">
              <label class="block-label">🥗 健康饮食</label>
              <div class="chips">
                 <span v-for="d in diets" :key="d.key"
                       class="chip-checkbox"
                       :class="{checked: selectedDiets.includes(d.key), disabled: d.disabled}"
                       @click="!d.disabled && toggleDiet(d.key)">
                   <i class="check-icon">{{ selectedDiets.includes(d.key) ? '☑' : '☐' }}</i> {{ d.label }}
                 </span>
              </div>
            </div>

            <!-- 块2：口味辣度 -->
            <div class="setting-block">
              <label class="block-label">🌶️ 口味辣度</label>
              <div class="chips">
                   <span class="chip-sm"
                         :class="{active: selectedTaste === ''}"
                         @click="selectedTaste = ''">不限</span>
                <span v-for="t in tastes" :key="t.key"
                      class="chip-sm"
                      :class="{active: selectedTaste === t.key, disabled: t.disabled}"
                      @click="!t.disabled && (selectedTaste = t.key)">
                     {{ t.label }}
                   </span>
              </div>
            </div>
          </div>
        </div>

        <!-- 3. 提交按钮 -->
        <button class="full-width-btn" @click="handleAI" :disabled="loading">
          {{ loading ? 'AI 正在全力构思中...' : '开始AI创意搭配' }}
        </button>

        <!-- 4. 推广链接 (新增) -->
        <div class="promotion-box">
          <a href="https://union-click.jd.com/jdc?e=618%7Cpc%7C&p=JF8BAMgJK1olXDYDZBoCUBVIMzZNXhpXVhgcAx0JShIIWDoXSQVJQzZ1FV80aR4fVg9RGCltCWRVEyE0VB1BD2M4HlsUXgEDVlZeCHsUAm0OHV0XXA4CZG5dC3tcbW44GVsUXg4HVl5UD3sXBWgPGVoVXQYAU1ZeOEwXCl9TTjUSX1MCBF1ZCE8XAWYLK2slXjYFVFdJDjlWUXsOaWslXDYBZG5fCUoTCl84xdWBNQV5FjdUQBwSYBVaeAxtBdiMwE8veEIQCm4ZK2slbQ"
             target="_blank"
             rel="noopener noreferrer">
            需要食材 ？点击此处新鲜食材马上达 ！
          </a>
        </div>

        <!-- 5. 结果展示 (保持不变) -->
        <div v-if="aiResponse" class="ai-result-area">
          <div v-if="aiResponse.error" class="error-box">🛑 {{ aiResponse.error }}</div>
          <div v-else>
            <div v-for="(recipe, index) in aiResponse" :key="index" class="ai-recipe-card">
              <div class="recipe-header">
                <div class="recipe-index">NO.{{ index + 1 }}</div>
                <h3>{{ recipe.name }}</h3>
                <div class="recipe-tags"><span v-for="t in recipe.tags" :key="t">{{ t }}</span></div>
              </div>
              <div class="recipe-section ingredients-section">
                <h4>🥘 所需食材</h4>
                <div class="ing-grid">
                  <div class="ing-group">
                    <span class="label-highlight">已有食材</span>
                    <div class="ing-list">
                      <span v-for="u in recipe.userIngredients" :key="u" class="ing-tag user-own">{{ u }}</span>
                    </div>
                  </div>
                  <div class="ing-group" v-if="recipe.aiIngredients && recipe.aiIngredients.length">
                    <span class="label-ai">AI另加</span>
                    <div class="ing-list">
                      <span v-for="a in recipe.aiIngredients" :key="a" class="ing-tag ai-add">{{ a }}</span>
                    </div>
                  </div>
                  <div class="ing-group"><span class="label-normal">调味料</span><div class="ing-text">{{ recipe.seasonings.join('、') }}</div></div>
                </div>
              </div>
              <div class="recipe-section">
                <h4>🍳 烹饪步骤</h4>
                <div class="step-list">
                  <div v-for="(step, idx) in recipe.steps" :key="idx" class="step-item"><div class="step-num">{{ idx + 1 }}</div><div class="step-content">{{ step }}</div></div>
                </div>
              </div>
              <div class="recipe-footer">
                <div class="info-item">⏱ 预计时间：<b>{{ recipe.time }}</b></div>
                <div class="info-item">🔥 难度等级：<b>{{ recipe.difficulty }}</b></div>
                <div class="info-item nutritional">🥗 营养特点：{{ recipe.nutrition }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 热门推荐菜谱 -->
      <div class="section-header"><h2>热门推荐菜谱</h2></div>
      <div class="recipe-grid">
        <RecipeCard v-for="r in dbRecipes" :key="r.id" :recipe="r" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { getAiRecommendation } from '../services/ai';
import api from '../services/api';
import RecipeCard from '../components/RecipeCard.vue';

const route = useRoute();

// 数据状态
const ingredients = ref([]);
const inputVal = ref('');
const recipeCount = ref(1);
const selectedCuisines = ref([]); // 改为数组，支持多选
const selectedTaste = ref('');
const selectedDiets = ref([]);

// 选项配置
const cuisines = ['鲁菜', '川菜', '粤菜', '苏菜', '闽菜', '浙菜', '湘菜', '徽菜'];
const diets = ref([
  { key: '低盐', label: '低盐', disabled: false },
  { key: '低脂', label: '低脂', disabled: false },
  { key: '低卡', label: '低卡', disabled: false },
  { key: '素食', label: '素食', disabled: false }
]);
const tastes = ref([
  { key: '微辣', label: '微辣', disabled: false },
  { key: '中辣', label: '中辣', disabled: false },
  { key: '重辣', label: '重辣', disabled: false },
  { key: '变态辣', label: '变态辣', disabled: false }
]);

const loading = ref(false);
const aiResponse = ref(null);
const dbRecipes = ref([]);

// --- 智能互斥逻辑 ---
const checkConflicts = () => {
  const txt = ingredients.value.join(',');

  // 1. 高脂肪 -> 禁用低脂
  const fattyWords = ['五花肉', '肥肉', '猪蹄', '油炸'];
  const isFatty = fattyWords.some(w => txt.includes(w));
  diets.value.find(d => d.key === '低脂').disabled = isFatty;
  if (isFatty && selectedDiets.value.includes('低脂')) {
    selectedDiets.value = selectedDiets.value.filter(d => d !== '低脂');
  }

  // 2. 肉类 -> 禁用素食
  const meatWords = ['肉', '鸡', '鱼', '虾', '牛', '羊', '排骨'];
  const isMeat = meatWords.some(w => txt.includes(w));
  diets.value.find(d => d.key === '素食').disabled = isMeat;
  if (isMeat && selectedDiets.value.includes('素食')) {
    selectedDiets.value = selectedDiets.value.filter(d => d !== '素食');
  }

  // 3. 辣椒 -> 强制辣度 (此处逻辑可根据需求调整，当前仅作为提示)
  const spicyWords = ['辣椒', '剁椒', '泡椒'];
  const isSpicy = spicyWords.some(w => txt.includes(w));
  // 如果想要更智能，可以自动选上微辣，或者禁用不辣(如果有不辣选项)
};

watch(ingredients, checkConflicts, { deep: true });

// --- 交互方法 ---
const addIng = () => { if(inputVal.value.trim()){ ingredients.value.push(inputVal.value.trim()); inputVal.value=''; }};
const removeIng = (i) => ingredients.value.splice(i, 1);

// 菜系多选逻辑
const toggleCuisine = (c) => {
  if (selectedCuisines.value.includes(c)) {
    selectedCuisines.value = selectedCuisines.value.filter(item => item !== c);
  } else {
    selectedCuisines.value.push(c);
  }
};

const toggleDiet = (key) => { if(selectedDiets.value.includes(key)) selectedDiets.value = selectedDiets.value.filter(k=>k!==key); else selectedDiets.value.push(key); };

const handleAI = async () => {
  if(ingredients.value.length === 0) return alert("请至少输入一种食材");
  loading.value = true;
  aiResponse.value = null;
  try {
    const res = await getAiRecommendation({
      ingredients: ingredients.value,
      cuisines: selectedCuisines.value, // 直接传数组
      taste: selectedTaste.value,
      dietary: selectedDiets.value,
      count: recipeCount.value
    });
    if (res.error) aiResponse.value = { error: res.error };
    else aiResponse.value = Array.isArray(res) ? res : [res];
  } catch(e) { aiResponse.value = { error: "AI 服务暂时繁忙" }; }
  finally { loading.value = false; }
};

onMounted(async () => {
  try {
    const res = await api.get('/recipes');
    dbRecipes.value = res.data.slice(0, 3);
  } catch(e) {}

  if (route.query.ing) {
    ingredients.value = route.query.ing.split(',');
    setTimeout(handleAI, 500);
  }
});
</script>

<style scoped>
/* 基础布局 */
.hero-section { background: linear-gradient(120deg, #FDFBF7 0%, #FEF3E2 100%); padding: 50px 0; margin-bottom: 30px; }
.hero-inner { display: flex; align-items: center; justify-content: space-between; }
.hero-text h1 { font-size: 36px; color: #333; margin-bottom: 15px; font-weight: 800; }
.hero-img { width: 45%; border-radius: 8px; overflow: hidden; box-shadow: 0 10px 20px rgba(0,0,0,0.1); }

.ai-panel { background: #fff; padding: 30px; border-radius: 12px; box-shadow: 0 5px 20px rgba(0,0,0,0.03); border: 1px solid #eee; margin-bottom: 40px; }
.panel-header-line { font-size: 18px; font-weight: bold; margin-bottom: 25px; color: #333; border-bottom: 1px solid #f0f0f0; padding-bottom: 15px; }
.panel-header-line span { color: #F6BA6B; font-weight: 900; margin-right: 8px; }

/* 输入框 */
.form-group label { display: block; margin-bottom: 8px; font-size: 14px; color: #555; font-weight: 600; }
.ing-input-box { border: 1px solid #ddd; padding: 8px; border-radius: 6px; display: flex; flex-wrap: wrap; align-items: center; gap: 8px; background: #fafafa; transition: 0.3s; }
.ing-input-box:focus-within { border-color: #F6BA6B; background: #fff; }
.ing-input-box input { border: none; outline: none; flex: 1; padding: 5px; font-size: 14px; background: transparent; }
.active-chip { background: #FFF3E0; border-color: #F6BA6B; color: #F6BA6B; padding: 4px 10px; border-radius: 20px; font-size: 13px; cursor: pointer; border:1px solid #F6BA6B; }

/* 两列布局 */
.form-row { display: grid; grid-template-columns: 1.2fr 1fr; gap: 40px; margin: 30px 0; }

/* 左列样式 */
.left-col {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 菜系区块 */
.cuisine-block label {
  display: block;
  margin-bottom: 12px;
  font-size: 14px;
  color: #333;
  font-weight: bold;
}

.sub-label {
  font-weight: normal;
  color: #999;
  font-size: 12px;
  margin-left: 5px;
}

.cuisine-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.chip {
  display: inline-block;
  padding: 6px 16px;
  border: 1px solid #eee;
  border-radius: 20px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  transition: 0.2s;
  background: #fff;
}

.chip:hover {
  border-color: #F6BA6B;
  color: #F6BA6B;
}

.chip.active {
  background: #F6BA6B;
  color: #fff;
  border-color: #F6BA6B;
  box-shadow: 0 2px 6px rgba(246, 186, 107, 0.3);
}

/* 生成数量区块 */
.count-block {
  background: #fdfdfd;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
  margin-top: 10px;
}

.count-block .block-label {
  margin-bottom: 15px !important;
  font-size: 14px !important;
  color: #333 !important;
  font-weight: bold;
  display: block;
}

.count-control {
  display: flex;
  align-items: center;
  gap: 8px;
}

.count-control button {
  width: 36px;
  height: 36px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 4px;
  color: #666;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: 0.2s;
}

.count-control button:hover {
  border-color: #F6BA6B;
  color: #F6BA6B;
}

.count-control input {
  width: 60px;
  height: 36px;
  text-align: center;
  border: 1px solid #ddd;
  border-radius: 4px;
  outline: none;
  background: #fff;
  font-size: 14px;
  font-weight: bold;
}

.count-tip {
  font-size: 14px;
  color: #666;
  margin-left: 10px;
  font-weight: 500;
}

/* 右列样式 */
.right-col {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.setting-block {
  background: #fdfdfd;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
}

.block-label {
  margin-bottom: 15px !important;
  font-size: 14px !important;
  color: #333 !important;
  font-weight: bold;
}

/* 健康多选 */
.chip-checkbox {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 8px 15px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  margin-right: 10px;
  margin-bottom: 8px;
  transition: 0.2s;
  background: #fff;
}

.chip-checkbox:hover {
  border-color: #F6BA6B;
}

.chip-checkbox.checked {
  border-color: #F6BA6B;
  color: #F6BA6B;
  background: #FFFBF5;
}

.check-icon {
  font-style: normal;
  font-weight: bold;
}

.chip-checkbox.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #eee;
  border-color: #ddd;
  color: #999;
}

/* 辣度单选 */
.chip-sm {
  display: inline-block;
  padding: 6px 14px;
  margin-right: 10px;
  margin-bottom: 8px;
  border: 1px solid #eee;
  border-radius: 6px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  background: #fff;
  transition: 0.2s;
}

.chip-sm:hover {
  color: #F6BA6B;
  border-color: #F6BA6B;
}

.chip-sm.active {
  background: #F6BA6B;
  color: #fff;
  border-color: #F6BA6B;
}

.chip-sm.disabled {
  opacity: 0.5;
  pointer-events: none;
}

/* 提交按钮 */
.full-width-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #F6BA6B 0%, #F5A623 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: 0.3s;
  margin-top: 20px;
}

.full-width-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(246, 186, 107, 0.4);
}

.full-width-btn:disabled {
  background: #cccccc;
  cursor: not-allowed;
}

/* 推广链接样式 (新增) */
.promotion-box {
  margin: 20px 0;
  text-align: center;
}

.promotion-box a {
  display: inline-block;
  padding: 12px 24px;
  background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
  color: white;
  text-decoration: none;
  border-radius: 8px;
  font-weight: bold;
  font-size: 15px;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.promotion-box a:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(76, 175, 80, 0.4);
  background: linear-gradient(135deg, #45a049 0%, #3d8b40 100%);
}

.promotion-box a:active {
  transform: translateY(0);
}

/* 结果展示样式 */
.ai-result-area { margin-top: 30px; }
.error-box { color: #d32f2f; background: #ffebee; padding: 15px; border-radius: 8px; text-align: center; font-weight: bold; }
.ai-recipe-card { background: #fff; border: 1px solid #e0e0e0; border-radius: 12px; padding: 0; margin-bottom: 30px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.05); transition: transform 0.3s; }
.recipe-header { background: linear-gradient(135deg, #FFF8E1 0%, #fff 100%); padding: 20px; border-bottom: 1px dashed #eee; display: flex; align-items: center; gap: 15px; }
.recipe-index { background: #F6BA6B; color: #fff; padding: 4px 10px; border-radius: 4px; font-size: 12px; font-weight: bold; }
.recipe-header h3 { margin: 0; font-size: 20px; color: #333; flex: 1; }
.recipe-tags span { font-size: 12px; color: #F6BA6B; border: 1px solid #F6BA6B; padding: 2px 8px; border-radius: 10px; margin-left: 5px; }
.recipe-section { padding: 20px; border-bottom: 1px solid #f9f9f9; }
.recipe-section h4 { margin: 0 0 15px 0; font-size: 16px; color: #333; border-left: 4px solid #F6BA6B; padding-left: 10px; }
.ing-grid { display: flex; flex-direction: column; gap: 12px; }
.ing-group { display: flex; align-items: flex-start; gap: 15px; }
.label-highlight { background: #FFE0B2; color: #E65100; font-size: 12px; padding: 4px 8px; border-radius: 4px; font-weight: bold; min-width: 70px; text-align: center; }
.label-ai { background: #E1F5FE; color: #0277BD; font-size: 12px; padding: 4px 8px; border-radius: 4px; font-weight: bold; min-width: 70px; text-align: center; }
.label-normal { background: #F5F5F5; color: #616161; font-size: 12px; padding: 4px 8px; border-radius: 4px; min-width: 70px; text-align: center; }
.ing-list { display: flex; flex-wrap: wrap; gap: 10px; flex: 1; }
.ing-tag { padding: 4px 10px; border-radius: 4px; font-size: 14px; }
.user-own { border: 1px solid #FFE0B2; background: #FFF3E0; color: #333; font-weight: 500; }
.ai-add { border: 1px dashed #B3E5FC; background: #E1F5FE; color: #555; }
.ing-text { font-size: 14px; color: #666; line-height: 1.8; }
.step-list { display: flex; flex-direction: column; gap: 15px; }
.step-item { display: flex; gap: 15px; }
.step-num { width: 24px; height: 24px; background: #F6BA6B; color: #fff; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 12px; flex-shrink: 0; font-weight: bold; }
.step-content { font-size: 15px; color: #444; line-height: 1.6; }
.recipe-footer { padding: 15px 20px; background: #fafafa; display: flex; gap: 30px; font-size: 13px; color: #666; }
.info-item b { color: #333; margin-left: 5px; }
.nutritional { flex: 1; text-align: right; color: #888; font-style: italic; }

/* 热门推荐菜谱 */
.section-header { margin: 40px 0 20px 0; border-bottom: 1px solid #eee; padding-bottom: 10px; }
.section-header h2 { margin: 0; color: #333; font-size: 22px; font-weight: 700; }
.recipe-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
</style>