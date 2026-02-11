<template>
  <div class="admin-container space-y-6 animate-fade-in p-2">
    <!-- 顶部标题 -->
    <div class="flex items-center justify-between mb-8">
      <div>
        <h1 class="text-3xl font-black text-slate-900 tracking-tight">管理中心</h1>
        <p class="text-slate-500 mt-1 font-medium">系统运行状态与核心业务管理</p>
      </div>
      <div class="flex gap-3">
        <n-tag type="primary" round secondary size="large">
          <template #icon><n-icon><person-outline /></n-icon></template>
          管理员模式
        </n-tag>
      </div>
    </div>

    <!-- 自定义高级 Tab 切换 -->
    <div class="flex gap-2 p-1 bg-slate-100 rounded-2xl w-fit mb-6 border border-slate-200">
      <button 
        v-for="tab in tabs" 
        :key="tab.value"
        @click="activeTab = tab.value"
        class="px-6 py-2.5 rounded-xl text-sm font-bold transition-all duration-300 flex items-center gap-2"
        :class="activeTab === tab.value 
          ? 'bg-white text-amber-600 shadow-sm' 
          : 'text-slate-500 hover:text-slate-800'"
      >
        <n-icon :component="tab.icon" />
        {{ tab.label }}
      </button>
    </div>

    <!-- 1. 用户管理 -->
    <div v-if="activeTab === 'users'" class="space-y-4">
      <n-card :bordered="false" class="premium-card">
        <div class="flex justify-between items-center mb-6">
          <h3 class="text-lg font-bold text-slate-800">账户体系管理</h3>
          <div class="flex gap-2">
            <n-button size="small" secondary @click="fetchUsers">刷新列表</n-button>
          </div>
        </div>
        <n-data-table
          :columns="userColumns"
          :data="users"
          :loading="loadingUsers"
          :pagination="{ pageSize: 12 }"
          class="admin-table"
        />
      </n-card>
    </div>

    <!-- 2. 股票管理 -->
    <div v-if="activeTab === 'stocks'" class="space-y-4">
      <n-card :bordered="false" class="premium-card">
        <div class="flex justify-between items-center mb-6">
          <h3 class="text-lg font-bold text-slate-800">证券池调控</h3>
          <n-button type="primary" size="medium" @click="showAddStock = true" round class="shadow-md">
            <template #icon><n-icon><add-outline /></n-icon></template>
            上架新股
          </n-button>
        </div>
        <n-data-table
          :columns="stockColumns"
          :data="stocks"
          :loading="loadingStocks"
          :pagination="{ pageSize: 12 }"
          class="admin-table"
        />
      </n-card>
    </div>

    <!-- 3. 公告发布 -->
    <div v-if="activeTab === 'notify'" class="flex justify-center py-8">
      <n-card :bordered="false" class="premium-card max-w-2xl w-full">
        <div class="flex flex-col items-center mb-8 text-center">
          <div class="w-16 h-16 bg-amber-100 text-amber-600 rounded-3xl flex items-center justify-center mb-4 shadow-inner">
            <n-icon size="32"><notifications-outline /></n-icon>
          </div>
          <h3 class="text-xl font-black text-slate-800">全员系统公告</h3>
          <p class="text-slate-400 text-sm mt-1">发布后所有活跃用户将在第一时间收到站内消息提醒</p>
        </div>

        <n-form :model="notifyForm" class="space-y-4">
          <n-form-item label="消息标题" label-placement="top">
            <n-input v-model:value="notifyForm.title" placeholder="如：系统维护通知 / 活动上线" size="large" />
          </n-form-item>
          <n-form-item label="业务类型" label-placement="top">
            <n-select 
              v-model:value="notifyForm.type" 
              :options="[
                {label: '系统通知', value: 'SYSTEM'},
                {label: '安全提醒', value: 'SECURITY'},
                {label: '活动公告', value: 'ACTIVITY'}
              ]" 
              size="large"
            />
          </n-form-item>
          <n-form-item label="正文内容" label-placement="top">
            <n-input 
              v-model:value="notifyForm.content" 
              type="textarea" 
              :rows="5" 
              placeholder="请输入详细的公告内容..." 
              size="large"
            />
          </n-form-item>
          <div class="pt-4">
            <n-button block type="primary" size="large" round icon-placement="right" @click="sendSystemNotify" :loading="sendingNotify">
              立即推送公告
              <template #icon><n-icon><paper-plane-outline /></n-icon></template>
            </n-button>
          </div>
        </n-form>
      </n-card>
    </div>

    <!-- 4. 知识库管理 -->
    <div v-if="activeTab === 'knowledge'" class="space-y-4">
      <n-card :bordered="false" class="premium-card">
        <div class="flex justify-between items-center mb-6">
          <h3 class="text-lg font-bold text-slate-800">AI 知识语料库</h3>
          <n-button type="primary" size="medium" @click="showAddKnowledge = true" round class="shadow-md">
            <template #icon><n-icon><add-outline /></n-icon></template>
            添加语料
          </n-button>
        </div>
        <n-data-table
          :columns="knowledgeColumns"
          :data="knowledgeList"
          :loading="loadingKnowledge"
          :pagination="{ pageSize: 12 }"
          class="admin-table"
        />
      </n-card>
    </div>

    <!-- 弹窗部分保持一致逻辑 -->
    <n-modal v-model:show="showAddStock" preset="card" title="新增股票规格" class="w-[500px] premium-modal">
       <n-form :model="stockForm" label-placement="top" class="mt-4">
        <n-form-item label="股票代码">
          <n-input v-model:value="stockForm.code" placeholder="6 位数字代码" />
        </n-form-item>
        <n-form-item label="股票名称">
          <n-input v-model:value="stockForm.name" placeholder="请输入简称" />
        </n-form-item>
        <n-form-item label="初始价格">
          <n-input-number v-model:value="stockForm.currentPrice" :min="0" :precision="2" class="w-full" />
        </n-form-item>
      </n-form>
      <template #action>
        <div class="flex justify-end gap-3">
          <n-button quaternary @click="showAddStock = false">放弃</n-button>
          <n-button type="primary" @click="addStock" round>确 认 上 架</n-button>
        </div>
      </template>
    </n-modal>

    <n-modal v-model:show="showAddKnowledge" preset="card" title="录入决策语料" class="w-[600px] premium-modal">
       <n-form :model="knowledgeForm" label-placement="top">
        <n-form-item label="核心命题">
          <n-input v-model:value="knowledgeForm.title" placeholder="如：如何理解量化交易中的回撤率" />
        </n-form-item>
        <n-form-item label="详细解析 (RAG 将检索此内容)">
          <n-input v-model:value="knowledgeForm.content" type="textarea" :rows="8" />
        </n-form-item>
      </n-form>
      <template #action>
        <div class="flex justify-end gap-3">
          <n-button quaternary @click="showAddKnowledge = false">取消</n-button>
          <n-button type="primary" @click="addKnowledge" round>投 喂 AI</n-button>
        </div>
      </template>
    </n-modal>

  </div>
