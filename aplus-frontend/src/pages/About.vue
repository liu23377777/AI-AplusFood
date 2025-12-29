<template>
  <div class="container about">

    <!-- 页面标题 -->
    <div class="section-header">
      <h2>关于我们</h2>
      <p class="subtitle">A+ 美食推荐系统</p>
    </div>

    <!-- 项目介绍 -->
    <div class="about-panel">
      <div class="about-left">
        <h3>项目简介</h3>
        <p>
          A+ 美食推荐系统致力于利用人工智能技术，
          帮助用户解决日常生活中“今天吃什么”的选择难题。
        </p>
        <p>
          系统结合用户偏好、饮食习惯与推荐算法，
          提供个性化、美味且健康的饮食推荐方案。
        </p>

        <div class="stats">
          <div class="stat-item">
            <strong>50,000+</strong>
            <span>推荐次数</span>
          </div>
          <div class="stat-item">
            <strong>1,200+</strong>
            <span>菜品数据</span>
          </div>
          <div class="stat-item">
            <strong>95%</strong>
            <span>满意度</span>
          </div>
        </div>
      </div>

      <div class="about-right">
        <img :src="aboutImg" alt="关于我们主图" />
      </div>
    </div>

    <!-- 项目团队 -->
    <div class="section-header small">
      <h3>项目团队</h3>
    </div>

    <div class="team-grid">
      <div class="team-card" v-for="member in team" :key="member.name">
        <img class="avatar" :src="member.avatar" alt="avatar" />
        <h4>{{ member.name }}</h4>
        <p>{{ member.role }}</p>
      </div>
    </div>

    <!-- 项目特色 -->
    <div class="section-header small">
      <h3>项目特色</h3>
    </div>

    <div class="feature-grid">
      <div class="feature-card">
        <h4>🤖 AI 智能推荐</h4>
        <p>基于用户偏好和行为数据，实现精准美食推荐。</p>
      </div>
      <div class="feature-card">
        <h4>📊 数据驱动分析</h4>
        <p>通过数据统计与分析，持续优化推荐效果。</p>
      </div>
      <div class="feature-card">
        <h4>🎯 个性化体验</h4>
        <p>根据不同用户需求，提供定制化饮食方案。</p>
      </div>
      <div class="feature-card">
        <h4>🍽 实际应用价值</h4>
        <p>适用于日常饮食决策与健康管理场景。</p>
      </div>
    </div>

  </div>
</template>

<script setup>
// 右侧主图
import aboutImg from '@/img/A+.png'

// 团队头像
import avatarMls from '@/img/team/wkn.png'
import avatarLjq from '@/img/team/lhz.webp'
import avatarZk from '@/img/team/zy.png'
import avatarLzx from '@/img/team/lzl.png'
import avatarCzw from '@/img/team/lzr.png'
import avatarLxn from '@/img/team/lyp.png'

const team = [
  { name: '吴卡诺', role: '项目负责人', avatar: avatarMls },
  { name: '李豪泽', role: '后端开发', avatar: avatarLjq },
  { name: '赵耀', role: '前端开发', avatar: avatarZk },
  { name: '刘泽梁', role: '算法与数据分析', avatar: avatarLzx },
  { name: '陆泽榕', role: '系统测试', avatar: avatarCzw },
  { name: '刘屹鹏', role: '文档与答辩', avatar: avatarLxn }
]
</script>

<style scoped>
.about {
  padding-bottom: 60px;
}

/* 标题 */
.section-header {
  text-align: center;
  margin: 40px 0 30px;
}
.section-header h2 {
  font-size: 26px;
  font-weight: bold;
}
.subtitle {
  font-size: 14px;
  color: #888;
}
.section-header.small h3 {
  font-size: 20px;
  text-align: left;
  border-left: 4px solid #F6BA6B;
  padding-left: 12px;
}

/* 项目介绍 */
.about-panel {
  display: flex;
  gap: 40px;
  background: #fff;
  border-radius: 10px;
  padding: 30px;
  border: 1px solid #eee;
}
.about-left {
  flex: 1;
}
.about-left h3 {
  margin-bottom: 15px;
}
.about-left p {
  line-height: 1.8;
  color: #555;
  margin-bottom: 10px;
}
.stats {
  display: flex;
  gap: 30px;
  margin-top: 20px;
}
.stat-item strong {
  display: block;
  font-size: 22px;
  color: #F6BA6B;
}
.stat-item span {
  font-size: 13px;
  color: #888;
}
.about-right img {
  width: 35%;
  margin-left: auto;
  border-radius: 8px;
}

/* 团队 */
.team-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 25px;
}
.team-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  padding: 25px;
  text-align: center;
}
.avatar {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 10px;
  border: 2px solid #F6BA6B;
}
.team-card h4 {
  margin: 6px 0 4px;
}
.team-card p {
  font-size: 13px;
  color: #777;
}

/* 项目特色 */
.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 25px;
}
.feature-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  padding: 25px;
}
.feature-card h4 {
  margin-bottom: 8px;
}
.feature-card p {
  font-size: 14px;
  color: #666;
}
</style>
