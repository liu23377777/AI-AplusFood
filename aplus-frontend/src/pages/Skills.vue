<template>
  <div class="container">
    <div class="section-header"><h2>烹饪技巧</h2></div>

    <!-- 分类筛选 Chips -->
    <div class="category-bar">
      <span
          v-for="cat in categories"
          :key="cat"
          class="chip"
          :class="{active: currentCategory === cat}"
          @click="filterSkills(cat)"
      >
        {{ cat }}
      </span>
    </div>

    <!-- 技巧文章列表 (两列布局) -->
    <div class="skill-grid">
      <div v-for="skill in skills" :key="skill.id" class="skill-card">
        <div class="skill-icon">{{ skill.icon }}</div>
        <div class="skill-content">
          <h3>{{ skill.title }}</h3>
          <p class="summary">{{ skill.summary }}</p>
          <div class="meta">
            <span>阅读时间: {{ skill.readTime }}分钟</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="skills.length === 0" class="empty-state">
      该分类下暂无技巧数据
    </div>

    <!-- 推广链接 (新增) -->
    <div class="promotion-box">
      <a href="https://union-click.jd.com/jdc?e=618%7Cpc%7C&p=JF8BANkJK1olXDYDZBoCUBVIMzZNXhpXVhgcBgcNVxRDXnBTTkRHA1ocDgYYWhJDXClYWA8KBENeCW4UbSIUcXVWeDl3DXZaUh9fDAJAVhF4F1clWAYDV1lcCkMUA18LGlkTWwAAVVZdOHsXAF9DdVolXwYDV1ZYCkseBF8IHVwSXwcCV19fDksWM2gIEmtOCGgFVgtdWEgTA2sIGVIWbTYyV25aCEIDBR1JSU8TLzYyVW5eOHsVAm4MEmslg4iWIV4reD5kVTZ-Zi1CW3AFLIDTnFplaG8MHkolbTYy"
         target="_blank"
         rel="noopener noreferrer">
        还在为没有一把顺手的厨具而犯愁 ？点击此处精致厨具任你挑 ！
      </a>
    </div>

    <!-- 推荐视频 -->
    <div class="section-header video-header">
      <h2>推荐视频</h2>
    </div>

    <div class="video-grid">
      <div
          v-for="video in videos"
          :key="video.id"
          class="video-card"
          @click="confirmOpenVideo(video)"
      >
        <div class="video-cover">
          <img :src="video.coverImg" />
          <div class="play-btn">▶</div>
          <div class="duration">{{ video.duration }}</div>
        </div>
        <div class="video-info">
          <h4>{{ video.title }}</h4>
          <p>{{ video.description }}</p>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../services/api'

const categories = [
  '全部技巧',
  '刀工技巧',
  '火候掌握',
  '调味秘诀',
  '食材处理',
  '烹饪方法'
]

const currentCategory = ref('全部技巧')
const skills = ref([])
const videos = ref([])

// 获取数据（技巧 + 视频联动）
const fetchData = async () => {
  const res = await api.get('/skills', {
    params: { category: currentCategory.value }
  })
  skills.value = res.data.skills
  videos.value = res.data.videos
}

// 分类切换
const filterSkills = (cat) => {
  currentCategory.value = cat
  fetchData()
}

// ⭐ 点击视频 → 弹窗确认 → 再跳转
const confirmOpenVideo = (video) => {
  const ok = window.confirm(
      `即将前往第三方视频平台：\n\n《${video.title}》\n\n是否继续？`
  )
  if (ok) {
    window.open(video.videoUrl, '_blank')
  }
}

onMounted(fetchData)
</script>