</template>

<script setup>
import { ref, h, onMounted, watch } from 'vue'
import { 
  NCard, NDataTable, NButton, NIcon, NModal, NForm, NFormItem, 
  NInput, NInputNumber, NTag, NPopconfirm, useMessage, NSelect
} from 'naive-ui'
import { 
  AddOutline, TrashOutline, BanOutline, RefreshOutline, 
  PersonOutline, StatsChartOutline, BookOutline, NotificationsOutline,
  PaperPlaneOutline, ShieldCheckmarkOutline, CheckmarkCircleOutline
} from '@vicons/ionicons5'
import request from '../api/request'

const message = useMessage()
const activeTab = ref('users')

const tabs = [
  { label: '用户管辖', value: 'users', icon: PersonOutline },
  { label: '证券池', value: 'stocks', icon: StatsChartOutline },
  { label: '全员通告', value: 'notify', icon: NotificationsOutline },
  { label: '决策语料', value: 'knowledge', icon: BookOutline }
]

// 用户管理
const users = ref([])
const loadingUsers = ref(false)

const userColumns = [
  { title: 'UID', key: 'id', width: 60 },
  { title: '用户名', key: 'username', width: 120, render: r => h('span', { class: 'font-bold' }, r.username) },
  { title: '邮箱', key: 'email', minWidth: 150 },
  { title: '权限角色', key: 'role', width: 100, render: r => h(NTag, { type: r.role === 'ADMIN' ? 'warning' : 'primary', secondary: true, round: true, size: 'small' }, () => r.role) },
  { title: '当前状态', key: 'status', width: 100, render: r => h(NTag, { type: r.status === 'BANNED' ? 'error' : 'success', size: 'small', round: true }, () => r.status || 'NORMAL') },
  { 
    title: '行政指令', 
    key: 'actions',
    width: 140,
    render: r => h('div', { class: 'flex gap-2' }, [
      r.status === 'BANNED' 
        ? h(NPopconfirm, { onPositiveClick: () => unbanUser(r.id) }, {
            default: () => '确定要恢复该用户的访问权限吗？',
            trigger: () => h(NButton, { size: 'tiny', type: 'success', quaternary: true, circle: true }, { icon: () => h(NIcon, null, { default: () => h(CheckmarkCircleOutline) }) })
          })
        : h(NPopconfirm, { onPositiveClick: () => banUser(r.id) }, {
            default: () => '确定要封禁该用户吗？封禁后将无法登录。',
            trigger: () => h(NButton, { size: 'tiny', type: 'warning', quaternary: true, circle: true }, { icon: () => h(NIcon, null, { default: () => h(BanOutline) }) })
          }),
      h(NPopconfirm, { onPositiveClick: () => deleteUser(r.id) }, {
        default: () => '警告：删除操作不可逆，将移除所有关联数据。',
        trigger: () => h(NButton, { size: 'tiny', type: 'error', quaternary: true, circle: true }, { icon: () => h(NIcon, null, { default: () => h(TrashOutline) }) })
      })
    ])
  }
]

