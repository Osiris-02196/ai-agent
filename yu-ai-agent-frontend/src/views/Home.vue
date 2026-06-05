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
  position: relative;
  background-color: #0a0e27;
  background-image:
    radial-gradient(1px 1px at 10% 15%, rgba(255,255,255,0.8), transparent),
    radial-gradient(1.5px 1.5px at 22% 30%, rgba(255,255,255,0.6), transparent),
    radial-gradient(1px 1px at 35% 8%, rgba(255,255,255,0.7), transparent),
    radial-gradient(2px 2px at 45% 55%, rgba(255,255,255,0.9), transparent),
    radial-gradient(1px 1px at 52% 72%, rgba(255,255,255,0.5), transparent),
    radial-gradient(1.5px 1.5px at 60% 25%, rgba(255,255,255,0.7), transparent),
    radial-gradient(1px 1px at 70% 80%, rgba(255,255,255,0.6), transparent),
    radial-gradient(2px 2px at 78% 40%, rgba(255,255,255,0.8), transparent),
    radial-gradient(1px 1px at 85% 12%, rgba(255,255,255,0.5), transparent),
    radial-gradient(1.5px 1.5px at 92% 60%, rgba(255,255,255,0.7), transparent),
    radial-gradient(2.5px 2.5px at 50% 35%, rgba(255,255,255,1), transparent),
    radial-gradient(2px 2px at 15% 65%, rgba(255,255,255,0.8), transparent),
    radial-gradient(1.5px 1.5px at 40% 90%, rgba(255,255,255,0.5), transparent),
    radial-gradient(1px 1px at 65% 5%, rgba(255,255,255,0.6), transparent),
    radial-gradient(2px 2px at 25% 45%, rgba(255,255,255,0.7), transparent),
    radial-gradient(1px 1px at 75% 55%, rgba(255,255,255,0.4), transparent),
    linear-gradient(180deg, #0a0e27 0%, #12103a 40%, #0d1b3e 70%, #080e20 100%);
}

.hero {
  text-align: center;
  margin-bottom: 48px;
}

.hero h1 {
  font-size: 36px;
  color: #e0e0f0;
  margin-bottom: 12px;
  text-shadow: 0 0 40px rgba(255, 255, 255, 0.08);
}

.subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.45);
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
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  backdrop-filter: blur(12px);
}

.card:hover {
  transform: translateY(-6px);
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.18);
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.3);
}

.card-icon {
  font-size: 56px;
  margin-bottom: 20px;
}

.card-body h2 {
  font-size: 22px;
  color: #e0e0f0;
  margin-bottom: 10px;
}

.card-body p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  line-height: 1.7;
  margin-bottom: 16px;
}

.card-tag {
  display: inline-block;
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  font-size: 12px;
}
</style>
