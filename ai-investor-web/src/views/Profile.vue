<template>
  <div class="space-y-6 animate-fade-in py-4">
    <!-- 顶部概览卡片 -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      
      <!-- 1. 左侧：核心名片 -->
      <n-card :bordered="false" class="premium-card flex flex-col items-center pt-10">
        <div class="relative group mx-auto w-32 h-32 mb-6">
          <n-avatar
            round
            :size="128"
            :src="userStore.userInfo?.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${userStore.userInfo?.username || 'default'}`"
            class="ring-4 ring-amber-500/10 shadow-2xl cursor-pointer hover:scale-105 transition-all duration-500"
            @click="triggerFileInput"
          />
          <div 
            class="absolute inset-0 rounded-full bg-black/40 flex flex-col items-center justify-center opacity-0 group-hover:opacity-100 transition-all duration-300 cursor-pointer backdrop-blur-sm"
            @click="triggerFileInput"
          >
            <n-icon size="28" color="white"><CameraOutline /></n-icon>
            <span class="text-[10px] text-white font-bold mt-1 uppercase tracking-widest">更换头像</span>
          </div>
          <input 
            ref="fileInputRef"
            type="file" 
            accept="image/*" 
            class="hidden"
            @change="handleFileChange"
          />
        </div>

        <div class="text-center mb-8">
          <h2 class="text-2xl font-black text-slate-800 tracking-tight">{{ userStore.userInfo?.username }}</h2>
          <p class="text-slate-400 font-medium mt-1">{{ userStore.userInfo?.email || '未绑定电子邮箱' }}</p>
        </div>

        <div class="w-full space-y-4 px-2">
          <div class="flex items-center justify-between p-3 rounded-2xl bg-slate-50 border border-slate-100/50">
            <div class="flex items-center gap-3">
              <div class="w-8 h-8 rounded-lg bg-emerald-100 text-emerald-600 flex items-center justify-center">
                <n-icon><ShieldCheckmarkOutline /></n-icon>
              </div>
              <span class="text-sm font-bold text-slate-500">账户状态</span>
            </div>
            <n-tag :type="userStore.userInfo?.status === 'NORMAL' ? 'success' : 'error'" round size="small" secondary>
              {{ userStore.userInfo?.status === 'NORMAL' ? '运行良好' : '异常限制' }}
            </n-tag>
          </div>

          <div class="flex items-center justify-between p-3 rounded-2xl bg-slate-50 border border-slate-100/50">
            <div class="flex items-center gap-3">
              <div class="w-8 h-8 rounded-lg bg-amber-100 text-amber-600 flex items-center justify-center">
                <n-icon><WalletOutline /></n-icon>
              </div>
              <span class="text-sm font-bold text-slate-500">账户余额</span>
            </div>
            <span class="font-black text-slate-800 tabular-nums">¥{{ (userStore.userInfo?.balance || 0).toLocaleString('zh-CN', {minimumFractionDigits: 2}) }}</span>
          </div>

          <div class="flex items-center justify-between p-3 rounded-2xl bg-slate-50 border border-slate-100/50">
            <div class="flex items-center gap-3">
              <div class="w-8 h-8 rounded-lg bg-indigo-100 text-indigo-600 flex items-center justify-center">
                <n-icon><BarChartOutline /></n-icon>
              </div>
              <span class="text-sm font-bold text-slate-500">累计收益率</span>
            </div>
            <span class="font-black" :class="Number(userStore.userInfo?.profitRate || 0) >= 0 ? 'text-rose-500' : 'text-emerald-500'">
              {{ Number(userStore.userInfo?.profitRate || 0).toFixed(2) }}%
            </span>
          </div>
        </div>
      </n-card>

      <!-- 2. 右侧：设置区域 -->
      <div class="lg:col-span-2 space-y-6">
        <!-- 修改资料 -->
        <n-card :bordered="false" title="资料设置" class="premium-card">
          <template #header-extra>
            <n-icon size="20" class="text-slate-300"><mail-outline /></n-icon>
          </template>
          <div class="py-2">
            <p class="text-xs font-bold text-slate-400 mb-2 uppercase tracking-widest">电子邮箱 (用于接收交易通知)</p>
            <div class="flex gap-3">
              <n-input 
                v-model:value="profileForm.email" 
                placeholder="example@investor.com" 
                size="large"
                clearable
                class="flex-1 rounded-xl"
              >
                <template #prefix>
                   <n-icon><MailOutline /></n-icon>
                </template>
              </n-input>
              <n-button 
                type="primary" 
                size="large"
                @click="handleUpdateProfile" 
                :loading="updatingProfile"
                round
                class="px-8 shadow-md"
              >
                <template #icon><n-icon><SaveOutline /></n-icon></template>
                保存修改
              </n-button>
            </div>
          </div>
        </n-card>

        <!-- 修改密码 -->
        <n-card :bordered="false" title="安全认证" class="premium-card">
          <template #header-extra>
            <n-icon size="20" class="text-slate-300"><key-outline /></n-icon>
          </template>
          
          <n-form 
            ref="formRef" 
            :model="formData" 
            :rules="rules" 
            label-placement="top"
            class="mt-2"
          >
            <div class="grid grid-cols-1 md:grid-cols-2 gap-x-6">
              <n-form-item label="当前登录密码" path="oldPassword">
                <n-input 
                  v-model:value="formData.oldPassword" 
                  type="password"
                  placeholder="请输入旧密码验证身份"
                  show-password-on="mousedown"
                  size="large"
                />
              </n-form-item>
              
              <div class="hidden md:block"></div> <!-- 占位 -->

              <n-form-item label="设置新密码" path="newPassword">
                <n-input 
                  v-model:value="formData.newPassword" 
                  type="password"
                  placeholder="请输入新密码"
                  show-password-on="mousedown"
                  size="large"
                />
              </n-form-item>
              
              <n-form-item label="确认新密码" path="confirmPassword">
                <n-input 
                  v-model:value="formData.confirmPassword" 
                  type="password"
                  placeholder="请再次确认新密码"
                  show-password-on="mousedown"
                  size="large"
                />
              </n-form-item>
            </div>
            
            <div class="mt-4 flex justify-end">
              <n-button 
                type="primary"
                size="large"
                @click="handleSubmit"
                :loading="loading"
                round
                class="px-10 shadow-lg"
              >
                <template #icon><n-icon><KeyOutline /></n-icon></template>
                立即重置密码
              </n-button>
            </div>
          </n-form>
        </n-card>

        <!-- 角色显示 (只读装饰) -->
        <div class="flex items-center gap-4 p-4 rounded-3xl bg-slate-900 text-white shadow-xl overflow-hidden relative">
          <div class="absolute right-[-20px] top-[-20px] opacity-10">
            <n-icon size="120"><PersonCircleOutline /></n-icon>
          </div>
          <div class="w-12 h-12 rounded-2xl bg-white/10 flex items-center justify-center flex-shrink-0">
             <n-icon size="24"><ShieldCheckmarkOutline /></n-icon>
          </div>
          <div>
            <div class="text-[10px] font-black uppercase tracking-[0.2em] opacity-50">当前赋权角色</div>
            <div class="text-lg font-black tracking-tight">
              {{ userStore.userInfo?.role === 'ADMIN' ? '首席系统管理员 (ADMIN)' : '标准证券交易员 (USER)' }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { 
  useMessage, NForm, NFormItem, NInput, NAvatar, NIcon, 
  NCard, NTag, NButton, NInputNumber 
} from 'naive-ui'
import { 
  CameraOutline, SaveOutline, KeyOutline, MailOutline, 
  ShieldCheckmarkOutline, WalletOutline, BarChartOutline,
  PersonCircleOutline
} from '@vicons/ionicons5'
import { useUserStore } from '../stores/user'
import { updatePassword, uploadAvatar, updateProfile } from '../api/user'

const message = useMessage()
const userStore = useUserStore()

const formRef = ref(null)
const fileInputRef = ref(null)
const loading = ref(false)
const updatingProfile = ref(false)

// 资料表单
const profileForm = ref({
  email: ''
})

const formData = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

onMounted(() => {
  if (userStore.userInfo?.email) {
    profileForm.value.email = userStore.userInfo.email
  }
})

const triggerFileInput = () => {
  fileInputRef.value?.click()
}

// 处理文件上传
const handleFileChange = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return

  if (!file.type.startsWith('image/')) {
    message.error('请选择图片文件')
    return
  }
  if (file.size > 2 * 1024 * 1024) {
    message.error('图片大小不能超过 2MB')
    return
  }

  let loadingMsg = null
  try {
    // duration: 0 表示持续显示直到手动关闭
    loadingMsg = message.loading('正在同步云端头像...', { duration: 0 })
    
    // 模拟一下上传过程（如果是真实接口通常很快）
    const uploadRes = await uploadAvatar(file)
    const ossUrl = uploadRes.data

    await updateProfile({ avatar: ossUrl })
    await userStore.fetchUserInfo()
    
    loadingMsg.destroy()
    message.success('头像同步完成')
  } catch (error) {
    loadingMsg?.destroy()
    message.error(error.message || '上传异常')
  } finally {
    e.target.value = ''
  }
}

