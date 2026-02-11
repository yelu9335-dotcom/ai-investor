<template>
  <div class="login-page">
    <!-- 🖼️ 左侧：品牌视觉区 -->
    <div class="brand-section">
      <div class="bg-glow"></div>
      <div class="bg-grid"></div>
      
      <div class="brand-content">
        <div class="logo-wrapper">
           <n-icon size="48" color="#fff"><globe-outline /></n-icon>
        </div>
        <h1 class="brand-name">智投 AI</h1>
        <p class="brand-tagline">用科技预见价值，让投资更具智慧</p>
        
        <div class="feature-card">
          <div class="card-header">
            <span class="dot red"></span>
            <span class="dot yellow"></span>
            <span class="dot green"></span>
          </div>
          <div class="card-body">
            <div class="data-row">
              <span class="label">AI 预测准确率</span>
              <span class="value up">+12.5%</span>
            </div>
            <div class="data-row">
              <span class="label">今日推荐收益</span>
              <span class="value up">+3.2%</span>
            </div>
          </div>
        </div>
      </div>

      <p class="brand-footer">© 2026 AI Investor. All Rights Reserved.</p>
    </div>

    <!-- 📝 右侧：登录表单区 -->
    <div class="form-section">
      <div class="form-card">
        <div class="form-header">
          <h2>欢迎回来</h2>
          <p>登录您的智能投资账户</p>
        </div>

        <n-form ref="formRef" :model="formData" :rules="rules" size="large" :show-label="false">
          <n-form-item path="username">
            <n-input v-model:value="formData.username" placeholder="请输入账号或邮箱" class="custom-input">
              <template #prefix><n-icon size="18" color="#9ca3af"><person-outline /></n-icon></template>
            </n-input>
          </n-form-item>
          
          <n-form-item path="password">
            <n-input
              v-model:value="formData.password"
              type="password"
              show-password-on="click"
              placeholder="请输入登录密码"
              class="custom-input"
              @keyup.enter="handleLogin"
            >
              <template #prefix><n-icon size="18" color="#9ca3af"><lock-closed-outline /></n-icon></template>
            </n-input>
          </n-form-item>

          <div class="form-options">
            <n-checkbox v-model:checked="rememberMe">
              <span class="option-text">记住我</span>
            </n-checkbox>
            <a href="#" class="link-text">忘记密码？</a>
          </div>

          <button class="submit-btn" :disabled="loading" @click="handleLogin">
            <span v-if="loading" class="spinner"></span>
            <span>{{ loading ? '登录中...' : '立即登录' }}</span>
            <n-icon v-if="!loading" size="18"><arrow-forward-outline /></n-icon>
          </button>
        </n-form>

        <div class="form-footer">
          <span>还没有账户？</span>
          <router-link to="/register" class="link-primary">立即免费注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { NForm, NFormItem, NInput, NCheckbox, NIcon, useMessage } from 'naive-ui'
import { PersonOutline, LockClosedOutline, GlobeOutline, ArrowForwardOutline } from '@vicons/ionicons5'
import { useUserStore } from '../../stores/user'
import request from '../../api/request'

const router = useRouter()
const userStore = useUserStore()
const message = useMessage()
const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const formData = ref({ username: '', password: '' })
const rules = {
  username: { required: true, message: '请输入账号', trigger: ['blur', 'input'] },
  password: { required: true, message: '请输入密码', trigger: ['blur', 'input'] }
}

