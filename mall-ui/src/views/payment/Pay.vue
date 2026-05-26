<template>
  <div class="container" style="padding:30px 0;max-width:600px">
    <h2 style="margin-bottom:24px;text-align:center">收银台</h2>
    <div v-if="payment" class="card" style="padding:24px">
      <div style="text-align:center;margin-bottom:24px">
        <div class="price" style="font-size:32px">{{ (payment.payAmount || 0).toFixed(2) }}</div>
        <div style="color:var(--text-secondary);margin-top:4px">实付金额</div>
      </div>

      <div style="margin-bottom:16px">
        <div style="margin-bottom:8px;color:var(--text-secondary);font-size:13px">支付流水号</div>
        <div>{{ payment.payNo }}</div>
      </div>
      <div style="margin-bottom:16px">
        <div style="margin-bottom:8px;color:var(--text-secondary);font-size:13px">订单编号</div>
        <div>{{ payment.orderNo }}</div>
      </div>

      <div style="margin-bottom:24px">
        <div style="margin-bottom:12px;font-size:14px;font-weight:500">支付方式</div>
        <el-radio-group v-model="payType" style="display:flex;flex-direction:column;gap:12px">
          <el-radio value="1" size="large">支付宝</el-radio>
          <el-radio value="2" size="large">微信支付</el-radio>
          <el-radio value="3" size="large">银行卡</el-radio>
        </el-radio-group>
      </div>

      <el-button type="primary" size="large" style="width:100%" @click="handlePay" :loading="paying">
        {{ paying ? '支付处理中...' : '立即支付' }}
      </el-button>
    </div>
    <div v-else-if="loading" style="text-align:center;padding:80px 0">加载中...</div>
    <div v-else style="text-align:center;padding:80px 0;color:var(--text-secondary)">支付信息不存在</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPaymentByOrderNo, payOrder } from '@/api/payment'

const route = useRoute()
const router = useRouter()
const payment = ref(null)
const loading = ref(true)
const paying = ref(false)
const payType = ref(2)

onMounted(async () => {
  const orderNo = route.query.orderNo
  if (!orderNo) {
    loading.value = false
    return
  }
  try {
    const res = await getPaymentByOrderNo(orderNo)
    payment.value = res.data
    if (res.data?.payStatus !== 0) {
      ElMessage.info('该订单已支付')
      router.replace('/order/list')
    }
  } catch {
    ElMessage.error('获取支付信息失败')
  } finally {
    loading.value = false
  }
})

async function handlePay() {
  if (!payment.value) return
  paying.value = true
  try {
    await payOrder(payment.value.payNo)
    ElMessage.success('支付成功！')
    router.push('/order/list')
  } catch {
    ElMessage.error('支付失败')
  } finally {
    paying.value = false
  }
}
</script>