// 更新资料
const handleUpdateProfile = async () => {
  if (!profileForm.value.email) return message.warning('请输入邮箱')
  
  updatingProfile.value = true
  try {
    await updateProfile({ email: profileForm.value.email })
    await userStore.fetchUserInfo()
    message.success('电子邮箱已更新')
  } catch (error) {
    message.error(error.message || '更新失败')
  } finally {
    updatingProfile.value = false
  }
}

const validatePasswordSame = (rule, value) => {
  if (value !== formData.value.newPassword) {
    return new Error('两次输入的密码不一致')
  }
  return true
}

const rules = {
  oldPassword: { required: true, message: '必须输入旧密码以验证身份', trigger: 'blur' },
  newPassword: { 
    required: true, 
    min: 6,
    message: '新密码长度至少为 6 位', 
    trigger: 'blur' 
  },
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validatePasswordSame, trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
  } catch (error) {
    return
  }
  
  loading.value = true
  try {
    await updatePassword({
      oldPassword: formData.value.oldPassword,
      newPassword: formData.value.newPassword,
      confirmPassword: formData.value.confirmPassword
    })
    message.success('安全密码修改成功，请妥善保管')
    formData.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (error) {
    message.error(error.message || '身份验证失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.premium-card {
  border-radius: 1.5rem;
  background: white;
  border: 1px solid #f1f5f9;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.02);
}

.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

:deep(.n-card-header__main) {
  font-weight: 800;
  color: #1e293b;
}

:deep(.n-input) {
  border-radius: 0.75rem;
  background-color: #f8fafc;
}
</style>