const fetchUsers = async () => {
  loadingUsers.value = true
  try {
    const res = await request.get('/admin', { params: { page: 1, size: 50 } })
    users.value = res.data.records || []
  } catch (e) { message.error('拉取用户失败') }
  finally { loadingUsers.value = false }
}

const banUser = async (id) => {
  try {
    await request.put('/admin/ban', [id])
    message.success('已封禁')
    fetchUsers()
  } catch (e) { message.error('封禁失败') }
}

const unbanUser = async (id) => {
  try {
    await request.put('/admin/unban', [id])
    message.success('已解除限制')
    fetchUsers()
  } catch (e) { message.error('操作失败') }
}

const deleteUser = async (id) => {
  try {
    await request.delete(`/admin/${id}`)
    message.success('已移除')
    fetchUsers()
  } catch (e) { message.error('删除失败') }
}

// 证券池
const stocks = ref([])
const loadingStocks = ref(false)
const showAddStock = ref(false)
const stockForm = ref({ code: '', name: '', currentPrice: 10.0 })

const stockColumns = [
  { title: '证券代码', key: 'code', width: 100, render: r => h('code', { class: 'bg-slate-100 px-2 py-1 rounded text-xs font-mono font-bold' }, r.code) },
  { title: '证券名称', key: 'name', width: 150 },
  { title: '实时汇率', key: 'currentPrice', width: 120, render: r => h('span', { class: 'font-mono' }, r.currentPrice?.toFixed(2)) },
  {
    title: '移除',
    key: 'actions',
    width: 60,
    render: r => h(NPopconfirm, { onPositiveClick: () => deleteStock(r.id) }, {
      default: () => '下架该证券？',
      trigger: () => h(NButton, { size: 'tiny', type: 'error', quaternary: true, circle: true }, { icon: () => h(NIcon, null, { default: () => h(TrashOutline) }) })
    })
  }
]

const fetchStocks = async () => {
  loadingStocks.value = true
  try {
    const res = await request.get('/stocks', { params: { page: 1, size: 100 } })
    stocks.value = res.data.records || []
  } finally { loadingStocks.value = false }
}

const addStock = async () => {
  try {
    await request.post('/admin/stocks', stockForm.value)
    message.success('已上架')
    showAddStock.value = false
    fetchStocks()
  } catch (e) { message.error('添加失败') }
}

// 全员通告
const notifyForm = ref({ title: '', content: '', type: 'SYSTEM' })
const sendingNotify = ref(false)

const sendSystemNotify = async () => {
  if (!notifyForm.value.title || !notifyForm.value.content) {
    return message.warning('请填写完整')
  }
  sendingNotify.value = true
  try {
    await request.post('/admin/notify', notifyForm.value)
    message.success('公告已全员推送')
    notifyForm.value = { title: '', content: '', type: 'SYSTEM' }
  } catch (e) { message.error('推送失败') }
  finally { sendingNotify.value = false }
}

// 知识库
const knowledgeList = ref([])
const loadingKnowledge = ref(false)
const showAddKnowledge = ref(false)
const knowledgeForm = ref({ title: '', content: '' })

const knowledgeColumns = [
  { title: '命题', key: 'title', width: 200, ellipsis: { tooltip: true } },
  { title: '语料深度', key: 'content', ellipsis: { tooltip: true } },
  {
    title: '指令',
    key: 'actions',
    width: 60,
    render: r => h(NPopconfirm, { onPositiveClick: () => deleteKnowledge(r.id) }, {
      default: () => '删除该语料？其将不再作为 AI 决策参考。',
      trigger: () => h(NButton, { size: 'tiny', type: 'error', quaternary: true, circle: true }, { icon: () => h(NIcon, null, { default: () => h(TrashOutline) }) })
    })
  }
]

const fetchKnowledge = async () => {
  loadingKnowledge.value = true
  try {
    const res = await request.get('/knowledge')
    knowledgeList.value = res.data || []
  } finally { loadingKnowledge.value = false }
}

const addKnowledge = async () => {
  try {
    await request.post('/knowledge', knowledgeForm.value)
    message.success('语料已喂入')
    showAddKnowledge.value = false
    fetchKnowledge()
  } catch (e) { message.error('添加失败') }
}

onMounted(() => {
  fetchUsers()
  fetchStocks()
  fetchKnowledge()
})
</script>

<style scoped>
.premium-card {
  border-radius: 1.5rem;
  background: white;
  border: 1px solid #f1f5f9;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.02);
}

.premium-modal {
  border-radius: 2rem;
}

.admin-table :deep(.n-data-table-th) {
  background-color: #f8fafc;
  color: #64748b;
  font-weight: 800;
  text-transform: uppercase;
  font-size: 0.75rem;
  letter-spacing: 0.05em;
}

.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
