<template>
  <div class="recipe-card-wrapper">
    <!-- 卡片主体 -->
    <div class="recipe-card" @click="showModal = true">
      <div class="img-wrapper">
        <img :src="imgSrc" alt="food" />
        <!-- 左上角菜系 Badge -->
        <span class="cuisine-badge">{{ recipe.cuisine }}</span>
      </div>
      <div class="content">
        <h3>{{ recipe.name }}</h3>
        <!-- 难度转星级，时间单位 -->
        <div class="meta">
          <span>难度: <span style="color:gold">{{ stars }}</span></span>
          <span class="divider">·</span>
          <span>时间: {{ recipe.duration }}分钟</span>
        </div>
        <!-- 底部标签 (从tags解析) -->
        <div class="tags">
          <span v-for="(t, i) in parsedTags.slice(0, 3)" :key="i">{{ t }}</span>
        </div>
      </div>
    </div>

    <!-- 详情弹窗 (Modal) -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-content">
        <button class="close-btn" @click="showModal = false">×</button>
        <div class="modal-header">
          <img :src="imgSrc" class="modal-img" />
          <div class="modal-title-area">
            <h2>{{ recipe.name }}</h2>
            <div class="modal-chips">
              <span class="modal-tag">{{ recipe.cuisine }}</span>
              <span class="modal-tag">{{ recipe.duration }}分钟</span>
              <span class="modal-tag">难度: {{ stars }}</span>
            </div>
          </div>
        </div>
        <div class="modal-body">
          <div class="section">
            <h4>🛒 所需食材</h4>
            <div class="ingredients-list">
              <span v-for="(ing, i) in parsedIngredients" :key="i" class="ing-item">
                {{ ing }}
              </span>
            </div>
          </div>
          <div class="section">
            <h4>🍳 烹饪步骤</h4>
            <ul class="steps-list">
              <li v-for="(step, i) in parsedSteps" :key="i">
                <span class="step-num">{{ i + 1 }}</span> {{ step }}
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue';

const props = defineProps(['recipe']);
const showModal = ref(false);

// 图片处理
const imgSrc = computed(() => {
  let url = props.recipe.coverImg;

  // 1. 空值检查
  if (!url) return 'https://placehold.co/300x200?text=No+Data';

  // 2. 如果是网络图片 (http开头)，直接用
  if (url.startsWith('http')) return url;

  // 3. 【核心修改】如果是本地路径 (/img/...)
  // 浏览器会自动把它变成 http://你的域名/img/...
  // 这样 Nginx 就能拦截到它，并去文件夹里找图片
  if (url.startsWith('/')) {
    return url;
  }

  // 如果数据库存的是 "img/xxx.jpg" (没斜杠)，补一个斜杠
  return `/${url}`;
});

// 难度转星星
const stars = computed(() => "★".repeat(props.recipe.difficulty || 1));

// JSON 解析工具
const safeParse = (str) => {
  try {
    return typeof str === 'string' ? JSON.parse(str) : (str || []);
  } catch (e) { return []; }
};

const parsedTags = computed(() => safeParse(props.recipe.tags));
const parsedIngredients = computed(() => safeParse(props.recipe.ingredients));
const parsedSteps = computed(() => safeParse(props.recipe.steps));
</script>

<style scoped>
.recipe-card {
  background: #fff; border-radius: 8px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05); transition: all 0.3s;
  border: 1px solid #eee; cursor: pointer;
  height: 100%; display: flex; flex-direction: column;
}
.recipe-card:hover { transform: translateY(-5px); box-shadow: 0 8px 20px rgba(0,0,0,0.1); }

.img-wrapper { height: 160px; position: relative; background: #f0f0f0; }
.img-wrapper img { width: 100%; height: 100%; object-fit: cover; }
.cuisine-badge {
  position: absolute; top: 10px; left: 10px; /* 左上角 */
  background: rgba(246, 186, 107, 0.95); color: #fff;
  padding: 3px 8px; font-size: 12px; border-radius: 4px; font-weight: bold;
}

.content { padding: 12px; display: flex; flex-direction: column; flex: 1; }
.content h3 { margin: 0 0 8px 0; font-size: 16px; color: #333; }
.meta { font-size: 12px; color: #999; margin-bottom: 12px; }
.divider { margin: 0 5px; }

.tags { margin-top: auto; display: flex; gap: 5px; flex-wrap: wrap; }
.tags span {
  background: #fdfdfd; border: 1px solid #eee; color: #666;
  font-size: 11px; padding: 2px 6px; border-radius: 4px;
}

/* --- Modal Styles --- */
.modal-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.6); z-index: 1000;
  display: flex; justify-content: center; align-items: center;
  animation: fadeIn 0.2s;
}
.modal-content {
  background: #fff; width: 600px; max-width: 90%; max-height: 90vh;
  border-radius: 12px; overflow-y: auto; position: relative;
  box-shadow: 0 10px 30px rgba(0,0,0,0.2);
  animation: slideUp 0.3s;
}
.close-btn {
  position: absolute; top: 10px; right: 15px; font-size: 24px;
  background: none; color: #fff; z-index: 2; cursor: pointer;
}
.modal-header { position: relative; height: 200px; }
.modal-img { width: 100%; height: 100%; object-fit: cover; }
.modal-title-area {
  position: absolute; bottom: 0; left: 0; right: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.8), transparent);
  padding: 20px; color: #fff;
}
.modal-title-area h2 { margin: 0 0 10px 0; }
.modal-chips span {
  background: rgba(255,255,255,0.2); padding: 4px 10px;
  border-radius: 4px; font-size: 12px; margin-right: 10px;
}

.modal-body { padding: 25px; }
.section { margin-bottom: 25px; }
.section h4 {
  font-size: 16px; border-left: 4px solid #F6BA6B;
  padding-left: 10px; margin-bottom: 15px; color: #333;
}
.ingredients-list { display: flex; flex-wrap: wrap; gap: 10px; }
.ing-item {
  background: #FFF8E1; color: #d35400; padding: 5px 15px;
  border-radius: 20px; font-size: 14px;
}
.steps-list li { margin-bottom: 12px; line-height: 1.6; color: #555; display: flex; }
.step-num {
  background: #F6BA6B; color: #fff; width: 24px; height: 24px;
  border-radius: 50%; display: inline-flex; align-items: center;
  justify-content: center; margin-right: 10px; flex-shrink: 0; font-size: 12px;
}

@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
@keyframes slideUp { from { transform: translateY(20px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
</style>