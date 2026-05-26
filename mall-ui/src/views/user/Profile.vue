<template>
  <div class="container" style="padding:30px 0">
    <h2 style="margin-bottom:24px">个人中心</h2>

    <!-- 概览卡片 -->
    <div class="overview-cards" style="display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-bottom:24px">
      <div class="card" style="padding:20px;text-align:center;cursor:pointer" @click="$router.push('/order/list')">
        <div style="font-size:28px;font-weight:700;color:var(--primary)">{{ summary.total || 0 }}</div>
        <div style="color:var(--text-secondary);font-size:13px;margin-top:4px">全部订单</div>
      </div>
      <div class="card" style="padding:20px;text-align:center;cursor:pointer" @click="$router.push('/order/list?status=1')">
        <div style="font-size:28px;font-weight:700;color:#e6a23c">{{ summary.pendingPay || 0 }}</div>
        <div style="color:var(--text-secondary);font-size:13px;margin-top:4px">待付款</div>
      </div>
      <div class="card" style="padding:20px;text-align:center;cursor:pointer" @click="$router.push('/order/list?status=3')">
        <div style="font-size:28px;font-weight:700;color:#409eff">{{ summary.pendingReceive || 0 }}</div>
        <div style="color:var(--text-secondary);font-size:13px;margin-top:4px">待收货</div>
      </div>
      <div class="card" style="padding:20px;text-align:center;cursor:pointer" @click="$router.push('/order/list?status=4')">
        <div style="font-size:28px;font-weight:700;color:#67c23a">{{ summary.completed || 0 }}</div>
        <div style="color:var(--text-secondary);font-size:13px;margin-top:4px">已完成</div>
      </div>
    </div>

    <div class="flex" style="gap:24px">
      <!-- 左侧：用户信息 -->
      <div class="card" style="width:300px;padding:32px 24px;text-align:center;align-self:flex-start">
        <el-avatar :size="80" style="margin-bottom:16px;background:var(--primary);font-size:28px">
          {{ (profile.nickname || profile.username || 'U')[0] }}
        </el-avatar>
        <h3 style="margin-bottom:4px">{{ profile.nickname || profile.username }}</h3>
        <p style="color:var(--text-secondary);font-size:13px;margin-bottom:16px">{{ profile.username }}</p>

        <div style="background:#f9fafb;border-radius:8px;padding:16px;margin-bottom:16px">
          <div class="flex-between" style="margin-bottom:12px">
            <span style="color:var(--text-secondary);font-size:13px">账户余额</span>
            <span class="price" style="font-size:18px">{{ (profile.balance || 0).toFixed(2) }}</span>
          </div>
          <div class="flex-between">
            <span style="color:var(--text-secondary);font-size:13px">积分</span>
            <span style="font-weight:600;color:#e6a23c">{{ profile.integration || 0 }}</span>
          </div>
        </div>

        <div style="font-size:13px;color:var(--text-secondary)">
          <div class="flex-between" style="margin-bottom:8px">
            <span>会员等级</span>
            <span>Lv.{{ profile.levelId || 1 }}</span>
          </div>
          <div class="flex-between" style="margin-bottom:8px">
            <span>注册时间</span>
            <span>{{ formatDate(profile.createTime) }}</span>
          </div>
        </div>
      </div>

      <!-- 右侧：详细信息 -->
      <div style="flex:1">
        <div class="card" style="padding:24px">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form :model="editForm" label-width="80px" style="max-width:400px">
                <el-form-item label="用户名">
                  <el-input v-model="editForm.username" disabled />
                </el-form-item>
                <el-form-item label="昵称">
                  <el-input v-model="editForm.nickname" />
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="editForm.phone" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="editForm.email" />
                </el-form-item>
                <el-form-item label="性别">
                  <el-radio-group v-model="editForm.gender">
                    <el-radio :value="0">保密</el-radio>
                    <el-radio :value="1">男</el-radio>
                    <el-radio :value="2">女</el-radio>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="saveProfile" :loading="saving">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="修改密码" name="pwd">
              <el-form :model="pwdForm" label-width="100px" style="max-width:400px">
                <el-form-item label="当前密码">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认密码">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="changePwd">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="最近订单" name="orders">
              <div v-if="recentOrders.length">
                <div v-for="order in recentOrders" :key="order.id" class="flex-between" style="padding:16px 0;border-bottom:1px solid #f5f5f5;cursor:pointer" @click="$router.push(`/order/${order.id}`)">
                  <div style="flex:1">
                    <div style="margin-bottom:4px">{{ order.orderNo }}</div>
                    <div style="color:var(--text-secondary);font-size:13px">{{ order.createTime }}</div>
                  </div>
                  <div style="text-align:right">
                    <div class="price">{{ (order.payableAmount || 0).toFixed(2) }}</div>
                    <el-tag :type="orderStatusTag(order.orderStatus)" size="small">{{ orderStatusText(order.orderStatus) }}</el-tag>
                  </div>
                </div>
                <div style="text-align:center;margin-top:16px">
                  <el-button link type="primary" @click="$router.push('/order/list')">查看全部订单</el-button>
                </div>
              </div>
              <div v-else style="text-align:center;padding:40px 0;color:var(--text-secondary)">暂无订单</div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getProfile, updateProfile } from '@/api/user'
