<template>
  <div class="container">
    <div class="section-header"><h2>菜谱大全</h2></div>

    <!-- 筛选工具栏 -->
    <div class="filter-bar">
      <!-- 菜系 -->
      <div class="filter-group">
        <label>菜系</label>
        <select v-model="filters.cuisine" @change="fetchRecipes">
          <option>全部菜系</option>
          <option>鲁菜</option><option>川菜</option><option>粤菜</option>
          <option>苏菜</option><option>闽菜</option><option>浙菜</option>
          <option>湘菜</option><option>徽菜</option>
        </select>
      </div>

      <!-- 烹饪时间 -->
      <div class="filter-group">
        <label>烹饪时间</label>
        <select v-model="filters.time" @change="fetchRecipes">
          <option>全部时间</option>
          <option>5分钟内</option>
          <option>5-10分钟</option>
          <option>10-20分钟</option>
          <option>20-40分钟</option>
          <option>40分钟以上</option>
        </select>
      </div>

      <!-- 难度 -->
      <div class="filter-group">
        <label>难度</label>
        <select v-model="filters.difficulty" @change="fetchRecipes">
          <option>全部难度</option>
          <option>⭐ (1星)</option>
          <option>⭐⭐ (2星)</option>
          <option>⭐⭐⭐ (3星)</option>
          <option>⭐⭐⭐⭐ (4星)</option>
          <option>⭐⭐⭐⭐⭐ (5星)</option>
        </select>
      </div>

      <!-- 搜索框 -->
      <div class="search-group">
        <input
            type="text"
            class="search-input"
            v-model="filters.keyword"
            placeholder="搜索菜谱名..."
            @keydown.enter="fetchRecipes"
        />
        <button class="search-btn" @click="fetchRecipes">🔍</button>
      </div>
    </div>

    <!-- 菜品列表 (固定一行3个) -->
    <!-- 增加一点顶部间距，因为删掉了筛选栏 -->
    <div class="recipe-grid-fixed" style="margin-top: 30px;">
      <RecipeCard v-for="r in recipes" :key="r.id" :recipe="r" />
    </div>

    <!-- 空状态 -->
    <div v-if="recipes.length === 0" style="text-align:center; padding: 60px; color:#999">
      暂无相关菜谱，请尝试调整筛选条件
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import api from '../services/api';
import RecipeCard from '../components/RecipeCard.vue';

const recipes = ref([]);

const filters = ref({
  cuisine: '全部菜系',
  time: '全部时间',
  difficulty: '全部难度',
  keyword: ''
});

const fetchRecipes = async () => {
  try {
    const params = {};
    if(filters.value.cuisine !== '全部菜系') params.cuisine = filters.value.cuisine;
    if(filters.value.time !== '全部时间') params.time = filters.value.time;
    if(filters.value.difficulty !== '全部难度') params.difficulty = filters.value.difficulty;
    if(filters.value.keyword) params.keyword = filters.value.keyword;

    const res = await api.get('/recipes', { params });
    recipes.value = res.data;
  } catch (e) {
    console.error("Failed to fetch recipes", e);
  }
};

onMounted(() => {
  fetchRecipes();
});
</script>

<style scoped>
.filter-bar {
  display: flex; gap: 20px; background: #fff; padding: 20px;
  border: 1px solid #eee; border-radius: 8px; align-items: flex-end;
  box-shadow: 0 2px 10px rgba(0,0,0,0.02);
}
.filter-group { display: flex; flex-direction: column; gap: 8px; }
.filter-group label { font-size: 13px; color: #555; font-weight: 600; }
.filter-group select {
  padding: 8px 12px; border: 1px solid #ddd; border-radius: 4px;
  min-width: 140px; font-size: 14px; color: #333; outline: none;
}
.filter-group select:focus { border-color: #F6BA6B; }

.search-group { flex: 1; display: flex; align-items: flex-end; }
.search-input {
  flex: 1; padding: 9px 12px; border: 1px solid #ddd; border-radius: 4px 0 0 4px;
  border-right: none; outline: none; height: 38px; font-size: 14px;
}
.search-input:focus { border-color: #F6BA6B; }
.search-btn {
  padding: 0 20px; height: 38px;
  background: #F6BA6B;
  border: 1px solid #F6BA6B;
  color: #fff;
  border-radius: 0 4px 4px 0;
}

/* 重点：强制一行3个 */
.recipe-grid-fixed {
  display: grid;
  grid-template-columns: repeat(3, 1fr); /* 固定3列 */
  gap: 30px;
}
</style>