<style scoped>
/* 头部标题 */
.section-header {
  text-align: center;
  margin: 40px 0 20px;
  position: relative;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
}
.section-header h2 { font-size: 24px; color: #333; display: inline-block; font-weight: bold; }
.video-header { margin-top: 60px; text-align: left; border-left: 5px solid #F6BA6B; padding-left: 15px; border-bottom: none; }
.video-header h2 { font-size: 20px; }

/* 分类 Chips */
.category-bar { display: flex; justify-content: center; gap: 15px; margin-bottom: 30px; flex-wrap: wrap; }
.chip {
  padding: 6px 20px; border: 1px solid #ddd; border-radius: 20px;
  font-size: 14px; color: #666; cursor: pointer; transition: 0.3s;
  background: #fff;
}
.chip:hover { border-color: #F6BA6B; color: #F6BA6B; }
.chip.active { background: #F6BA6B; color: #fff; border-color: #F6BA6B; box-shadow: 0 4px 10px rgba(246, 186, 107, 0.3); }

/* 技巧卡片 Grid (2列) */
.skill-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 25px; }
.skill-card {
  border: 1px solid #eee; border-radius: 8px; padding: 20px;
  background: #fff; display: flex; gap: 20px;
  transition: transform 0.2s, box-shadow 0.2s;
}
.skill-card:hover { transform: translateY(-3px); box-shadow: 0 5px 15px rgba(0,0,0,0.05); border-color: #F6BA6B; }

.skill-icon {
  width: 60px; height: 60px; background: #FFF3E0; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  font-size: 28px; flex-shrink: 0; border: 1px solid #FFE0B2;
}
.skill-content { flex: 1; }
.skill-content h3 { margin: 0 0 8px 0; font-size: 16px; color: #333; font-weight: bold; }
.summary { font-size: 13px; color: #666; line-height: 1.6; margin-bottom: 10px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.meta { font-size: 12px; color: #999; background: #f9f9f9; display: inline-block; padding: 2px 8px; border-radius: 4px; }

/* 推广链接样式 (新增) */
.promotion-box {
  margin: 40px 0;
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFECB3 100%);
  border-radius: 12px;
  border: 2px solid #FFD54F;
}

.promotion-box a {
  display: inline-block;
  padding: 14px 28px;
  background: linear-gradient(135deg, #FF9800 0%, #F57C00 100%);
  color: white;
  text-decoration: none;
  border-radius: 8px;
  font-weight: bold;
  font-size: 16px;
  box-shadow: 0 4px 15px rgba(255, 152, 0, 0.3);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.promotion-box a:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(255, 152, 0, 0.4);
  background: linear-gradient(135deg, #F57C00 0%, #EF6C00 100%);
}

.promotion-box a:active {
  transform: translateY(0);
}

/* 视频 Grid (3列) */
.video-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 25px; }
.video-card { border: 1px solid #eee; border-radius: 8px; overflow: hidden; background: #fff; transition: 0.3s; }
.video-card:hover { box-shadow: 0 8px 20px rgba(0,0,0,0.08); }

.video-cover { height: 160px; position: relative; background: #000; display: flex; align-items: center; justify-content: center; cursor: pointer; }
.video-cover img { width: 100%; height: 100%; object-fit: cover; opacity: 0.8; transition: 0.3s; }
.video-card:hover .video-cover img { opacity: 0.6; }

.play-btn {
  position: absolute; width: 40px; height: 40px; background: rgba(255,255,255,0.9);
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
  font-size: 18px; color: #F6BA6B; box-shadow: 0 0 10px rgba(0,0,0,0.3);
  transition: 0.3s;
}
.video-card:hover .play-btn { transform: scale(1.1); background: #fff; }

.duration {
  position: absolute; bottom: 8px; right: 8px; background: rgba(0,0,0,0.7);
  color: #fff; padding: 2px 6px; border-radius: 4px; font-size: 11px;
}

.video-info { padding: 15px; }
.video-info h4 { margin: 0 0 8px 0; font-size: 15px; color: #333; }
.video-info p { margin: 0; font-size: 12px; color: #888; }

.empty-state { grid-column: 1 / -1; text-align: center; padding: 40px; color: #999; background: #f9f9f9; border-radius: 8px; }
</style>