const handleLogin = async () => {
  try { await formRef.value?.validate() } catch (e) { return }
  loading.value = true
  try {
    const res = await request.post('/login', formData.value)
    userStore.setToken(res.data)
    localStorage.removeItem('chat_session_v2')
    await userStore.fetchUserInfo()
    message.success('登录成功，欢迎回来')
    router.push('/')
  } catch (error) {
    message.error(error.message || '账号或密码错误')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ========== 页面容器 ========== */
.login-page {
  display: flex;
  min-height: 100vh;
  width: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* ========== 左侧品牌区 ========== */
.brand-section {
  flex: 0 0 55%;
  position: relative;
  background: #111827;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 60px;
  overflow: hidden;
}

.bg-glow {
  position: absolute;
  inset: 0;
  background: 
    radial-gradient(circle at 10% 20%, rgba(249, 115, 22, 0.4) 0%, transparent 40%),
    radial-gradient(circle at 90% 80%, rgba(251, 146, 60, 0.3) 0%, transparent 40%);
  filter: blur(60px);
}

.bg-grid {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 50px 50px;
}

.brand-content {
  position: relative;
  z-index: 10;
  text-align: center;
  color: white;
}

.logo-wrapper {
  width: 90px;
  height: 90px;
  background: linear-gradient(135deg, #f97316, #ea580c);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 30px;
  box-shadow: 0 20px 40px rgba(249, 115, 22, 0.4);
}

.brand-name {
  font-size: 56px;
  font-weight: 800;
  letter-spacing: 2px;
  margin-bottom: 16px;
}

.brand-tagline {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 50px;
}

/* 数据卡片 */
.feature-card {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  width: 300px;
  overflow: hidden;
  backdrop-filter: blur(10px);
}

.card-header {
  padding: 12px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  gap: 6px;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
.dot.red { background: #ef4444; }
.dot.yellow { background: #eab308; }
.dot.green { background: #22c55e; }

.card-body {
  padding: 20px;
}

.data-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}

.data-row .label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.data-row .value {
  font-size: 18px;
  font-weight: 700;
  font-family: 'SF Mono', 'Consolas', monospace;
}

.data-row .value.up {
  color: #22c55e;
}

.brand-footer {
  position: absolute;
  bottom: 30px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.4);
}

/* ========== 右侧表单区 ========== */
.form-section {
  flex: 0 0 45%;
  background: #f8fafc;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
}

.form-card {
  width: 100%;
  max-width: 400px;
  background: white;
  border-radius: 20px;
  padding: 50px 40px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
}

.form-header {
  margin-bottom: 40px;
}

.form-header h2 {
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
}

.form-header p {
  font-size: 15px;
  color: #64748b;
}

/* ========== 输入框样式 ========== */
.custom-input :deep(.n-input) {
  height: 52px !important;
  background: #f1f5f9 !important;
  border: 2px solid transparent !important;
  border-radius: 12px !important;
  font-size: 15px !important;
  transition: all 0.2s ease !important;
}

.custom-input :deep(.n-input:hover) {
  background: #e2e8f0 !important;
}

.custom-input :deep(.n-input--focus) {
  background: white !important;
  border-color: #f97316 !important;
  box-shadow: 0 0 0 4px rgba(249, 115, 22, 0.1) !important;
}

.custom-input :deep(.n-input__placeholder) {
  color: #94a3b8 !important;
}

.custom-input :deep(.n-input__input-el) {
  color: #1e293b !important;
  font-weight: 500 !important;
}

/* ========== 选项区 ========== */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 20px 0 30px;
}

.option-text {
  font-size: 14px;
  color: #64748b;
}

.link-text {
  font-size: 14px;
  color: #f97316;
  text-decoration: none;
  font-weight: 600;
}

.link-text:hover {
  text-decoration: underline;
}

/* ========== 提交按钮 ========== */
.submit-btn {
  width: 100%;
  height: 52px;
  background: linear-gradient(135deg, #f97316, #ea580c);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 8px 20px rgba(249, 115, 22, 0.35);
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(249, 115, 22, 0.45);
}

.submit-btn:active {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* ========== 底部区域 ========== */
.form-footer {
  margin-top: 35px;
  text-align: center;
  font-size: 14px;
  color: #64748b;
}

.link-primary {
  color: #f97316;
  font-weight: 700;
  text-decoration: none;
  margin-left: 6px;
}

.link-primary:hover {
  text-decoration: underline;
}

/* ========== 加载动画 ========== */
.spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ========== 响应式适配 ========== */
@media (max-width: 1024px) {
  .login-page {
    flex-direction: column;
  }
  
  .brand-section {
    flex: 0 0 auto;
    min-height: 300px;
    padding: 40px 20px;
  }
  
  .brand-name {
    font-size: 36px;
  }
  
  .brand-tagline, .feature-card {
    display: none;
  }
  
  .form-section {
    flex: 1;
    padding: 30px 20px;
  }
  
  .form-card {
    padding: 30px 24px;
    box-shadow: none;
    background: transparent;
  }
}
</style>
