<template>
  <div class="home">
    <div class="hero">
      <h1>AI 智能助手平台</h1>
      <p class="subtitle">选择你想要使用的 AI 助手</p>
    </div>

    <div class="app-cards">
      <div class="card" @click="goTo('/love-app')">
        <div class="card-icon">💕</div>
        <div class="card-body">
          <h2>AI 恋爱大师</h2>
          <p>专业的恋爱咨询 AI 助手，帮你解决恋爱中的各种问题。</p>
          <span class="card-tag">实时对话</span>
        </div>
      </div>

      <div class="card" @click="goTo('/manus')">
        <div class="card-icon">🤖</div>
        <div class="card-body">
          <h2>AI 超级智能体</h2>
          <p>强大的 AI 智能体，通过自主思考帮你完成复杂任务。</p>
          <span class="card-tag">实时对话</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()

function goTo(path) {
  router.push(path)
}
</script>

<style scoped>
.home {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 40px 20px;
}

.hero {
  text-align: center;
  margin-bottom: 48px;
}

.hero h1 {
  font-size: 36px;
  color: #1a1a1a;
  margin-bottom: 12px;
}

.subtitle {
  font-size: 16px;
  color: #888;
}

.app-cards {
  display: flex;
  gap: 32px;
  flex-wrap: wrap;
  justify-content: center;
}

.card {
  width: 340px;
  padding: 32px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.12);
}

.card-icon {
  font-size: 56px;
  margin-bottom: 20px;
}

.card-body h2 {
  font-size: 22px;
  color: #1a1a1a;
  margin-bottom: 10px;
}

.card-body p {
  font-size: 14px;
  color: #666;
  line-height: 1.7;
  margin-bottom: 16px;
}

.card-tag {
  display: inline-block;
  padding: 4px 12px;
  background: #e8f4fd;
  color: #1976d2;
  border-radius: 20px;
  font-size: 12px;
}
</style>
