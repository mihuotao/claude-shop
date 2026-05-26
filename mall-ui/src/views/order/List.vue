<template>
  <div class="container" style="padding:30px 0">
    <h2 style="margin-bottom:24px">我的订单</h2>
    <el-tabs v-model="status" @tab-change="fetchOrders">
      <el-tab-pane label="全部" name="" />
      <el-tab-pane label="待支付" name="1" />
      <el-tab-pane label="待发货" name="2" />
      <el-tab-pane label="待收货" name="3" />
      <el-tab-pane label="已完成" name="4" />
      <el-tab-pane label="已取消" name="5" />
    </el-tabs>
    <div v-if="orders.length">
      <div v-for="order in orders" :key="order.id" class="card" style="padding:20px;margin-bottom:16px">
        <div class="flex-between" style="margin-bottom:12px;padding-bottom:12px;border-bottom:1px solid #f5f5f5">
          <span style="color:var(--text-secondary);font-size:13px">
            订单号：{{ order.orderNo }} | {{ order.createTime }}
          </span>
          <el-tag :type="statusTag(order.status)">{{ statusText(order.status) }}</el-tag>
        </div>
        <div v-for="item in (order.items || [])" :key="item.id" class="flex" style="padding:8px 0">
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
        <div class="flex-between" style="margin-top:12px;padding-top:12px;border-top:1px solid #f5f5f5">
          <span>共 {{ order.items?.length || 0 }} 件商品，
            合计：<span class="price" style="font-size:18px">{{ order.totalAmount }}</span>
          </span>
          <div class="flex" style="gap:8px">
            <el-button size="small" @click="$router.push(`/order/${order.id}`)">查看详情</el-button>
            <el-button v-if="order.status === 1" size="small" type="danger" @click="handleCancel(order)">取消订单</el-button>
            <el-button v-if="order.status === 3" size="small" type="primary" @click="handleConfirm(order)">确认收货</el-button>
          </div>
        </div>
      </div>
    </div>
    <div v-else class="card flex-center" style="padding:80px 0;color:var(--text-secondary)">暂无订单</div>
    <el-pagination v-if="total > 0" style="margin-top:24px;justify-content:center"
      v-model:current-page="pageNum" :page-size="pageSize" :total="total"
      layout="prev, pager, next" @current-change="fetchOrders" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderPage, cancelOrder, confirmReceive } from '@/api/order'

const status = ref('')
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const statusMap = { 1: '待支付', 2: '待发货', 3: '待收货', 4: '已完成', 5: '已取消', 6: '退款中', 7: '已退款' }
function statusText(s) { return statusMap[s] || '未知' }
function statusTag(s) {
  if (s === 1) return 'danger'
  if (s === 2 || s === 3) return 'warning'
  if (s === 4) return 'success'
  return 'info'
}

async function fetchOrders() {
  try {
    const res = await getOrderPage({ pageNum: pageNum.value, pageSize: pageSize.value, status: status.value || undefined })
    orders.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {}
}

async function handleCancel(order) {
  try {
    await ElMessageBox.prompt('请输入取消原因', '取消订单', { confirmButtonText: '确定', inputPlaceholder: '取消原因' })
  } catch { return }
  try {
    await cancelOrder(order.id, '用户取消')
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch {}
}

async function handleConfirm(order) {
  try {
    await ElMessageBox.confirm('确认已收到商品？', '确认收货', { type: 'warning' })
  } catch { return }
  try {
    await confirmReceive(order.id)
    ElMessage.success('确认收货成功')
    fetchOrders()
  } catch {}
}

onMounted(fetchOrders)
</script>

<style scoped lang="scss">
.img-placeholder { width: 64px; height: 64px; background: #f5f5f5;
  display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 10px; }
</style>
