<template>
  <div class="container" style="padding:30px 0;max-width:900px">
    <div class="flex-between" style="margin-bottom:24px">
      <h2>订单详情</h2>
      <el-button @click="$router.push('/order/list')">返回订单列表</el-button>
    </div>
    <div v-if="order" class="card" style="padding:24px">
      <div class="flex-between" style="margin-bottom:20px;padding-bottom:16px;border-bottom:1px solid #f5f5f5">
        <div>
          <span style="color:var(--text-secondary)">订单号：</span>{{ order.orderNo }}
        </div>
        <el-tag :type="statusTag(order.status)" size="large">{{ statusText(order.status) }}</el-tag>
      </div>

      <h4 style="margin-bottom:12px">收货信息</h4>
      <div style="margin-bottom:20px;color:var(--text-secondary)">
        <div>{{ order.contactName }} {{ order.contactPhone }}</div>
        <div>{{ order.province }}{{ order.city }}{{ order.district }} {{ order.detail }}</div>
      </div>

      <h4 style="margin-bottom:12px">商品信息</h4>
      <div v-for="item in (order.items || [])" :key="item.id" class="flex" style="padding:12px 0;border-bottom:1px solid #f5f5f5">
        <el-image :src="item.mainImage" style="width:64px;height:64px;border-radius:4px" fit="cover">
          <template #error><div class="img-placeholder">无图</div></template>
        </el-image>
        <div style="flex:1;margin-left:12px">
          <div>{{ item.skuName }}</div>
          <div class="flex-between" style="margin-top:8px">
            <span class="price">{{ item.price }}</span>
            <span style="color:var(--text-secondary)">x{{ item.quantity }}</span>
          </div>
        </div>
      </div>

      <div style="text-align:right;margin-top:20px;line-height:2;color:var(--text-secondary)">
        <div>商品总额：¥{{ (order.totalAmount || 0).toFixed(2) }}</div>
        <div v-if="order.discountAmount">优惠金额：-¥{{ (order.discountAmount || 0).toFixed(2) }}</div>
        <div v-if="order.freight > 0">运费：¥{{ (order.freight || 0).toFixed(2) }}</div>
        <div style="margin-top:8px;font-size:18px">
          实付金额：<span class="price" style="font-size:24px">{{ (order.payAmount || 0).toFixed(2) }}</span>
        </div>
      </div>

      <div style="margin-top:20px;display:flex;gap:12px;justify-content:flex-end">
        <el-button v-if="order.status === 1" type="danger" @click="handleCancel">取消订单</el-button>
        <el-button v-if="order.status === 3" type="primary" @click="handleConfirm">确认收货</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, cancelOrder, confirmReceive } from '@/api/order'

const route = useRoute()
const order = ref(null)

const statusMap = { 1: '待支付', 2: '待发货', 3: '待收货', 4: '已完成', 5: '已取消', 6: '退款中', 7: '已退款' }
function statusText(s) { return statusMap[s] || '未知' }
function statusTag(s) {
  if (s === 1) return 'danger'
  if (s === 2 || s === 3) return 'warning'
  if (s === 4) return 'success'
  return 'info'
}

async function fetchDetail() {
  try {
    const res = await getOrderDetail(route.params.id)
    order.value = res.data
  } catch {}
}

async function handleCancel() {
  try {
    await ElMessageBox.prompt('请输入取消原因', '取消订单', { confirmButtonText: '确定' })
  } catch { return }
  try {
    await cancelOrder(order.value.id, '用户取消')
    ElMessage.success('订单已取消')
    fetchDetail()
  } catch {}
}

async function handleConfirm() {
  try {
    await ElMessageBox.confirm('确认已收到商品？', '确认收货', { type: 'warning' })
  } catch { return }
  try {
    await confirmReceive(order.value.id)
    ElMessage.success('确认收货成功')
    fetchDetail()
  } catch {}
}

onMounted(fetchDetail)
</script>

<style scoped lang="scss">
.img-placeholder { width: 64px; height: 64px; background: #f5f5f5;
  display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 10px; }
</style>