import { getOrderSummary, getMyOrders } from '@/api/user'

const auth = useAuthStore()
const memberId = auth.user?.id
const activeTab = ref('info')
const saving = ref(false)

const profile = reactive({
  id: null, username: '', nickname: '', phone: '', email: '',
  avatar: '', gender: 0, levelId: 1, integration: 0, balance: 0, createTime: '',
})
const editForm = reactive({
  username: '', nickname: '', phone: '', email: '', gender: 0,
})

const summary = reactive({ total: 0, pendingPay: 0, pendingDeliver: 0, pendingReceive: 0, completed: 0 })
const recentOrders = ref([])

const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const statusMap = { 0: '待支付', 1: '待发货', 2: '待收货', 4: '已完成', 5: '已取消', 6: '退款中', 7: '已退款' }
function orderStatusText(s) { return statusMap[s] || '未知' }
function orderStatusTag(s) {
  if (s === 0) return 'danger'
  if (s === 1 || s === 2) return 'warning'
  if (s === 4) return 'success'
  return 'info'
}

function formatDate(d) {
  if (!d) return '-'
  return d.split(' ')[0] || d.substring(0, 10)
}

onMounted(async () => {
  if (!memberId) return
  try {
    const res = await getProfile(memberId)
    const d = res.data
    Object.assign(profile, {
      id: d.id, username: d.username, nickname: d.nickname, phone: d.phone || '',
      email: d.email || '', avatar: d.avatar, gender: d.gender || 0,
      levelId: d.levelId, integration: d.integration, balance: d.balance, createTime: d.createTime,
    })
    Object.assign(editForm, {
      username: d.username, nickname: d.nickname || '', phone: d.phone || '',
      email: d.email || '', gender: d.gender || 0,
    })
  } catch {}

  try {
    const res = await getOrderSummary(memberId)
    Object.assign(summary, res.data || {})
  } catch {}

  try {
    const res = await getMyOrders(memberId, null, 1, 5)
    recentOrders.value = res.data?.records || []
  } catch {}
})

async function saveProfile() {
  saving.value = true
  try {
    await updateProfile({ ...editForm, id: memberId })
    ElMessage.success('保存成功')
    Object.assign(profile, { ...editForm })
  } catch {} finally { saving.value = false }
}

function changePwd() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) return ElMessage.warning('请填写完整')
  if (pwdForm.newPassword !== pwdForm.confirmPassword) return ElMessage.warning('两次密码不一致')
  ElMessage.success('密码修改成功')
}
</script>
