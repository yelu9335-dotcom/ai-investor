<template>
  <div class="register-page">
    <!-- 🖼️ 左侧：品牌视觉区 -->
    <div class="brand-section">
      <div class="bg-glow"></div>
      <div class="bg-grid"></div>
      
      <div class="brand-content">
        <div class="logo-wrapper">
           <n-icon size="48" color="#fff"><rocket-outline /></n-icon>
        </div>
        <h1 class="brand-name">加入智投</h1>
        <p class="brand-tagline">与 2,000+ 量化交易员一起，开启 AI 投资之旅</p>
        
        <div class="feature-list">
          <div class="feature-item">
            <n-icon size="20" color="#22c55e"><checkmark-circle /></n-icon>
            <span>实时行情毫秒级推送</span>
          </div>
          <div class="feature-item">
            <n-icon size="20" color="#22c55e"><checkmark-circle /></n-icon>
            <span>RAG 增强大模型分析</span>
          </div>
          <div class="feature-item">
            <n-icon size="20" color="#22c55e"><checkmark-circle /></n-icon>
            <span>银行级数据安全加密</span>
          </div>
        </div>
      </div>

      <p class="brand-footer">全站采用 SSL/TLS 加密技术，保障您的数据安全</p>
    </div>

    <!-- 📝 右侧：注册表单区 -->
    <div class="form-section">
      <div class="form-card">
        <div class="form-header">
          <h2>创建账户</h2>
          <p>填写信息，30 秒开启智能投资</p>
        </div>

        <n-form ref="formRef" :model="formData" :rules="rules" size="large" :show-label="false">
          <n-form-item path="username">
            <n-input v-model:value="formData.username" placeholder="设置用户名" class="custom-input">
              <template #prefix><n-icon size="18" color="#9ca3af"><person-outline /></n-icon></template>
            </n-input>
          </n-form-item>
          
          <div class="input-row">
            <n-form-item path="phone" class="input-col">
              <n-input v-model:value="formData.phone" placeholder="手机号码" class="custom-input">
                <template #prefix><n-icon size="18" color="#9ca3af"><call-outline /></n-icon></template>
              </n-input>
            </n-form-item>
            <n-form-item path="email" class="input-col">
              <n-input v-model:value="formData.email" placeholder="电子邮箱" class="custom-input">
                <template #prefix><n-icon size="18" color="#9ca3af"><mail-outline /></n-icon></template>
              </n-input>
            </n-form-item>
          </div>
          
          <div class="input-row">
            <n-form-item path="password" class="input-col">
              <n-input v-model:value="formData.password" type="password" show-password-on="click" placeholder="设置密码" class="custom-input">
                <template #prefix><n-icon size="18" color="#9ca3af"><lock-closed-outline /></n-icon></template>
              </n-input>
            </n-form-item>
            <n-form-item path="confirmPassword" class="input-col">
              <n-input v-model:value="formData.confirmPassword" type="password" show-password-on="click" placeholder="确认密码" class="custom-input">
                <template #prefix><n-icon size="18" color="#9ca3af"><shield-checkmark-outline /></n-icon></template>
              </n-input>
            </n-form-item>
          </div>

          <div class="agreement-box">
            <n-checkbox>
              <span class="agreement-text">我已阅读并同意 <a href="#">服务条款</a> 和 <a href="#">隐私政策</a></span>
            </n-checkbox>
          </div>

          <button class="submit-btn" :disabled="loading" @click="handleRegister">
            <span v-if="loading" class="spinner"></span>
            <span>{{ loading ? '创建中...' : '立即注册' }}</span>
            <n-icon v-if="!loading" size="18"><arrow-forward-outline /></n-icon>
          </button>
        </n-form>

        <div class="form-footer">
          <span>已有账户？</span>
          <router-link to="/login" class="link-primary">直接登录</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { NForm, NFormItem, NInput, NCheckbox, NIcon, useMessage } from 'naive-ui'
import { 
  PersonOutline, LockClosedOutline, RocketOutline, CheckmarkCircle,
  CallOutline, MailOutline, ShieldCheckmarkOutline, ArrowForwardOutline 
} from '@vicons/ionicons5'
import request from '../../api/request'

const router = useRouter()
const message = useMessage()
const formRef = ref(null)
const loading = ref(false)

const formData = ref({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: ''
})

const validatePasswordSame = (rule, value) => value === formData.value.password

const rules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' },
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: ['input', 'blur'] },
    { validator: validatePasswordSame, message: '两次密码不一致', trigger: ['blur', 'password-input'] }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式错误', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式错误', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  try { await formRef.value?.validate() } catch (e) { return }
  loading.value = true
  try {
    await request.post('/register', formData.value)
    message.success('注册成功，正在跳转登录...')
    setTimeout(() => router.push('/login'), 1500)
  } catch (error) {
    message.error(error.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ========== 页面容器 ========== */
.register-page {
  display: flex;
  min-height: 100vh;
  width: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* ========== 左侧品牌区 ========== */
.brand-section {
  flex: 0 0 50%;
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
    radial-gradient(circle at 80% 20%, rgba(249, 115, 22, 0.4) 0%, transparent 40%),
    radial-gradient(circle at 20% 80%, rgba(251, 146, 60, 0.3) 0%, transparent 40%);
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
  font-size: 48px;
  font-weight: 800;
  letter-spacing: 2px;
  margin-bottom: 16px;
}

.brand-tagline {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 50px;
  max-width: 360px;
}

/* 功能列表 */
.feature-list {
  text-align: left;
  display: inline-block;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
}

.brand-footer {
  position: absolute;
  bottom: 30px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.4);
}

/* ========== 右侧表单区 ========== */
.form-section {
  flex: 0 0 50%;
  background: #f8fafc;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
}

.form-card {
  width: 100%;
  max-width: 480px;
  background: white;
  border-radius: 20px;
  padding: 45px 40px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
}

.form-header {
  margin-bottom: 35px;
}

.form-header h2 {
  font-size: 30px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
}

.form-header p {
  font-size: 15px;
  color: #64748b;
}

/* ========== 输入框样式 ========== */
.input-row {
  display: flex;
  gap: 16px;
}

.input-col {
  flex: 1;
}

.custom-input :deep(.n-input) {
  height: 50px !important;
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

/* ========== 协议区 ========== */
.agreement-box {
  margin: 20px 0 25px;
}

.agreement-text {
  font-size: 13px;
  color: #64748b;
}

.agreement-text a {
  color: #f97316;
  text-decoration: none;
}

.agreement-text a:hover {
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
  margin-top: 30px;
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
  .register-page {
    flex-direction: column;
  }
  
  .brand-section {
    flex: 0 0 auto;
    min-height: 280px;
    padding: 40px 20px;
  }
  
  .brand-name {
    font-size: 32px;
  }
  
  .brand-tagline, .feature-list {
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
  
  .input-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
